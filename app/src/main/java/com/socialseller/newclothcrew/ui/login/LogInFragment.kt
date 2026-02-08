package com.socialseller.newclothcrew.ui.login

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.TextWatcher
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.AuthViewModel
import com.socialseller.newclothcrew.databinding.FragmentLogInBinding
import com.socialseller.newclothcrew.utility.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LogInFragment : Fragment() {
    private var _binding: FragmentLogInBinding? = null
    private val binding get() = _binding!!

    // get ViewModel (Hilt will provide it)
    private val authViewModel: AuthViewModel by viewModels()

    private lateinit var progressDialog: ProgressDialog

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentLogInBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressDialog = ProgressDialog(requireContext())

        binding.edtMobileNumber.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {}

            override fun beforeTextChanged(
                p0: CharSequence?,
                p1: Int,
                p2: Int,
                p3: Int
            ) {

            }

            override fun onTextChanged(
                p0: CharSequence?,
                p1: Int,
                p2: Int,
                p3: Int
            ) {
                val mobileNumber = p0.toString()
                binding.buttonRequestOTP.isEnabled = mobileNumber.length == 10
            }
        })

        binding.buttonRequestOTP.setOnClickListener {
            val mobileNumber = binding.edtMobileNumber.text.toString()
            authViewModel.sendOtp(mobileNumber)
        }

        observeSendOtpResult() // observe the result when sendOtp() is called from authViewModel. See line number - 63

        linkCall()
    }

    private fun observeSendOtpResult() {
        // Observe LiveData
        authViewModel.sendOtpResult.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        // show progress bar
                        progressDialog.show()
                        binding.buttonRequestOTP.isEnabled = false
                    }

                    is Resource.Success -> {
                        progressDialog.dismiss()

                        // ✅ Navigate to OTP screen with mobile number
                        val action = LogInFragmentDirections
                            .actionLogInFragmentToOTPVerifyFragment(binding.edtMobileNumber.text.toString())
                        findNavController().navigate(action)

                    }

                    is Resource.Error -> {
                        progressDialog.dismiss()
                        binding.buttonRequestOTP.isEnabled = true
                        // show error message
                        Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            }


        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun linkCall(){
        val textView = binding.textView3
        val text = "By continuing, I agree to Terms of use and Privacy Policy"

        val spannableString = SpannableString(text)

// Define clickable spans
        val termsClick = object : ClickableSpan() {
            override fun onClick(widget: View) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://clothcrew.socialseller.in/terms_and_conditions"))
                startActivity(intent)
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = ContextCompat.getColor(requireContext(), R.color.maroon)
                ds.isUnderlineText = false
            }
        }

        val privacyClick = object : ClickableSpan() {
            override fun onClick(widget: View) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://clothcrew.socialseller.in/privacy_policy"))
                startActivity(intent)
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = ContextCompat.getColor(requireContext(), R.color.maroon)
                ds.isUnderlineText = false
            }
        }

// Apply clickable spans
        spannableString.setSpan(termsClick, text.indexOf("Terms of use"), text.indexOf("Terms of use") + "Terms of use".length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        spannableString.setSpan(privacyClick, text.indexOf("Privacy Policy"), text.indexOf("Privacy Policy") + "Privacy Policy".length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        textView.text = spannableString
        textView.movementMethod = LinkMovementMethod.getInstance()
        textView.highlightColor = Color.TRANSPARENT

    }
}