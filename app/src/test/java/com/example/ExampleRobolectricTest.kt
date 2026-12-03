package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.ui.theme.RahnegarTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ره‌نگار", appName)
    }

    @Test
    fun `main navigation tabs are displayed and clickable`() {
        composeRule.setContent {
            RahnegarTheme {
                RahnegarApp()
            }
        }
        composeRule.onNodeWithTag("nav_today").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_plans").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_timer").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_analytics").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_analytics").performClick()
        composeRule.onNodeWithTag("analytics_period_selector").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_timer").performClick()
        composeRule.onNodeWithTag("start_live_timer_button").assertIsDisplayed()
    }
}
