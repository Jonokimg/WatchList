package com.example.assignment3

import androidx.recyclerview.widget.RecyclerView
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Espresso tests for DetailFragment.
 *
 * Covers: navigation to Detail, key views visible, back navigation,
 * edit navigation and edit-mode UI state.
 *
 * REQUIRES: at least one document in Firestore (or emulator) so the
 * RecyclerView has an item to tap. The Thread.sleep is a simple wait
 * for the Firestore snapshot; swap for an IdlingResource in CI pipelines.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class DetailFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    /** Open the first item in the list before each test. */
    @Before
    fun openFirstItem() {
        // Wait for Firestore snapshot to populate the RecyclerView
        Thread.sleep(1500)
        onView(withId(R.id.recyclerView))
            .perform(
                RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(0, click())
            )
    }

    // ── Key views visible ─────────────────────────────────────────────────

    @Test
    fun detailTitle_isDisplayed() {
        onView(withId(R.id.tvDetailTitle))
            .check(matches(isDisplayed()))
    }

    @Test
    fun detailStatus_isDisplayed() {
        onView(withId(R.id.tvDetailStatus))
            .check(matches(isDisplayed()))
    }

    @Test
    fun detailRatingValue_isDisplayed() {
        onView(withId(R.id.tvDetailRatingValue))
            .check(matches(isDisplayed()))
    }

    @Test
    fun detailNotes_isDisplayed() {
        onView(withId(R.id.tvDetailNotes))
            .check(matches(isDisplayed()))
    }

    @Test
    fun editButton_isDisplayed() {
        onView(withId(R.id.btnEdit))
            .check(matches(isDisplayed()))
    }

    @Test
    fun deleteButton_isDisplayed() {
        onView(withId(R.id.btnDetailDelete))
            .check(matches(isDisplayed()))
    }

    // ── Navigation ────────────────────────────────────────────────────────

    @Test
    fun backButton_navigatesBackToHome() {
        onView(withId(R.id.btnDetailBack)).perform(click())
        onView(withId(R.id.btnAdd)).check(matches(isDisplayed()))
    }

    @Test
    fun editButton_navigatesToAddEditFragment() {
        onView(withId(R.id.btnEdit)).perform(click())
        onView(withId(R.id.btnSave)).check(matches(isDisplayed()))
    }

    // ── Edit mode state (navigated to from Detail) ────────────────────────

    @Test
    fun editMode_pageTitleShowsEditString() {
        onView(withId(R.id.btnEdit)).perform(click())
        onView(withId(R.id.tvPageTitle))
            .check(matches(withText(R.string.title_edit_movie)))
    }

    @Test
    fun editMode_deleteButtonIsVisible() {
        onView(withId(R.id.btnEdit)).perform(click())
        onView(withId(R.id.btnDelete))
            .check(matches(isDisplayed()))
    }
}