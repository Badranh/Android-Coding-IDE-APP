package net.cryptobrewery.mediumarticleproject.ui.editor

import androidx.annotation.StringRes

data class EditorState(
    val projectName: String = "",
    val projectPath: String = "",
    val files: List<String> = emptyList(),
    val currentFile: String? = null,
    val code: String = "",
    val hasUnsavedChanges: Boolean = false,
    val showAddFileDialog: Boolean = false
)

sealed interface EditorIntent {
    data class LoadProject(val projectName: String) : EditorIntent
    data class SelectFile(val fileName: String) : EditorIntent
    data class UpdateCode(val code: String) : EditorIntent
    data object SaveFile : EditorIntent
    data object ShowAddFileDialog : EditorIntent
    data object DismissAddFileDialog : EditorIntent
    data class AddFile(val fileName: String) : EditorIntent
    data class DeleteFile(val fileName: String) : EditorIntent
}

sealed interface EditorEffect {
    data class ShowToast(@StringRes val messageResId: Int) : EditorEffect
}
