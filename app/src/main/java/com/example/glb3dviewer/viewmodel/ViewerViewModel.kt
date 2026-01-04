package com.example.glb3dviewer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.glb3dviewer.data.db.ModelDao
import com.example.glb3dviewer.data.storage.ModelStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

data class ViewerUiState(
    val title: String = "",
    val file: File? = null,
    val error: String? = null
)

class ViewerViewModel(
    private val dao: ModelDao,
    private val storage: ModelStorage
) : ViewModel() {

    private val _state = MutableStateFlow(ViewerUiState())
    val state: StateFlow<ViewerUiState> = _state

    fun load(modelId: String) {
        viewModelScope.launch {
            val entity = dao.getById(modelId)
            if (entity == null) {
                _state.value = ViewerUiState(error = "Model not found")
                return@launch
            }
            val f = storage.getModelFile(entity.fileName)
            if (!f.exists()) {
                _state.value = ViewerUiState(error = "File missing from storage")
                return@launch
            }
            _state.value = ViewerUiState(
                title = entity.name,
                file = f,
                error = null
            )
        }
    }
}
