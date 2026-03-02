package com.example.projectwork

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegisterInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<RegistrationActivity>()

    @Before
    fun setup() {
        Intents.init()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    @Test
    fun testSuccessfulRegister_navigatesToLogin() {

        // ✅ Unique email every run so Firebase never rejects it
        val uniqueEmail = "testuser_${System.currentTimeMillis()}@gmail.com"

        composeRule.onNodeWithTag("fullname").performTextInput("Ram Sharma")
        composeRule.onNodeWithTag("email").performTextInput(uniqueEmail)
        composeRule.onNodeWithTag("phone").performTextInput("9800000000")
        composeRule.onNodeWithTag("password").performTextInput("123456")
        composeRule.onNodeWithTag("agree").performClick()
        composeRule.onNodeWithTag("button").performClick()

        // ✅ Wait for Firebase to finish and activity to close
        composeRule.waitUntil(timeoutMillis = 15000) {
            composeRule.activity.isFinishing || composeRule.activity.isDestroyed
        }

        Intents.intended(hasComponent(LoginActivity::class.java.name))
    }
}