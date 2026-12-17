package sa.edu.iau.cshj.studyplanner.ui.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import sa.edu.iau.cshj.studyplanner.StudyPlannerViewModel
import sa.edu.iau.cshj.studyplanner.notifications.AskNotificationPermission
import sa.edu.iau.cshj.studyplanner.ui.screens.PlannerHomeRoute
import sa.edu.iau.cshj.studyplanner.ui.screens.SettingsScreen
import sa.edu.iau.cshj.studyplanner.ui.screens.StudyLocationScreen
import sa.edu.iau.cshj.studyplanner.ui.screens.TaskDetailRoute
import sa.edu.iau.cshj.studyplanner.ui.theme.StudyPlannerTheme
import sa.edu.iau.cshj.studyplanner.util.shareTaskList

@Composable
fun StudyPlannerApp(viewModel: StudyPlannerViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Lab 8/10/12: one effect reacts to ViewModel messages and presents transient UI feedback.
    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    StudyPlannerTheme(darkTheme = uiState.darkTheme) {
        NavHost(
            navController = navController,
            startDestination = PlannerHome
        ) {
            composable<PlannerHome> {
                AskNotificationPermission()
                PlannerHomeRoute(
                    uiState = uiState,
                    snackbarHostState = snackbarHostState,
                    onAddTask = viewModel::onAddTask,
                    onTaskClick = { taskId -> navController.navigate(TaskDetailById(taskId)) },
                    onDoneChange = { taskId, done ->
                        uiState.tasks.firstOrNull { it.id == taskId }?.let {
                            viewModel.onTaskCheckedChange(it, done)
                        }
                    },
                    onDeleteTask = viewModel::onDeleteTask,
                    onDeleteDone = viewModel::onDeleteDone,
                    onRemindMe = viewModel::onRemindMe,
                    onShareTasks = { shareTaskList(context) },
                    onSettingsClick = { navController.navigate(PlannerSettings) }
                )
            }

            // Part 2 route retained exactly as the Lab 5 title-carrying route.
            composable<TaskDetail> { entry ->
                val route = entry.toRoute<TaskDetail>()
                val task = uiState.tasks.firstOrNull { it.title == route.title }
                TaskDetailRoute(
                    title = route.title,
                    task = task,
                    onDoneChange = { done -> task?.let { viewModel.onTaskCheckedChange(it, done) } },
                    onMapClick = { task?.let { navController.navigate(StudyMap(it.id)) } },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Part 4 opens the same stateless detail screen by stable Room primary key.
            composable<TaskDetailById> { entry ->
                val route = entry.toRoute<TaskDetailById>()
                val task = uiState.tasks.firstOrNull { it.id == route.taskId }
                TaskDetailRoute(
                    title = task?.title ?: "Task not found",
                    task = task,
                    onDoneChange = { done -> task?.let { viewModel.onTaskCheckedChange(it, done) } },
                    onMapClick = { task?.let { navController.navigate(StudyMap(it.id)) } },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable<PlannerSettings> {
                SettingsScreen(
                    userName = uiState.userName,
                    darkTheme = uiState.darkTheme,
                    dailyReminderEnabled = uiState.dailyReminderEnabled,
                    onSaveUserName = viewModel::onUpdateUserName,
                    onDarkThemeChange = viewModel::onToggleDarkTheme,
                    onDailyReminderChange = viewModel::onToggleDailyReminder,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable<StudyMap> { entry ->
                val route = entry.toRoute<StudyMap>()
                val task = uiState.tasks.firstOrNull { it.id == route.taskId }
                if (task != null) {
                    StudyLocationScreen(
                        task = task,
                        onSaveLocation = { name, latitude, longitude ->
                            viewModel.onSaveLocation(task.id, name, latitude, longitude)
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                } else {
                    TaskDetailRoute(
                        title = "Task not found",
                        task = null,
                        onDoneChange = {},
                        onMapClick = {},
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
