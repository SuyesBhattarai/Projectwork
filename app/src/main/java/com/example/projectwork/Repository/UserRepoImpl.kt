package com.example.projectwork.Repository

import com.example.projectwork.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase


class UserRepoImpl : UserRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
    private val ref: DatabaseReference = database.getReference("Users")
    override fun login(
        email: String,
        password: String,
        callback: (Boolean, String) -> Unit
    ) {
       auth.signInWithEmailAndPassword(email, password)
           .addOnCompleteListener {
               if (it.isSuccessful){
                   callback(true,"Login success")
               }else{
                   callback(false,it.exception?.message ?: "Login failed")
               }
           }
    }

    override fun register(
        email: String,
        password: String,
        callBack: (Boolean, String, String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email,password)
            .addOnCompleteListener {
                if (it.isSuccessful){
                    callBack(true,"Registration sucess",
                        auth.currentUser?.uid?:"")
                }else{
                    callBack(false,it.exception?.message?: "Registration failed","")
                }

            }

    }

    override fun forgetPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    ) {
       auth.sendPasswordResetEmail(email)
           .addOnCompleteListener {
               if (it.isSuccessful){
                   callback(true,"Reset email sent to $email")
               }
           }
    }

    override fun addUserToDatabase(
        userId: String,
        model: UserModel,
        callBack: (Boolean, String) -> Unit
    ) {
       ref.child(userId).setValue(model).addOnCompleteListener{
           if (it.isSuccessful){
               callBack(true,"Registration success")

           }else{
               callBack(false,it.exception?.message ?: "Database error")
           }
       }
    }

    override fun resetPassword(
        email: String,
        result: (Boolean, String) -> Unit
    ) {
        FirebaseAuth.getInstance()
            .sendPasswordResetEmail(email)
            .addOnSuccessListener {
                result(true, "Password reset email sent")
            }
            .addOnFailureListener {
                result(false, it.message ?: "Error occurred")
            }
    }


}