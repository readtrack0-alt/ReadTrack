package com.readtrack.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.readtrack.app.data.model.Book

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val progress: Int,
    val isSynced: Boolean = false,
    val isDeleted: Boolean = false
)

fun BookEntity.toDomain() = Book(id, title, author, progress)

fun Book.toEntity(isSynced: Boolean = false) = BookEntity(id, title, author, progress, isSynced = isSynced)