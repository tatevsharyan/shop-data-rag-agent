package com.shopassistant.db

import org.springframework.stereotype.Component

/**
 * Describes the database for the model: each table's CREATE statement
 * (which includes our column comments) plus its row count.
 * The search index tables (review_embeddings, reviews_fts) are left out: Claude reaches them through search_reviews.
 * Built once at startup, so the system prompt stays identical and can be cached.
 */
@Component
class SchemaService(sqlRunner: SqlRunner) {

    val description: String = sqlRunner.connection().use { conn ->
        val tables = conn.createStatement().use { st ->
            st.executeQuery(
                "SELECT name, sql FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' AND name != 'review_embeddings' AND name NOT LIKE 'reviews_fts%' ORDER BY name",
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
