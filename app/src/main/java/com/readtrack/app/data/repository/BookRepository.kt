package com.readtrack.app.data.repository

import android.content.Context
import com.readtrack.app.data.local.AppDatabase
import com.readtrack.app.data.local.toDomain
import com.readtrack.app.data.local.toEntity
import com.readtrack.app.data.model.Book
import com.readtrack.app.data.remote.BookDoc
import com.readtrack.app.data.remote.FirestoreService
import com.readtrack.app.data.remote.RetrofitInstance
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class BookRepository(context: Context) {

    private val booksRef = FirestoreService.getUserBooksCollection()

    private val db = AppDatabase.getDatabase(context)
    private val dao = db.bookDao()

    private val scope = CoroutineScope(Dispatchers.IO)

    fun observeBooks(): Flow<List<Book>> {
        return dao.getBooks().map { list ->
            list.map { it.toDomain() }
        }
    }

    fun listenToBooks(
        onError: (String) -> Unit = {}
    ) {
        booksRef.addSnapshotListener { snapshot, error ->

            if (error != null) {
                onError(error.message ?: "Unknown error")
                return@addSnapshotListener
            }

            val books = snapshot?.documents?.mapNotNull {
                it.toObject(Book::class.java)
            } ?: emptyList()

            scope.launch {
                dao.insertBooks(books.map { it.toEntity() })
            }
        }
    }

    fun addBook(book: Book) {

        val doc = booksRef.document()
        val newBook = book.copy(id = doc.id)

        scope.launch {
            dao.insertBooks(listOf(newBook.toEntity()))
        }

        doc.set(newBook)
    }

    suspend fun getBookById(bookId: String): Book? {
        return dao.getBooks()
            .map { list -> list.find { it.id == bookId }?.toDomain() }
            .let { flow -> flow }
            .firstOrNull()
    }

    fun updateBook(book: Book) {

        scope.launch {
            dao.insertBooks(listOf(book.toEntity()))
        }

        booksRef.document(book.id).set(book)
    }

    fun deleteBook(bookId: String) {

        scope.launch {
            dao.deleteBook(bookId)
        }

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