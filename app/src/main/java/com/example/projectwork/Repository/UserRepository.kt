package com.example.projectwork.Repository

import com.example.projectwork.model.UserModel

interface UserRepository {
    fun login(email:String,password: String,
              callback:(Boolean, String)-> Unit)

    fun register(email:String, password: String,
                 callBack: (Boolean, String, String) -> Unit
    )

    fun forgetPassword(email: String,
                       callback:(Boolean,String)-> Unit)

    fun addUserToDatabase(userId:String,model: UserModel,
                          callBack: (Boolean, String) -> Unit)
    fun resetPassword(
        email: String,
        result: (Boolean, String) -> Unit
    )



}