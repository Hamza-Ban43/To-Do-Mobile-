package com.taskflow.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import androidx.test.platform.app.InstrumentationRegistry
import com.taskflow.app.presentation.addtask.AddTaskActivity
import com.taskflow.app.presentation.agent.AgentActivity
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val composeTestRule =
        createAndroidComposeRule<MainActivity>()

    private fun isActivityResumed(
        activityClass: Class<*>
    ): Boolean {

        var found = false

        InstrumentationRegistry
            .getInstrumentation()
            .runOnMainSync {

                found = ActivityLifecycleMonitorRegistry
                    .getInstance()
                    .getActivitiesInStage(Stage.RESUMED)
                    .any { activityClass.isInstance(it) }
            }

        return found
    }

    // Test 1: Open Add Task Activity
    @Test
    fun addTaskActivityOpens() {

        composeTestRule
            .onNodeWithTag("home_add_task")
            .assertIsDisplayed()
            .performClick()

        composeTestRule.waitUntil(timeoutMillis = 10000) {
            isActivityResumed(AddTaskActivity::class.java)
        }

        assertTrue(
            isActivityResumed(AddTaskActivity::class.java)
        )
    }

    // Test 2: Return from Add Task Activity
    @Test
    fun backFromAddTaskWorks() {

        composeTestRule
            .onNodeWithTag("home_add_task")
            .performClick()

        composeTestRule.waitUntil(timeoutMillis = 10000) {
            isActivityResumed(AddTaskActivity::class.java)
        }

        pressBack()

        composeTestRule.waitUntil(timeoutMillis = 10000) {
            isActivityResumed(MainActivity::class.java)
        }

        composeTestRule
            .onNodeWithText("TaskFlow")
            .assertIsDisplayed()
    }

    // Test 3: Open AI Assistant Activity
    @Test
    fun agentActivityOpens() {

        composeTestRule
            .onNodeWithText("AI Assistant")
            .assertIsDisplayed()
            .performClick()

        composeTestRule.waitUntil(timeoutMillis = 10000) {
            isActivityResumed(AgentActivity::class.java)
        }

        assertTrue(
            isActivityResumed(AgentActivity::class.java)
        )

        composeTestRule
            .onNodeWithText("AI Task Assistant")
            .assertIsDisplayed()
    }

    // Test 4: Return from AI Assistant
    @Test
    fun backFromAgentWorks() {

        composeTestRule
            .onNodeWithText("AI Assistant")
            .performClick()

        composeTestRule.waitUntil(timeoutMillis = 10000) {
            isActivityResumed(AgentActivity::class.java)
        }

        pressBack()

        composeTestRule.waitUntil(timeoutMillis = 10000) {
            isActivityResumed(MainActivity::class.java)
        }

        composeTestRule
            .onNodeWithText("TaskFlow")
            .assertIsDisplayed()
    }
}