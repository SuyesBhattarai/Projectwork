package com.example.projectwork.model

data class UserModel (
     val id: String = "",
     val fullName: String = "",
     val email: String = "",
     val phone: String = ""


){
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "fullName" to fullName,
            "email" to email,
            "phone" to phone
        )
    }
}
