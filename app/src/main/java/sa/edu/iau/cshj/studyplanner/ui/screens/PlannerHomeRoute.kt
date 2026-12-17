package sa.edu.iau.cshj.studyplanner.ui.screens

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import sa.edu.iau.cshj.studyplanner.data.StudyTask
import sa.edu.iau.cshj.studyplanner.domain.PlannerUiState

/**
 * Route owns screen-only state (the unfinished input draft), while the ViewModel owns task data.
 * State flows down to PlannerHomeScreen and actions flow back up through lambdas.
 */
@Composable
fun PlannerHomeRoute(
    uiState: PlannerUiState,
    snackbarHostState: SnackbarHostState,
    onAddTask: (String, String) -> Unit,
    onTaskClick: (Int) -> Unit,
    onDoneChange: (Int, Boolean) -> Unit,
    onDeleteTask: (StudyTask) -> Unit,
    onDeleteDone: () -> Unit,
    onRemindMe: () -> Unit,
    onShareTasks: () -> Unit,
    onSettingsClick: () -> Unit
) {
    var draftTitle by rememberSaveable { mutableStateOf("") }
    var draftCourse by rememberSaveable { mutableStateOf("") }

    PlannerHomeScreen(
        uiState = uiState,
        draftTitle = draftTitle,
        draftCourse = draftCourse,
        snackbarHostState = snackbarHostState,
        onDraftTitleChange = { draftTitle = it },
        onDraftCourseChange = { draftCourse = it },
        onAddTask = {
            if (draftTitle.isNotBlank()) {
                onAddTask(draftTitle, draftCourse)
                draftTitle = ""
                draftCourse = ""
            }
        },
        onTaskClick = onTaskClick,
        onDoneChange = onDoneChange,
        onDeleteTask = onDeleteTask,
        onDeleteDone = onDeleteDone,
        onRemindMe = onRemindMe,
        onShareTasks = onShareTasks,
        onSettingsClick = onSettingsClick
    )
}
