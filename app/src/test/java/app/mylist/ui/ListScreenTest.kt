package app.mylist.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onParent
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import app.mylist.MainActivity
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
// Android 13: newer Robolectric images are often refused by Maven Central's per-file download limit.
@Config(sdk = [33], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class ListScreenTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun add(text: String) {
        rule.onNodeWithContentDescription("Add a to-do").performClick()
        rule.onNodeWithText("What do you need to do?").performTextInput(text)
        rule.onNodeWithText("Add").performClick()
        rule.waitForIdle()
    }

    private fun top(text: String) = rule.onNodeWithText(text).fetchSemanticsNode().boundsInRoot.top

    @Test
    fun addTickOffDeleteUndoAndReorder() {
        rule.onNodeWithText("Nothing to do yet").assertIsDisplayed()

        add("Water the plants")
        add("Call the dentist")
        add("Buy milk")
        assertTrue("newest on top", top("Buy milk") < top("Call the dentist"))

        // A ticked-off to-do is hidden, with no sign of a finished section...
        rule.onNodeWithContentDescription("Tick off: Call the dentist").performClick()
        rule.waitForIdle()
        assertTrue(rule.onAllNodesWithTextCount("Call the dentist") == 0)
        assertTrue(rule.onAllNodesWithTextCount("Finished (1)") == 0)

        // ...until the person turns finished tasks on from the menu.
        showFinished()
        rule.onNodeWithText("Finished (1)").assertIsDisplayed()
        assertTrue("finished goes below the open ones", top("Call the dentist") > top("Water the plants"))

        // Swipe a to-do away, then bring it back.
        rule.onNodeWithText("Water the plants").performTouchInput { swipeLeft() }
        rule.waitForIdle()
        assertTrue(rule.onAllNodesWithTextCount("Water the plants") == 0)
        rule.onNodeWithText("Undo").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Water the plants").assertIsDisplayed()

        // Reorder the way a screen reader does: "Move down" on the top to-do.
        val row = rule.onNodeWithText("Buy milk").onParent()
        rule.runOnIdle {
            row.fetchSemanticsNode().config[SemanticsActions.CustomActions]
                .first { it.label == "Move down" }.action()
        }
        rule.waitForIdle()
        assertTrue("moved below", top("Buy milk") > top("Water the plants"))

        // Edit through the sheet.
        rule.onNodeWithText("Buy milk").performClick()
        rule.onNodeWithText("Edit to-do").assertIsDisplayed()
        rule.onNode(hasSetTextAction()).performTextInput(" and eggs")
        rule.onNodeWithText("Save").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Buy milk and eggs").assertIsDisplayed()

        // Turning the switch off hides them again.
        showFinished()
        assertTrue(rule.onAllNodesWithTextCount("Call the dentist") == 0)
    }

    /** Flips "Show finished tasks" in the menu. */
    private fun showFinished() {
        rule.onNodeWithContentDescription("More options").performClick()
        rule.onNodeWithText("Show finished tasks").performClick()
        rule.waitForIdle()
    }

    private fun androidx.compose.ui.test.junit4.AndroidComposeTestRule<*, *>.onAllNodesWithTextCount(text: String) =
        onAllNodes(androidx.compose.ui.test.hasText(text)).fetchSemanticsNodes().size
}
