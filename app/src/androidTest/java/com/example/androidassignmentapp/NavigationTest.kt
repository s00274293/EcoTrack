package com.example.androidassignmentapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun verifyHomeDashboardScreenDisplayedOnLaunch() {
        composeTestRule.onNodeWithText("EcoTrack Dashboard").assertIsDisplayed()
        composeTestRule.onNodeWithText("Live Environment Sensors").assertIsDisplayed()
    }

    @Test
    fun navigateToObservationsListScreen() {
        composeTestRule.onNodeWithText("Observations").performClick()
        composeTestRule.onNodeWithText("All Field Observations").assertIsDisplayed()
    }

    @Test
    fun navigateToSettingsScreen() {
        composeTestRule.onNodeWithText("Settings").performClick()
        composeTestRule.onNodeWithText("Settings & Sensor Diagnostics").assertIsDisplayed()
    }
}
