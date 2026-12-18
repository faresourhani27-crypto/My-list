package app.mylist.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import app.mylist.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.onParent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class DoneFeelTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun count(text: String) = rule.onAllNodes(hasText(text)).fetchSemanticsNodes().size

    private fun addToDo(text: String) {
        rule.onNodeWithContentDescription("Add a to-do").performClick()
        rule.onNodeWithText("What do you need to do?").performTextInput(text)
        rule.onNodeWithText("Add").performClick()
        rule.waitForIdle()
    }

    @Test
    fun tickingPlaysTheSoundAndTheBurstRunsBeforeItLeaves() {
        addToDo("Polish the shoes")
        val before = rule.activity.doneSound.plays

        rule.mainClock.autoAdvance = false
        rule.onNodeWithContentDescription("Tick off: Polish the shoes").performClick()
        rule.mainClock.advanceTimeBy(400)
        assertEquals("the sound plays once", before + 1, rule.activity.doneSound.plays)
        assertEquals("still there while the burst plays", 1, count("Polish the shoes"))

        rule.mainClock.advanceTimeBy(1500)
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        assertEquals("gone once it has played", 0, count("Polish the shoes"))

        // Unticking (with done tasks shown) plays nothing.
        rule.onNodeWithContentDescription("More options").performClick()
        rule.onNodeWithText("Show done tasks").performClick()
        rule.waitForIdle()
        rule.onNodeWithContentDescription("Untick: Polish the shoes").performClick()
        rule.waitForIdle()
        assertEquals(before + 1, rule.activity.doneSound.plays)

        // Leave the list as it was.
        rule.onNodeWithText("Polish the shoes").performTouchInput { swipeLeft() }
        rule.onNodeWithContentDescription("More options").performClick()
        rule.onNodeWithText("Show done tasks").performClick()
        rule.waitForIdle()
    }

    @Test
    fun aNewToDoAddedFarDownGlidesIntoView() {
        val names = (1..25).map { "Errand $it" }
        names.forEach { addToDo(it) }
        rule.onNodeWithTag("todo-list").performScrollToIndex(24)
        rule.waitForIdle()
        assertEquals("scrolled away from the top", 0, count("Errand 25"))

        addToDo("Newest errand")
        rule.onNodeWithText("Newest errand").assertIsDisplayed()

        // Leave the list as it was. (Delete through the row's action: a swipe can land on the
        // Undo bar near the bottom of the screen.)
        (names + "Newest errand").forEach { name ->
            rule.onNodeWithTag("todo-list").performScrollToNode(hasText(name))
            val row = rule.onNodeWithText(name).onParent()
            rule.runOnIdle {
                row.fetchSemanticsNode().config[SemanticsActions.CustomActions].first { it.label == "Delete" }.action()
            }
            rule.waitForIdle()
        }
        assertTrue(count("Errand 1") == 0)
    }
}
