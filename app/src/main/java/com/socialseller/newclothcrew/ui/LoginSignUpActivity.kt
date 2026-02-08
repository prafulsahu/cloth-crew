package com.socialseller.newclothcrew.ui

import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.socialseller.newclothcrew.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginSignUpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login_sign_up)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val statusBarColor = ContextCompat.getColor(this, R.color.maroon)

        if (Build.VERSION.SDK_INT >= 35) {
            // Modern approach — draw system bar background
            WindowCompat.setDecorFitsSystemWindows(window, false)
            window.setBackgroundDrawableResource(R.color.maroon)

            // Apply background to status bar area
            window.insetsController?.let { controller ->
                controller.hide(WindowInsetsCompat.Type.statusBars())
                controller.show(WindowInsetsCompat.Type.statusBars())
            }
        } else {
            // Legacy for older Android
            window.statusBarColor = statusBarColor
        }



    }
}