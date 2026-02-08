package com.socialseller.newclothcrew.ui.completeprofile

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.socialseller.newclothcrew.MainActivity
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.AuthViewModel
import com.socialseller.newclothcrew.data.viewmodel.ProfileViewModel
import com.socialseller.newclothcrew.databinding.FragmentCompleteProfileBinding
import com.socialseller.newclothcrew.ui.HomeActivity
import com.socialseller.newclothcrew.utility.PreferenceManager
import com.socialseller.newclothcrew.utility.ProgressDialog
import com.socialseller.newclothcrew.utility.ToastUtil
import com.socialseller.newclothcrew.utility.ToastUtil.showFancyToast
import com.socialseller.newclothcrew.utility.ToastUtil.showWarningToast
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class CompleteProfileFragment : Fragment() {

    private var _binding: FragmentCompleteProfileBinding? = null
    private val binding get() = _binding!!
    private var cameraImageUri: Uri? = null

    private val authViewModel: AuthViewModel by viewModels()
    private val profileViewModel: ProfileViewModel by viewModels()

    @Inject
    lateinit var prefs: PreferenceManager

    private lateinit var progressDialog: ProgressDialog


    // --- Camera Permission Launcher ---
    private val requestCameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                openCamera()
            } else {
                Toast.makeText(requireContext(), "Camera permission denied", Toast.LENGTH_SHORT)
                    .show()
            }
        }

    // Gallery picker
    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                binding.profileImage.setImageURI(it)
                val file = uriToFile(requireContext(), it) // 👈 convert uri to File
                file?.let { f -> authViewModel.uploadImage(f) }
            }
        }

    fun uriToFile(context: Context, uri: Uri): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val tempFile = File.createTempFile("profile_", ".jpg", context.cacheDir)
            tempFile.outputStream().use { outputStream ->
                inputStream.copyTo(outputStream)
            }
            tempFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Camera capture
    private val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && cameraImageUri != null) {
                binding.profileImage.setImageURI(cameraImageUri)
                val file = uriToFile(requireContext(), cameraImageUri!!)
                file?.let { authViewModel.uploadImage(it) }
            }
        }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentCompleteProfileBinding.inflate(inflater, container, false)
//        if (prefs.userName != null) {
//            startActivity(Intent(requireContext(), HomeActivity::class.java))
//            requireActivity().finish()
//        }
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressDialog = ProgressDialog(requireContext())

        binding.buttonNext.setOnClickListener {
            if (prefs.avatarId > 0) {
                val name = binding.fullNameEditText.text.toString()
                profileViewModel.updateProfile(
                    userId = prefs.userId,
                    avatarId = prefs.avatarId,
                    name = name,
                    phone = prefs.getPhone()!!
                )
            } else {
                ToastUtil.showWarningToast(requireContext(), "Please select profile picture!!")
            }

        }

        binding.editIcon.setOnClickListener {
            showImagePickerDialog()
        }

        binding.skipTextView.setOnClickListener {
            startActivity(Intent(requireContext(), MainActivity::class.java))
            requireActivity().finish()
        }

        setupNameWatcher()

        observeUploadResult()

        observerProfileUpdate()

        getProfile()
    }

    private fun getProfile() {
//        profileViewModel.
    }

    private fun observerProfileUpdate() {
        profileViewModel.updateProfileResult.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    // show progress
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()
                    showFancyToast(requireContext(), resource.data.message)
                    findNavController().navigate(R.id.action_completeProfileFragment_to_measurementFragment)
                }

                is Resource.Error -> {
                    progressDialog.dismiss()
                    showWarningToast(requireContext(), resource.message)
                }
            }
        }

    }

    private fun observeUploadResult() {
        authViewModel.uploadResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    // show loader (progress bar / dialog)
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()
                    ToastUtil.showFancyToast(requireContext(), "Upload Success!")
                    // You can also save URL from response
                    val uploadedUrl = result.data.firstOrNull()?.url
                    prefs.profileUrl = uploadedUrl
                    prefs.avatarId = result.data.firstOrNull()?.id ?: 0
                    Log.d("uploadedUrl", "observeUploadResult: $uploadedUrl")
                    // e.g. prefs.profileUrl = uploadedUrl
                }

                is Resource.Error -> {
                    progressDialog.dismiss()
                    ToastUtil.showWarningToast(requireContext(), "Upload Failed: ${result.message}")
                    Log.d("uploadedUrl", "observeUploadResult: ${result.message}")
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupNameWatcher() {
        binding.buttonNext.isEnabled = false // initially disabled

        binding.fullNameEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                binding.buttonNext.isEnabled = !s.isNullOrBlank()
            }
        })
    }

    private fun showImagePickerDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Select Profile Picture")
            .setItems(arrayOf("Choose from Gallery", "Take Photo")) { _, which ->
                when (which) {
                    0 -> pickImageLauncher.launch("image/*")
                    1 -> checkAndRequestCameraPermission()
                }
            }
            .show()
    }

    private fun openCamera() {
        val imageFile = File.createTempFile(
            "profile_", ".jpg",
            requireContext().cacheDir
        )

        cameraImageUri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            imageFile
        )

        takePictureLauncher.launch(cameraImageUri)
    }


    private fun checkAndRequestCameraPermission() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            openCamera()
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
}