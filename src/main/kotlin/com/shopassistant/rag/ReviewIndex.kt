package com.shopassistant.rag

import com.shopassistant.AppProperties
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.sql.Connection
import java.sql.DriverManager
import java.util.PriorityQueue

data class ReviewHit(
    val reviewId: String,
    val orderId: String,
    val score: Int,
    val createdAt: String?,
    val title: String?,
    val message: String?,
    val similarity: Double,
)

/**
 * Search customer reviews by meaning.
 *
 * Embeddings are computed once and stored in the review_embeddings table of the same SQLite file.
 * At startup they are loaded into one float array (about 41k x 384 = 63 MB). With this many
 * reviews an exact search (one dot product per review) takes a few milliseconds, so no
 * approximate vector index is needed.
 */
@Component
class ReviewIndex(private val props: AppProperties, private val embedder: Embedder) {

    private val log = LoggerFactory.getLogger(javaClass)
    private val dim = Embedder.DIMENSIONS
    private val reviewIds: Array<String>
    private val vectors: FloatArray
    private val positionById: Map<String, Int>

    init {
        connect().use { conn ->
            buildMissingEmbeddings(conn)
            val ids = mutableListOf<String>()
            val blobs = mutableListOf<ByteArray>()
            conn.createStatement().use { st ->
                st.executeQuery("SELECT review_id, embedding FROM review_embeddings ORDER BY review_id").use { rs ->
                    while (rs.next()) {
                        ids += rs.getString(1)
                        blobs += rs.getBytes(2)
                    }
                }
            }
            reviewIds = ids.toTypedArray()
            vectors = FloatArray(ids.size * dim)
            blobs.forEachIndexed { i, blob ->
                ByteBuffer.wrap(blob).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(vectors, i * dim, dim)
            }
            positionById = ids.withIndex().associate { (i, id) -> id to i }
            log.info("Review index loaded: {} reviews", ids.size)
        }
    }

    val size: Int get() = reviewIds.size

    /**
     * Returns the reviews closest in meaning to [query].
     * If [onlyReviewIds] is given, only those reviews are considered (used for SQL filters).
     */
    fun search(query: String, limit: Int, onlyReviewIds: Collection<String>? = null): List<ReviewHit> {
        val q = embedder.embedQuery(query)
        val positions: Sequence<Int> = onlyReviewIds?.asSequence()?.mapNotNull { positionById[it] }?.distinct()
            ?: (0 until reviewIds.size).asSequence()

        // Keep the best `limit` matches in a min-heap.
        val top = PriorityQueue<Pair<Int, Float>>(compareBy { it.second })
        for (p in positions) {
            var dot = 0f
            val base = p * dim
            for (d in 0 until dim) dot += q[d] * vectors[base + d]
            if (top.size < limit) top.add(p to dot)
            else if (dot > top.peek().second) { top.poll(); top.add(p to dot) }
        }
        val ranked = top.sortedByDescending { it.second }
        val details = loadDetails(ranked.map { reviewIds[it.first] })
        return ranked.mapNotNull { (p, sim) -> details[reviewIds[p]]?.copy(similarity = sim.toDouble()) }
    }

    private fun loadDetails(ids: List<String>): Map<String, ReviewHit> {
        if (ids.isEmpty()) return emptyMap()
        val placeholders = ids.joinToString(",") { "?" }
        connect().use { conn ->
            conn.prepareStatement(
                """SELECT review_id, MIN(order_id), MAX(score), MAX(created_at), MAX(title), MAX(message)
                   FROM reviews WHERE review_id IN ($placeholders) GROUP BY review_id""",
            ).use { st ->
                ids.forEachIndexed { i, id -> st.setString(i + 1, id) }
                st.executeQuery().use { rs ->
                    val out = mutableMapOf<String, ReviewHit>()
                    while (rs.next()) {
                        out[rs.getString(1)] = ReviewHit(
                            rs.getString(1), rs.getString(2), rs.getInt(3), rs.getString(4), rs.getString(5), rs.getString(6), 0.0,
                        )
                    }
                    return out
                }
            }
        }
    }

    /** Embeds every review with text that has no embedding yet. Takes a few minutes the first time. */
    private fun buildMissingEmbeddings(conn: Connection) {
        conn.createStatement().use {
            it.execute("CREATE TABLE IF NOT EXISTS review_embeddings (review_id TEXT PRIMARY KEY, embedding BLOB NOT NULL)")
        }
        val todo = mutableListOf<Pair<String, String>>()
        conn.createStatement().use { st ->
            st.executeQuery(
                """SELECT review_id, TRIM(COALESCE(MAX(title) || '. ', '') || COALESCE(MAX(message), '')) AS text
                   FROM reviews
                   WHERE (title IS NOT NULL OR message IS NOT NULL)
                     AND review_id NOT IN (SELECT review_id FROM review_embeddings)
                   GROUP BY review_id""",
            ).use { rs -> while (rs.next()) todo += rs.getString(1) to rs.getString(2) }
        }
        // Texts like ".", "****" or line breaks carry no meaning but still get a vector, and that vector
        // shows up in searches on rare topics. Skip them, and remove any stored earlier.
        val junk = todo.filter { isJunk(it.second) }.map { it.first }.toMutableList()
        todo.removeAll { isJunk(it.second) }
        conn.createStatement().use { st ->
            st.executeQuery(
                """SELECT e.review_id, TRIM(COALESCE(MAX(r.title) || '. ', '') || COALESCE(MAX(r.message), ''))
                   FROM review_embeddings e JOIN reviews r USING (review_id) GROUP BY e.review_id""",
            ).use { rs -> while (rs.next()) if (isJunk(rs.getString(2) ?: "")) junk += rs.getString(1) }
        }
        if (junk.isNotEmpty()) {
            conn.prepareStatement("DELETE FROM review_embeddings WHERE review_id = ?").use { del ->
                junk.forEach { del.setString(1, it); del.addBatch() }
                del.executeBatch()
            }
        }
        if (todo.isEmpty()) return

        log.info("Embedding {} reviews (first run only)...", todo.size)
        val started = System.currentTimeMillis()
        todo.sortBy { it.second.length } // similar lengths in a batch means less padding
        conn.autoCommit = false
        conn.prepareStatement("INSERT INTO review_embeddings (review_id, embedding) VALUES (?, ?)").use { insert ->
            todo.chunked(BATCH_SIZE).forEachIndexed { i, batch ->
                val embeddings = embedder.embedPassages(batch.map { it.second })
                batch.zip(embeddings).forEach { (review, vector) ->
                    val bytes = ByteBuffer.allocate(dim * 4).order(ByteOrder.LITTLE_ENDIAN)
                    bytes.asFloatBuffer().put(vector)
                    insert.setString(1, review.first)
                    insert.setBytes(2, bytes.array())
                    insert.addBatch()
                }
                insert.executeBatch()
                conn.commit()
                val done = minOf((i + 1) * BATCH_SIZE, todo.size)
                if (i % 50 == 0 || done == todo.size) log.info("  {} / {}", done, todo.size)
            }
        }
        conn.autoCommit = true
        log.info("Embedded {} reviews in {} s", todo.size, (System.currentTimeMillis() - started) / 1000)
    }

    /** Fewer than 2 letters: nothing to search for ("ok" and "bom" are kept). */
    private fun isJunk(text: String) = text.count { it.isLetter() } < 2

    private fun connect(): Connection = DriverManager.getConnection("jdbc:sqlite:${File(props.dbPath).absolutePath}")

    companion object {
        private const val BATCH_SIZE = 64
    }
}
