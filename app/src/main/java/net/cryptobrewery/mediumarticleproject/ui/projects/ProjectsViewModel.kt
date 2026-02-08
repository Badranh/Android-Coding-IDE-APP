package net.cryptobrewery.mediumarticleproject.ui.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.cryptobrewery.mediumarticleproject.R
import net.cryptobrewery.mediumarticleproject.data.ProjectRepository

class ProjectsViewModel(
    private val repository: ProjectRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProjectsState())
    val state: StateFlow<ProjectsState> = _state.asStateFlow()

    private val _effects = Channel<ProjectsEffect>(Channel.BUFFERED)
    val effects: Flow<ProjectsEffect> = _effects.receiveAsFlow()

    init {
        processIntent(ProjectsIntent.LoadProjects)
    }

    fun processIntent(intent: ProjectsIntent) {
        when (intent) {
            is ProjectsIntent.LoadProjects -> loadProjects()
            is ProjectsIntent.ShowCreateDialog -> {
                _state.update { it.copy(showCreateDialog = true) }
            }
            is ProjectsIntent.DismissCreateDialog -> {
                _state.update { it.copy(showCreateDialog = false) }
            }
            is ProjectsIntent.CreateProject -> createProject(intent.name)
            is ProjectsIntent.OpenProject -> openProject(intent.name)
        }
    }

    private fun loadProjects() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val projects = repository.listProjects()
            _state.update { it.copy(projects = projects, isLoading = false) }
        }
    }

    private fun createProject(name: String) {
        if (name.isBlank()) {
            sendToast(R.string.msg_project_name_empty)
            return
        }
        if (name.contains(".") || name.contains(" ")) {
            sendToast(R.string.msg_project_name_invalid)
            return
        }
        viewModelScope.launch {
            if (repository.createProject(name)) {
                _state.update {
                    it.copy(
                        projects = it.projects + name,
                        showCreateDialog = false
                    )
                }
                _effects.send(ProjectsEffect.ShowToast(R.string.msg_project_created))
            } else {
                _effects.send(ProjectsEffect.ShowToast(R.string.msg_project_exists))
            }
        }
    }

    private fun openProject(name: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            _effects.send(ProjectsEffect.NavigateToEditor(name))
            _state.update { it.copy(isLoading = false) }
        }
    }

    private fun sendToast(messageResId: Int) {
        viewModelScope.launch {
            _effects.send(ProjectsEffect.ShowToast(messageResId))
        }
    }
}
