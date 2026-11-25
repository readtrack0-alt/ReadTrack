package com.readtrack.app.data.model

data class Book(
    val id: String = "",
    val title: String = "",
    val author: String = "",
    val progress: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)