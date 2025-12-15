package com.example.espressoa11y

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.ActivityTestRule
import org.hamcrest.Matchers.containsString
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginFlowTest {

    @get:Rule
    val activityRule = ActivityTestRule(LoginActivity::class.java, true, true)

    @Test
    fun login_withValidCredentials_navigatesToHome() {
        onView(withId(R.id.usernameField))
            .perform(replaceText(LoginActivity.DEMO_USERNAME), closeSoftKeyboard())
        onView(withId(R.id.passwordField))
            .perform(replaceText(LoginActivity.DEMO_PASSWORD), closeSoftKeyboard())

        onView(withId(R.id.loginButton)).perform(click())

        onView(withText(R.string.home_banner)).check(matches(isDisplayed()))
    }

    @Test
    fun login_withInvalidCredentials_showsError() {
        onView(withId(R.id.usernameField))
            .perform(replaceText("wrong@browserstack.com"), closeSoftKeyboard())
        onView(withId(R.id.passwordField))
            .perform(replaceText("WrongPassword"), closeSoftKeyboard())

        onView(withId(R.id.loginButton)).perform(click())

        onView(withId(R.id.errorText))
            .check(matches(isDisplayed()))
            .check(matches(withText(containsString("Invalid credentials"))))
    }

    @Test
    fun getStarted_opensInstructionsScreen() {
        onView(withId(R.id.usernameField))
            .perform(replaceText(LoginActivity.DEMO_USERNAME), closeSoftKeyboard())
        onView(withId(R.id.passwordField))
            .perform(replaceText(LoginActivity.DEMO_PASSWORD), closeSoftKeyboard())
        onView(withId(R.id.loginButton)).perform(click())

        onView(withId(R.id.getStartedButton)).perform(click())

        onView(withId(R.id.instructionsTitle)).check(matches(isDisplayed()))
        onView(withId(R.id.instructionsWebView)).check(matches(isDisplayed()))
    }
}


