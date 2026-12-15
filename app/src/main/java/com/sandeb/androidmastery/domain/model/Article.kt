package com.sandeb.androidmastery.domain.model

data class Article(val id: Int, val title: String, val body: String)

enum class DataSource(val label: String) {
    Remote("Remote API"), Database("Room Database"), Static("Static Data")
}
