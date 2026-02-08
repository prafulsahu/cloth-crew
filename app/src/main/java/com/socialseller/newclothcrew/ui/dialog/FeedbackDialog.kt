package com.socialseller.newclothcrew.ui.dialog

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.socialseller.newclothcrew.R
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.viewmodel.storedata.StoreDataViewModel
import com.socialseller.newclothcrew.model.review.CreateReviewRequest
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FeedbackDialog : DialogFragment() {

    private var selectedRating = -1
    private val viewModel: StoreDataViewModel by viewModels()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_feedback, null)

        val stepRating = view.findViewById<LinearLayout>(R.id.stepRating)
        val stepFeedback = view.findViewById<LinearLayout>(R.id.stepFeedbackText)
        val stepFeedbackTextButton = view.findViewById<LinearLayout>(R.id.stepFeedbackTextButton)
        val stepThankYou = view.findViewById<LinearLayout>(R.id.stepThankYou)
        val ratingContainer = view.findViewById<LinearLayout>(R.id.ratingContainer)
        val editFeedback = view.findViewById<EditText>(R.id.editFeedback)
        val progressSubmit = view.findViewById<ProgressBar>(R.id.progressSubmit)

        val btnNextRating = view.findViewById<Button>(R.id.btnNextFromRating)
        val btnBackFeedback = view.findViewById<Button>(R.id.btnBackFromFeedback)
        val btnSubmitFeedback = view.findViewById<Button>(R.id.btnSubmitFeedback)
        val btnCloseThankYou = view.findViewById<Button>(R.id.btnCloseThankYou)

        setupRatingBoxes(ratingContainer)

        btnNextRating.setOnClickListener {
            if (selectedRating == -1) {
                Toast.makeText(requireContext(), "Please select a rating", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            stepRating.visibility = View.GONE
            stepFeedback.visibility = View.VISIBLE
        }

        btnBackFeedback.setOnClickListener {
            stepFeedback.visibility = View.GONE
            stepRating.visibility = View.VISIBLE
        }

        btnSubmitFeedback.setOnClickListener {
            val feedbackText = editFeedback.text.toString().trim()
            if (feedbackText.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter feedback", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = CreateReviewRequest(
                rating = selectedRating.toString(),
                review = feedbackText
            )
            // Show loader
            progressSubmit.visibility = View.VISIBLE
            stepFeedbackTextButton.visibility = View.GONE
//            stepThankYou.visibility = View.VISIBLE

            viewModel.createReview(request)
        }

        // ✅ Observe result
        viewModel.createReview.observe(this) { event ->
            val result = event.getContentIfNotHandled() ?: return@observe

            when (result) {
                is Resource.Loading -> {
                    progressSubmit.visibility = View.VISIBLE
                    stepFeedbackTextButton.visibility = View.GONE
                }

                is Resource.Success -> {
                    progressSubmit.visibility = View.GONE
                    stepFeedbackTextButton.visibility = View.VISIBLE
                    stepFeedback.visibility = View.GONE
                    stepThankYou.visibility = View.VISIBLE
                }

                is Resource.Error -> {
                    progressSubmit.visibility = View.GONE
                    stepFeedbackTextButton.visibility = View.VISIBLE
                    Toast.makeText(requireContext(), result.message, Toast.LENGTH_SHORT).show()
                }

            }
        }

        btnCloseThankYou.setOnClickListener {
            dismiss()
        }

        return MaterialAlertDialogBuilder(requireContext())
            .setView(view)
            .create()
    }

    private fun setupRatingBoxes(container: LinearLayout) {
        val gradientColors = listOf(
            "#FF0000", "#FF3300", "#FF6600", "#FF9900", "#FFCC00",
            "#FFFF00", "#CCFF00", "#99FF00", "#66FF00", "#33FF00", "#00CC00"
        )

        for (i in 0..10) {
            val tv = TextView(requireContext()).apply {
                text = i.toString()
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                textSize = 14f
                setPadding(8, 16, 8, 16)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(4, 0, 4, 0)
                }

                background = GradientDrawable().apply {
                    cornerRadius = 6f
                    setColor(Color.parseColor(gradientColors[i]))
                    setStroke(1, Color.WHITE)
                }

                setOnClickListener {
                    selectedRating = i
                    highlightSelected(container, this)
                }
            }
            container.addView(tv)
        }
    }

    private fun highlightSelected(container: LinearLayout, selectedView: TextView) {
        for (i in 0 until container.childCount) {
            val child = container.getChildAt(i) as TextView
            child.alpha = if (child == selectedView) 1f else 0.5f
        }
    }
}