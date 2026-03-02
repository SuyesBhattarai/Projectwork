package com.example.projectwork

import com.example.projectwork.Repository.UserRepository  // ✅ correct import
import com.example.projectwork.viewmodel.UserViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import org.mockito.kotlin.*

class UserViewModelTest {

    // ✅ LOGIN SUCCESS
    @Test
    fun login_success_test() {
        val repo = mock<UserRepository>()  // ✅ UserRepository not UserRepo
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(true, "Login success")
            null
        }.`when`(repo).login(eq("test@gmail.com"), eq("123456"), any())

        var successResult = false
        var messageResult = ""

        viewModel.login("test@gmail.com", "123456") { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Login success", messageResult)
        verify(repo).login(eq("test@gmail.com"), eq("123456"), any())
    }

    // ❌ LOGIN FAILURE
    @Test
    fun login_failure_test() {
        val repo = mock<UserRepository>()  // ✅ UserRepository not UserRepo
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(false, "Invalid credentials")
            null
        }.`when`(repo).login(eq("wrong@gmail.com"), eq("wrongpass"), any())

        var successResult = false
        var messageResult = ""

        viewModel.login("wrong@gmail.com", "wrongpass") { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertFalse(successResult)
        assertEquals("Invalid credentials", messageResult)
        verify(repo).login(eq("wrong@gmail.com"), eq("wrongpass"), any())
    }

    // ✅ REGISTER SUCCESS
    @Test
    fun register_success_test() {
        val repo = mock<UserRepository>()  // ✅ UserRepository not UserRepo
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, String) -> Unit>(2)
            callback(true, "Registration successful", "user123")
            null
        }.`when`(repo).register(eq("newuser@gmail.com"), eq("123456"), any())

        var successResult = false
        var messageResult = ""
        var userIdResult = ""

        viewModel.register("newuser@gmail.com", "123456") { success, msg, userId ->
            successResult = success
            messageResult = msg
            userIdResult = userId
        }

        assertTrue(successResult)
        assertEquals("Registration successful", messageResult)
        assertEquals("user123", userIdResult)
        verify(repo).register(eq("newuser@gmail.com"), eq("123456"), any())
    }

    // ❌ REGISTER FAILURE
    @Test
    fun register_failure_test() {
        val repo = mock<UserRepository>()  // ✅ UserRepository not UserRepo
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, String) -> Unit>(2)
            callback(false, "Email already exists", "")
            null
        }.`when`(repo).register(eq("existing@gmail.com"), eq("123456"), any())

        var successResult = false
        var messageResult = ""

        viewModel.register("existing@gmail.com", "123456") { success, msg, _ ->
            successResult = success
            messageResult = msg
        }

        assertFalse(successResult)
        assertEquals("Email already exists", messageResult)
        verify(repo).register(eq("existing@gmail.com"), eq("123456"), any())
    }
}