package com.example.yamikani_chanza.ui.screens.add_attraction

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.yamikani_chanza.data.AttractionViewModel
import com.example.yamikani_chanza.data.UploadState

@Composable
fun AddAttractionScreen(
    attractionViewModel: AttractionViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") } // Corrected the typo from mutableStateof
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val uploadState by attractionViewModel.uploadState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val imagePickerLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        imageUri = uri
    }

    LaunchedEffect(uploadState) {
        when (val state = uploadState) {
            is UploadState.Success -> {
                snackbarHostState.showSnackbar(state.message)
                attractionViewModel.resetUploadState()
                onNavigateBack()
            }
            is UploadState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                attractionViewModel.resetUploadState()
            }
            else -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(it)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
                Button(onClick = { imagePickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                    Text(if (imageUri != null) "Image Selected" else "Select Primary Image")
                }
                Button(
                    onClick = {
                        imageUri?.let {
                            attractionViewModel.addNewAttraction(name, description, location, category, it)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uploadState != UploadState.Loading && imageUri != null
                ) {
                    Text("Add New Attraction")
                }
            }

            if (uploadState == UploadState.Loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}