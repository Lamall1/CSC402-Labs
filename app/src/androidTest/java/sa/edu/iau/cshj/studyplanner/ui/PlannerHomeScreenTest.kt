
package sa.edu.iau.cshj.studyplanner.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import sa.edu.iau.cshj.studyplanner.data.StudyTask
import sa.edu.iau.cshj.studyplanner.domain.PlannerUiState
import sa.edu.iau.cshj.studyplanner.ui.screens.PlannerHomeScreen
import sa.edu.iau.cshj.studyplanner.ui.theme.StudyPlannerTheme

@RunWith(AndroidJUnit4::class)
class PlannerHomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreenShowsGreetingInputAndTaskList() {
        composeRule.setContent {
            StudyPlannerTheme {
                PlannerHomeScreen(
                    uiState = PlannerUiState(
                        userName = "Lama",
                        tasks = listOf(
                            StudyTask(1, "Read Chapter 2", "CSC 402")
                        ),
                        isLoading = false
                    ),
                    draftTitle = "",
                    draftCourse = "",
                    snackbarHostState = SnackbarHostState(),
                    onDraftTitleChange = {},
                    onDraftCourseChange = {},
                    onAddTask = {},
                    onTaskClick = {},
                    onDoneChange = { _, _ -> },
                    onDeleteTask = {},
                    onDeleteDone = {},
                    onRemindMe = {},
                    onShareTasks = {},
                    onSettingsClick = {}
                )
            }
        }

        composeRule.onNodeWithText("Study Planner").assertExists()
        composeRule.onNodeWithText("Hello, Lama").assertExists()
        composeRule.onNodeWithText("New task").assertExists()
        composeRule.onNodeWithText("Read Chapter 2").assertExists()

        composeRule.onNodeWithContentDescription(
            "Open task Read Chapter 2",
            useUnmergedTree = true
        ).assertExists()

        composeRule.onNodeWithContentDescription(
            "Mark Read Chapter 2 as done",
            useUnmergedTree = true
        ).assertExists()
    }
}
