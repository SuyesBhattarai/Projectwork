package com.example.projectwork.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import com.example.projectwork.Repository.HostelRepository
import com.example.projectwork.model.BookingModel
import com.example.projectwork.model.HostelModel

class DashboardViewModel(private val repo: HostelRepository) : ViewModel() {

    fun getHostels(callback: (Boolean, List<HostelModel>, String) -> Unit) =
        repo.getHostels(callback)

    fun uploadImage(context: Context, uri: Uri, callback: (String?) -> Unit) =
        repo.uploadImage(context, uri, callback)

    fun addHostel(hostel: HostelModel, callback: (Boolean, String) -> Unit) =
        repo.addHostel(hostel, callback)

    fun deleteHostel(id: String, callback: (Boolean, String) -> Unit) =
        repo.deleteHostel(id, callback)


    fun createBooking(booking: BookingModel, callback: (Boolean, String, String) -> Unit) {
        repo.createBooking(booking) { success, message, bookingId ->
            callback(success, message, bookingId)
        }
    }

}


