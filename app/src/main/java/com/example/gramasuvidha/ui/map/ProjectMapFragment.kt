package com.example.gramasuvidha.ui.map

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.gramasuvidha.GramaSuvidhaApplication
import com.example.gramasuvidha.MainActivity
import com.example.gramasuvidha.R
import com.example.gramasuvidha.data.repository.ProjectRepository
import com.example.gramasuvidha.databinding.FragmentProjectMapBinding
import com.example.gramasuvidha.ui.ViewModelFactory
import com.example.gramasuvidha.ui.list.ProjectListViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ProjectMapFragment : Fragment(), OnMapReadyCallback {

    private var _binding: FragmentProjectMapBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProjectListViewModel by viewModels {
        ViewModelFactory((requireActivity().application as GramaSuvidhaApplication).repository)
    }
    private var googleMap: GoogleMap? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProjectMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        val mapFragment = childFragmentManager.findFragmentById(R.id.mapContainer) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        observeProjects()
    }

    private fun observeProjects() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.projects.collectLatest { projects ->
                googleMap?.clear()
                if (projects.isNotEmpty()) {
                    projects.forEach { project ->
                        val latLng = LatLng(project.latitude, project.longitude)
                        googleMap?.addMarker(
                            MarkerOptions()
                                .position(latLng)
                                .title(project.name)
                                .snippet(project.location)
                        )?.tag = project.id
                    }

                    // Move camera to first project or a central location
                    val firstProject = projects.first()
                    googleMap?.moveCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(firstProject.latitude, firstProject.longitude),
                            7f
                        )
                    )
                }
            }
        }

        googleMap?.setOnMarkerClickListener { marker ->
            val projectId = marker.tag as? Int
            if (projectId != null) {
                (requireActivity() as? MainActivity)?.onProjectSelected(projectId)
            }
            true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
