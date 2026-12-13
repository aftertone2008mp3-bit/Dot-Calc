package com.example

import android.content.Intent
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class DotCalcUiRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `simple calculator computes arithmetic and navigates across all modes`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_simple").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_ac").performClick()
        composeRule.waitForIdle()

        // 7 * 8 = 56
        composeRule.onNodeWithTag("btn_7").performClick()
        composeRule.onNodeWithTag("btn_mul").performClick()
        composeRule.onNodeWithTag("btn_8").performClick()
        composeRule.onNodeWithTag("btn_equals").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("display_result").assertTextEquals("56")

        // Switch to Scientific
        composeRule.onNodeWithTag("nav_scientific").performClick()
        composeRule.waitUntilAtLeastOneExists(hasTestTag("sci_btn_2nd"), timeoutMillis = 3000)
        composeRule.onNodeWithTag("sci_btn_2nd").assertIsDisplayed()
        composeRule.onNodeWithTag("angle_unit_badge").assertIsDisplayed()

        // Switch to Converter
        composeRule.onNodeWithTag("nav_converter").performClick()
        composeRule.waitUntilAtLeastOneExists(hasTestTag("conv_swap_btn"), timeoutMillis = 3000)
        composeRule.onNodeWithTag("conv_swap_btn").assertIsDisplayed()

        // Switch to MORE and open Programmer, GST
        composeRule.onNodeWithTag("nav_more").performClick()
        composeRule.waitUntilAtLeastOneExists(hasTestTag("more_card_programmer"), timeoutMillis = 3000)
        composeRule.onNodeWithTag("more_card_programmer").performClick()
        composeRule.waitUntilAtLeastOneExists(hasTestTag("prog_base_hex"), timeoutMillis = 3000)
        composeRule.onNodeWithTag("prog_base_hex").assertIsDisplayed()

        composeRule.onNodeWithTag("more_back_btn").performClick()
        composeRule.waitUntilAtLeastOneExists(hasTestTag("more_card_gst"), timeoutMillis = 3000)
        composeRule.onNodeWithTag("more_card_gst").performClick()
        composeRule.waitUntilAtLeastOneExists(hasTestTag("gst_total"), timeoutMillis = 3000)
        composeRule.onNodeWithTag("gst_total").assertIsDisplayed()
    }

    @Test
    fun `easter egg triggers on 01092009 in simple mode and opens external links`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_simple").performClick()
        composeRule.waitUntilAtLeastOneExists(hasTestTag("btn_ac"), timeoutMillis = 3000)
        composeRule.onNodeWithTag("btn_ac").performClick()
        composeRule.waitForIdle()

        val sequence = listOf("0", "1", "0", "9", "2", "0", "0", "9")
        sequence.forEach { d ->
            composeRule.onNodeWithTag("btn_$d").performClick()
        }
        composeRule.onNodeWithTag("btn_equals").performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(3000L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("secret_easter_egg_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("secret_title").assertTextEquals("YOU FOUND SOMETHING.")
        composeRule.onNodeWithTag("secret_closing_line").assertTextEquals("NOT EVERYTHING IS MEANT TO BE CALCULATED.")

        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val shadowApp = shadowOf(app)

        composeRule.onNodeWithTag("secret_btn_instagram").performClick()
        val igIntent = shadowApp.nextStartedActivity
        assertNotNull(igIntent)
        assertEquals(Intent.ACTION_VIEW, igIntent.action)
        assertEquals("https://www.instagram.com/cine_kushal369/", igIntent.dataString)

        composeRule.onNodeWithTag("secret_btn_after_image").performClick()
        val aiIntent = shadowApp.nextStartedActivity
        assertNotNull(aiIntent)
        assertEquals(Intent.ACTION_VIEW, aiIntent.action)
        assertEquals("https://afterimage01.ai.studio/#villeneuve", aiIntent.dataString)

        composeRule.onNodeWithTag("secret_back_btn").performClick()
        composeRule.waitUntilAtLeastOneExists(hasTestTag("btn_equals"), timeoutMillis = 3000)
        composeRule.onNodeWithTag("btn_equals").assertIsDisplayed()
    }

    @Test
    fun `easter egg does not trigger in scientific mode`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_scientific").performClick()
        composeRule.waitUntilAtLeastOneExists(hasTestTag("sci_btn_ac"), timeoutMillis = 3000)
        composeRule.onNodeWithTag("sci_btn_ac").performClick()
        composeRule.waitForIdle()

        val sequence = listOf("0", "1", "0", "9", "2", "0", "0", "9")
        sequence.forEach { d ->
            composeRule.onNodeWithTag("sci_btn_$d").performClick()
        }
        composeRule.onNodeWithTag("sci_btn_equals").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("display_result").assertTextEquals("1092009")
        composeRule.onNodeWithText("YOU FOUND SOMETHING.").assertDoesNotExist()
    }
}
