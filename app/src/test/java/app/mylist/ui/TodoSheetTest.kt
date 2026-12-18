package app.mylist.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import app.mylist.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Robolectric can hand a test the screen a previous test left behind, so this test doesn't
// assume the list starts empty.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class TodoSheetTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun count(text: String) = rule.onAllNodes(hasText(text)).fetchSemanticsNodes().size

    // The sheet's field label: only there while the sheet is open (the button also says "New to-do").
    private val field = "What do you need to do?"

    @Test
    fun eachNewSheetStartsEmptyAndBackClosesIt() {
        rule.onNodeWithContentDescription("Add a to-do").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("New to-do in Personal").assertIsDisplayed()
        rule.onNodeWithText("Add").assertIsDisplayed()
        assertEquals("no Cancel button", 0, count("Cancel"))
        assertEquals("nothing to delete yet", 0, count("Delete"))
        rule.onNodeWithText(field).performTextInput("Half typed")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        assertEquals(0, count(field))

        rule.onNodeWithContentDescription("Add a to-do").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("New to-do in Personal").assertIsDisplayed()
        assertEquals("starts empty", 0, count("Half typed"))

        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        assertEquals(0, count(field))
    }

    @Test
    fun editSheetHasDeleteAndSave() {
        rule.onNodeWithContentDescription("Add a to-do").performClick()
        rule.onNodeWithText(field).performTextInput("Post the letter")
        rule.onNodeWithText("Add").performClick()
        rule.waitForIdle()

        rule.onNodeWithText("Post the letter").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Edit to-do").assertIsDisplayed()
        rule.onNodeWithText("Delete").assertIsDisplayed()
        rule.onNodeWithText("Save").assertIsDisplayed()
        assertEquals("no Cancel button", 0, count("Cancel"))

        // Leave the list as it was for the next screen test.
        rule.onNodeWithText("Delete").performClick()
        rule.waitForIdle()
        assertEquals(0, count("Post the letter"))
    }
}
