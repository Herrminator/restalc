package com.johler.restalc

import android.content.Intent
import android.content.Intent.ACTION_MAIN
import android.content.Intent.ACTION_VIEW
import androidx.test.espresso.Espresso.*
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.intent.Intents.*
import androidx.test.espresso.intent.matcher.IntentMatchers.*
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.MediumTest
import androidx.test.filters.SmallTest
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith


@RunWith(AndroidJUnit4::class)
class DetailsTest {
    @Test
    @SmallTest
    fun smokeTest() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.johler.restalc", appContext.packageName)
    }

    @get:Rule
    var activityScenarioRule = ActivityScenarioRule(Restalc::class.java)

    @Test
    @MediumTest
    fun calculateTest() {
        onView(withId(R.id.button_done)).perform(click())
        // next view
        intended(hasComponent(ViewActivity::class.qualifiedName))
    }

    @Before
    fun setUp() {
        init() // Intents
    }

    @After
    fun tearDown() {
        release() // Intents
    }
}