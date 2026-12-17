package sa.edu.iau.cshj.studyplanner.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import sa.edu.iau.cshj.studyplanner.data.StudyTask

/** Stateless, reusable task row (Lab 7). State and actions arrive through parameters. */
@Composable
fun TaskItem(
    task: StudyTask,
    onTaskClick: (Int) -> Unit,
    onDoneChange: (Int, Boolean) -> Unit,
    onDeleteClick: (StudyTask) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth().clickable { onTaskClick(task.id) }) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp)
                    .semantics { contentDescription = "Open task ${task.title}" }
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(task.course, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (!task.locationName.isNullOrBlank()) {
                    Text("Location: ${task.locationName}", style = MaterialTheme.typography.labelSmall)
                }
            }

            Checkbox(
                checked = task.isDone,
                onCheckedChange = { checked -> onDoneChange(task.id, checked) },
                modifier = Modifier.semantics {
                    contentDescription = if (task.isDone) "Mark ${task.title} as not done" else "Mark ${task.title} as done"
                }
            )
            IconButton(onClick = { onDeleteClick(task) }) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete ${task.title}")
            }
        }
    }
}

@Preview(showBackground = true, name = "Task not done")
@Composable
fun TaskItemPreviewNotDone() {
    TaskItem(
        task = StudyTask(id = 1, title = "Read Chapter 2", course = "CSC 402"),
        onTaskClick = {}, onDoneChange = { _, _ -> }, onDeleteClick = {}
    )
}

@Preview(showBackground = true, name = "Task done")
@Composable
fun TaskItemPreviewDone() {
    TaskItem(
        task = StudyTask(id = 2, title = "Finish Lab 6", course = "Mobile Apps", isDone = true),
        onTaskClick = {}, onDoneChange = { _, _ -> }, onDeleteClick = {}
    )
}
