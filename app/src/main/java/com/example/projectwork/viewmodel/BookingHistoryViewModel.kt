package com.example.projectwork.viewmodel

import androidx.lifecycle.ViewModel
import com.example.projectwork.Repository.HostelRepository
import com.example.projectwork.model.BookingModel
import com.google.firebase.auth.FirebaseAuth

class BookingHistoryViewModel(private val repo: HostelRepository) : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    // ✅ Check if current user is admin
    fun isAdmin(): Boolean {
        val email = auth.currentUser?.email ?: return false
        return email == "admin@hostel.com"  // 🔁 change to your actual admin email
    }

    // ✅ Normal user — fetch only their bookings
    fun getUserBookings(callback: (Boolean, List<BookingModel>, String) -> Unit) {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            callback(false, emptyList(), "User not authenticated")
            return
        }
        repo.getUserBookings(userId, callback)
    }

    // ✅ Admin — fetch ALL bookings from all users
    fun getAllBookings(callback: (Boolean, List<BookingModel>, String) -> Unit) {
        repo.getAllBookings(callback)
    }

    fun cancelBooking(bookingId: String, callback: (Boolean, String) -> Unit) {
        repo.cancelBooking(bookingId, callback)
    }
}