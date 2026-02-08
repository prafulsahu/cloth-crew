package com.socialseller.newclothcrew.utility

import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import com.socialseller.newclothcrew.R

class ProgressDialog(context: Context) {
    private val dialog: Dialog = Dialog(context).apply {
        setContentView(LayoutInflater.from(context).inflate(R.layout.item_dialog_progress, null))
        setCancelable(false) // prevent dismiss on back press or outside touch
        window?.setBackgroundDrawableResource(android.R.color.transparent)
    }

    fun show() {
        if (!dialog.isShowing) dialog.show()
    }

    fun dismiss() {
        if (dialog.isShowing) dialog.dismiss()
    }
}
