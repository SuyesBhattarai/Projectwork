package com.example.projectwork

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<LoginActivity>()

    @Before
    fun setup() {
        Intents.init()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    // ✅ Successful login → goes to DashBoardActivity
    @Test
    fun testSuccessfulLogin_navigatesToDashboard() {
        composeRule.onNodeWithTag("email")
            .performTextInput("ram@gmail.com")

        composeRule.onNodeWithTag("password")
            .performTextInput("123456")

        composeRule.onNodeWithTag("button")
            .performClick()

        Intents.intended(hasComponent(DashBoardActivity::class.java.name))
    }

    // ➡️ Click Signup link → goes to RegistrationActivity
    @Test
    fun testClickRegister_navigatesToRegistration() {
        composeRule.onNodeWithTag("register")
            .performClick()

        Intents.intended(hasComponent(RegistrationActivity::class.java.name))
    }
}