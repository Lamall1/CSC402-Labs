package sa.edu.iau.cshj.studyplanner.data

import kotlinx.coroutines.flow.Flow

/** Repository boundary: the ViewModel talks to this class, not directly to Room. */
class TaskRepository(private val dao: StudyTaskDao) {
    val allTasks: Flow<List<StudyTask>> = dao.getAllTasks()

    fun taskById(id: Int): Flow<StudyTask?> = dao.getTaskById(id)

    suspend fun add(title: String, course: String) {
        dao.insert(StudyTask(title = title, course = course))
    }

    suspend fun setDone(task: StudyTask, done: Boolean) {
        dao.update(task.copy(isDone = done))
    }

    suspend fun delete(task: StudyTask) {
        dao.delete(task)
    }

    suspend fun deleteDone() {
        dao.deleteDone()
    }

    suspend fun countUnfinished(): Int = dao.countUnfinished()

    suspend fun saveLocation(
        task: StudyTask,
        name: String,
        latitude: Double,
        longitude: Double
    ) {
        dao.update(
            task.copy(
                locationName = name.trim().ifBlank { "Study location" },
                latitude = latitude,
                longitude = longitude
            )
        )
    }
}
