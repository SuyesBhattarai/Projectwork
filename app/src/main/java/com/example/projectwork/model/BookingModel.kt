package com.example.projectwork.model

data class BookingModel(
    val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val userPhone: String = "",
    val hostelId: String = "",
    val hostelName: String = "",
    val hostelImageUrl: String = "",
    val totalPrice: String = "",
    val bookingStatus: String = "CONFIRMED",
    val bookingDate: Long = 0L  // ✅ changed from System.currentTimeMillis() to 0L
)