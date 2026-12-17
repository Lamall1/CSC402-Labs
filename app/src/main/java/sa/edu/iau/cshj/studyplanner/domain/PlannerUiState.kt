package sa.edu.iau.cshj.studyplanner.domain

import sa.edu.iau.cshj.studyplanner.data.StudyTask

/**
 * Immutable state rendered by the Study Planner screens.
 * Progress values are derived from [tasks], so the list remains the single source of truth.
 */
data class PlannerUiState(
    val userName: String = "Student",
    val tasks: List<StudyTask> = emptyList(),
    val isLoading: Boolean = true,
    val message: String? = null,
    val darkTheme: Boolean = false,
    val dailyReminderEnabled: Boolean = true
) {
    val totalTasks: Int get() = tasks.size
    val completedTasks: Int get() = tasks.count { it.isDone }
    val unfinishedTasks: Int get() = totalTasks - completedTasks
    val progress: Float get() = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks
}
