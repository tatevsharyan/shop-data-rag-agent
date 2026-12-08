package com.shopassistant.eval

import com.shopassistant.AppProperties
import com.shopassistant.rag.Embedder
import com.shopassistant.rag.ReviewHit
import com.shopassistant.rag.ReviewIndex
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import tools.jackson.databind.json.JsonMapper
import java.io.File
import java.text.Normalizer
import java.time.LocalDate

/**
 * Measures review search quality without calling Claude.
 *
 * For each English query in eval/retrieval/cases.json we take the top 10 reviews and check:
 * - precision@10: share of results whose text contains one of the case's Portuguese keywords
 *   (accents removed, case ignored). The keyword lists are approximate labels, so the report
 *   lists every miss for a human to check.
 * - star agreement@10: for complaint queries, share of results with 1-2 stars; for praise, 4-5 stars.
 *
 * Run: mvn test -Dgroups=eval -Dsurefire.excludedGroups=
 * Writes eval/retrieval/report.md.
 */
@Tag("eval")
class RetrievalEvalTest {

    data class Case(val id: String, val query: String, val relevant: Regex, val stars: String?)

    data class CaseResult(val case: Case, val hits: List<ReviewHit>, val relevant: List<Boolean>, val starsOk: List<Boolean>?) {
        val precision = relevant.count { it }.toDouble() / hits.size
        val precisionAt5 = relevant.take(5).count { it }.toDouble() / minOf(5, hits.size)
        val starAgreement = starsOk?.let { it.count { ok -> ok }.toDouble() / it.size }
    }

    private val k = 10

    @Test
    fun `review search quality`() {
        val props = AppProperties(
            dbPath = "data/olist.db", embeddingModelPath = "models/multilingual-e5-small",
            model = "unused", maxRows = 1, queryTimeoutSeconds = 10, maxToolCalls = 1,
        )
        val index = ReviewIndex(props, Embedder(props))
        val cases = loadCases(File("eval/retrieval/cases.json"))

        val started = System.currentTimeMillis()
        val results = cases.map { c ->
            val hits = index.search(c.query, k)
            val relevant = hits.map { c.relevant.containsMatchIn(normalize("${it.title ?: ""} ${it.message ?: ""}")) }
            val starsOk = when (c.stars) {
                "low" -> hits.map { it.score <= 2 }
                "high" -> hits.map { it.score >= 4 }
                else -> null
            }
            CaseResult(c, hits, relevant, starsOk)
        }
        val msPerQuery = (System.currentTimeMillis() - started) / cases.size

        val report = buildReport(results, index.size, msPerQuery)
        File("eval/retrieval/report.md").writeText(report)
        println(report.substringBefore("## Per case"))
    }

    private fun loadCases(file: File): List<Case> {
        @Suppress("UNCHECKED_CAST")
        val raw = JsonMapper.builder().build().readValue(file, List::class.java) as List<Map<String, Any?>>
        return raw.map {
            Case(it["id"] as String, it["query"] as String, Regex(it["relevant"] as String), it["stars"] as String?)
        }
    }

    /** Lowercase and strip accents, so "não" matches "nao". */
    private fun normalize(s: String) =
        Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}"), "")

    private fun pct(x: Double) = "%.0f%%".format(x * 100)

    private fun buildReport(results: List<CaseResult>, indexSize: Int, msPerQuery: Long): String = buildString {
        val meanP = results.map { it.precision }.average()
        val meanP5 = results.map { it.precisionAt5 }.average()
        val starCases = results.filter { it.starAgreement != null }
        val meanStars = starCases.map { it.starAgreement!! }.average()

        appendLine("# Review search evaluation")
        appendLine()
        appendLine("Run on ${LocalDate.now()} · ${results.size} queries · top $k results each · $indexSize reviews indexed · ~$msPerQuery ms per query")
        appendLine()
        appendLine("| Metric | Score |")
        appendLine("|---|---|")
        appendLine("| **Precision@10** (keyword-labelled) | **${pct(meanP)}** |")
        appendLine("| Precision@5 | ${pct(meanP5)} |")
        appendLine("| Star agreement@10 (${starCases.size} complaint/praise queries) | ${pct(meanStars)} |")
        appendLine()
        appendLine("Relevance labels are Portuguese keyword patterns (see `cases.json`), so they are approximate: a result marked ✗ can be a real miss or a synonym the pattern doesn't cover. Every ✗ is listed below.")
        appendLine()
        appendLine("| Case | Query | P@10 | P@5 | Stars |")
        appendLine("|---|---|---|---|---|")
        results.sortedBy { it.precision }.forEach {
            appendLine("| ${it.case.id} | ${it.case.query} | ${pct(it.precision)} | ${pct(it.precisionAt5)} | ${it.starAgreement?.let(::pct) ?: "–"} |")
        }
        appendLine()
        appendLine("## Per case")
        results.forEach { r ->
            appendLine()
            appendLine("### ${r.case.id}: \"${r.case.query}\" (P@10 ${pct(r.precision)})")
            appendLine()
            r.hits.forEachIndexed { i, h ->
                val text = listOfNotNull(h.title, h.message).joinToString(" | ").replace(Regex("\\s+"), " ").take(140)
                appendLine("${i + 1}. ${if (r.relevant[i]) "✓" else "✗"} ${h.score}★ `${"%.3f".format(h.similarity)}` $text")
            }
        }
    }
}
