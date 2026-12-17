package sa.edu.iau.cshj.studyplanner

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import sa.edu.iau.cshj.studyplanner.data.StudyDatabase
import sa.edu.iau.cshj.studyplanner.data.StudyTask
import sa.edu.iau.cshj.studyplanner.data.TaskRepository
import sa.edu.iau.cshj.studyplanner.data.UserPreferencesRepository
import sa.edu.iau.cshj.studyplanner.domain.PlannerStateHolder
import sa.edu.iau.cshj.studyplanner.domain.PlannerUiState
import sa.edu.iau.cshj.studyplanner.notifications.ReminderWorker
import sa.edu.iau.cshj.studyplanner.notifications.cancelDailyReminder
import sa.edu.iau.cshj.studyplanner.notifications.scheduleDailyReminder
import java.util.concurrent.TimeUnit

/**
 * ViewModel for the whole app. Room Flow is the source of truth for tasks;
 * Preferences DataStore is the source of truth for user settings.
 */
class StudyPlannerViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TaskRepository(
        StudyDatabase.getDatabase(application).studyTaskDao()
    )
    private val preferencesRepository = UserPreferencesRepository(application)
    private val stateHolder = PlannerStateHolder()

    val uiState = stateHolder.state

    init {
        // The short initial delay makes the Lab 8 loading state visible on first launch.
        viewModelScope.launch {
            repository.allTasks
                .onStart { delay(450) }
                .catch { error ->
                    stateHolder.update {
                        it.copy(isLoading = false, message = "Could not load tasks: ${error.localizedMessage ?: "unknown error"}")
                    }
                }
                .collect { tasks -> stateHolder.setTasks(tasks) }
        }

        viewModelScope.launch {
            preferencesRepository.preferences.collect { preferences ->
                stateHolder.update {
                    it.copy(
                        userName = preferences.userName,
                        darkTheme = preferences.darkTheme,
                        dailyReminderEnabled = preferences.dailyReminderEnabled
                    )
                }
            }
        }
    }

    fun onAddTask(title: String, course: String) {
        if (title.isBlank()) {
            stateHolder.showMessage("Please enter a task title")
            return
        }
        viewModelScope.launch {
            runCatching { repository.add(title.trim(), course.trim().ifBlank { "General" }) }
                .onSuccess { stateHolder.showMessage("Task added") }
                .onFailure { stateHolder.showMessage("Could not add task") }
        }
    }

    fun onTaskCheckedChange(task: StudyTask, done: Boolean) {
        viewModelScope.launch {
            runCatching { repository.setDone(task, done) }
                .onSuccess {
                    if (done) stateHolder.showMessage("Marked as done")
                }
                .onFailure { stateHolder.showMessage("Could not update task") }
        }
    }

    fun onDeleteTask(task: StudyTask) {
        viewModelScope.launch {
            runCatching { repository.delete(task) }
                .onSuccess { stateHolder.showMessage("Task deleted") }
                .onFailure { stateHolder.showMessage("Could not delete task") }
        }
    }

    fun onDeleteDone() {
        viewModelScope.launch {
            runCatching { repository.deleteDone() }
                .onSuccess { stateHolder.showMessage("Done tasks cleared") }
                .onFailure { stateHolder.showMessage("Could not clear done tasks") }
        }
    }

    fun onRemindMe() {
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(10, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(getApplication()).enqueue(request)
        stateHolder.showMessage("Reminder in 10 seconds. Close the app!")
    }

    fun onSaveLocation(taskId: Int, name: String, latitude: Double, longitude: Double) {
        val task = uiState.value.tasks.firstOrNull { it.id == taskId }
        if (task == null) {
            stateHolder.showMessage("Task not found")
            return
        }
        viewModelScope.launch {
            runCatching { repository.saveLocation(task, name, latitude, longitude) }
                .onSuccess { stateHolder.showMessage("Study location saved") }
                .onFailure { stateHolder.showMessage("Could not save location") }
        }
    }

    fun onUpdateUserName(name: String) {
        viewModelScope.launch { preferencesRepository.saveUserName(name) }
    }

    fun onToggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setDarkTheme(enabled) }
    }

    fun onToggleDailyReminder(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDailyReminderEnabled(enabled)
            if (enabled) {
                scheduleDailyReminder(getApplication())
            } else {
                cancelDailyReminder(getApplication())
            }
        }
    }

    fun onMessageShown() = stateHolder.dismissMessage()
}
