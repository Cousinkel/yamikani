package com.example.yamikani_chanza.data

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yamikani_chanza.data.remote.FirebaseClient
import com.google.firebase.firestore.FieldValue
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.*

sealed class UploadState {
    object Idle : UploadState()
    object Loading : UploadState()
    data class Success(val message: String) : UploadState()
    data class Error(val message: String) : UploadState()
}

class AttractionViewModel : ViewModel() {

    // **FIX:** Initialize with DummyData to prevent blank screen.
    private val _attractions = MutableStateFlow(DummyData.attractions)
    val attractions: StateFlow<List<Attraction>> = _attractions.asStateFlow()

    private val _uploadState = MutableStateFlow<UploadState>(UploadState.Idle)
    val uploadState: StateFlow<UploadState> = _uploadState.asStateFlow()

    private val attractionsCollection = FirebaseClient.firestore.collection("attractions")

    init {
        // Listen for real-time updates from Firestore.
        attractionsCollection.addSnapshotListener { snapshots, e ->
            if (e != null) {
                // Handle error, but the UI already has local data, so it won't be blank.
                return@addSnapshotListener
            }
            if (snapshots != null && !snapshots.isEmpty) {
                val serverList = snapshots.toObjects(Attraction::class.java)
                _attractions.value = serverList
            } else {
                // If the server is empty, populate it with the initial data.
                populateDatabaseWithInitialData()
            }
        }
    }

    private fun populateDatabaseWithInitialData() {
        DummyData.attractions.forEach { attraction ->
            attractionsCollection.document(attraction.id).set(attraction)
        }
    }

    fun addNewAttraction(name: String, description: String, location: String, category: String, imageUri: Uri) {
        viewModelScope.launch {
            _uploadState.value = UploadState.Loading
            try {
                val imageUrl = uploadImage(imageUri)
                val newAttraction = Attraction(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    description = description,
                    location = location,
                    category = category,
                    imageUrl = imageUrl
                )
                attractionsCollection.document(newAttraction.id).set(newAttraction).await()
                _uploadState.value = UploadState.Success("New attraction added!")
            } catch (e: Exception) {
                _uploadState.value = UploadState.Error("Failed to add new attraction: ${e.message}")
            }
        }
    }

    fun uploadImageToAttraction(attractionId: String, imageUri: Uri) {
        viewModelScope.launch {
            _uploadState.value = UploadState.Loading
            try {
                val imageUrl = uploadImage(imageUri)
                val imageId = "userImages.${UUID.randomUUID()}"
                attractionsCollection.document(attractionId).update(imageId, imageUrl).await()
                _uploadState.value = UploadState.Success("Image uploaded successfully!")
            } catch (e: Exception) {
                _uploadState.value = UploadState.Error("Upload failed: ${e.message}")
            }
        }
    }

    private suspend fun uploadImage(uri: Uri): String {
        val storageRef = FirebaseStorage.getInstance().reference
        val imageRef = storageRef.child("images/${UUID.randomUUID()}")
        imageRef.putFile(uri).await()
        return imageRef.downloadUrl.await().toString()
    }

    fun resetUploadState() {
        _uploadState.value = UploadState.Idle
    }
}