package sa.edu.iau.cshj.studyplanner.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyTaskDao {
    @Query("SELECT * FROM study_tasks ORDER BY id")
    fun getAllTasks(): Flow<List<StudyTask>>

    @Query("SELECT * FROM study_tasks WHERE id = :taskId LIMIT 1")
    fun getTaskById(taskId: Int): Flow<StudyTask?>

    @Insert
    suspend fun insert(task: StudyTask)

    @Update
    suspend fun update(task: StudyTask)

    @Delete
    suspend fun delete(task: StudyTask)

    @Query("SELECT COUNT(*) FROM study_tasks WHERE is_done = 0")
    suspend fun countUnfinished(): Int

    @Query("DELETE FROM study_tasks WHERE is_done = 1")
    suspend fun deleteDone()
}
