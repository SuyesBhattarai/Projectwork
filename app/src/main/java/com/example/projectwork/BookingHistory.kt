package com.example.projectwork

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import com.example.projectwork.model.BookingModel
import com.example.projectwork.viewmodel.BookingHistoryViewModel

class BookingHistoryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BookingHistoryBody()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingHistoryBody() {
    var bookings by remember { mutableStateOf<List<BookingModel>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val context = LocalContext.current
    val viewModel = remember { BookingHistoryViewModel(HostelRepoImpl()) }

    // ✅ Check if admin and load accordingly
    val isAdmin = viewModel.isAdmin()

    LaunchedEffect(Unit) {
        if (isAdmin) {
            // ✅ Admin sees ALL bookings from all users
            viewModel.getAllBookings { success, data, message ->
                isLoading = false
                if (success) {
                    bookings = data
                } else {
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            // Normal user sees only their own bookings
            viewModel.getUserBookings { success, data, message ->
                isLoading = false
                if (success) {
                    bookings = data
                } else {
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                // ✅ Title changes based on admin or user
                title = {
                    Text(
                        if (isAdmin) "All Bookings (Admin)" else "My Bookings",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { (context as ComponentActivity).finish() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2C7A7B))
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F5F5))
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color(0xFF2C7A7B)
                )
            } else if (bookings.isEmpty()) {
                EmptyBookingsView()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(bookings) { booking ->
                        BookingCard(booking, isAdmin)  // ✅ pass isAdmin
                    }
                }
            }
        }
    }
}

@Composable
fun BookingCard(booking: BookingModel, isAdmin: Boolean = false) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = if (booking.hostelImageUrl.isEmpty())
                    "https://via.placeholder.com/150"
                else
                    booking.hostelImageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .weight(1f)
            ) {
                Text(booking.hostelName, fontWeight = FontWeight.Bold, fontSize = 18.sp)

                // ✅ Admin sees who booked — user sees their own info
                if (isAdmin) {
                    Text(
                        "Booked by: ${booking.userEmail}",
                        color = Color(0xFF2C7A7B),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("Phone: ${booking.userPhone}", color = Color.Gray, fontSize = 14.sp)
                    Text("User ID: ${booking.userId}", color = Color.Gray, fontSize = 12.sp)
                } else {
                    Text("Email: ${booking.userEmail}", color = Color.Gray, fontSize = 14.sp)
                    Text("Phone: ${booking.userPhone}", color = Color.Gray, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Total Paid: Rs. ${booking.totalPrice}",
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF2C7A7B),
                    fontSize = 16.sp
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (booking.bookingStatus == "CONFIRMED")
                    Color(0xFFE8F5E9)
                else
                    Color(0xFFFFEBEE)
            ) {
                Text(
                    text = booking.bookingStatus,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (booking.bookingStatus == "CONFIRMED")
                        Color(0xFF2E7D32)
                    else
                        Color.Red
                )
            }
        }
    }
}

@Composable
fun EmptyBookingsView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.BookmarkBorder,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = Color.Gray
        )
        Text("No Bookings Found", color = Color.Gray, fontWeight = FontWeight.Medium)
    }
}
