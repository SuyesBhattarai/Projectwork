package com.example.projectwork

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.projectwork.Repository.HostelRepoImpl
import com.example.projectwork.model.BookingModel
import com.example.projectwork.model.HostelModel
import com.example.projectwork.model.UserModel
import com.example.projectwork.viewmodel.DashboardViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class HostelDetailActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val hostel = intent.getSerializableExtra("hostel_data") as? HostelModel
        val viewModel = DashboardViewModel(HostelRepoImpl())

        setContent {
            if (hostel != null) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Hostel Details", color = Color.White) },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2C7A7B))
                        )
                    }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .padding(padding)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        AsyncImage(
                            model = if (hostel.imageUrl.isEmpty()) "https://via.placeholder.com/400" else hostel.imageUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxWidth().height(250.dp),
                            contentScale = ContentScale.Crop
                        )

                        Column(modifier = Modifier.padding(16.dp)) {

                            Text(hostel.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Owner: ${hostel.ownerName}", fontSize = 18.sp, color = Color.DarkGray)
                            Text("Contact: ${hostel.phoneNumber}", fontSize = 16.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Price: Rs. ${hostel.price}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF2C7A7B)
                            )
                            Spacer(modifier = Modifier.height(32.dp))

                            Button(
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C7A7B)),
                                onClick = {
                                    val currentUser = FirebaseAuth.getInstance().currentUser
                                    if (currentUser != null) {

                                        // ✅ Fetch user's phone from Firebase database first
                                        val userRef = FirebaseDatabase.getInstance()
                                            .getReference("Users")
                                            .child(currentUser.uid)

                                        userRef.get().addOnSuccessListener { snapshot ->
                                            // ✅ Get user's actual phone number
                                            val userModel = snapshot.getValue(UserModel::class.java)
                                            val userPhone = userModel?.phone ?: "N/A"

                                            val booking = BookingModel(
                                                userId = currentUser.uid,
                                                userEmail = currentUser.email ?: "N/A", // ✅ user's email
                                                userPhone = userPhone,                   // ✅ user's phone
                                                hostelId = hostel.id,
                                                hostelName = hostel.name,
                                                hostelImageUrl = hostel.imageUrl,
                                                totalPrice = hostel.price,
                                                bookingStatus = "CONFIRMED"
                                            )

                                            viewModel.createBooking(booking) { success, message, _ ->
                                                Toast.makeText(this@HostelDetailActivity, message, Toast.LENGTH_SHORT).show()
                                                if (success) finish()
                                            }

                                        }.addOnFailureListener {
                                            // ✅ If fetch fails, still create booking without phone
                                            val booking = BookingModel(
                                                userId = currentUser.uid,
                                                userEmail = currentUser.email ?: "N/A",
                                                userPhone = "N/A",
                                                hostelId = hostel.id,
                                                hostelName = hostel.name,
                                                hostelImageUrl = hostel.imageUrl,
                                                totalPrice = hostel.price,
                                                bookingStatus = "CONFIRMED"
                                            )

                                            viewModel.createBooking(booking) { success, message, _ ->
                                                Toast.makeText(this@HostelDetailActivity, message, Toast.LENGTH_SHORT).show()
                                                if (success) finish()
                                            }
                                        }

                                    } else {
                                        Toast.makeText(this@HostelDetailActivity, "Please login to book", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            ) {
                                Text("Confirm Booking", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
