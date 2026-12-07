package com.readtrack.app.data.remote

data class OpenLibraryResponse(
    val docs: List<BookDoc>
)

data class BookDoc(
    val title: String?,
    val author_name: List<String>?
)