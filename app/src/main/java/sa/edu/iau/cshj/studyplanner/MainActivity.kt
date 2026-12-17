package sa.edu.iau.cshj.studyplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import sa.edu.iau.cshj.studyplanner.data.UserPreferencesRepository
import sa.edu.iau.cshj.studyplanner.notifications.createReminderChannel
import sa.edu.iau.cshj.studyplanner.notifications.scheduleDailyReminder
import sa.edu.iau.cshj.studyplanner.ui.navigation.StudyPlannerApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createReminderChannel(this)
        lifecycleScope.launch {
            val preferences = UserPreferencesRepository(applicationContext).preferences.first()
            if (preferences.dailyReminderEnabled) scheduleDailyReminder(applicationContext)
        }
        enableEdgeToEdge()
        setContent {
            StudyPlannerApp()
        }
    }
}
