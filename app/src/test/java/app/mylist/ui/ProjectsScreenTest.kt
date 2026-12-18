package app.mylist.ui

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import app.mylist.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// The screen may be one an earlier test left behind, so these tests use project names no other
// test does and delete what they add.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class ProjectsScreenTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun count(text: String) = rule.onAllNodes(hasText(text)).fetchSemanticsNodes().size
    private fun chip(name: String) = rule.onNode(hasText(name) and hasClickAction())

    private fun menu(item: String) {
        rule.onNodeWithContentDescription("More options").performClick()
        rule.onNodeWithText(item).performClick()
        rule.waitForIdle()
    }

    private fun addToDo(text: String) {
        rule.onNodeWithContentDescription("Add a to-do").performClick()
        rule.onNodeWithText("What do you need to do?").performTextInput(text)
        rule.onNodeWithText("Add").performClick()
        rule.waitForIdle()
    }

    @Test
    fun eachProjectHasItsOwnToDosAndCanBeDeleted() {
        menu("New project")
        rule.onNodeWithText("New project").assertIsDisplayed()
        rule.onNodeWithText("Project name, like Study").performTextInput("Garden")
        rule.onNodeWithText("Save").performClick()
        rule.waitForIdle()

        // The new project is opened at once, empty.
        chip("Garden").assertIsSelected()
        chip("Personal").assertIsNotSelected()
        rule.onNodeWithText("No to-dos in Garden").assertIsDisplayed()

        addToDo("Plant the tulips")
        rule.onNodeWithText("1 to-do").assertIsDisplayed()
        assertEquals("the count is shown once", 1, count("1 to-do"))
        chip("Garden").assert(hasText("1"))

        // Other projects don't show it.
        chip("Personal").performClick()
        rule.waitForIdle()
        chip("Personal").assertIsSelected()
        assertEquals(0, count("Plant the tulips"))

        // Press and hold a project to rename or delete it. A project with to-dos asks first.
        chip("Garden").performTouchInput { longClick() }
        rule.waitForIdle()
        rule.onNodeWithText("Edit project").assertIsDisplayed()
        rule.onNodeWithText("Delete project").performClick()
        rule.onNodeWithText("Delete with 1 to-do?").performClick()
        rule.waitForIdle()
        assertEquals(0, count("Garden"))
        chip("Personal").assertIsSelected()
    }

    @Test
    fun tapTheCurrentProjectToRenameIt() {
        chip("Personal").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Edit project").assertIsDisplayed()
        rule.onNode(hasSetTextAction()).performTextReplacement("Home")
        rule.onNodeWithText("Save").performClick()
        rule.waitForIdle()
        chip("Home").assertIsSelected()
        assertEquals("no big project heading", 1, count("Home"))

        // The last project can't be deleted.
        chip("Home").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Delete project").performClick()
        rule.onNodeWithText("Keep at least one project").assertIsDisplayed()
        rule.onNode(hasSetTextAction()).performTextReplacement("Personal")
        rule.onNodeWithText("Save").performClick()
        rule.waitForIdle()
        chip("Personal").assertIsSelected()
    }
}
