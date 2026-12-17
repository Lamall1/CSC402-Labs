package sa.edu.iau.cshj.studyplanner.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import sa.edu.iau.cshj.studyplanner.data.StudyTask

/** A small, testable state holder used by the ViewModel. */
class PlannerStateHolder(initialState: PlannerUiState = PlannerUiState()) {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<PlannerUiState> = _state.asStateFlow()

    fun update(transform: (PlannerUiState) -> PlannerUiState) {
        _state.update(transform)
    }

    fun setTasks(tasks: List<StudyTask>) {
        _state.update { it.copy(tasks = tasks, isLoading = false) }
    }

    fun showMessage(message: String) {
        _state.update { it.copy(message = message) }
    }

    fun dismissMessage() {
        _state.update { it.copy(message = null) }
    }
}
