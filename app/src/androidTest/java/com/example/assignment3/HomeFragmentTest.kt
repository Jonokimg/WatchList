package com.example.assignment3

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.hamcrest.Matchers.not
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Espresso tests for HomeFragment.
 *
 * Covers: launch state, search input, empty state, FAB visibility and navigation,
 * filter chip group rendering.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class HomeFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    // ── Launch state ──────────────────────────────────────────────────────

    @Test
    fun appTitle_isDisplayedOnLaunch() {
        onView(withId(R.id.tvAppTitle))
            .check(matches(isDisplayed()))
    }

    @Test
    fun addFab_isVisibleOnLaunch() {
        onView(withId(R.id.btnAdd))
            .check(matches(isDisplayed()))
    }

    @Test
    fun recyclerView_isVisibleOnLaunch() {
        onView(withId(R.id.recyclerView))
            .check(matches(isDisplayed()))
    }

    // ── Search ────────────────────────────────────────────────────────────

    @Test
    fun searchField_acceptsTextInput() {
        onView(withId(R.id.etSearch))
            .perform(typeText("Inception"), closeSoftKeyboard())
        onView(withId(R.id.etSearch))
            .check(matches(withText("Inception")))
    }

    @Test
    fun searchField_noMatchQuery_showsEmptyState() {
        onView(withId(R.id.etSearch))
            .perform(typeText("zzzzzzz_no_match_zzzzzz"), closeSoftKeyboard())
        onView(withId(R.id.tvEmptyState))
            .check(matches(isDisplayed()))
        onView(withId(R.id.recyclerView))
            .check(matches(not(isDisplayed())))
    }

    @Test
    fun searchField_clearingQuery_hidesEmptyState() {
        onView(withId(R.id.etSearch))
            .perform(typeText("zzzzzzz_no_match_zzzzzz"), closeSoftKeyboard())
        onView(withId(R.id.etSearch))
            .perform(clearText(), closeSoftKeyboard())
        // RecyclerView should return once the query is cleared
        onView(withId(R.id.recyclerView))
            .check(matches(isDisplayed()))
    }

    // ── Filter chips ──────────────────────────────────────────────────────

    @Test
    fun filterChipGroup_isDisplayed() {
        onView(withId(R.id.chipGroupFilter))
            .check(matches(isDisplayed()))
    }

    // ── FAB navigation ────────────────────────────────────────────────────

    @Test
    fun addFab_click_navigatesToAddEditFragment() {
        onView(withId(R.id.btnAdd)).perform(click())
        // Confirm we arrived at AddEditFragment by checking a view unique to it
        onView(withId(R.id.btnSave)).check(matches(isDisplayed()))
    }
}