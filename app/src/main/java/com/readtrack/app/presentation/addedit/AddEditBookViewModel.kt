package com.readtrack.app.presentation.addedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.readtrack.app.data.model.Book
import com.readtrack.app.data.remote.BookDoc
import com.readtrack.app.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AddEditBookViewModel : ViewModel() {

    private val repository = BookRepository()

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState

    private var currentBookId: String? = null

    private val _searchResults = MutableStateFlow<List<BookDoc>>(emptyList())
    val searchResults: StateFlow<List<BookDoc>> = _searchResults

    private val _selectedBook = MutableStateFlow<BookDoc?>(null)
    val selectedBook: StateFlow<BookDoc?> = _selectedBook

    fun loadBook(bookId: String) {
        currentBookId = bookId

        _uiState.value = _uiState.value.copy(isLoading = true)

        repository.getBookById(bookId) { book ->
            book?.let {
                _uiState.value = _uiState.value.copy(
                    title = it.title,
                    author = it.author,
                    progress = it.progress.toString(),
                    isLoading = false
                )
            }
        }
    }

    fun onTitleChange(value: String) {
        _uiState.value = _uiState.value.copy(title = value)
    }

    fun onAuthorChange(value: String) {
        _uiState.value = _uiState.value.copy(author = value)
    }

    fun onProgressChange(value: String) {
        _uiState.value = _uiState.value.copy(progress = value)
    }

    fun saveBook() {
        val state = _uiState.value

        if (state.title.isBlank() || state.author.isBlank()) {
            _uiState.value = state.copy(error = "Fields cannot be empty")
            return
        }

        val progressInt = state.progress.toIntOrNull() ?: 0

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

        _uiState.value = state.copy(isSaved = true)
    }

    fun deleteBook() {
        currentBookId?.let {
            repository.deleteBook(it)
            _uiState.value = _uiState.value.copy(isSaved = true)
        }
    }

    fun searchBooks(query: String) {
        viewModelScope.launch {
            val results = repository.searchBooks(query)
            _searchResults.value = results
        }
    }

    fun selectBook(book: BookDoc) {
        _selectedBook.value = book

        _uiState.value = _uiState.value.copy(
            title = book.title ?: "",
            author = book.author_name?.firstOrNull() ?: ""
        )

        _searchResults.value = emptyList() // clear results
    }
}