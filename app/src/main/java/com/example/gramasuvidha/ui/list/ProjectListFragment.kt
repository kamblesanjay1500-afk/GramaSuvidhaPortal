package com.example.gramasuvidha.ui.list

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gramasuvidha.GramaSuvidhaApplication
import com.example.gramasuvidha.MainActivity
import com.example.gramasuvidha.R
import com.example.gramasuvidha.databinding.FragmentProjectListBinding
import com.example.gramasuvidha.ui.ViewModelFactory
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class ProjectListFragment : Fragment() {
    interface ProjectSelectionListener {
        fun onProjectSelected(projectId: Int)
        fun onShowMap()
        fun onShowDashboard()
    }

    private var _binding: FragmentProjectListBinding? = null
    private val binding get() = requireNotNull(_binding)
    private var listener: ProjectSelectionListener? = null

    private val viewModel: ProjectListViewModel by viewModels {
        ViewModelFactory((requireActivity().application as GramaSuvidhaApplication).repository)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        listener = context as? ProjectSelectionListener
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProjectListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = ProjectAdapter { listener?.onProjectSelected(it.id) }
        binding.projectRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.projectRecyclerView.adapter = adapter
        binding.languageButton.setOnClickListener { (requireActivity() as MainActivity).toggleLanguage() }
        binding.mapFab.setOnClickListener { listener?.onShowMap() }
        binding.dashboardButton.setOnClickListener { listener?.onShowDashboard() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.projects.collect { projects ->
                    adapter.submitList(projects)
                    binding.emptyText.visibility = if (projects.isEmpty()) View.VISIBLE else View.GONE
                    if (projects.isNotEmpty()) {
                        Snackbar.make(binding.root, R.string.offline_ready, Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
