package com.shopassistant

import com.shopassistant.db.SqlRunner
import com.shopassistant.db.UnsafeQueryException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.sql.SQLException

/** Checks that model-written SQL cannot change the database. Uses data/olist.db. */
class SqlRunnerTest {

    private val runner = SqlRunner(
        AppProperties(dbPath = "data/olist.db", embeddingModelPath = "unused", model = "unused", maxRows = 5, queryTimeoutSeconds = 5, maxToolCalls = 1),
    )

    @Test
    fun `runs a select`() {
        val r = runner.run("SELECT COUNT(*) AS n FROM orders")
        assertEquals(listOf("n"), r.columns)
        assertEquals(99441, (r.rows[0][0] as Number).toInt())
    }

    @Test
    fun `caps rows and reports truncation`() {
        val r = runner.run("SELECT order_id FROM orders")
        assertEquals(5, r.rows.size)
        assertTrue(r.truncated)
    }

    @Test
    fun `rejects writes`() {
        assertThrows<UnsafeQueryException> { runner.run("DELETE FROM orders") }
        assertThrows<UnsafeQueryException> { runner.run("DROP TABLE orders") }
        assertThrows<UnsafeQueryException> { runner.run("UPDATE orders SET status = 'x'") }
    }

    @Test
    fun `rejects several statements`() {
        assertThrows<UnsafeQueryException> { runner.run("SELECT 1; DELETE FROM orders") }
    }

    @Test
    fun `read-only connection blocks writes hidden in a WITH`() {
        // Passes the keyword check, but SQLite refuses it because the connection is read-only.
        assertThrows<SQLException> {
            runner.run("WITH x AS (SELECT 1) DELETE FROM orders WHERE order_id IN (SELECT * FROM x)")
        }
        assertEquals(99441, (runner.run("SELECT COUNT(*) FROM orders").rows[0][0] as Number).toInt())
    }
}
