package sa.edu.iau.cshj.studyplanner.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import sa.edu.iau.cshj.studyplanner.data.StudyTask
import sa.edu.iau.cshj.studyplanner.util.shareTask

/**
 * Route-level owner of Android sharing. The Screen stays stateless and only reports events.
 * This follows Lab 5: build ACTION_SEND in a Route, never inside a Screen composable.
 */
@Composable
fun TaskDetailRoute(
    title: String,
    task: StudyTask?,
    onDoneChange: (Boolean) -> Unit,
    onMapClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    TaskDetailScreen(
        uiState = TaskDetailUiState(
            taskId = task?.id,
            title = title,
            course = task?.course.orEmpty(),
            isDone = task?.isDone ?: false,
            locationName = task?.locationName,
            latitude = task?.latitude,
            longitude = task?.longitude
        ),
        onDoneChange = onDoneChange,
        onShareClick = { shareTask(context, title, task?.course.orEmpty()) },
        onMapClick = onMapClick,
        onBackClick = onBackClick,
        modifier = modifier
    )
}
