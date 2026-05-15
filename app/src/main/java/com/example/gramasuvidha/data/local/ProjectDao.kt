package com.example.gramasuvidha.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.gramasuvidha.data.model.ProjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY id")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :projectId")
    fun observeProject(projectId: Int): Flow<ProjectEntity?>

    @Query("SELECT COUNT(*) FROM projects")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM projects WHERE status = 'Completed'")
    fun observeCompletedCount(): Flow<Int>

    @Query("SELECT AVG(progressPercentage) FROM projects")
    fun observeAverageProgress(): Flow<Double?>

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun countProjects(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(projects: List<ProjectEntity>)
}
