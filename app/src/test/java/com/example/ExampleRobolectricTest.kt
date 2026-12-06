package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun readAppNameFromContext() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("CrowdClock", appName)
  }

  @Test
  fun acceptanceChecklist_nowAndPatternsFlow() {
    composeTestRule.waitForIdle()

    // Initial load: demo mode on at minute 0
    composeTestRule.onNodeWithTag("demo_mode_pill").assertIsDisplayed()
    composeTestRule.onNodeWithText("10–15 min into lunch (12:40–12:45)").assertIsDisplayed()
    composeTestRule.onNodeWithText("Wait about 10 more min").assertIsDisplayed()
    composeTestRule
      .onNodeWithText("Not enough reports yet to estimate today's wait.")
      .assertIsDisplayed()

    // Tap three report buttons in demo mode -> Today's wait shows median estimate
    composeTestRule.onNodeWithTag("report_btn_1").performClick()
    composeTestRule.onNodeWithTag("report_btn_4").performClick()
    composeTestRule.onNodeWithTag("report_btn_8").performClick()
    composeTestRule.waitForIdle()

    composeTestRule
      .onNodeWithText("Right now: about 4 min wait (from 3 reports)")
      .assertIsDisplayed()

    // Switch to Patterns tab -> 8 bars, Simulated sample data label, Best tag on 10-15
    composeTestRule.onNodeWithTag("tab_patterns").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("sample_data_label").assertIsDisplayed()
    composeTestRule.onNodeWithTag("best_bar_tag").assertIsDisplayed()
    for (start in listOf(0, 5, 10, 15, 20, 25, 30, 35)) {
      composeTestRule.onNodeWithTag("chart_bar_$start").assertExists()
    }
  }
}
