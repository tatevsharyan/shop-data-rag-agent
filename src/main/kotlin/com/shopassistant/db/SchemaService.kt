package com.shopassistant.db

import org.springframework.stereotype.Component

/**
 * Describes the database for the model: each table's CREATE statement
 * (which includes our column comments) plus its row count.
 * The review_embeddings table is left out: Claude reaches it through the search_reviews tool.
 * Built once at startup, so the system prompt stays identical and can be cached.
 */
@Component
class SchemaService(sqlRunner: SqlRunner) {

    val description: String = sqlRunner.connection().use { conn ->
        val tables = conn.createStatement().use { st ->
            st.executeQuery(
                "SELECT name, sql FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' AND name != 'review_embeddings' ORDER BY name",
            ).use { rs ->
                buildList { while (rs.next()) add(rs.getString("name") to rs.getString("sql")) }
            }
        }
        tables.joinToString("\n\n") { (name, ddl) ->
            val count = conn.createStatement().use { st ->
                st.executeQuery("SELECT COUNT(*) FROM \"$name\"").use { rs -> rs.next(); rs.getLong(1) }
            }
            "-- $name: $count rows\n$ddl;"
        }
    }
}
