package com.example.gramasuvidha.ui.detail

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.gramasuvidha.GramaSuvidhaApplication
import com.example.gramasuvidha.R
import com.example.gramasuvidha.data.model.ProjectEntity
import com.example.gramasuvidha.databinding.FragmentProjectDetailBinding
import com.example.gramasuvidha.ui.ViewModelFactory
import com.example.gramasuvidha.ui.camera.CameraFragment
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class ProjectDetailFragment : Fragment() {
    private var _binding: FragmentProjectDetailBinding? = null
    private val binding get() = requireNotNull(_binding)
    private var capturedImagePath: String? = null

    private val viewModel: ProjectDetailViewModel by viewModels {
        ViewModelFactory(
            repository = (requireActivity().application as GramaSuvidhaApplication).repository,
            projectId = requireArguments().getInt(ARG_PROJECT_ID)
        )
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProjectDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.backButton.setOnClickListener { requireActivity().onBackPressedDispatcher.onBackPressed() }
        binding.submitFeedbackButton.setOnClickListener { submitFeedback() }
        binding.takePhotoButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, CameraFragment())
                .addToBackStack(null)
                .commit()
        }

        setFragmentResultListener("cameraRequest") { _, bundle ->
            val path = bundle.getString("imagePath")
            capturedImagePath = path
            if (path != null) {
                binding.capturedPhotoPreview.visibility = View.VISIBLE
                binding.capturedPhotoPreview.setImageURI(Uri.parse(path))
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.project.collect { project ->
                        if (project != null) bindProject(project)
                    }
                }
                launch {
                    viewModel.feedbackSaved.collect {
                        binding.issueInput.text?.clear()
                        binding.ratingBar.rating = 0f
                        binding.capturedPhotoPreview.visibility = View.GONE
                        capturedImagePath = null
                        Snackbar.make(binding.root, R.string.feedback_saved, Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun bindProject(project: ProjectEntity) = with(binding) {
        val showKannada = resources.configuration.locales[0].language == "kn"
        projectName.text = if (showKannada) project.nameKn else project.name
        locationValue.text = if (showKannada) project.locationKn else project.location
        budgetValue.text = project.budget
        statusValue.text = localizedStatus(project.status)
        descriptionValue.text = if (showKannada) project.descriptionKn else project.description
        completionValue.text = project.expectedCompletionDate
        progressBar.progress = project.progressPercentage
        progressValue.text = getString(R.string.progress_format, project.progressPercentage)
    }

    private fun submitFeedback() {
        val rating = binding.ratingBar.rating.toInt()
        val issue = binding.issueInput.text?.toString().orEmpty()
        if (rating == 0 && issue.isBlank()) {
            Snackbar.make(binding.root, R.string.feedback_required, Snackbar.LENGTH_SHORT).show()
            return
        }
        viewModel.submitFeedback(rating, issue, capturedImagePath)
    }

    private fun localizedStatus(status: String): String {
        return getString(if (status == "Completed") R.string.status_completed else R.string.status_ongoing)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_PROJECT_ID = "project_id"

        fun newInstance(projectId: Int): ProjectDetailFragment =
            ProjectDetailFragment().apply {
                arguments = Bundle().apply { putInt(ARG_PROJECT_ID, projectId) }
            }
    }
}
