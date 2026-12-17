package sa.edu.iau.cshj.studyplanner.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import sa.edu.iau.cshj.studyplanner.data.StudyTask

class PlannerStateHolderTest {
    @Test
    fun progressIsDerivedFromTheTaskList() {
        val holder = PlannerStateHolder()
        holder.setTasks(
            listOf(
                StudyTask(id = 1, title = "Read", course = "CSC 402", isDone = true),
                StudyTask(id = 2, title = "Practice", course = "CSC 402", isDone = false),
                StudyTask(id = 3, title = "Review", course = "CSC 231", isDone = true),
                StudyTask(id = 4, title = "Submit", course = "CSC 311", isDone = false)
            )
        )

        val state = holder.state.value
        assertEquals(4, state.totalTasks)
        assertEquals(2, state.completedTasks)
        assertEquals(2, state.unfinishedTasks)
        assertEquals(0.5f, state.progress)
        assertFalse(state.isLoading)
    }

    @Test
    fun emptyTaskListHasZeroProgress() {
        val state = PlannerUiState(isLoading = false)
        assertEquals(0, state.totalTasks)
        assertEquals(0f, state.progress)
    }

    @Test
    fun messageCanBeDismissed() {
        val holder = PlannerStateHolder()
        holder.showMessage("Task added")
        assertEquals("Task added", holder.state.value.message)

        holder.dismissMessage()
        assertNull(holder.state.value.message)
    }

    @Test
    fun stateUpdatesUseAReplacementValue() {
        val holder = PlannerStateHolder(PlannerUiState(userName = "Student"))
        holder.update { it.copy(userName = "Lama") }
        assertEquals("Lama", holder.state.value.userName)
        assertEquals("Student", PlannerUiState(userName = "Student").userName)
    }
}
