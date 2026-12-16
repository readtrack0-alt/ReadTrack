package com.readtrack.app.data.repository

import android.content.Context
import com.google.firebase.firestore.ListenerRegistration
import com.readtrack.app.data.local.AppDatabase
import com.readtrack.app.data.local.toDomain
import com.readtrack.app.data.local.toEntity
import com.readtrack.app.data.model.Book
import com.readtrack.app.data.remote.BookDoc
import com.readtrack.app.data.remote.FirestoreService
import com.readtrack.app.data.remote.NetworkMonitor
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

    val networkMonitor = NetworkMonitor(context)

    private var firestoreListener: ListenerRegistration? = null

    fun observeBooks(): Flow<List<Book>> {
        return dao.getBooks().map { list -> list.map { it.toDomain() } }
    }

    private fun attachFirestoreListener(onError: (String) -> Unit = {}) {
        firestoreListener?.remove()
        firestoreListener = booksRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                onError(error.message ?: "Unknown error")
                return@addSnapshotListener
            }
            val books = snapshot?.documents?.mapNotNull {
                it.toObject(Book::class.java)
            } ?: emptyList()

            scope.launch {
                dao.insertBooks(books.map { it.toEntity(isSynced = true) })
            }
        }
    }

    // When offline: just pause the listener. Room data stays intact for offline reading.
    // When cache is cleared externally (Settings > Clear Cache), Room is empty → nothing shows.
    private fun detachFirestoreListener() {
        firestoreListener?.remove()
        firestoreListener = null
    }

    fun startNetworkAwareSync(onError: (String) -> Unit = {}) {
        scope.launch {
            networkMonitor.isOnline.collect { online ->
                if (online) {
                    syncPendingBooks()
                    attachFirestoreListener(onError)
                } else {
                    detachFirestoreListener()
                }
            }
        }
    }

    fun addBook(book: Book) {
        val doc = booksRef.document()
        val newBook = book.copy(id = doc.id)

        scope.launch {
            dao.insertBooks(listOf(newBook.toEntity(isSynced = false)))

            if (networkMonitor.isOnline.value) {
                doc.set(newBook)
                    .addOnSuccessListener { scope.launch { dao.markSynced(newBook.id) } }
            }
        }
    }

    fun updateBook(book: Book) {
        scope.launch {
            dao.insertBooks(listOf(book.toEntity(isSynced = false)))

            if (networkMonitor.isOnline.value) {
                booksRef.document(book.id).set(book)
                    .addOnSuccessListener { scope.launch { dao.markSynced(book.id) } }
            }
        }
    }

    fun deleteBook(bookId: String) {
        scope.launch {
            dao.markDeleted(bookId)

            if (networkMonitor.isOnline.value) {
                booksRef.document(bookId).delete()
                    .addOnSuccessListener { scope.launch { dao.hardDeleteBook(bookId) } }
            }
        }
    }

    suspend fun getBookById(bookId: String): Book? {
        return dao.getBooks()
            .map { list -> list.find { it.id == bookId }?.toDomain() }
            .firstOrNull()
    }

    private fun syncPendingBooks() {
        scope.launch {
            val pending = dao.getUnsyncedBooks()
            for (entity in pending) {
                if (entity.isDeleted) {
                    booksRef.document(entity.id).delete()
                        .addOnSuccessListener { scope.launch { dao.hardDeleteBook(entity.id) } }
                } else {
                    val book = entity.toDomain()
                    booksRef.document(entity.id).set(book)
                        .addOnSuccessListener { scope.launch { dao.markSynced(entity.id) } }
                }
            }
        }
    }

    suspend fun searchBooks(query: String): List<BookDoc> {
        return try {
            RetrofitInstance.api.searchBooks(query).docs
        } catch (e: Exception) {
            emptyList()
        }
    }
}