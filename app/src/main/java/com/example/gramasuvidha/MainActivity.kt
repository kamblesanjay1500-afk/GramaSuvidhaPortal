package com.example.gramasuvidha

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.gramasuvidha.databinding.ActivityMainBinding
import com.example.gramasuvidha.ui.detail.ProjectDetailFragment
import com.example.gramasuvidha.ui.list.ProjectListFragment
import com.example.gramasuvidha.ui.map.ProjectMapFragment
import com.example.gramasuvidha.ui.dashboard.DashboardFragment

class MainActivity : AppCompatActivity(), ProjectListFragment.ProjectSelectionListener {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, ProjectListFragment())
                .commit()
        }
    }

    override fun onProjectSelected(projectId: Int) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, ProjectDetailFragment.newInstance(projectId))
            .addToBackStack(ProjectDetailFragment::class.java.simpleName)
            .commit()
    }

    override fun onShowMap() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, ProjectMapFragment())
            .addToBackStack(ProjectMapFragment::class.java.simpleName)
            .commit()
    }

    override fun onShowDashboard() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, DashboardFragment())
            .addToBackStack(DashboardFragment::class.java.simpleName)
            .commit()
    }

    fun toggleLanguage() {
        val currentLanguage = AppCompatDelegate.getApplicationLocales()[0]?.language ?: "en"
        val nextLanguage = if (currentLanguage == "kn") "en" else "kn"
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(nextLanguage))
    }
}
