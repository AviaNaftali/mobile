package com.example.mobileproject.features.editPost

import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.mobileproject.databinding.FragmentEditPostBinding
import com.squareup.picasso.Picasso

class EditPostFragment : Fragment() {

    private var _binding: FragmentEditPostBinding? = null
    private val binding get() = _binding!!
    private val viewModel: EditPostViewModel by viewModels()
    private var imageUri: Uri? = null
    private var placeId: String? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            imageUri = uri
            binding.selectedImage.setImageURI(uri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditPostBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        placeId = arguments?.getString("placeId")
        if (placeId == null) {
            findNavController().popBackStack()
            return
        }

        viewModel.placeData.observe(viewLifecycleOwner) { place ->
            place?.let {
                binding.titleEditText.setText(it.title)
                binding.categoryEditText.setText(it.category)
                binding.descriptionEditText.setText(it.description)
                if (it.imageUrl.isNotEmpty() && imageUri == null) {
                    Picasso.get().load(it.imageUrl).into(binding.selectedImage)
                }
            }
        }

        viewModel.fetchPlaceData(placeId!!)

        binding.imagePickerCard.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.updateButton.setOnClickListener {
            val title = binding.titleEditText.text.toString()
            val description = binding.descriptionEditText.text.toString()
            val category = binding.categoryEditText.text.toString()

            if (title.isEmpty() || description.isEmpty() || category.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.updateButton.isEnabled = false
            val bitmap = if (imageUri != null) (binding.selectedImage.drawable as? BitmapDrawable)?.bitmap else null

            viewModel.updatePlace(placeId!!, title, description, category, bitmap) { success ->
                if (success) {
                    Toast.makeText(requireContext(), "Place updated successfully!", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                } else {
                    binding.updateButton.isEnabled = true
                    Toast.makeText(requireContext(), "Failed to update place", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
