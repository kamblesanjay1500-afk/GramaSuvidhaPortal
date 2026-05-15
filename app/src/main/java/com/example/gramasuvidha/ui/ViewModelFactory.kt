package com.example.gramasuvidha.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.gramasuvidha.data.repository.ProjectRepository
import com.example.gramasuvidha.ui.detail.ProjectDetailViewModel
import com.example.gramasuvidha.ui.list.ProjectListViewModel

class ViewModelFactory(
    private val repository: ProjectRepository,
    private val projectId: Int? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(ProjectListViewModel::class.java) ->
                ProjectListViewModel(repository) as T
            modelClass.isAssignableFrom(ProjectDetailViewModel::class.java) ->
                ProjectDetailViewModel(requireNotNull(projectId), repository) as T
            modelClass.isAssignableFrom(com.example.gramasuvidha.ui.dashboard.DashboardViewModel::class.java) ->
                com.example.gramasuvidha.ui.dashboard.DashboardViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}
