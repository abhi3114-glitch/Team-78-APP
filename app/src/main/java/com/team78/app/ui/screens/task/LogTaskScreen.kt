package com.team78.app.ui.screens.task

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.team78.app.data.model.Category
import com.team78.app.ui.components.Team78Button
import com.team78.app.ui.components.Team78TextField
import com.team78.app.ui.theme.BlackBackground
import com.team78.app.ui.theme.DarkSurface
import com.team78.app.ui.theme.SecondaryText
import com.team78.app.utils.Resource
import java.io.ByteArrayOutputStream
import java.io.InputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogTaskScreen(
    onNavigateBack: () -> Unit,
    viewModel: LogTaskViewModel = viewModel()
) {
    val context = LocalContext.current
    val categoriesState by viewModel.categoriesState.collectAsState()
    val submissionState by viewModel.submissionState.collectAsState()
    
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var description by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var imageBytes by remember { mutableStateOf<ByteArray?>(null) }

    var currentPhotoUri by remember { mutableStateOf<Uri?>(null) }
    
    // Function to create a temp file and URI
    fun createTempPictureUri(): Uri {
        val tempFile = java.io.File.createTempFile("picture_${System.currentTimeMillis()}", ".jpg", context.cacheDir).apply {
            createNewFile()
            deleteOnExit()
        }
        return androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
        uri?.let {
            val iStream: InputStream? = context.contentResolver.openInputStream(it)
            val byteBuffer = ByteArrayOutputStream()
            val bufferSize = 1024
            val buffer = ByteArray(bufferSize)
            var len = 0
            while (iStream!!.read(buffer).also { len = it } != -1) {
                byteBuffer.write(buffer, 0, len)
            }
            imageBytes = byteBuffer.toByteArray()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentPhotoUri != null) {
            imageUri = currentPhotoUri
            currentPhotoUri?.let { uri ->
                 val iStream = context.contentResolver.openInputStream(uri)
                 val bytes = iStream?.readBytes()
                 imageBytes = bytes
            }
        }
    }

    LaunchedEffect(submissionState) {
        when (val state = submissionState) {
            is Resource.Success -> {
                Toast.makeText(context, "Task Logged Successfully +${selectedCategory?.points} pts", Toast.LENGTH_LONG).show()
                viewModel.resetState()
                onNavigateBack()
            }
            is Resource.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log Activity") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BlackBackground,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Category", style = MaterialTheme.typography.labelSmall)
            Spacer(modifier = Modifier.height(8.dp))
            
            when (val state = categoriesState) {
                is Resource.Loading -> CircularProgressIndicator(color = Color.White)
                is Resource.Error -> Text("Failed to load categories", color = Color.Red)
                is Resource.Success -> {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.data) { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category },
                                label = { Text("${category.name} (+${category.points})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color.White,
                                    selectedLabelColor = Color.Black,
                                    containerColor = DarkSurface,
                                    labelColor = SecondaryText
                                )
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Proof", style = MaterialTheme.typography.labelSmall)
            Spacer(modifier = Modifier.height(8.dp))
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurface)
                    .border(1.dp, SecondaryText, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(imageUri),
                        contentDescription = "Selected Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Row(
                         modifier = Modifier.fillMaxSize(),
                         verticalAlignment = Alignment.CenterVertically,
                         horizontalArrangement = Arrangement.Center
                    ) {
                         // Gallery
                         Column(
                             horizontalAlignment = Alignment.CenterHorizontally,
                             modifier = Modifier
                                 .clickable { galleryLauncher.launch("image/*") }
                                 .padding(16.dp)
                         ) {
                             Icon(Icons.Default.Add, contentDescription = "Gallery", tint = SecondaryText)
                             Text("Gallery", color = SecondaryText)
                         }
                         
                         Spacer(modifier = Modifier.width(32.dp))
                         
                         // Camera
                         val permissionLauncher = rememberLauncherForActivityResult(
                             ActivityResultContracts.RequestPermission()
                         ) { isGranted ->
                             if (isGranted) {
                                 try {
                                     val uri = createTempPictureUri()
                                     currentPhotoUri = uri
                                     cameraLauncher.launch(uri)
                                 } catch (e: Exception) {
                                     Toast.makeText(context, "Failed to open camera: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                                 }
                             } else {
                                 Toast.makeText(context, "Camera permission required", Toast.LENGTH_SHORT).show()
                             }
                         }

                         Column(
                             horizontalAlignment = Alignment.CenterHorizontally,
                             modifier = Modifier
                                 .clickable {
                                     val permissionCheck = androidx.core.content.ContextCompat.checkSelfPermission(
                                         context,
                                         android.Manifest.permission.CAMERA
                                     )
                                     if (permissionCheck == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                         try {
                                             val uri = createTempPictureUri()
                                             currentPhotoUri = uri
                                             cameraLauncher.launch(uri)
                                         } catch (e: Exception) {
                                              Toast.makeText(context, "Failed to open camera: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                                         }
                                     } else {
                                         permissionLauncher.launch(android.Manifest.permission.CAMERA)
                                     }
                                 }
                                 .padding(16.dp)
                         ) {
                             Icon(Icons.Filled.CameraAlt, contentDescription = "Camera", tint = SecondaryText)
                             Text("Camera", color = SecondaryText)
                         }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Team78TextField(
                value = description,
                onValueChange = { description = it },
                label = "Description (Optional)"
            )

            Spacer(modifier = Modifier.weight(1f))

            Team78Button(
                text = "SUBMIT WORK",
                onClick = { 
                    selectedCategory?.let { 
                        viewModel.submitTask(it, description, imageBytes) 
                    } ?: Toast.makeText(context, "Select a Category", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.padding(bottom = 16.dp),
                enabled = selectedCategory != null && imageBytes != null,
                isLoading = submissionState is Resource.Loading
            )
        }
    }
}
