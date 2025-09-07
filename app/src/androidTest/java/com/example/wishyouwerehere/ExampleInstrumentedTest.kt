package com.example.wishyouwerehere


import android.view.View
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun changeLocationName_updatesInMainActivity() {
        val testName = "TestLocationName"
        // click on the first image in the grid view
        onView(withIndex(withId(R.id.locationImage), 0)).perform(click())

        // change the name field
        onView(withId(R.id.locationName)).perform(clearText(), typeText(testName), closeSoftKeyboard())

        // return to main activity
        pressBack()

        // check the name field for first index to see if it has changed
        onView(withIndex(withId(R.id.locationTitle), 0))
            .check(matches(withText(testName)))
    }

    // Helper to match view at a specific index
    // taken from https://stackoverflow.com/questions/29378552/in-espresso-how-to-avoid-ambiguousviewmatcherexception-when-multiple-views-matc
    fun withIndex(matcher: org.hamcrest.Matcher<View>, index: Int): org.hamcrest.Matcher<View> {
        var currentIndex = 0
        return object : org.hamcrest.TypeSafeMatcher<View>() {
            override fun describeTo(description: org.hamcrest.Description) {
                description.appendText("with index: $index")
                matcher.describeTo(description)
            }
            override fun matchesSafely(view: View): Boolean {
                if (matcher.matches(view)) {
                    if (currentIndex == index) {
                        currentIndex++
                        return true
                    }
                    currentIndex++
                }
                return false
            }
        }
    }
}
