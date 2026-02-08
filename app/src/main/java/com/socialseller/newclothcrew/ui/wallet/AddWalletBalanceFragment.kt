package com.socialseller.newclothcrew.ui.wallet

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.airbnb.lottie.LottieAnimationView
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.AuthViewModel
import com.socialseller.newclothcrew.data.viewmodel.globalstore.BankDetails
import com.socialseller.newclothcrew.data.viewmodel.globalstore.GlobalOrStoreViewModel
import com.socialseller.newclothcrew.databinding.BottomSheetPaymentBinding
import com.socialseller.newclothcrew.databinding.FragmentAddWalletBalanceBinding
import com.socialseller.newclothcrew.model.addmoney.AddMoneyRequest
import com.socialseller.newclothcrew.utility.CurrencyUtils.toRupee
import com.socialseller.newclothcrew.utility.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.io.FileOutputStream
import kotlin.getValue
import kotlin.toString

@AndroidEntryPoint
class AddWalletBalanceFragment : Fragment() {

    private var _binding: FragmentAddWalletBalanceBinding? = null
    private val binding get() = _binding!!

    lateinit var progressDialog: ProgressDialog
    lateinit var bottomSheetDialog: BottomSheetDialog
    private var activeBottomSheetBinding: BottomSheetPaymentBinding? = null

    private val authViewModel: AuthViewModel by activityViewModels()
    private val globalViewModel: GlobalOrStoreViewModel by activityViewModels()
    var amountInInt = 0
    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri->
            val name = getFileName(requireContext(), selectedUri)
            activeBottomSheetBinding?.apply {
                tvUpload.text = name
                inputLayout.visibility = View.VISIBLE

                btnUploadFile.setOnClickListener {
//                    etAmount.setText(amountInInt.toString())
                    val amount = etAmount.text.toString()
                    if (amount.isEmpty()) {
                        etAmount.error = "Enter amount"
                        etAmount.requestFocus()
                        return@setOnClickListener
                    }
                    amountInInt = amount.toInt()
                    bottomSheetDialog.dismiss()

                    // ✅ Convert URI to File
                    val file = createFileFromUri(selectedUri)
                    file?.let {
                        authViewModel.uploadImage(file)
                    }
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentAddWalletBalanceBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressDialog= ProgressDialog(requireContext())

        aboutMe()

        binding.backImageButton.setOnClickListener { findNavController().navigateUp() }

        binding.addAmountEditText.addTextChangedListener { text ->
            val input = text.toString().trim()
            binding.btnAddMoney.isEnabled =
                input.isNotEmpty() && input.toIntOrNull() != null && input.toInt() > 999
        }


        binding.btnAddMoney.setOnClickListener {
//            showFancyToast("Money added successfully done!!")
            amountInInt = binding.addAmountEditText.text.toString().trim().toInt()
            globalViewModel.getBankDetails()

        }

        observeGlobalData()

        observeUploadFile()
        observeAddMoney()

    }

    private fun observeGlobalData() {
        globalViewModel.bankDetails.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    Toast.makeText(requireContext(), "Something is wrong!!", Toast.LENGTH_SHORT)
                        .show()
                }

                Resource.Loading -> {
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()
                    val data = resource.data.data.firstOrNull()
                    showPaymentBottomSheet(data!!)
                }
            }
        }
    }
    private fun observeUploadFile() {
        authViewModel.uploadResult.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    Toast.makeText(requireContext(), "Something is wrong!!", Toast.LENGTH_SHORT)
                        .show()
                }

                Resource.Loading -> {
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()
                    val data = resource.data.firstOrNull()?.id ?: 0
                    Log.d("Add wallet", "observeUploadFile: $data")
                   //Add Money
                    globalViewModel.addMoney(
                        AddMoneyRequest(
                            amount = amountInInt,
                            screenshot = data
                        )
                    )
                }
            }
        }
    }
    private fun observeAddMoney() {
        globalViewModel.addMoney.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    progressDialog.dismiss()
                    Toast.makeText(requireContext(), "Something is wrong!!", Toast.LENGTH_SHORT)
                        .show()
                }

                Resource.Loading -> {
                    progressDialog.show()
                }

                is Resource.Success -> {
                    progressDialog.dismiss()
                    val data = resource.data.message
                    binding.addAmountEditText.setText("")
                    showSuccessDialog("Wallet will be updated once payment is verified!!")
                }
            }
        }
    }

    private fun showSuccessDialog(message: String = "Request successfully submitted") {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_success)
        dialog.setCancelable(true)

        // Transparent rounded corners
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        // Access views
        val messageText = dialog.findViewById<TextView>(R.id.message)
        val okButton = dialog.findViewById<Button>(R.id.noDataButton)
        val animationView = dialog.findViewById<LottieAnimationView>(R.id.noInternetAnimation)

        // Set message dynamically
        messageText.text = message

        // Start animation (optional, already autoplay in XML)
        animationView.playAnimation()

        // OK button click
        okButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun getFileName(context: Context, uri: Uri): String {
        var name = "selected_file"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) {
                name = cursor.getString(nameIndex)
            }
        }
        return name
    }

    private fun createFileFromUri(uri: Uri): File? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val file = File(requireContext().cacheDir, getFileName(requireContext(), uri))
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun showPaymentBottomSheet(data: BankDetails) {
        bottomSheetDialog = BottomSheetDialog(requireContext())
        val binding = BottomSheetPaymentBinding.inflate(LayoutInflater.from(requireContext()))
        bottomSheetDialog.setContentView(binding.root)

        // Keep binding reference
        activeBottomSheetBinding = binding

        // Default view
        binding.chipQr.isChecked = true

        Glide.with(requireContext()).load(data.qr).into(binding.imgQr)
        binding.layoutQr.visibility = View.VISIBLE //layoutUpload

        binding.etAccountName.text = "A/C Holder Name : ${data.account_holder_name}"
        binding.etAccountNumber.text = "Account Number : ${data.account_number}"
        binding.etIfsc.text = "IFSC Code : ${data.ifsc_code}"
        binding.layoutBank.visibility = View.GONE

        binding.etAmount.setText(amountInInt.toString())


        binding.chipGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                binding.chipQr.id -> {
                    binding.layoutQr.visibility = View.VISIBLE
                    binding.layoutBank.visibility = View.GONE
                }

                binding.chipBank.id -> {
                    binding.layoutQr.visibility = View.GONE
                    binding.layoutBank.visibility = View.VISIBLE
                }
            }
        }

        // ✅ Choose file click
        binding.btnChooseFile.setOnClickListener {
            // Create a chooser that filters to only image and PDF
            val mimeTypes = arrayOf("image/*", "application/pdf")

            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*" // needed to use multiple MIME types
                putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
            }

            // Use the Activity Result launcher
            filePickerLauncher.launch("*/*")
        }

        bottomSheetDialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null

    }

    private fun aboutMe() {
        authViewModel.getProfile()

        authViewModel.profileMeResponse.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    binding.tvBalanceAmount.text = "Something went wrong"
                    Log.d("ObserveAbout me", "observeAboutMe: ${resource.message}")
                }

                Resource.Loading -> {
                    binding.tvBalanceAmount.text = "Loading..."
                }

                is Resource.Success -> {
                    binding.tvBalanceAmount.text = resource.data.data.wallet_balance.toRupee()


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
}