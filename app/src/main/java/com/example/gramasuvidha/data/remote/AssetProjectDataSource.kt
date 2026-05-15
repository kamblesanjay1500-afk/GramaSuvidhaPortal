package com.example.gramasuvidha.data.remote

import android.content.Context
import com.example.gramasuvidha.data.model.ProjectEntity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class AssetProjectDataSource(private val context: Context) {
    fun loadProjects(): List<ProjectEntity> {
        val json = context.assets.open(PROJECTS_FILE).bufferedReader().use { it.readText() }
        val type = object : TypeToken<List<ProjectEntity>>() {}.type
        return Gson().fromJson(json, type)
    }

    private companion object {
        const val PROJECTS_FILE = "projects.json"
    }
}
