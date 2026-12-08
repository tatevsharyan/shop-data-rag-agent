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
 * Measures review search quality without calling Claude, for two modes:
 * - meaning: search by meaning only (the English query)
 * - hybrid: search by meaning + keyword search on the case's Portuguese keywords, merged by rank fusion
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

    data class Case(val id: String, val query: String, val keywords: String, val relevant: Regex, val stars: String?)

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

        val meaning = evaluate(cases) { index.search(it.query, k) }
        val hybrid = evaluate(cases) { index.search(it.query, k, keywords = it.keywords) }

        val report = buildReport(meaning, hybrid, index.size)
        File("eval/retrieval/report.md").writeText(report)
        println(report.substringBefore("## Per case"))
    }

    private data class Run(val results: List<CaseResult>, val msPerQuery: Long)

    private fun evaluate(cases: List<Case>, search: (Case) -> List<ReviewHit>): Run {
        val started = System.currentTimeMillis()
        val results = cases.map { c ->
            val hits = search(c)
            val relevant = hits.map { c.relevant.containsMatchIn(normalize("${it.title ?: ""} ${it.message ?: ""}")) }
            val starsOk = when (c.stars) {
                "low" -> hits.map { it.score <= 2 }
                "high" -> hits.map { it.score >= 4 }
                else -> null
            }
            CaseResult(c, hits, relevant, starsOk)
        }
        return Run(results, (System.currentTimeMillis() - started) / cases.size)
    }

    private fun loadCases(file: File): List<Case> {
        @Suppress("UNCHECKED_CAST")
        val raw = JsonMapper.builder().build().readValue(file, List::class.java) as List<Map<String, Any?>>
        return raw.map {
            Case(it["id"] as String, it["query"] as String, it["keywords"] as String, Regex(it["relevant"] as String), it["stars"] as String?)
        }
    }

    /** Lowercase and strip accents, so "não" matches "nao". */
    private fun normalize(s: String) =
        Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}"), "")

    private fun pct(x: Double) = "%.0f%%".format(x * 100)

    private fun summary(run: Run): Triple<Double, Double, Double> = Triple(
        run.results.map { it.precision }.average(),
        run.results.map { it.precisionAt5 }.average(),
        run.results.mapNotNull { it.starAgreement }.average(),
    )

    private fun buildReport(meaning: Run, hybrid: Run, indexSize: Int): String = buildString {
        val (mP, mP5, mS) = summary(meaning)
        val (hP, hP5, hS) = summary(hybrid)
        val n = meaning.results.size

        appendLine("# Review search evaluation")
        appendLine()
        appendLine("Run on ${LocalDate.now()} · $n queries · top $k results each · $indexSize reviews indexed")
        appendLine()
        appendLine("| Metric | Meaning only | Hybrid (meaning + keywords) |")
        appendLine("|---|---|---|")
        appendLine("| **Precision@10** | ${pct(mP)} | **${pct(hP)}** |")
        appendLine("| Precision@5 | ${pct(mP5)} | ${pct(hP5)} |")
        appendLine("| Star agreement@10 | ${pct(mS)} | ${pct(hS)} |")
        appendLine("| Time per query | ${meaning.msPerQuery} ms | ${hybrid.msPerQuery} ms |")
        appendLine()
        appendLine("Relevance labels are Portuguese keyword patterns (`relevant` in `cases.json`), so they are approximate: a result marked ✗ can be a real miss or a synonym the pattern doesn't cover.")
        appendLine("The hybrid mode searches with each case's `keywords` (a short translation, like Claude would pass). These overlap with the labels, which favours keyword search, so the per-case lists below matter more than the headline number.")
        appendLine()
        appendLine("| Case | Query | Keywords | P@10 meaning | P@10 hybrid | Stars meaning | Stars hybrid |")
        appendLine("|---|---|---|---|---|---|---|")
        meaning.results.zip(hybrid.results).sortedBy { it.second.precision - it.first.precision }.forEach { (m, h) ->
            appendLine("| ${m.case.id} | ${m.case.query} | ${m.case.keywords} | ${pct(m.precision)} | ${pct(h.precision)} | ${m.starAgreement?.let(::pct) ?: "–"} | ${h.starAgreement?.let(::pct) ?: "–"} |")
        }
        appendLine()
        appendLine("## Per case")
        meaning.results.zip(hybrid.results).forEach { (m, h) ->
            appendLine()
            appendLine("### ${m.case.id}: \"${m.case.query}\"")
            for ((label, r) in listOf("Meaning only" to m, "Hybrid, keywords: ${m.case.keywords}" to h)) {
                appendLine()
                appendLine("**$label** (P@10 ${pct(r.precision)})")
                appendLine()
                r.hits.forEachIndexed { i, hit ->
                    val text = listOfNotNull(hit.title, hit.message).joinToString(" | ").replace(Regex("\\s+"), " ").take(140)
                    val kw = if (hit.keywordMatch) " 🔑" else ""
                    appendLine("${i + 1}. ${if (r.relevant[i]) "✓" else "✗"} ${hit.score}★ `${"%.3f".format(hit.similarity)}`$kw $text")
                }
            }
        }
    }
}
