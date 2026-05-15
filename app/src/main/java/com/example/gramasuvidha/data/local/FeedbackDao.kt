package com.example.gramasuvidha.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.gramasuvidha.data.model.FeedbackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedbackDao {
    @Insert
    suspend fun insertFeedback(feedback: FeedbackEntity)

    @Query("SELECT * FROM feedback WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeFeedbackHistory(userId: String): Flow<List<FeedbackEntity>>
}
