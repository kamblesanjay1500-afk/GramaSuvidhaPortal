package com.example.gramasuvidha.ui.list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.gramasuvidha.R
import com.example.gramasuvidha.data.model.ProjectEntity
import com.example.gramasuvidha.databinding.ItemProjectBinding

class ProjectAdapter(
    private val onProjectClick: (ProjectEntity) -> Unit
) : ListAdapter<ProjectEntity, ProjectAdapter.ProjectViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProjectViewHolder {
        val binding = ItemProjectBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProjectViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProjectViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProjectViewHolder(
        private val binding: ItemProjectBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(project: ProjectEntity) = with(binding) {
            projectName.text = if (isKannada()) project.nameKn else project.name
            projectLocation.text = root.context.getString(R.string.location_label) + ": " +
                if (isKannada()) project.locationKn else project.location
            projectBudget.text = root.context.getString(R.string.budget_label) + ": " + project.budget
            projectStatus.text = localizedStatus(project)
            projectStatus.setTextColor(
                ContextCompat.getColor(
                    root.context,
                    if (project.status == "Completed") R.color.status_completed else R.color.status_ongoing
                )
            )
            root.setOnClickListener { onProjectClick(project) }
        }

        private fun localizedStatus(project: ProjectEntity): String {
            val resId = if (project.status == "Completed") R.string.status_completed else R.string.status_ongoing
            return binding.root.context.getString(R.string.status_label) + ": " + binding.root.context.getString(resId)
        }

        private fun isKannada(): Boolean =
            binding.root.resources.configuration.locales[0].language == "kn"
    }

    private object DiffCallback : DiffUtil.ItemCallback<ProjectEntity>() {
        override fun areItemsTheSame(oldItem: ProjectEntity, newItem: ProjectEntity): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: ProjectEntity, newItem: ProjectEntity): Boolean =
            oldItem == newItem
    }
}
