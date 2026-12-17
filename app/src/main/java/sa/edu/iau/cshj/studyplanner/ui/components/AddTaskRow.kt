package sa.edu.iau.cshj.studyplanner.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Stateless input row; its draft text is hoisted and rememberSaveable in the Route. */
@Composable
fun AddTaskRow(
    title: String,
    course: String,
    onTitleChange: (String) -> Unit,
    onCourseChange: (String) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text("New task") },
            placeholder = { Text("e.g. Review lecture notes") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = course,
                onValueChange = onCourseChange,
                label = { Text("Course") },
                placeholder = { Text(" e.g. CSC 402") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = onAdd, enabled = title.isNotBlank()) {
                Text("Add")
            }
        }
    }
}
