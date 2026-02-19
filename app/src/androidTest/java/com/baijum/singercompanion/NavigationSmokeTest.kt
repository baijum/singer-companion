package com.baijum.singercompanion

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class NavigationSmokeTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun app_launches_showsPitchMonitor() {
        rule.onAllNodesWithText("Pitch Monitor")[0].assertIsDisplayed()
    }

    @Test
    fun drawer_opens_showsSections() {
        openDrawer()
        rule.onNodeWithText("Practice").assertIsDisplayed()
        rule.onNodeWithText("Train").assertIsDisplayed()
        rule.onNodeWithText("Advanced").assertIsDisplayed()
    }

    @Test
    fun drawer_navigateToDrone() {
        openDrawer()
        rule.onNodeWithText("Reference Tone").performClick()
        rule.waitForIdle()
        rule.onAllNodesWithText("Reference Tone")[0].assertIsDisplayed()
    }

    @Test
    fun drawer_navigateToBreathing() {
        openDrawer()
        rule.onNodeWithText("Breathing Trainer").performClick()
        rule.waitForIdle()
        rule.onAllNodesWithText("Breathing Trainer")[0].assertIsDisplayed()
    }

    @Test
    fun drawer_navigateToSolfege() {
        openDrawer()
        rule.onNodeWithText("Solfège Practice").performClick()
        rule.waitForIdle()
    }

    @Test
    fun settings_opens() {
        rule.onNodeWithContentDescription(
            rule.activity.getString(R.string.cd_open_settings)
        ).performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Theme").assertIsDisplayed()
    }

    private fun openDrawer() {
        rule.onNodeWithContentDescription(
            rule.activity.getString(R.string.cd_open_drawer)
        ).performClick()
        rule.waitForIdle()
    }
}
