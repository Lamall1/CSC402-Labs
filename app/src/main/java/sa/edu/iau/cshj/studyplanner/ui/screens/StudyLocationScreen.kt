package sa.edu.iau.cshj.studyplanner.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import sa.edu.iau.cshj.studyplanner.BuildConfig
import sa.edu.iau.cshj.studyplanner.data.StudyTask

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyLocationScreen(
    task: StudyTask,
    onSaveLocation: (String, Double, Double) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val initialPoint = remember(task.id, task.latitude, task.longitude) {
        if (task.latitude != null && task.longitude != null) {
            LatLng(task.latitude, task.longitude)
        } else {
            // Default view centred around Jubail, Saudi Arabia until the student selects a point.
            LatLng(27.0174, 49.6583)
        }
    }
    var locationName by rememberSaveable(task.id) { mutableStateOf(task.locationName.orEmpty()) }
    var latitudeText by rememberSaveable(task.id) { mutableStateOf(initialPoint.latitude.toString()) }
    var longitudeText by rememberSaveable(task.id) { mutableStateOf(initialPoint.longitude.toString()) }
    val selectedPoint = LatLng(
        latitudeText.toDoubleOrNull()?.takeIf { it in -90.0..90.0 } ?: initialPoint.latitude,
        longitudeText.toDoubleOrNull()?.takeIf { it in -180.0..180.0 } ?: initialPoint.longitude
    )
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initialPoint, 12f)
    }
    val hasMapsKey = BuildConfig.MAPS_API_KEY.isNotBlank()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Study location") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(task.title, style = MaterialTheme.typography.titleLarge)
            Text("Tap the map to place a pin, then save the location for this task.", color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (hasMapsKey) {
                GoogleMap(
                    modifier = Modifier.fillMaxWidth().height(320.dp),
                    cameraPositionState = cameraPositionState,
                    onMapClick = { point ->
                        latitudeText = point.latitude.toString()
                        longitudeText = point.longitude.toString()
                    }
                ) {
                    Marker(
                        state = remember(selectedPoint) { MarkerState(position = selectedPoint) },
                        title = locationName.ifBlank { "Study location" }
                    )
                }
            } else {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Map API key needed", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Add MAPS_API_KEY to local.properties and enable Maps SDK for Android to display the interactive map. You can still enter coordinates below.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            OutlinedTextField(
                value = locationName,
                onValueChange = { locationName = it },
                label = { Text("Location name") },
                placeholder = { Text("e.g. Library") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = latitudeText,
                    onValueChange = { latitudeText = it },
                    label = { Text("Latitude") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = longitudeText,
                    onValueChange = { longitudeText = it },
                    label = { Text("Longitude") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            val latitude = latitudeText.toDoubleOrNull()
            val longitude = longitudeText.toDoubleOrNull()
            val validCoordinates = latitude != null && longitude != null &&
                latitude in -90.0..90.0 && longitude in -180.0..180.0

            Button(
                onClick = {
                    if (validCoordinates) onSaveLocation(
                        locationName,
                        requireNotNull(latitude),
                        requireNotNull(longitude)
                    )
                },
                enabled = validCoordinates,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save study location")
            }
        }
    }
}
