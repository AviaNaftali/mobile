package com.example.mobileproject.features.myPlaces

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobileproject.R
import com.example.mobileproject.databinding.FragmentMyPlacesBinding

class MyPlacesFragment : Fragment() {

    private var _binding: FragmentMyPlacesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MyPlacesViewModel by viewModels()
    private lateinit var adapter: MyPlacesAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyPlacesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = MyPlacesAdapter(
            emptyList(),
            onEditClick = { place ->
                val bundle = Bundle().apply {
                    putString("placeId", place.id)
                }
                findNavController().navigate(R.id.action_myPlacesFragment_to_editPostFragment, bundle)
            },
            onDeleteClick = { place ->
                viewModel.deletePlace(place.id) { success ->
                    if (success) {
                        Toast.makeText(context, "Place deleted successfully", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Failed to delete place", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )

        binding.myPlacesRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.myPlacesRecyclerView.adapter = adapter

        viewModel.myPlaces.observe(viewLifecycleOwner) { places ->
            adapter.updatePlaces(places)
        }

        viewModel.fetchMyPlaces()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
