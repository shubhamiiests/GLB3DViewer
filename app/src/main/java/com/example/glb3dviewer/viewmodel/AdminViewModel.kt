package com.example.glb3dviewer.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.glb3dviewer.data.db.ModelEntity
import com.example.glb3dviewer.domain.ModelItem
import com.example.glb3dviewer.data.db.ModelDao
import com.example.glb3dviewer.data.storage.ModelStorage
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class AdminUiState(
    val nameInput: String = "",
    val isImporting: Boolean = false,
    val error: String? = null
)

class AdminViewModel(
    private val dao: ModelDao,
    private val storage: ModelStorage
) : ViewModel() {
    val models: StateFlow<List<ModelItem>> =
        dao.observeAll()
            .map { list -> list.map { it.toDomain() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _ui = MutableStateFlow(AdminUiState())
    val ui: StateFlow<AdminUiState> = _ui

    fun updateNameInput(v: String) {
        _ui.value = _ui.value.copy(nameInput = v, error = null)
    }

    fun importGlb(uri: Uri) {
        val name = _ui.value.nameInput.trim()
        if (name.isBlank()) {
            _ui.value = _ui.value.copy(error = "Enter a model name first")
            return
        }

        viewModelScope.launch {
            try {
                _ui.value = _ui.value.copy(isImporting = true, error = null)

                val storedFileName = storage.importGlbFromUri(uri)
                val entity = ModelEntity(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    fileName = storedFileName,
                    createdAtEpochMs = System.currentTimeMillis()
                )
                dao.upsert(entity)

                _ui.value = _ui.value.copy(isImporting = false, nameInput = "")
            } catch (t: Throwable) {
                _ui.value =
                    _ui.value.copy(isImporting = false, error = t.message ?: "Import failed")
            }
        }
    }

    fun deleteModel(id: String, fileName: String) {
        viewModelScope.launch {
            dao.deleteById(id)
            storage.deleteFileIfExists(fileName)
        }
    }

    private fun ModelEntity.toDomain() = ModelItem(id, name, fileName, createdAtEpochMs)
}