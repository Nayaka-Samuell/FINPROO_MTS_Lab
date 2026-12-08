package com.karflex.app.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.karflex.app.core.ui.applySystemBarsAndImePadding
import com.karflex.app.databinding.ActivityLoginBinding

/**
 * US-02 Login. S-01 ships the screen and the link to Register only;
 * credential check, OTP and session come in S-02/S-03.
 */
class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.loginRoot.applySystemBarsAndImePadding()

        binding.loginRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
