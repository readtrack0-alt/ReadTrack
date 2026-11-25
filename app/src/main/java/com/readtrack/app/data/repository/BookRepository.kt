package com.readtrack.app.data.repository

import com.readtrack.app.data.model.Book
import com.readtrack.app.data.remote.FirestoreService

class BookRepository {

    private val booksRef = FirestoreService.getUserBooksCollection()

    fun addBook(book: Book) {
        val doc = booksRef.document()
        val newBook = book.copy(id = doc.id)
        doc.set(newBook)
    }
}