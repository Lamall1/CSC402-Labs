package sa.edu.iau.cshj.studyplanner.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF365C9A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8E3FF),
    onPrimaryContainer = Color(0xFF001A42),
    secondary = Color(0xFF52617A),
    tertiary = Color(0xFF65558F),
    background = Color(0xFFF7F8FC),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE9EDF5)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB0C7FF),
    onPrimary = Color(0xFF082F69),
    primaryContainer = Color(0xFF21477F),
    onPrimaryContainer = Color(0xFFD8E3FF),
    secondary = Color(0xFFBAC7E0),
    tertiary = Color(0xFFD0C0FF),
    background = Color(0xFF111318),
    surface = Color(0xFF191C22),
    surfaceVariant = Color(0xFF2A303A)
)

@Composable
fun StudyPlannerTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
