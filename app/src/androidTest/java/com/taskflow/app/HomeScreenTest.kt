package com.taskflow.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.taskflow.app.data.local.TaskEntity
import com.taskflow.app.presentation.home.HomeScreen
import com.taskflow.app.ui.theme.TaskFlowTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun launchHome(
        tasks: List<TaskEntity> = emptyList(),
        onAddClick: () -> Unit = {},
        onAgentClick: () -> Unit = {},
        onDeleteClick: (TaskEntity) -> Unit = {},
        onToggleCompletion: (TaskEntity, Boolean) -> Unit = { _, _ -> }
    ) {
        composeTestRule.setContent {
            TaskFlowTheme {
                HomeScreen(
                    tasks = tasks,
                    onAddClick = onAddClick,
                    onTaskClick = {},
                    onDeleteClick = onDeleteClick,
                    onToggleCompletion = onToggleCompletion,
                    onShareClick = {},
                    onAgentClick = onAgentClick
                )
            }
        }
    }

    // Test 1: Home Screen Title
    @Test
    fun homeScreenTitleIsDisplayed() {

        launchHome()

        composeTestRule
            .onNodeWithText("TaskFlow")
            .assertIsDisplayed()
    }

    // Test 2: Add Task Button
    @Test
    fun addTaskButtonWorks() {

        var clicked = false

        launchHome(
            onAddClick = { clicked = true }
        )

        composeTestRule
            .onNodeWithTag("home_add_task")
            .performClick()

        composeTestRule.runOnIdle {
            assertTrue(clicked)
        }
    }

    // Test 3: AI Assistant Button
    @Test
    fun aiAssistantButtonWorks() {

        var clicked = false

        launchHome(
            onAgentClick = { clicked = true }
        )

        composeTestRule
            .onNodeWithText("AI Assistant")
            .performClick()

        composeTestRule.runOnIdle {
            assertTrue(clicked)
        }
    }

    // Test 4: Display Tasks
    @Test
    fun tasksAreDisplayed() {

        launchHome(
            tasks = listOf(
                TaskEntity(
                    id = 1,
                    title = "Study Android"
                )
            )
        )

        composeTestRule.onNodeWithTag("task_list").performScrollToIndex(0)

        composeTestRule
            .onNodeWithText("Study Android", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
    }

    // Test 5: Pending Filter
    @Test
    fun pendingFilterWorks() {

        launchHome(
            tasks = listOf(
                TaskEntity(
                    id = 1,
                    title = "Study Android",
                    isCompleted = false
                ),
                TaskEntity(
                    id = 2,
                    title = "Buy milk",
                    isCompleted = true
                )
            )
        )

        composeTestRule
            .onNodeWithTag("filter_Pending")
            .performClick()

        composeTestRule.onNodeWithTag("task_list").performScrollToIndex(0)

        composeTestRule
            .onNodeWithText("Study Android", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Buy milk")
            .assertDoesNotExist()
    }

    // Test 6: Completed Filter
    @Test
    fun completedFilterWorks() {

        launchHome(
            tasks = listOf(
                TaskEntity(
                    id = 1,
                    title = "Study Android",
                    isCompleted = false
                ),
                TaskEntity(
                    id = 2,
                    title = "Buy milk",
                    isCompleted = true
                )
            )
        )

        composeTestRule
            .onNodeWithTag("filter_Completed")
            .performClick()

        composeTestRule.onNodeWithTag("task_list").performScrollToIndex(0)

        composeTestRule
            .onNodeWithText("Buy milk", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Study Android")
            .assertDoesNotExist()
    }

    // Test 7: Delete Confirmation Dialog
    @Test
    fun deleteDialogAppears() {

        launchHome(
            tasks = listOf(
                TaskEntity(
                    id = 1,
                    title = "Study Android"
                )
            )
        )

        composeTestRule.onNodeWithTag("task_list").performScrollToIndex(0)

        composeTestRule
            .onNodeWithTag("delete_task_1", useUnmergedTree = true)
            .assertExists()
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithText("Delete task?")
            .assertIsDisplayed()
    }

    // Test 8: Cancel Deletion
    @Test
    fun cancelDeletionWorks() {

        var deleted = false

        launchHome(
            tasks = listOf(
                TaskEntity(
                    id = 1,
                    title = "Study Android"
                )
            ),
            onDeleteClick = { deleted = true }
        )

        composeTestRule.onNodeWithTag("task_list").performScrollToIndex(0)

        composeTestRule
            .onNodeWithTag("delete_task_1", useUnmergedTree = true)
            .assertExists()
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithText("Delete task?")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Cancel")
            .performClick()

        composeTestRule
            .onNodeWithText("Delete task?")
            .assertDoesNotExist()

        composeTestRule.onNodeWithTag("task_list").performScrollToIndex(0)

        composeTestRule
            .onNodeWithText("Study Android", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule.runOnIdle {
            assertFalse(deleted)
        }
    }

    // Test 9: Confirm Deletion
    @Test
    fun confirmDeletionWorks() {

        var deletedTask: TaskEntity? = null

        val task = TaskEntity(
            id = 1,
            title = "Study Android"
        )

        launchHome(
            tasks = listOf(task),
            onDeleteClick = { deletedTask = it }
        )

        composeTestRule.onNodeWithTag("task_list").performScrollToIndex(0)

        composeTestRule
            .onNodeWithTag("delete_task_1", useUnmergedTree = true)
            .assertExists()
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithText("Delete task?")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Delete")
            .performClick()

        composeTestRule.runOnIdle {
            assertEquals(task, deletedTask)
        }
    }

    // Test 10: Task Completion Checkbox
    @Test
    fun taskCompletionCheckboxWorks() {

        var completed = false

        launchHome(
            tasks = listOf(
                TaskEntity(
                    id = 1,
                    title = "Study Android"
                )
            ),
            onToggleCompletion = { _, checked ->
                completed = checked
            }
        )

        composeTestRule.onNodeWithTag("task_list").performScrollToIndex(0)

        composeTestRule
            .onNodeWithTag("complete_task_1", useUnmergedTree = true)
            .assertExists()
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        composeTestRule.waitForIdle()

        composeTestRule.runOnIdle {
            assertTrue(completed)
        }
    }
}