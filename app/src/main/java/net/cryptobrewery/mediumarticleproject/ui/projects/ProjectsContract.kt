package net.cryptobrewery.mediumarticleproject.ui.projects

import androidx.annotation.StringRes

data class ProjectsState(
    val projects: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val showCreateDialog: Boolean = false
)

sealed interface ProjectsIntent {
    data object LoadProjects : ProjectsIntent
    data object ShowCreateDialog : ProjectsIntent
    data object DismissCreateDialog : ProjectsIntent
    data class CreateProject(val name: String) : ProjectsIntent
    data class OpenProject(val name: String) : ProjectsIntent
}

sealed interface ProjectsEffect {
    data class NavigateToEditor(val projectName: String) : ProjectsEffect
    data class ShowToast(@StringRes val messageResId: Int) : ProjectsEffect
}
