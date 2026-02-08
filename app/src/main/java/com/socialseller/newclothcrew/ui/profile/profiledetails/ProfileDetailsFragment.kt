package com.socialseller.newclothcrew.ui.profile.profiledetails

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.AuthViewModel
import com.socialseller.newclothcrew.data.viewmodel.ProfileViewModel
import com.socialseller.newclothcrew.databinding.FragmentProfileDetailsBinding
import com.socialseller.newclothcrew.utility.PreferenceManager
import com.socialseller.newclothcrew.utility.ProgressDialog
import com.socialseller.newclothcrew.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import kotlin.getValue

@AndroidEntryPoint
class ProfileDetailsFragment : Fragment() {

    @Inject
    lateinit var pref: PreferenceManager

    private var _binding : FragmentProfileDetailsBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by viewModels()
    private val viewModel: ProfileViewModel by viewModels()
    private lateinit var progressDialog: ProgressDialog
    var imageId = 0
    var isEdit = false


    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                binding.profileImage.setImageURI(it)
                val file = uriToFile(requireContext(), it) // 👈 convert uri to File
                file?.let { f -> authViewModel.uploadImage(f) }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentProfileDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (pref.isPremiumMember) binding.premiumLayout.visibility = View.VISIBLE

        binding.fullNameEditText.setText(pref.userName ?: "")
        binding.mobileNumberEditText.setText(pref.getPhone() ?: "")
        Glide.with(requireContext()).load(pref.profileUrl).placeholder(R.drawable.dummy_image).error(R.drawable.dummy_image).into(binding.profileImage)

        progressDialog = ProgressDialog(requireContext())
        imageId = pref.avatarId

        binding.editTextView.setOnClickListener {
            // 👉 switch to "edit mode"
            binding.editTextView.visibility = View.GONE
            binding.cancelTextView.visibility = View.VISIBLE
            binding.fullNameEditText.isEnabled = true
//            binding.mobileNumberEditText.isEnabled = true
            binding.saveButton.visibility = View.VISIBLE
            isEdit = true
        }

        binding.cancelTextView.setOnClickListener {
            // 👉 switch back to "view mode"
            binding.cancelTextView.visibility = View.GONE
            binding.editTextView.visibility = View.VISIBLE
            binding.fullNameEditText.isEnabled = false
            binding.mobileNumberEditText.isEnabled = false
            binding.saveButton.visibility = View.GONE
        }

        binding.saveButton.setOnClickListener {
            val name  = binding.fullNameEditText.text.toString().trim()
            val phone = binding.mobileNumberEditText.text.toString().trim()


            if (name.isBlank() || phone.isBlank()) {
                showWarningToast("Please fill all fields")
                return@setOnClickListener
            }

            viewModel.updateProfile(pref.userId,imageId,name,phone)

        }

        binding.backImageButton.setOnClickListener { findNavController().navigateUp() }

        binding.editIcon.setOnClickListener {
            if (!isEdit){
                showFancyToast("Please click on edit")
                return@setOnClickListener
            }
            // Create a chooser that filters to only image and PDF
            val mimeTypes = arrayOf("image/*")

            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*" // needed to use multiple MIME types
                putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
            }

            // Use the Activity Result launcher
            pickImageLauncher.launch("image/*")
        }
        observeUploadResult()
        observerProfileUpdate()
    }

    private fun observerProfileUpdate() {
        viewModel.updateProfileResult.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    // show progress
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()
                    ToastUtil.showFancyToast(requireContext(), resource.data.message)
                    binding.cancelTextView.visibility = View.GONE
                    binding.editTextView.visibility = View.VISIBLE
                    binding.fullNameEditText.isEnabled = false
                    binding.mobileNumberEditText.isEnabled = false
                    binding.saveButton.visibility = View.GONE
                }

                is Resource.Error -> {
                    progressDialog.dismiss()
                    ToastUtil.showWarningToast(requireContext(), resource.message)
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
                    pref.profileUrl = uploadedUrl
                    pref.avatarId = result.data.firstOrNull()?.id ?: 0
                    pref.userName = binding.fullNameEditText.text.toString().trim()
                    imageId = result.data.firstOrNull()?.id ?: 0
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

    private fun showFancyToast(text: String) {
        val inflater = LayoutInflater.from(requireContext())
        val layout = inflater.inflate(R.layout.toast_success, null)

        val messageText = layout.findViewById<TextView>(R.id.message)
        messageText.text = text

        Toast(requireContext()).apply {
            duration = Toast.LENGTH_SHORT
            view = layout
            show()
        }
    }

    private fun showWarningToast(text: String) {
        val layout = layoutInflater.inflate(R.layout.toast_warning, null)
        layout.findViewById<TextView>(R.id.message).text = text

        Toast(requireContext()).apply {
            duration = Toast.LENGTH_SHORT
            view = layout
            show()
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


    override fun onDestroyView() {
        super.onDestroyView()
        _binding= null
    }
}