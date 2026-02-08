package com.socialseller.newclothcrew

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.socialseller.newclothcrew.ui.HomeActivity
import com.socialseller.newclothcrew.ui.LoginSignUpActivity
import com.socialseller.newclothcrew.utility.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var prefs: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        // Decide navigation
        if (prefs.isLoggedIn) {
            // ✅ User logged in → Go to Home
            startActivity(Intent(this, HomeActivity::class.java))
        } else {
            // ❌ Not logged in → Go to login/signup
            startActivity(Intent(this, LoginSignUpActivity::class.java))
        }

        finish()
    }
}