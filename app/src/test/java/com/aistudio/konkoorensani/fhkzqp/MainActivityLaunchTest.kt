package com.aistudio.konkoorensani.fhkzqp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.aistudio.konkoorensani.fhkzqp.data.curriculum.FlashcardAndQuizBank
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MainActivityLaunchTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun app_launches_all_tabs_and_preserves_full_curriculum() {
        assertTrue(
            "All curriculum lessons must remain intact",
            FlashcardAndQuizBank.allLessons.size >= 150
        )
        assertTrue(
            "All flashcards must remain intact",
            FlashcardAndQuizBank.flashcards.isNotEmpty()
        )
        assertTrue(
            "All quiz questions must remain intact",
            FlashcardAndQuizBank.quizQuestions.isNotEmpty()
        )

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_dashboard_list").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_planner").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_tab_practice").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_tab_counseling").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_tab_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen").assertIsDisplayed()
    }
}
