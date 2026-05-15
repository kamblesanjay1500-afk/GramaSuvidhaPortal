package com.example.gramasuvidha.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gramasuvidha.data.model.ProjectEntity
import com.example.gramasuvidha.data.repository.ProjectRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProjectDetailViewModel(
    private val projectId: Int,
    private val repository: ProjectRepository
) : ViewModel() {
    val project: StateFlow<ProjectEntity?> = repository.observeProject(projectId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _feedbackSaved = MutableSharedFlow<Unit>()
    val feedbackSaved: SharedFlow<Unit> = _feedbackSaved

    fun submitFeedback(rating: Int, issue: String, imagePath: String? = null) {
        viewModelScope.launch {
            repository.saveFeedback(projectId, rating, issue, imagePath)
            _feedbackSaved.emit(Unit)
        }
    }
}
