package com.example.assignment3

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.hamcrest.Matchers.not
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Espresso tests for AddEditFragment.
 *
 * Covers: Add mode UI state, form validation, chip selection,
 * save navigation, back navigation.
 *
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class AddEditFragmentTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    /** Navigate to AddEditFragment before each test. */
    @Before
    fun navigateToAddEdit() {
        onView(withId(R.id.btnAdd)).perform(click())
    }

    // ── Add mode UI state ─────────────────────────────────────────────────

    @Test
    fun addMode_pageTitleShowsAddString() {
        onView(withId(R.id.tvPageTitle))
            .check(matches(withText(R.string.title_add_movie)))
    }

    @Test
    fun addMode_deleteButtonIsHidden() {
        onView(withId(R.id.btnDelete))
            .check(matches(not(isDisplayed())))
    }

    @Test
    fun addMode_saveButtonIsVisible() {
        onView(withId(R.id.btnSave))
            .check(matches(isDisplayed()))
    }

    @Test
    fun addMode_backButtonIsVisible() {
        onView(withId(R.id.btnBack))
            .check(matches(isDisplayed()))
    }

    // ── Form validation ───────────────────────────────────────────────────

    @Test
    fun save_withEmptyTitle_staysOnForm() {
        // Leave title blank and tap Save — validation should block navigation
        onView(withId(R.id.btnSave)).perform(click())
        // If still on the form, Save button is still visible
        onView(withId(R.id.btnSave)).check(matches(isDisplayed()))
    }


    // ── Status chips ──────────────────────────────────────────────────────

    @Test
    fun chips_planToWatchIsCheckedByDefault() {
        onView(withId(R.id.chipPlanToWatch))
            .check(matches(isChecked()))
    }

    @Test
    fun chips_selectingInProgress_checksItAndUnchecksDefault() {
        onView(withId(R.id.chipInProgress)).perform(click())
        onView(withId(R.id.chipInProgress)).check(matches(isChecked()))
        onView(withId(R.id.chipPlanToWatch)).check(matches(not(isChecked())))
    }

    @Test
    fun chips_selectingCompleted_checksItAndUnchecksDefault() {
        onView(withId(R.id.chipCompleted)).perform(click())
        onView(withId(R.id.chipCompleted)).check(matches(isChecked()))
        onView(withId(R.id.chipPlanToWatch)).check(matches(not(isChecked())))
    }

    // ── Form fields ───────────────────────────────────────────────────────

    @Test
    fun titleField_acceptsTextInput() {
        onView(withId(R.id.etTitle))
            .perform(typeText("Dune Part Two"), closeSoftKeyboard())
        onView(withId(R.id.etTitle))
            .check(matches(withText("Dune Part Two")))
    }

    @Test
    fun directorField_acceptsTextInput() {
        onView(withId(R.id.etDirector))
            .perform(typeText("Denis Villeneuve"), closeSoftKeyboard())
        onView(withId(R.id.etDirector))
            .check(matches(withText("Denis Villeneuve")))
    }

    @Test
    fun yearField_acceptsNumericInput() {
        onView(withId(R.id.etYear))
            .perform(typeText("2024"), closeSoftKeyboard())
        onView(withId(R.id.etYear))
            .check(matches(withText("2024")))
    }

    // ── Navigation ────────────────────────────────────────────────────────

    @Test
    fun backButton_navigatesBackToHome() {
        onView(withId(R.id.btnBack)).perform(click())
        onView(withId(R.id.btnAdd)).check(matches(isDisplayed()))
    }
}