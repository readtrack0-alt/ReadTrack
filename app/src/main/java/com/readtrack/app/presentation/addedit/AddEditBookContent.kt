package com.readtrack.app.presentation.addedit

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.readtrack.app.data.remote.BookDoc

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditBookContent(
    bookId: String?,
    state: AddEditUiState,
    searchResults: List<BookDoc>,
    onTitleChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onProgressChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onSave: () -> Unit,
    onDeleteConfirm: () -> Unit
) {

    if (state.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val screenTitle = if (bookId == null) "Add Book" else "Update Book"

    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(screenTitle) }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            OutlinedTextField(
                value = state.title,
                onValueChange = {
                    onTitleChange(it)
                    onSearch(it)
                },
                label = { Text("Search Book") },
                modifier = Modifier.fillMaxWidth()
            )

            if (searchResults.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                ) {
                    items(searchResults) { book ->
                        Text(
                            text = book.title ?: "No title",
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onTitleChange(book.title ?: "")
                                    onAuthorChange(book.author_name?.firstOrNull() ?: "")
                                }
                                .padding(8.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = state.author,
                onValueChange = onAuthorChange,
                label = { Text("Author") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.progress,
                onValueChange = onProgressChange,
                label = { Text("Progress (%)") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }

            if (state.error != null) {
                Text(state.error, color = MaterialTheme.colorScheme.error)
            }

            if (bookId != null) {
                Button(
                    onClick = { showDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Delete")
                }
            }

            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showDialog = false
                                onDeleteConfirm()
                            }
                        ) {
                            Text("Delete")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showDialog = false }
                        ) {
                            Text("Cancel")
                        }
                    },
                    title = { Text("Delete Book") },
                    text = {
                        Text("Are you sure you want to delete this book?")
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddBookPreview() {
    AddEditBookContent(
        bookId = null,
        state = AddEditUiState(
            title = "Atomic Habits",
            author = "James Clear",
            progress = "40"
        ),
        searchResults = emptyList(),
        onTitleChange = {},
        onAuthorChange = {},
        onProgressChange = {},
        onSearch = {},
        onSave = {},
        onDeleteConfirm = {}
    )
}