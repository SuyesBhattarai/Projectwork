package com.example.projectwork.Repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import com.example.projectwork.model.BookingModel
import com.example.projectwork.model.HostelModel
import com.google.firebase.database.*
import java.util.concurrent.Executors


class HostelRepoImpl : HostelRepository {

    private val cloudinary = com.cloudinary.Cloudinary(
        mapOf(
            "cloud_name" to "dwkiklr6n",
            "api_key" to "721144463587718",
            "api_secret" to "3q6QF9AVu8E80EtAL9eLELXr4mg"
        )
    )

    private val database = FirebaseDatabase.getInstance()
    private val hostelsRef = database.getReference("hostels")
    private val bookingsRef = database.getReference("bookings")

    // ---------------- HOSTELS ----------------

    override fun getHostels(callback: (Boolean, List<HostelModel>, String) -> Unit) {
        hostelsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<HostelModel>()
                for (child in snapshot.children) {
                    val hostel = child.getValue(HostelModel::class.java)
                    if (hostel != null) {
                        list.add(hostel.copy(id = child.key ?: ""))
                    }
                }
                callback(true, list, "Success")
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, emptyList(), error.message)
            }
        })
    }

    override fun addHostel(hostelModel: HostelModel, callback: (Boolean, String) -> Unit) {
        val id = if (hostelModel.id.isEmpty()) hostelsRef.push().key ?: "" else hostelModel.id
        if (id.isEmpty()) {
            callback(false, "Failed to generate ID")
            return
        }

        val hostelWithId = hostelModel.copy(id = id)

        hostelsRef.child(id).setValue(hostelWithId)
            .addOnSuccessListener { callback(true, "Saved Successfully") }
            .addOnFailureListener { callback(false, it.message ?: "Failed") }
    }

    override fun deleteHostel(hostelId: String, callback: (Boolean, String) -> Unit) {
        hostelsRef.child(hostelId).removeValue()
            .addOnSuccessListener { callback(true, "Deleted") }
            .addOnFailureListener { callback(false, it.message ?: "Delete failed") }
    }

    override fun searchHostels(query: String, callback: (Boolean, List<HostelModel>, String) -> Unit) {
        getHostels { success, list, msg ->
            if (!success) {
                callback(false, emptyList(), msg)
            } else {
                val filtered = list.filter {
                    it.name.contains(query, true) || it.address.contains(query, true)
                }
                callback(true, filtered, "Success")
            }
        }
    }

    // ---------------- BOOKINGS ----------------

    override fun createBooking(booking: BookingModel, callback: (Boolean, String, String) -> Unit) {
        val id = bookingsRef.push().key ?: ""
        if (id.isEmpty()) {
            callback(false, "Failed to create booking ID", "")
            return
        }

        bookingsRef.child(id).setValue(booking.copy(id = id))
            .addOnSuccessListener {
                callback(true, "Booking created", id)
            }
            .addOnFailureListener {
                callback(false, it.message ?: "Failed", "")
            }
    }

    override fun getUserBookings(userId: String, callback: (Boolean, List<BookingModel>, String) -> Unit) {
        bookingsRef.orderByChild("userId").equalTo(userId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<BookingModel>()
                    for (child in snapshot.children) {
                        try {
                            val id = child.child("id").getValue(String::class.java) ?: ""
                            val userId = child.child("userId").getValue(String::class.java) ?: ""
                            val userEmail = child.child("userEmail").getValue(String::class.java) ?: ""
                            val userPhone = child.child("userPhone").getValue(String::class.java) ?: ""
                            val hostelId = child.child("hostelId").getValue(String::class.java) ?: ""
                            val hostelName = child.child("hostelName").getValue(String::class.java) ?: ""
                            val hostelImageUrl = child.child("hostelImageUrl").getValue(String::class.java) ?: ""
                            val totalPrice = child.child("totalPrice").getValue(String::class.java) ?: ""
                            val bookingStatus = child.child("bookingStatus").getValue(String::class.java) ?: "CONFIRMED"
                            val bookingDate = child.child("bookingDate").getValue(Long::class.java) ?: 0L

                            val booking = BookingModel(
                                id = id,
                                userId = userId,
                                userEmail = userEmail,
                                userPhone = userPhone,
                                hostelId = hostelId,
                                hostelName = hostelName,
                                hostelImageUrl = hostelImageUrl,
                                totalPrice = totalPrice,
                                bookingStatus = bookingStatus,
                                bookingDate = bookingDate
                            )
                            list.add(booking)
                        } catch (e: Exception) {
                            Log.e("BOOKING", "Skipping bad booking: ${e.message}")
                        }
                    }
                    callback(true, list, "Success")
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(false, emptyList(), error.message)
                }
            })
    }

    // ✅ ADMIN: Get all bookings
    override fun getAllBookings(callback: (Boolean, List<BookingModel>, String) -> Unit) {
        bookingsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<BookingModel>()
                for (child in snapshot.children) {
                    try {
                        // ✅ Manually map each field to avoid type crash
                        val id = child.child("id").getValue(String::class.java) ?: ""
                        val userId = child.child("userId").getValue(String::class.java) ?: ""
                        val userEmail = child.child("userEmail").getValue(String::class.java) ?: ""
                        val userPhone = child.child("userPhone").getValue(String::class.java) ?: ""
                        val hostelId = child.child("hostelId").getValue(String::class.java) ?: ""
                        val hostelName = child.child("hostelName").getValue(String::class.java) ?: ""
                        val hostelImageUrl = child.child("hostelImageUrl").getValue(String::class.java) ?: ""
                        val totalPrice = child.child("totalPrice").getValue(String::class.java) ?: ""
                        val bookingStatus = child.child("bookingStatus").getValue(String::class.java) ?: "CONFIRMED"
                        val bookingDate = child.child("bookingDate").getValue(Long::class.java) ?: 0L

                        val booking = BookingModel(
                            id = id,
                            userId = userId,
                            userEmail = userEmail,
                            userPhone = userPhone,
                            hostelId = hostelId,
                            hostelName = hostelName,
                            hostelImageUrl = hostelImageUrl,
                            totalPrice = totalPrice,
                            bookingStatus = bookingStatus,
                            bookingDate = bookingDate
                        )
                        list.add(booking)
                    } catch (e: Exception) {
                        // ✅ Skip bad entries instead of crashing
                        Log.e("BOOKING", "Skipping bad booking: ${e.message}")
                    }
                }
                callback(true, list, "Success")
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, emptyList(), error.message)
            }
        })
    }

    override fun cancelBooking(bookingId: String, callback: (Boolean, String) -> Unit) {
        bookingsRef.child(bookingId).removeValue()
            .addOnSuccessListener { callback(true, "Booking cancelled") }
            .addOnFailureListener { callback(false, it.message ?: "Failed") }
    }

    // ---------------- IMAGE UPLOAD ----------------

    override fun uploadImage(context: Context, imageUri: Uri, callback: (String?) -> Unit) {
        Executors.newSingleThreadExecutor().execute {
            try {
                val inputStream = context.contentResolver.openInputStream(imageUri)
                    ?: throw Exception("Cannot open image stream")
                val response = cloudinary.uploader().upload(inputStream, emptyMap<String, Any>())
                inputStream.close()
                val url = response["secure_url"] as String?
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    callback(url)
                }
            } catch (e: Exception) {
                Log.e("UPLOAD", "Upload failed: ${e.message}", e)
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    callback(null)
                }
            }
        }
    }

    override fun getFileNameFromUri(context: Context, uri: Uri): String? {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) return it.getString(index)
            }
        }
        return null
    }
}
