package com.example.mobileproject.features.editProfile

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
import com.example.mobileproject.R
import com.example.mobileproject.databinding.FragmentEditProfileBinding
import com.squareup.picasso.Picasso

class EditProfileFragment : Fragment() {

    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: EditProfileViewModel by viewModels()
    private var imageUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            imageUri = uri
            binding.editProfileImage.setImageURI(uri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.userData.observe(viewLifecycleOwner) { user ->
            user?.let {
                binding.editName.setText(it.name)
                if (it.profileImageUrl.isNotEmpty() && imageUri == null) {
                    Picasso.get()
                        .load(it.profileImageUrl)
                        .placeholder(R.drawable.default_user)
                        .into(binding.editProfileImage)
                }
            }
        }

        viewModel.userEmail.observe(viewLifecycleOwner) { email ->
            binding.editProfileEmail.text = email ?: ""
        }

        viewModel.fetchUserData()

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.editProfileImageContainer.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.saveProfileButton.setOnClickListener {
            val newName = binding.editName.text.toString()
            if (newName.isEmpty()) {
                Toast.makeText(requireContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.saveProfileButton.isEnabled = false
            val bitmap = if (imageUri != null) (binding.editProfileImage.drawable as? BitmapDrawable)?.bitmap else null
            
            viewModel.updateProfile(newName, bitmap) { success ->
                if (success) {
                    Toast.makeText(requireContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                } else {
                    binding.saveProfileButton.isEnabled = true
                    Toast.makeText(requireContext(), "Failed to update profile", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
