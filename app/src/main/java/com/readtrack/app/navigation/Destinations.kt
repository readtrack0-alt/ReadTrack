package com.readtrack.app.navigation

import kotlinx.serialization.Serializable

@Serializable
object Splash

@Serializable
object Home


@Serializable
object Auth

@Serializable
data class AddEditBook(val bookId: String? = null)

@Serializable
object Settings