package com.sandeb.androidmastery.data.staticdata

import com.sandeb.androidmastery.domain.model.Article

object StaticArticles {
    val items = listOf(
        Article(1, "Build with clear boundaries", "Keep presentation, domain, and data responsibilities easy to understand."),
        Article(2, "Prefer observable local data", "Room Flow keeps the UI current when persisted data changes."),
        Article(3, "Make failures recoverable", "Expose a useful message and a direct retry action for remote requests.")
    )
}
