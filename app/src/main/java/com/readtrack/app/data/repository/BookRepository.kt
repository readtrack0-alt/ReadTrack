package com.readtrack.app.data.repository

import com.readtrack.app.data.model.Book
import com.readtrack.app.data.remote.BookDoc
import com.readtrack.app.data.remote.FirestoreService
import com.readtrack.app.data.remote.RetrofitInstance

class BookRepository {

    private val booksRef = FirestoreService.getUserBooksCollection()

    fun addBook(book: Book) {
        val doc = booksRef.document()
        val newBook = book.copy(id = doc.id)
        doc.set(newBook)
    }

    fun listenToBooks(
        onResult: (List<Book>) -> Unit,
        onError: (String) -> Unit
    ) {
        booksRef.addSnapshotListener { snapshot, error ->

            if (error != null) {
                onError(error.message ?: "Unknown error")
                return@addSnapshotListener
            }

            val books = snapshot?.documents?.mapNotNull {
                it.toObject(Book::class.java)
            } ?: emptyList()

            onResult(books)
        }
    }

    fun getBookById(
        bookId: String,
        onResult: (Book?) -> Unit
    ) {
        booksRef.document(bookId).get()
            .addOnSuccessListener { doc ->
                onResult(doc.toObject(Book::class.java))
            }
    }

    fun updateBook(book: Book) {
        booksRef.document(book.id).set(book)
    }

    fun deleteBook(bookId: String) {
        booksRef.document(bookId).delete()
    }

    suspend fun searchBooks(query: String): List<BookDoc> {
        return try {
            val response = RetrofitInstance.api.searchBooks(query)
            response.docs
        } catch (e: Exception) {
            emptyList()
        }
    }
}