package com.socialseller.newclothcrew.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class ScanOverlayView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private val cornerSize = 80f
    private val strokeWidth = 12f

    private val paintRed = Paint().apply {
        color = Color.parseColor("#FF4A4A")
        strokeWidth = this@ScanOverlayView.strokeWidth
        style = Paint.Style.STROKE
    }

    private val paintOrange = Paint().apply {
        color = Color.parseColor("#FF9800")
        strokeWidth = this@ScanOverlayView.strokeWidth
        style = Paint.Style.STROKE
    }

    private val paintBlue = Paint().apply {
        color = Color.parseColor("#4285F4")
        strokeWidth = this@ScanOverlayView.strokeWidth
        style = Paint.Style.STROKE
    }

    private val paintGreen = Paint().apply {
        color = Color.parseColor("#4CAF50")
        strokeWidth = this@ScanOverlayView.strokeWidth
        style = Paint.Style.STROKE
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // scanning area frame
        val left = width * 0.1f
        val top = height * 0.25f
        val right = width * 0.9f
        val bottom = height * 0.65f

        // Top-left corner (Red)
        canvas.drawLine(left, top, left + cornerSize, top, paintRed)
        canvas.drawLine(left, top, left, top + cornerSize, paintRed)

        // Top-right (Orange)
        canvas.drawLine(right, top, right - cornerSize, top, paintOrange)
        canvas.drawLine(right, top, right, top + cornerSize, paintOrange)

        // Bottom-left (Blue)
        canvas.drawLine(left, bottom, left + cornerSize, bottom, paintBlue)
        canvas.drawLine(left, bottom, left, bottom - cornerSize, paintBlue)

        // Bottom-right (Green)
        canvas.drawLine(right, bottom, right - cornerSize, bottom, paintGreen)
        canvas.drawLine(right, bottom, right, bottom - cornerSize, paintGreen)
    }
}