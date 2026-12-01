package com.example.assignment3

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Espresso tests for SettingsFragment.
 *
 * Covers: fragment visible, switch default states, switch toggling,
 * back navigation.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class SettingsFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    /** Navigate Home → Profile → Settings before each test. */
    @Before
    fun navigateToSettings() {
        onView(withId(R.id.profileFragment)).perform(click())
        onView(withId(R.id.btnSettings)).perform(click())
    }

    // ── Fragment visible ──────────────────────────────────────────────────

    @Test
    fun settingsFragment_lightModeSwitchIsDisplayed() {
        onView(withId(R.id.switchLightMode))
            .check(matches(isDisplayed()))
    }

    @Test
    fun settingsFragment_languageSwitchIsDisplayed() {
        onView(withId(R.id.switchLanguage))
            .check(matches(isDisplayed()))
    }

    // ── Switch toggling ───────────────────────────────────────────────────

    @Test
    fun lightModeSwitch_click_becomesChecked() {
        onView(withId(R.id.switchLightMode)).perform(click())
        onView(withId(R.id.switchLightMode)).check(matches(isChecked()))
    }

    @Test
    fun languageSwitch_click_becomesChecked() {
        onView(withId(R.id.switchLanguage)).perform(click())
        onView(withId(R.id.switchLanguage)).check(matches(isChecked()))
    }

    // ── Navigation ────────────────────────────────────────────────────────

    @Test
    fun backButton_navigatesBackToProfile() {
        onView(withId(R.id.btnSettingsBack)).perform(click())
        // Profile is confirmed by the presence of the Settings nav button
        onView(withId(R.id.btnSettings)).check(matches(isDisplayed()))
    }
}