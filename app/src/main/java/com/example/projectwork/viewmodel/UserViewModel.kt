package com.example.projectwork.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.projectwork.Repository.UserRepository
import com.example.projectwork.model.UserModel

class UserViewModel(val repo: UserRepository): ViewModel() {

    fun login(email:String,password: String,
              callback:(Boolean, String)-> Unit){
        repo.login(email, password,callback )

    }

    fun register(email:String, password: String,
                 callBack: (Boolean, String, String) -> Unit
    ){
        repo.register(email,password,callBack)

    }
    fun addUserToDatabase(userId:String, model: UserModel,
                          callBack: (Boolean, String) -> Unit){
        repo.addUserToDatabase(userId ,model,callBack)

    }


    fun forgetPassword(email: String,
                       callback:(Boolean,String)-> Unit){
        repo.forgetPassword(email, callback )

    }

    fun resetPassword(
        email: String,
        result: (Boolean, String) -> Unit
    ) {
        repo.resetPassword(email, result)
    }





}





