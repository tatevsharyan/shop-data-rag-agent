package com.shopassistant.db

import com.shopassistant.AppProperties
import org.sqlite.Function
import org.sqlite.SQLiteConfig
import org.sqlite.SQLiteDataSource
import org.springframework.stereotype.Component
import java.io.File
import java.sql.Connection
import java.text.Normalizer

data class QueryResult(
    val columns: List<String>,
    val rows: List<List<Any?>>,
    val truncated: Boolean,
)

class UnsafeQueryException(message: String) : RuntimeException(message)

/**
 * Runs SQL written by the model. Three layers of protection:
 * 1. The connection is opened read-only, so SQLite itself refuses writes.
 * 2. Only a single SELECT / WITH statement is accepted.
 * 3. Results are capped at maxRows and each query has a timeout.
 */
@Component
class SqlRunner(private val props: AppProperties) {

    private val dataSource = SQLiteDataSource(
        SQLiteConfig().apply {
            setReadOnly(true)
        },
    ).apply {
        val file = File(props.dbPath)
        require(file.exists()) { "Database not found at ${file.absolutePath}. Run scripts/build_db.sh first." }
        url = "jdbc:sqlite:${file.absolutePath}"
    }

    /** A read-only connection with the unaccent() SQL function added. */
    fun connection(): Connection = dataSource.connection.also { Function.create(it, "unaccent", Unaccent()) }

    fun run(sql: String, maxRows: Int = props.maxRows): QueryResult {
        val statement = validate(sql)
        connection().use { conn ->
            conn.createStatement().use { st ->
                st.queryTimeout = props.queryTimeoutSeconds
                st.maxRows = maxRows + 1 // one extra row tells us the result was cut off
                st.executeQuery(statement).use { rs ->
                    val meta = rs.metaData
                    val columns = (1..meta.columnCount).map { meta.getColumnLabel(it) }
                    val rows = mutableListOf<List<Any?>>()
                    while (rs.next()) {
                        rows += (1..meta.columnCount).map { rs.getObject(it) }
                    }
                    val truncated = rows.size > maxRows
                    return QueryResult(columns, rows.take(maxRows), truncated)
                }
            }
        }
    }

    private fun validate(sql: String): String {
        val trimmed = sql.trim().removeSuffix(";").trim()
        if (trimmed.isEmpty()) throw UnsafeQueryException("Empty query.")
        if (trimmed.contains(';')) throw UnsafeQueryException("Only one statement is allowed.")
        val firstWord = trimmed.substringBefore(' ').substringBefore('\n').lowercase()
        if (firstWord != "select" && firstWord != "with") {
            throw UnsafeQueryException("Only SELECT queries are allowed.")
        }
        return trimmed
    }
}

/**
 * unaccent(text): lowercase and remove accents, so unaccent('NÃO VEIO') = 'nao veio'.
 * SQLite's own lower() only handles A-Z, which makes LIKE searches on Portuguese text miss matches.
 */
class Unaccent : Function() {
    override fun xFunc() {
        val text = value_text(0)
        if (text == null) result() else result(unaccent(text))
    }

    companion object {
        fun unaccent(text: String): String =
            Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}"), "")
    }
}
