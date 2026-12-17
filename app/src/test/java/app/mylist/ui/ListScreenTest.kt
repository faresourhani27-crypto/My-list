package app.mylist.ui

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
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
import org.junit.Assert.assertEquals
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
        rule.onNodeWithText("Nothing to do").assertIsDisplayed()
        rule.onNodeWithText("Enjoy the calm, or add a to-do with the button below.").assertIsDisplayed()

        add("Water the plants")
        add("Call the dentist")
        add("Buy milk")
        assertTrue("newest on top", top("Buy milk") < top("Call the dentist"))

        // A ticked-off to-do is hidden, with no sign of a finished section...
        rule.onNodeWithContentDescription("Tick off: Call the dentist").performClick()
        rule.waitForIdle()
        assertTrue(rule.onAllNodesWithTextCount("Call the dentist") == 0)
        // The count line under the title only counts open to-dos while finished ones are hidden.
        rule.onNodeWithText("2 to-dos").assertIsDisplayed()
        assertEquals(
            "no trace of finished to-dos",
            0,
            rule.onAllNodes(hasText("finished", substring = true, ignoreCase = true)).fetchSemanticsNodes().size,
        )

        // ...until the person turns finished tasks on from the menu.
        showFinished()
        rule.onNodeWithText("2 to-dos, 1 finished").assertIsDisplayed()
        rule.onNodeWithText("Finished").assertIsDisplayed()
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

    @Test
    fun rowsKeepTheirNamesAndActions() {
        // The list may hold another test's to-dos, so this uses a name no other test does.
        add("Feed the cat")
        val row = rule.onNodeWithText("Feed the cat").onParent()
        val id = row.fetchSemanticsNode().config.getOrElseNullable(SemanticsProperties.TestTag) { null }
            ?: error("row has no tag")
        val tick = rule.onNodeWithTag("tick-${id.removePrefix("row-")}")
        tick.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
        tick.assertContentDescriptionEquals("Tick off: Feed the cat")
        tick.assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.Off))
        tick.assertTouchHeightIsEqualTo(48.dp)
        val labels = row.fetchSemanticsNode().config[SemanticsActions.CustomActions].map { it.label }
        assertTrue("Delete action", "Delete" in labels)
        assertTrue("only the known actions: $labels", labels.all { it in setOf("Move up", "Move down", "Delete") })

        showFinished()
        tick.performClick()
        rule.waitForIdle()
        tick.assertContentDescriptionEquals("Untick: Feed the cat")
        tick.assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.On))

        // A finished row can still be swiped away and brought back.
        rule.onNodeWithText("Feed the cat").performTouchInput { swipeLeft() }
        rule.waitForIdle()
        assertTrue(rule.onAllNodesWithTextCount("Feed the cat") == 0)
        rule.onNodeWithText("Undo").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Feed the cat").assertIsDisplayed()
        showFinished()

        // Leave the list as it was: the next screen test may be handed this screen.
        showFinished()
        rule.onNodeWithText("Feed the cat").performTouchInput { swipeLeft() }
        showFinished()
        rule.waitForIdle()
    }

    @Test
    fun newToDoButtonShowsItsTextAndKeepsItsName() {
        rule.onNodeWithContentDescription("Add a to-do")
            .assertHasClickAction()
            .assert(hasText("New to-do"))
            .assertIsDisplayed()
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
