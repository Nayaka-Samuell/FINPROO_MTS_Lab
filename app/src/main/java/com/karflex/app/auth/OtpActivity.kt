package com.karflex.app.auth

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.karflex.app.core.otp.PendingOtp
import com.karflex.app.core.ui.applySystemBarsAndImePadding
import com.karflex.app.databinding.ActivityOtpBinding

/**
 * US-03 OTP. S-02 ships the screen only; code verification and session creation come in S-03.
 */
class OtpActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOtpBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.otpRoot.applySystemBarsAndImePadding()
    }

    override fun onDestroy() {
        // Leaving this screen for good (Back or finish) voids the code, per US-03.
        if (isFinishing) PendingOtp.clear()
        super.onDestroy()
    }
}
