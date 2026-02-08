package com.socialseller.newclothcrew.ui.otpverify

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.AuthViewModel
import com.socialseller.newclothcrew.databinding.FragmentOTPVerifyBinding
import com.socialseller.newclothcrew.ui.HomeActivity
import com.socialseller.newclothcrew.utility.PreferenceManager
import com.socialseller.newclothcrew.utility.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.random.Random

@AndroidEntryPoint
class OTPVerifyFragment : Fragment() {

    private var _binding: FragmentOTPVerifyBinding? = null
    private val binding get() = _binding!!

    private lateinit var progressDialog: ProgressDialog

    @Inject lateinit var preferenceManager: PreferenceManager

    // Inject AuthViewModel
    private val authViewModel: AuthViewModel by viewModels()

    private var countDownTimer: CountDownTimer? = null
    private val otpTimeout: Long = 60000 // 1 minute in ms

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentOTPVerifyBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        preferenceManager = PreferenceManager(requireContext())


        findNavController().addOnDestinationChangedListener { _, destination, _ ->
            val destName = try {
                resources.getResourceEntryName(destination.id)
            } catch (e: Exception) {
                destination.id.toString()
            }
            Log.d("NavDebug", "Now at: $destName")
        }

        progressDialog = ProgressDialog(requireContext())

        val mobileNumber = arguments?.let {
            OTPVerifyFragmentArgs.fromBundle(it).mobileNumber
        }
        val maskedMobileNumber = "+91-XXX-XXX-" +mobileNumber?.takeLast(4)
        binding.textViewMaskMobile.text = "6 digit OTP sent to $maskedMobileNumber"

        binding.verifyOtpButton.setOnClickListener {
            val otp = getEnteredOtp()
            if (otp.length == 6) {
                authViewModel.verifyOtp(mobileNumber!!, otp)
            }
        }
        binding.backButton.setOnClickListener {      findNavController().popBackStack(R.id.logInFragment, false) }

        binding.textResendOtp.setOnClickListener {
            if (binding.textResendOtp.isEnabled) {
                // Call your resendOtp API here
                Toast.makeText(requireContext(), "Resending OTP...", Toast.LENGTH_SHORT).show()
                startOtpTimer() // restart timer after resend
            }
        }

        setupOtpInputs()

        observeViewModel()

        startOtpTimer()

        observeAboutMe()


    }

    private fun observeAboutMe() {
        authViewModel.profileMeResponse.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    Toast.makeText(requireContext(), "About me "+resource.message, Toast.LENGTH_SHORT).show()
                    Log.d("ObserveAbout me", "observeAboutMe: ${resource.message}")
                }
                Resource.Loading -> {
                    progressDialog.show()
                }
                is Resource.Success -> {
                    progressDialog.dismiss()

                    if (resource.data.data.name.equals("Guest", ignoreCase = true)){
                        findNavController().navigate(R.id.action_OTPVerifyFragment_to_completeProfileFragment)
                    }else{
                        preferenceManager.gstNumber = resource.data.data.gst_Number
                        preferenceManager.isPremiumMember = resource.data.data.isPremium
                        startActivity(Intent(requireContext(), HomeActivity::class.java))
                        requireActivity().finish()
                    }

                }
            }

        }
    }

    private fun startOtpTimer() {
        binding.textResendOtp.isEnabled = false
        binding.textResendOtp.setTextColor(requireContext().getColor(R.color.blue)) // during countdown


        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(otpTimeout, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                binding.textResendOtp.text = " Resend OTP in $seconds s"
            }

            override fun onFinish() {
                binding.textResendOtp.text = "Resend OTP"
                binding.textResendOtp.isEnabled = true
                binding.textResendOtp.setTextColor(requireContext().getColor(R.color.maroon)) // after finished
            }
        }.start()
    }

    private fun observeViewModel() {
        authViewModel.verifyOtpResult.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    Toast.makeText(requireContext(), "Verify otp "+resource.message, Toast.LENGTH_SHORT).show()
                    Log.d("OTPVerifyFragment", "observeViewModel: ${resource.message}")
                    binding.verifyOtpButton.isEnabled = true
                    // Handle error
                }
                Resource.Loading -> {
                    progressDialog.show()
                    binding.verifyOtpButton.isEnabled = false
//                    Toast.makeText(requireContext(), "Loading...", Toast.LENGTH_SHORT).show()
                }
                is Resource.Success<*> -> {
                    progressDialog.dismiss()
//                    findNavController().navigate(R.id.action_OTPVerifyFragment_to_completeProfileFragment)
                    authViewModel.getProfile()
                }
            }
        }
    }

    private fun getEnteredOtp():String {
        return binding.otp1.text.toString() +
                binding.otp2.text.toString() +
                binding.otp3.text.toString() +
                binding.otp4.text.toString() +
                binding.otp5.text.toString() +
                binding.otp6.text.toString()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        countDownTimer?.cancel()
        _binding = null
    }

    // TO setup OTP fields as auto focus when user enters the OTP
    private fun setupOtpInputs() {
        val editTexts = listOf(
            binding.otp1,
            binding.otp2,
            binding.otp3,
            binding.otp4,
            binding.otp5,
            binding.otp6
        )

        for (i in editTexts.indices) {
            editTexts[i].addTextChangedListener(object : TextWatcher {

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    if (s?.length == 1 && i < editTexts.size - 1) {
                        editTexts[i + 1].requestFocus()
                    } else if (s?.isEmpty() == true && i > 0) {
                        editTexts[i - 1].requestFocus()
                    }
                    binding.verifyOtpButton.isEnabled = editTexts.all { it.text.isNotEmpty() }
                }
            })
        }
    }

}