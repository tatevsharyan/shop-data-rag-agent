package com.shopassistant.web

import com.shopassistant.rag.ReviewHit
import com.shopassistant.rag.ReviewIndex
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/** Direct access to the review search, without Claude. Handy for checking search quality. */
@RestController
@RequestMapping("/api")
class SearchController(private val reviewIndex: ReviewIndex) {

    @GetMapping("/search")
    fun search(
        @RequestParam q: String,
        @RequestParam(required = false) keywords: String?,
        @RequestParam(defaultValue = "10") limit: Int,
    ): List<ReviewHit> = reviewIndex.search(q, limit.coerceIn(1, 50), keywords = keywords?.takeIf { it.isNotBlank() })
}
