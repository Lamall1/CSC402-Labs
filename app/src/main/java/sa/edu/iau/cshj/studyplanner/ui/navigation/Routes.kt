package sa.edu.iau.cshj.studyplanner.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object PlannerHome

/** Lab 5 route: a detail screen that receives the task title. */
@Serializable
data class TaskDetail(val title: String)

/** Lab 7 extension: use the database ID when opening a task from the LazyColumn. */
@Serializable
data class TaskDetailById(val taskId: Int)

@Serializable
object PlannerSettings

@Serializable
data class StudyMap(val taskId: Int)
