package com.example.gramasuvidha.data.repository

import com.example.gramasuvidha.data.local.FeedbackDao
import com.example.gramasuvidha.data.local.ProjectDao
import com.example.gramasuvidha.data.model.FeedbackEntity
import com.example.gramasuvidha.data.model.ProjectEntity
import com.example.gramasuvidha.data.remote.AssetProjectDataSource
import kotlinx.coroutines.flow.Flow

class ProjectRepository(
    private val projectDao: ProjectDao,
    private val feedbackDao: FeedbackDao,
    private val assetProjectDataSource: AssetProjectDataSource,
    private val authRepository: AuthRepository
) {
    fun observeProjects(): Flow<List<ProjectEntity>> = projectDao.observeProjects()

    fun observeProject(projectId: Int): Flow<ProjectEntity?> = projectDao.observeProject(projectId)

    fun observeTotalCount(): Flow<Int> = projectDao.observeTotalCount()
    fun observeCompletedCount(): Flow<Int> = projectDao.observeCompletedCount()
    fun observeAverageProgress(): Flow<Double?> = projectDao.observeAverageProgress()

    suspend fun ensureProjectsCached() {
        if (projectDao.countProjects() == 0) {
            projectDao.insertProjects(assetProjectDataSource.loadProjects())
        }
    }

    suspend fun saveFeedback(projectId: Int, rating: Int, issue: String, imagePath: String? = null) {
        feedbackDao.insertFeedback(
            FeedbackEntity(
                projectId = projectId,
                userId = authRepository.currentUserId(),
                rating = rating,
                issue = issue.trim(),
                imagePath = imagePath
            )
        )
    }
}
