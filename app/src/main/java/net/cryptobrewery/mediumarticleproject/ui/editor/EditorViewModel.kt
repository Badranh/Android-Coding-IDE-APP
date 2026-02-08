package net.cryptobrewery.mediumarticleproject.ui.editor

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
import net.cryptobrewery.mediumarticleproject.data.ProjectRepository

class EditorViewModel(
    private val repository: ProjectRepository = ProjectRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(EditorState())
    val state: StateFlow<EditorState> = _state.asStateFlow()

    private val _effects = Channel<EditorEffect>(Channel.BUFFERED)
    val effects: Flow<EditorEffect> = _effects.receiveAsFlow()

    fun processIntent(intent: EditorIntent) {
        when (intent) {
            is EditorIntent.LoadProject -> loadProject(intent.projectName)
            is EditorIntent.SelectFile -> selectFile(intent.fileName)
            is EditorIntent.UpdateCode -> updateCode(intent.code)
            is EditorIntent.SaveFile -> saveFile()
            is EditorIntent.ShowAddFileDialog -> {
                _state.update { it.copy(showAddFileDialog = true) }
            }
            is EditorIntent.DismissAddFileDialog -> {
                _state.update { it.copy(showAddFileDialog = false) }
            }
            is EditorIntent.AddFile -> addFile(intent.fileName)
            is EditorIntent.DeleteFile -> deleteFile(intent.fileName)
        }
    }

    private fun loadProject(projectName: String) {
        viewModelScope.launch {
            val projectPath = repository.getProjectPath(projectName)
            val files = repository.listFiles(projectName)
            _state.update {
                it.copy(
                    projectName = projectName,
                    projectPath = projectPath,
                    files = files,
                    currentFile = null,
                    code = "",
                    hasUnsavedChanges = false
                )
            }
        }
    }

    private fun selectFile(fileName: String) {
        viewModelScope.launch {
            val content = repository.readFile(_state.value.projectPath, fileName)
            _state.update {
                it.copy(
                    currentFile = fileName,
                    code = content,
                    hasUnsavedChanges = false
                )
            }
        }
    }

    private fun updateCode(code: String) {
        _state.update { it.copy(code = code, hasUnsavedChanges = true) }
    }

    private fun saveFile() {
        val current = _state.value
        if (current.currentFile == null) {
            viewModelScope.launch {
                _effects.send(EditorEffect.ShowToast("No file selected"))
            }
            return
        }
        if (!current.hasUnsavedChanges) {
            viewModelScope.launch {
                _effects.send(EditorEffect.ShowToast("No changes to save"))
            }
            return
        }
        viewModelScope.launch {
            if (repository.saveFile(current.projectPath, current.currentFile, current.code)) {
                _state.update { it.copy(hasUnsavedChanges = false) }
                _effects.send(EditorEffect.ShowToast("Saved successfully"))
            } else {
                _effects.send(EditorEffect.ShowToast("Failed to save file"))
            }
        }
    }

    private fun addFile(fileName: String) {
        if (fileName.contains(" ") || !fileName.contains(".")) {
            viewModelScope.launch {
                _effects.send(EditorEffect.ShowToast("File name must contain an extension and no spaces"))
            }
            return
        }
        viewModelScope.launch {
            if (repository.createFile(_state.value.projectPath, fileName)) {
                _state.update {
                    it.copy(
                        files = it.files + fileName,
                        showAddFileDialog = false
                    )
                }
                _effects.send(EditorEffect.ShowToast("File created"))
            } else {
                _effects.send(EditorEffect.ShowToast("File already exists"))
            }
        }
    }

    private fun deleteFile(fileName: String) {
        viewModelScope.launch {
            if (repository.deleteFile(_state.value.projectPath, fileName)) {
                _state.update { state ->
                    state.copy(
                        files = state.files - fileName,
                        currentFile = if (state.currentFile == fileName) null else state.currentFile,
                        code = if (state.currentFile == fileName) "" else state.code,
                        hasUnsavedChanges = if (state.currentFile == fileName) false else state.hasUnsavedChanges
                    )
                }
                _effects.send(EditorEffect.ShowToast("File deleted"))
            } else {
                _effects.send(EditorEffect.ShowToast("Failed to delete file"))
            }
        }
    }
}
