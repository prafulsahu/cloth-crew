package com.socialseller.newclothcrew.utility

import android.content.Context
import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Toast
import com.socialseller.newclothcrew.R

object ToastUtil {
    fun showFancyToast(context: Context, text: String) {
        val inflater = LayoutInflater.from(context)
        val layout = inflater.inflate(R.layout.toast_success, null)

        val messageText = layout.findViewById<TextView>(R.id.message)
        messageText.text = text

        Toast(context).apply {
            duration = Toast.LENGTH_SHORT
            view = layout
            show()
        }
    }

    fun showWarningToast(context: Context, text: String) {
        val inflater = LayoutInflater.from(context)
        val layout = inflater.inflate(R.layout.toast_warning, null)

        val messageText = layout.findViewById<TextView>(R.id.message)
        messageText.text = text

        Toast(context).apply {
            duration = Toast.LENGTH_SHORT
            view = layout
            show()
        }
    }
}