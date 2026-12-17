package sa.edu.iau.cshj.studyplanner.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview

/** Data passed into the stateless detail screen. */
data class TaskDetailUiState(
    val taskId: Int?,
    val title: String,
    val course: String,
    val isDone: Boolean,
    val locationName: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    uiState: TaskDetailUiState,
    onDoneChange: (Boolean) -> Unit,
    onShareClick: () -> Unit,
    onMapClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Task details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onShareClick) {
                        Icon(Icons.Default.Share, contentDescription = "Share task")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(uiState.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(uiState.course, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

            Card(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Task status", style = MaterialTheme.typography.titleMedium)
                        Text(if (uiState.isDone) "Completed" else "Still to do", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Checkbox(checked = uiState.isDone, onCheckedChange = onDoneChange)
                }
            }

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Study location", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(uiState.locationName ?: "No location added yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (uiState.latitude != null && uiState.longitude != null) {
                        Text("${uiState.latitude}, ${uiState.longitude}", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(onClick = onMapClick) {
                        Text(if (uiState.locationName == null) "Add location" else "Edit location")
                    }
                }
            }

            Button(onClick = onShareClick, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Share, contentDescription = null)
                Text("  Share task")
            }
            OutlinedButton(onClick = onBackClick, modifier = Modifier.fillMaxWidth()) {
                Text("Back to tasks")
            }
        }
    }
}

@Preview(showBackground = true, name = "Task detail - pending")
@Composable
fun TaskDetailPreviewPending() {
    TaskDetailScreen(
        uiState = TaskDetailUiState(1, "Review Lecture 8", "CSC 402", false),
        onDoneChange = {}, onShareClick = {}, onMapClick = {}, onBackClick = {}
    )
}

@Preview(showBackground = true, name = "Task detail - completed")
@Composable
fun TaskDetailPreviewCompleted() {
    TaskDetailScreen(
        uiState = TaskDetailUiState(2, "Submit the lab report", "Mobile Apps", true),
        onDoneChange = {}, onShareClick = {}, onMapClick = {}, onBackClick = {}
    )
}
