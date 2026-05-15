package com.example.gramasuvidha.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gramasuvidha.data.repository.ProjectRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class DashboardViewModel(repository: ProjectRepository) : ViewModel() {
    val totalProjects: StateFlow<Int> = repository.observeTotalCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val completedProjects: StateFlow<Int> = repository.observeCompletedCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val averageProgress: StateFlow<Double?> = repository.observeAverageProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)
}
