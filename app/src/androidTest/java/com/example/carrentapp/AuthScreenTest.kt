package com.example.carrentapp

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.carrentapp.presentation.auth.AuthActivity
import com.google.firebase.auth.FirebaseAuth
import org.hamcrest.Matchers.not
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthScreenTest {

    @Before
    fun signOut() {
        FirebaseAuth.getInstance().signOut()
    }

    @Test
    fun invalidEmail_showsEmailError() {
        ActivityScenario.launch(AuthActivity::class.java).use {
            typeSignUp(email = "not-an-email", password = "123456", confirm = "123456")
            onView(withId(R.id.submitButton)).perform(click())

            onView(withText(R.string.error_email)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun shortPassword_showsPasswordError() {
        ActivityScenario.launch(AuthActivity::class.java).use {
            typeSignUp(email = "test@mail.com", password = "123", confirm = "123")
            onView(withId(R.id.submitButton)).perform(click())

            onView(withText(R.string.error_password)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun passwordsMismatch_showsConfirmError() {
        ActivityScenario.launch(AuthActivity::class.java).use {
            typeSignUp(email = "test@mail.com", password = "123456", confirm = "654321")
            onView(withId(R.id.submitButton)).perform(click())

            onView(withText(R.string.error_passwords_dont_match)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun switchToSignIn_hidesConfirmField() {
        ActivityScenario.launch(AuthActivity::class.java).use {
            onView(withId(R.id.switchModeButton)).perform(click())

            onView(withId(R.id.confirmPasswordLayout)).check(matches(not(isDisplayed())))
        }
    }

    private fun typeSignUp(email: String, password: String, confirm: String) {
        onView(withId(R.id.emailInput)).perform(typeText(email), closeSoftKeyboard())
        onView(withId(R.id.passwordInput)).perform(typeText(password), closeSoftKeyboard())
        onView(withId(R.id.confirmPasswordInput)).perform(typeText(confirm), closeSoftKeyboard())
    }
}
