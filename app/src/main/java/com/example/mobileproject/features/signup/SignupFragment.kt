package com.example.mobileproject.features.signup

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
import com.example.mobileproject.databinding.FragmentSignupBinding
import com.example.mobileproject.model.User

class SignupFragment : Fragment() {

    private var _binding: FragmentSignupBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SignupViewModel by viewModels()
    private var imageUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            imageUri = uri
            binding.profileImageView.setImageURI(uri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.addPhotoButton.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.signupButton.setOnClickListener {
            val name = binding.nameEditText.text.toString()
            val email = binding.emailEditText.text.toString()
            val password = binding.passwordEditText.text.toString()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.signupButton.isEnabled = false

            viewModel.signup(email, password) { uid, error ->
                if (uid != null) {
                    uploadImageAndSaveUser(uid, name)
                } else {
                    binding.signupButton.isEnabled = true
                    Toast.makeText(requireContext(), "Signup failed: $error", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.loginRedirectText.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun uploadImageAndSaveUser(uid: String, name: String) {
        val bitmap = (binding.profileImageView.drawable as? BitmapDrawable)?.bitmap
        if (bitmap != null && imageUri != null) {
            viewModel.uploadUserImage(bitmap, uid) { url ->
                saveUserToFirestore(uid, name, url ?: "")
            }
        } else {
            saveUserToFirestore(uid, name, "")
        }
    }

    private fun saveUserToFirestore(uid: String, name: String, imageUrl: String) {
        val user = User(id = uid, name = name, profileImageUrl = imageUrl)
        viewModel.addUser(user) { success ->
            if (success) {
                findNavController().navigate(R.id.action_signupFragment_to_feedFragment)
            } else {
                binding.signupButton.isEnabled = true
                Toast.makeText(requireContext(), "Failed to save user data", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
