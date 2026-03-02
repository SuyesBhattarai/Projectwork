package com.example.projectwork

import android.content.Intent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import android.os.Bundle
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.projectwork.Repository.HostelRepoImpl
import com.example.projectwork.model.HostelModel
import com.example.projectwork.viewmodel.DashboardViewModel
import com.google.firebase.auth.FirebaseAuth

class DashBoardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DashboardBody() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardBody() {
    val context = LocalContext.current
    val viewModel = remember { DashboardViewModel(HostelRepoImpl()) }
    var hostels by remember { mutableStateOf<List<HostelModel>>(emptyList()) }
    val isAdmin = FirebaseAuth.getInstance().currentUser?.email == "admin@hostel.com"

    // Refresh list from Firebase
    fun refreshHostels() {
        viewModel.getHostels { success, data, _ ->
            if (success) hostels = data
        }
    }

    LaunchedEffect(Unit) { refreshHostels() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("HamroHostel", color = Color.White) },
                actions = {
                    IconButton(onClick = { context.startActivity(Intent(context, BookingHistoryActivity::class.java)) }) {
                        Icon(Icons.Default.History, contentDescription = null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2C7A7B))
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(onClick = {
                    val intent = Intent(context, AddHostelActivity::class.java)
                    context.startActivity(intent)
                }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
        ) {
            items(hostels) { hostel ->
                HostelCard(hostel, isAdmin, viewModel) {
                    // Refresh after delete
                    refreshHostels()
                }
            }
        }
    }
}

@Composable
fun HostelCard(
    hostel: HostelModel,
    isAdmin: Boolean,
    viewModel: DashboardViewModel,
    onListChange: () -> Unit
) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = hostel.imageUrl,
                contentDescription = null,
                modifier = Modifier.size(90.dp).clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(hostel.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Owner: ${hostel.ownerName}", color = Color.Gray, fontSize = 14.sp)
                Text("Price: Rs. ${hostel.price}", color = Color(0xFF2C7A7B), fontWeight = FontWeight.Bold)
            }

            Column(horizontalAlignment = Alignment.End) {
                Button(
                    onClick = {
                        val intent = Intent(context, HostelDetailActivity::class.java)
                        intent.putExtra("hostel_data", hostel)
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C7A7B))
                ) { Text("Details", fontSize = 12.sp) }

                if (isAdmin) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row {
                        // EDIT
                        IconButton(onClick = {
                            val intent = Intent(context, AddHostelActivity::class.java)
                            intent.putExtra("hostel_data", hostel)
                            context.startActivity(intent)
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.Blue)
                        }

                        // DELETE
                        IconButton(onClick = {
                            viewModel.deleteHostel(hostel.id) { success, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                if (success) onListChange()
                            }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}
