package com.example.gramasuvidha.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.gramasuvidha.data.model.FeedbackEntity
import com.example.gramasuvidha.data.model.ProjectEntity

@Database(
    entities = [ProjectEntity::class, FeedbackEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun feedbackDao(): FeedbackDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "grama_suvidha.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
