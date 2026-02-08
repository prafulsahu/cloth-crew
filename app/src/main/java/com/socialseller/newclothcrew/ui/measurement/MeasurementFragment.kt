package com.socialseller.newclothcrew.ui.measurement

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.AuthViewModel
import com.socialseller.newclothcrew.databinding.FragmentMeasurementBinding
import com.socialseller.newclothcrew.model.measurement.MeasurementRequest
import com.socialseller.newclothcrew.ui.HomeActivity
import com.socialseller.newclothcrew.utility.PreferenceManager
import com.socialseller.newclothcrew.utility.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.getValue

@AndroidEntryPoint
class MeasurementFragment : Fragment() {
    private var _binding: FragmentMeasurementBinding? = null

    private val authViewModel: AuthViewModel by viewModels()
    private val binding get() = _binding!!

    private var gender: String = "Male"

    @Inject
    lateinit var preferenceManager: PreferenceManager

    private val progressDialog: ProgressDialog by lazy {
        ProgressDialog(requireContext())
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentMeasurementBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.genderImageView.setImageResource(R.drawable.male_measurement)
        // Default selection - Male
        setSpinnerData(isMale = true)
        preferenceManager = PreferenceManager(requireContext())



        binding.finishButton.setOnClickListener {
            authViewModel.addMeasurement(
                MeasurementRequest(
                    userId = preferenceManager.userId,
                    gender = gender,
                    armpit = binding.spinnerArmhole.selectedItem.toString().toDouble(),
                    chest = binding.spinnerChest.selectedItem.toString().toDouble(),
                    sleeveLength = binding.spinnerSleeves.selectedItem.toString().toDouble(),
                    hips = binding.spinnerHips.selectedItem.toString().toDouble(),
                    thigh = binding.spinnerThigh.selectedItem.toString().toDouble(),
                    ankle = binding.spinnerAnkle.selectedItem.toString().toDouble(),
                    shoulder = binding.spinnerShoulder.selectedItem.toString().toDouble(),
                    biceps = binding.spinnerBiceps.selectedItem.toString().toDouble(),
                    waist = binding.spinnerWaist.selectedItem.toString().toDouble(),
                    outsideLeg = binding.spinnerOutsideLeg.selectedItem.toString().toDouble(),
                )
            )
        }

        observerMeasurement()



        binding.genderRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.maleRadioButton -> {
                    binding.genderImageView.setImageResource(R.drawable.male_measurement)
                    setSpinnerData(isMale = true)
                }

                R.id.femaleRadioButton -> {
                    binding.genderImageView.setImageResource(R.drawable.female_measurement)
                    setSpinnerData(isMale = false)
                }
            }
        }

        binding.skipText.setOnClickListener {
            goToHomeActivity()
            requireActivity().finish()
        }

//        binding.finishButton.setOnClickListener {
//            goToHomeActivity()
//            requireActivity().finish()
//        }

    }

    private fun observerMeasurement() {
        authViewModel.measurementRequest.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    Toast.makeText(
                        requireContext(),
                        "About me " + resource.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }

                Resource.Loading -> {
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()
                    if (resource.data.success) {

                        Toast.makeText(
                            requireContext(),
                            "Submitted successfully done!!",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Something went wrong!! You can update it from your profile!!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    goToHomeActivity()

                }
            }

        }
    }

    private fun goToHomeActivity() {
        val intent = Intent(requireContext(), HomeActivity::class.java)
        startActivity(intent)
        requireActivity().finish() // optional, closes current activity hosting the fragment
    }

    private fun setSpinnerData(isMale: Boolean) {
        if (isMale) {
            setAdapter(binding.spinnerArmhole, R.array.male_armhole)
            setAdapter(binding.spinnerShoulder, R.array.male_shoulder)
            setAdapter(binding.spinnerBiceps, R.array.male_biceps)
            setAdapter(binding.spinnerChest, R.array.male_chest)
            setAdapter(binding.spinnerWaist, R.array.male_waist)
            setAdapter(binding.spinnerHips, R.array.male_hips)
            setAdapter(binding.spinnerSleeves, R.array.male_sleeves_length)
            setAdapter(binding.spinnerOutsideLeg, R.array.male_outside_leg)
            setAdapter(binding.spinnerThigh, R.array.male_thigh)
            setAdapter(binding.spinnerAnkle, R.array.male_ankle)
            gender = "Male"
        } else {
            setAdapter(binding.spinnerArmhole, R.array.female_armhole)
            setAdapter(binding.spinnerShoulder, R.array.female_shoulder)
            setAdapter(binding.spinnerBiceps, R.array.female_biceps)
            setAdapter(binding.spinnerChest, R.array.female_chest)
            setAdapter(binding.spinnerWaist, R.array.female_waist)
            setAdapter(binding.spinnerHips, R.array.female_hips)
            setAdapter(binding.spinnerSleeves, R.array.female_sleeves_length)
            setAdapter(binding.spinnerOutsideLeg, R.array.female_outside_leg)
            setAdapter(binding.spinnerThigh, R.array.female_thigh)
            setAdapter(binding.spinnerAnkle, R.array.female_ankle)
            gender = "Female"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setAdapter(spinner: Spinner, arrayResId: Int) {
        ArrayAdapter.createFromResource(
            requireContext(),
            arrayResId,
            android.R.layout.simple_spinner_dropdown_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinner.adapter = adapter
        }
    }
}