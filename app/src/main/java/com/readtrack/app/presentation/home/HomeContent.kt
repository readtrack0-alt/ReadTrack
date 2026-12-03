package com.readtrack.app.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.readtrack.app.data.model.Book

@Composable
fun HomeContent(
    books: List<Book>,
    isLoading: Boolean,
    error: String?,
    onAddClick: () -> Unit,
    onBookClick: (String) -> Unit
) {

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick
            ) {
                Text("+")
            }
        }
    ) { padding ->

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    CircularProgressIndicator()
                }
            }

            error != null -> {
                Text(text = error)
            }

            books.isEmpty() -> {
                Text("No books yet. Start reading!")
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(books.size) { index ->
                        val book = books[index]
                        BookItem(
                            book = book,
                            onClick = { onBookClick(book.id) }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomePreview() {
    HomeContent(
        books = listOf(
            Book(
                title = "Atomic Habits",
                author = "James Clear",
                progress = 40
            ),
            Book(
                title = "Deep Work",
                author = "Cal Newport",
                progress = 70
            )
        ),
        isLoading = false,
        error = null,
        onAddClick = {},
        onBookClick = {}
    )
}