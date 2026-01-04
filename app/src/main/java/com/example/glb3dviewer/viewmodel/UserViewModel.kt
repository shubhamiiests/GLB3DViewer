package com.example.glb3dviewer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.glb3dviewer.data.db.ModelDao
import com.example.glb3dviewer.domain.ModelItem
import kotlinx.coroutines.flow.*

class UserViewModel(
    dao: ModelDao
) : ViewModel() {

    val models: StateFlow<List<ModelItem>> =
        dao.observeAll()
            .map { list -> list.map { ModelItem(it.id, it.name, it.fileName, it.createdAtEpochMs) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}