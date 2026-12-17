
package sa.edu.iau.cshj.studyplanner.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import sa.edu.iau.cshj.studyplanner.data.StudyTask
import sa.edu.iau.cshj.studyplanner.domain.PlannerUiState
import sa.edu.iau.cshj.studyplanner.ui.components.AddTaskRow
import sa.edu.iau.cshj.studyplanner.ui.components.TaskItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerHomeScreen(
    uiState: PlannerUiState,
    draftTitle: String,
    draftCourse: String,
    snackbarHostState: SnackbarHostState,
    onDraftTitleChange: (String) -> Unit,
    onDraftCourseChange: (String) -> Unit,
    onAddTask: () -> Unit,
    onTaskClick: (Int) -> Unit,
    onDoneChange: (Int, Boolean) -> Unit,
    onDeleteTask: (StudyTask) -> Unit,
    onDeleteDone: () -> Unit,
    onRemindMe: () -> Unit,
    onShareTasks: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Study Planner",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Plan a little. Progress a lot.",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onRemindMe) {
                        Icon(
                            Icons.Default.NotificationsActive,
                            contentDescription = "Test study reminder"
                        )
                    }
                    IconButton(onClick = onShareTasks) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Share task list"
                        )
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 18.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Hello, ${uiState.userName}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Make today count — one task at a time.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Your progress",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "${uiState.completedTasks} of ${uiState.totalTasks} tasks completed",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            "${(uiState.progress * 100).toInt()}%",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    LinearProgressIndicator(
                        progress = { uiState.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .semantics {
                                contentDescription =
                                    "Task completion ${uiState.completedTasks} of ${uiState.totalTasks}"
                            },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                    )
                }
            }

            Text(
                "Add a task",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            AddTaskRow(
                title = draftTitle,
                course = draftCourse,
                onTitleChange = onDraftTitleChange,
                onCourseChange = onDraftCourseChange,
                onAdd = onAddTask
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Your tasks",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (uiState.completedTasks > 0) {
                    TextButton(onClick = onDeleteDone) {
                        Text("Clear done")
                    }
                }
            }

            when {
                uiState.isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Loading your study tasks…",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                uiState.tasks.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "No tasks yet",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Add your first one above.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        items(uiState.tasks, key = { it.id }) { task ->
                            TaskItem(
                                task = task,
                                onTaskClick = onTaskClick,
                                onDoneChange = onDoneChange,
                                onDeleteClick = onDeleteTask
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Study Planner - Empty")
@Composable
fun PlannerHomePreviewEmpty() {
    PlannerHomeScreen(
        uiState = PlannerUiState(userName = "Lama", isLoading = false),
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

@Preview(showBackground = true, name = "Study Planner - Progress")
@Composable
fun PlannerHomePreviewProgress() {
    PlannerHomeScreen(
        uiState = PlannerUiState(
            userName = "Lama",
            tasks = listOf(
                StudyTask(1, "Read Chapter 2", "CSC 402", true),
                StudyTask(2, "Finish Lab 6", "Mobile Apps"),
                StudyTask(3, "Review lecture notes", "CSC 311"),
                StudyTask(4, "Prepare quiz", "CSC 231", true),
                StudyTask(5, "Submit assignment", "CSC 402")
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
