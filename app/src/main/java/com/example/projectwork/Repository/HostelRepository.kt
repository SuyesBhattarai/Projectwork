package com.example.projectwork.Repository

import android.content.Context
import android.net.Uri
import com.example.projectwork.model.BookingModel
import com.example.projectwork.model.HostelModel

interface HostelRepository {

    fun getHostels(callback: (Boolean, List<HostelModel>, String) -> Unit)

    fun searchHostels(query: String, callback: (Boolean, List<HostelModel>, String) -> Unit)

    fun createBooking(booking: BookingModel, callback: (Boolean, String, String) -> Unit)

    fun getUserBookings(userId: String, callback: (Boolean, List<BookingModel>, String) -> Unit)

    // ✅ NEW: For Admin
    fun getAllBookings(callback: (Boolean, List<BookingModel>, String) -> Unit)

    fun cancelBooking(bookingId: String, callback: (Boolean, String) -> Unit)

    fun uploadImage(context: Context, imageUri: Uri, callback: (String?) -> Unit)

    fun addHostel(hostelModel: HostelModel, callback: (Boolean, String) -> Unit)

    fun deleteHostel(hostelId: String, callback: (Boolean, String) -> Unit)

    fun getFileNameFromUri(context: Context, uri: Uri): String?
}
