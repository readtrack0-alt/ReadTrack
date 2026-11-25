package com.readtrack.app.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirestoreService {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun getUserBooksCollection() =
        db.collection("users")
            .document(auth.currentUser?.uid ?: throw Exception("User not logged in"))
            .collection("books")
}