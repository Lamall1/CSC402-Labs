package sa.edu.iau.cshj.studyplanner.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.studyPlannerDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "study_planner_preferences"
)

data class UserPreferences(
    val userName: String = "Student",
    val darkTheme: Boolean = false,
    val dailyReminderEnabled: Boolean = true
)

/** Preferences DataStore for the student's name, theme, and daily reminder choice (Lab 9). */
class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val DAILY_REMINDER = booleanPreferencesKey("daily_reminder_enabled")
    }

    val preferences: Flow<UserPreferences> = context.studyPlannerDataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { values ->
            UserPreferences(
                userName = values[Keys.USER_NAME] ?: "Student",
                darkTheme = values[Keys.DARK_THEME] ?: false,
                dailyReminderEnabled = values[Keys.DAILY_REMINDER] ?: true
            )
        }

    suspend fun saveUserName(value: String) {
        context.studyPlannerDataStore.edit { it[Keys.USER_NAME] = value.trim().ifBlank { "Student" } }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.studyPlannerDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setDailyReminderEnabled(enabled: Boolean) {
        context.studyPlannerDataStore.edit { it[Keys.DAILY_REMINDER] = enabled }
    }
}
