package com.example.projectwork.model

import java.io.Serializable

data class HostelModel(
    val id: String = "",
    val name: String = "",
    val ownerName: String = "",
    val phoneNumber: String = "",
    val price: String = "",
    val address: String = "",
    val imageUrl: String = ""
) : Serializable
