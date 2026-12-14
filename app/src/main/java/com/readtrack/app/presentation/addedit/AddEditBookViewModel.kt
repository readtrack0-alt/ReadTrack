package com.readtrack.app.presentation.addedit

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.readtrack.app.data.model.Book
import com.readtrack.app.data.remote.BookDoc
import com.readtrack.app.data.repository.BookRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AddEditBookViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BookRepository(application)

    private val _uiState = MutableStateFlow(AddEditUiState(isLoading = false))
    val uiState: StateFlow<AddEditUiState> = _uiState

    private var currentBookId: String? = null

    private val _searchResults = MutableStateFlow<List<BookDoc>>(emptyList())
    val searchResults: StateFlow<List<BookDoc>> = _searchResults

    private val _selectedBook = MutableStateFlow<BookDoc?>(null)
    val selectedBook: StateFlow<BookDoc?> = _selectedBook

    private var searchJob: Job? = null

    fun loadBook(bookId: String) {
        currentBookId = bookId

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val book = repository.getBookById(bookId)

            if (book != null) {
                _uiState.value = _uiState.value.copy(
                    title = book.title,
                    author = book.author,
                    progress = book.progress.toString(),
                    isLoading = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Book not found"
                )
            }
        }
    }

    fun onTitleChange(value: String) {
        _uiState.value = _uiState.value.copy(
            title = value,
            error = null
        )
    }

    fun onAuthorChange(value: String) {
        _uiState.value = _uiState.value.copy(
            author = value,
            error = null
        )
    }

    fun onProgressChange(value: String) {
        _uiState.value = _uiState.value.copy(
            progress = value,
            error = null
        )
    }

    fun saveBook() {
        val state = _uiState.value

        if (state.title.isBlank() || state.author.isBlank()) {
            _uiState.value = state.copy(error = "Fields cannot be empty")
            return
        }

        val progressInt = (state.progress.toIntOrNull() ?: 0).coerceIn(0, 100)

        val book = Book(
            id = currentBookId ?: "",
            title = state.title,
            author = state.author,
            progress = progressInt
        )

        if (currentBookId == null) {
            repository.addBook(book)
        } else {
            repository.updateBook(book)
        }

        _uiState.value = state.copy(
            isSaved = true,
            error = null
        )
    }

    fun deleteBook() {
        currentBookId?.let {
            repository.deleteBook(it)
            _uiState.value = _uiState.value.copy(isSaved = true)
        }
    }

    fun searchBooks(query: String) {
        searchJob?.cancel()

        if (query.length < 3) {
            _searchResults.value = emptyList()
            return
        }

        searchJob = viewModelScope.launch {
            delay(400)
            val results = repository.searchBooks(query)
            _searchResults.value = results
        }
    }

    fun selectBook(book: BookDoc) {
        _selectedBook.value = book

        _uiState.value = _uiState.value.copy(
            title = book.title ?: "",
            author = book.author_name?.firstOrNull() ?: "",
            error = null
        )

        _searchResults.value = emptyList()
    }
}