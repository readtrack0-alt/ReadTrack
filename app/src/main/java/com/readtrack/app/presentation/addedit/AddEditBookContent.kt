package com.readtrack.app.presentation.addedit

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.readtrack.app.data.remote.BookDoc

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditBookContent(
    bookId: String?,
    state: AddEditUiState,
    searchResults: List<BookDoc>,
    selectedBook: BookDoc?,
    onTitleChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onProgressChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onSave: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onBookSelected: (BookDoc) -> Unit,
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

    val context = LocalContext.current

    val screenTitle = if (bookId == null) "Add Book" else "Update Book"

    var showDialog by remember { mutableStateOf(false) }

    var showPreviewDialog by remember { mutableStateOf(false) }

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

            if (state.title.isNotBlank() && searchResults.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    items(searchResults.take(5)) { book ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onBookSelected(book) }
                                .padding(8.dp)
                        ) {
                            Text(
                                text = book.title ?: "No title",
                                style = MaterialTheme.typography.bodyLarge
                            )

                            Text(
                                text = book.author_name?.firstOrNull() ?: "Unknown author",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            selectedBook?.let { book ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {

                        Text(
                            text = book.title ?: "",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = book.author_name?.firstOrNull() ?: "",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        val description = book.first_sentence?.firstOrNull()

                        if (!description.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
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
                onClick = { showPreviewDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }

            Button(
                onClick = {
                    val shareText = """
            📚 Book: ${state.title}
            ✍️ Author: ${state.author}
            📊 Progress: ${state.progress}%
        """.trimIndent()

                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }

                    context.startActivity(
                        Intent.createChooser(intent, "Share via")
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Share Progress")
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

            if (showPreviewDialog) {
                AlertDialog(
                    onDismissRequest = { showPreviewDialog = false },

                    confirmButton = {
                        TextButton(
                            onClick = {
                                showPreviewDialog = false
                                onSave()
                            }
                        ) {
                            Text("Confirm")
                        }
                    },

                    dismissButton = {
                        TextButton(
                            onClick = { showPreviewDialog = false }
                        ) {
                            Text("Cancel")
                        }
                    },

                    title = { Text("Confirm Update") },

                    text = {
                        Column {

                            Text("📚 Title: ${state.title}")
                            Text("✍️ Author: ${state.author}")
                            Text("📊 Progress: ${state.progress}%")

                        }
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
        selectedBook = null,
        onTitleChange = {},
        onAuthorChange = {},
        onProgressChange = {},
        onSearch = {},
        onSave = {},
        onDeleteConfirm = {},
        onBookSelected = {}
    )
}