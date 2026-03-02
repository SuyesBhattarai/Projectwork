package com.example.projectwork

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.projectwork.Repository.HostelRepoImpl
import com.example.projectwork.model.HostelModel
import com.example.projectwork.ui.theme.ImageUtils
import com.example.projectwork.viewmodel.DashboardViewModel

class AddHostelActivity : ComponentActivity() {
    private lateinit var imageUtils: ImageUtils
    private var selectedImageUri by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        imageUtils = ImageUtils(this, this)
        imageUtils.registerLaunchers { uri -> selectedImageUri = uri }

        val hostelToEdit = intent.getSerializableExtra("hostel_data") as? HostelModel

        setContent {
            AddHostelBody(
                selectedImageUri = selectedImageUri,
                onPickImage = { imageUtils.launchImagePicker() },
                hostelToEdit = hostelToEdit
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHostelBody(
    selectedImageUri: Uri?,
    onPickImage: () -> Unit,
    hostelToEdit: HostelModel? = null
) {
    var hName by remember { mutableStateOf(hostelToEdit?.name ?: "") }
    var hOwnerName by remember { mutableStateOf(hostelToEdit?.ownerName ?: "") }
    var hContact by remember { mutableStateOf(hostelToEdit?.phoneNumber ?: "") }
    var hPrice by remember { mutableStateOf(hostelToEdit?.price ?: "") }
    var hAddress by remember { mutableStateOf(hostelToEdit?.address ?: "") }
    var isUploading by remember { mutableStateOf(false) }

    val viewModel = remember { DashboardViewModel(HostelRepoImpl()) }
    val context = LocalContext.current
    val activity = context as? Activity

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if(hostelToEdit != null) "Edit Hostel" else "Add New Hostel", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { activity?.finish() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2C7A7B))
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                // Image Picker Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { onPickImage() }
                ) {
                    if (selectedImageUri != null) {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = "Selected Image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else if (hostelToEdit?.imageUrl != null) {
                        AsyncImage(
                            model = hostelToEdit.imageUrl,
                            contentDescription = "Existing Image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("Tap to select hostel image", color = Color.Gray)
                            }
                        }
                    }
                }

                // Input Fields
                OutlinedTextField(hName, { hName = it }, label = { Text("Hostel Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(hOwnerName, { hOwnerName = it }, label = { Text("Owner Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(hContact, { hContact = it }, label = { Text("Contact Number") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(hPrice, { hPrice = it }, label = { Text("Price") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(hAddress, { hAddress = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(20.dp))

                if (isUploading) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    Button(
                        onClick = {
                            if (hName.isEmpty() || hOwnerName.isEmpty() ||
                                hContact.isEmpty() || hPrice.isEmpty() || hAddress.isEmpty()
                            ) {
                                Toast.makeText(context, "Fill all fields and select image", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            isUploading = true

                            val uploadAndSave: (String) -> Unit = { imageUrl ->
                                val hostel = HostelModel(
                                    id = hostelToEdit?.id ?: "",
                                    name = hName,
                                    ownerName = hOwnerName,
                                    phoneNumber = hContact,
                                    price = hPrice,
                                    address = hAddress,
                                    imageUrl = imageUrl
                                )
                                viewModel.addHostel(hostel) { success, msg ->
                                    isUploading = false
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    if (success) activity?.finish()
                                }
                            }

                            if (selectedImageUri != null) {
                                viewModel.uploadImage(context, selectedImageUri!!) { url ->
                                    if (url != null) uploadAndSave(url)
                                    else {
                                        isUploading = false
                                        Toast.makeText(context, "Image upload failed", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            } else {
                                // Keep old image if no new image selected
                                uploadAndSave(hostelToEdit?.imageUrl ?: "")
                            }

                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C7A7B))
                    ) {
                        Text(if(hostelToEdit != null) "Update Hostel" else "Save & Publish Hostel", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}
