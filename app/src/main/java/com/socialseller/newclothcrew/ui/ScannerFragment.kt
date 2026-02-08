package com.socialseller.newclothcrew.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.view.marginEnd
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.adapter.productdetails.SizesAdapter
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.cart.AddToCartViewModel
import com.socialseller.newclothcrew.databinding.FragmentScannerBinding
import com.socialseller.newclothcrew.databinding.ToastWarningBinding
import com.socialseller.newclothcrew.model.cart.AddToCartRequest
import com.socialseller.newclothcrew.utility.ProgressDialog
import com.socialseller.newclothcrew.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ScannerFragment : Fragment() {

    private var _binding: FragmentScannerBinding? = null
    private val binding get() = _binding!!
    private var processing = false
    private var isScanned = false
    private val CAMERA_PERMISSION = Manifest.permission.CAMERA
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<LinearLayout>
    var variantId: Int? = null
    private lateinit var dialog: ProgressDialog
    var selectedSize: String? = null

    private val viewmodel: AddToCartViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentScannerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialog = ProgressDialog(requireContext())

        if (ContextCompat.checkSelfPermission(
                requireContext(),
                CAMERA_PERMISSION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            requestPermissions(arrayOf(CAMERA_PERMISSION), 101)
        }

        observeGetVariant()
        observeAddToCart()

        bottomSheetBehavior = BottomSheetBehavior.from(binding.bottomSheet)

        bottomSheetBehavior.peekHeight = 140
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED

        binding.addToCartButton.setOnClickListener {
            if (selectedSize == null) {
                Toast.makeText(requireContext(), "Please select a size", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            binding.addToCartButton.visibility = View.GONE
            binding.addedToCartButton.visibility = View.VISIBLE

            viewmodel.addToCart(
                AddToCartRequest(
                    VariantId = variantId ?: 0,
                    quantity = 1,
                    selectedSize = selectedSize ?: "Free"
                )
            )
        }

        binding.addedToCartButton.setOnClickListener {
            findNavController().navigate(
                R.id.myCartFragment,
                null,
                NavOptions.Builder().setPopUpTo(R.id.scannerFragment, true).build()
            )
        }

//        var isFlashOn = false
//        val camera =
//
//        binding.btnFlash.setOnClickListener {
//            isFlashOn = !isFlashOn
//            camera.enableTorch(isFlashOn)
//        }

        binding.btnClose.setOnClickListener {
            findNavController().navigateUp()
        }

    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.previewView.surfaceProvider)
            }

            val analyzer = ImageAnalysis.Builder().build().also {
                it.setAnalyzer(ContextCompat.getMainExecutor(requireContext()), QrAnalyzer())
            }

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            cameraProvider.bindToLifecycle(this, cameraSelector, preview, analyzer)
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    inner class QrAnalyzer : ImageAnalysis.Analyzer {

        private val scanner = BarcodeScanning.getClient()

        @ExperimentalGetImage
        override fun analyze(imageProxy: ImageProxy) {
            if (processing) {
                imageProxy.close()
                return
            }

            val mediaImage = imageProxy.image ?: return
            val inputImage =
                InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

            processing = true
            scanner.process(inputImage).addOnSuccessListener { barcodes ->
                for (barcode in barcodes) {
                    barcode.rawValue?.let { qrValue ->
                        onQrDetected(qrValue)
                    }
                }
            }.addOnCompleteListener {
                processing = false
                imageProxy.close()
            }
        }
    }

    private fun onQrDetected(qrText: String) {

        if (isScanned) return
        isScanned = true
        val parts = qrText.split("/")
        variantId = parts.last().toInt()

//        Toast.makeText(requireContext(), "Product ID: $variantId", Toast.LENGTH_SHORT).show()
        val action =
            ScannerFragmentDirections.actionScannerFragmentToProductDetailsFragment(variantId!!)
        findNavController().navigate(
            action,
            NavOptions.Builder().setPopUpTo(R.id.scannerFragment, true).build()
        )

//        viewmodel.getVariant(variantId!!)

//        getVariantDetails(variantId)
    }


    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 101 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            Toast.makeText(requireContext(), "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeGetVariant() {
        viewmodel.getVariant.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    dialog.dismiss()
                    Log.d("observeGetVariant Error", "observeGetVariant: ${resource.message}")
                }

                Resource.Loading -> {
                    dialog.show()
                }

                is Resource.Success -> {
                    dialog.dismiss()

                    bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
                    bottomSheetBehavior.skipCollapsed = false
                    bottomSheetBehavior.isFitToContents = true
//                    val sizes = resource.data.secondary_attribute?.value  // ["L","XXL","XXXL"]

                    val sizes =
                        resource.data.secondary_attribute?.value
                            ?: emptyList() // depends on your API model
                    val sizesAdapter = SizesAdapter(sizes) { selectedSize ->

                        this.selectedSize = selectedSize

                    }

                    binding.rvSizes.layoutManager =
                        LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
                    binding.rvSizes.adapter = sizesAdapter
                }
            }
        }
    }

    private fun observeAddToCart() {
        viewmodel.addToCart.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Error -> {
                    dialog.dismiss()
                    ToastUtil.showWarningToast(requireContext(), resource.message)
                }

                Resource.Loading -> {
                    dialog.show()
                }

                is Resource.Success -> {
                    dialog.dismiss()
                    ToastUtil.showFancyToast(requireContext(), resource.data.message!!)
                    viewmodel.getMyCart()
                }
            }
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}