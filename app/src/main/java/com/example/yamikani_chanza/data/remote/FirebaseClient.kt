package com.example.yamikani_chanza.data.remote

import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.FirebaseStorage

object FirebaseClient {
    val firestore = Firebase.firestore
    val storage = FirebaseStorage.getInstance()
}