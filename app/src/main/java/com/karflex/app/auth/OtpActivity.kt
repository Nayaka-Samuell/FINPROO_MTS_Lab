package com.karflex.app.auth

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.karflex.app.R
import com.karflex.app.core.otp.OtpGenerator
import com.karflex.app.core.otp.OtpResult
import com.karflex.app.core.otp.PendingOtp
import com.karflex.app.core.session.SessionManager
import com.karflex.app.core.ui.applySystemBarsAndImePadding
import com.karflex.app.core.ui.showFieldError
import com.karflex.app.core.ui.showToast
import com.karflex.app.core.ui.textValue
import com.karflex.app.databinding.ActivityOtpBinding

/** US-03: check the SMS code; on success create the session and open Home. */
class OtpActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOtpBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.otpRoot.applySystemBarsAndImePadding()

        // The code lives in memory only. If the process was killed, it is gone: log in again.
        if (PendingOtp.current == null) {
            endAndReturnToLogin(R.string.otp_error_expired)
            return
        }

        binding.otpVerifyButton.setOnClickListener { verify() }
        binding.otpCodeInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                verify()
                true
            } else {
                false
            }
        }
    }

    private fun verify() {
        binding.otpCodeLayout.error = null
        val input = binding.otpCodeInput.textValue().trim()
        // Format problems do not use up an attempt; only a real 4-digit guess does.
        when {
            input.isEmpty() -> {
                showFieldError(binding.otpCodeLayout, getString(R.string.otp_error_empty))
                return
            }

            input.length != OtpGenerator.CODE_LENGTH || !input.all { it in '0'..'9' } -> {
                showFieldError(binding.otpCodeLayout, getString(R.string.otp_error_length))
                return
            }
        }

        val challenge = PendingOtp.current
        if (challenge == null) {
            endAndReturnToLogin(R.string.otp_error_expired)
            return
        }
        val now = System.currentTimeMillis()
        when (val result = challenge.verify(input, now)) {
            is OtpResult.Success -> {
                PendingOtp.clear()
                SessionManager(this).create(result.userId, now)
                openHomeClearingTask()
            }

            is OtpResult.Wrong -> {
                binding.otpCodeInput.text = null
                showFieldError(
                    binding.otpCodeLayout,
                    resources.getQuantityString(R.plurals.otp_error_wrong, result.attemptsLeft, result.attemptsLeft),
                )
            }

            OtpResult.TooManyAttempts -> {
                endAndReturnToLogin(R.string.otp_error_too_many_attempts)
            }

            OtpResult.Expired -> {
                endAndReturnToLogin(R.string.otp_error_expired)
            }
        }
    }

    /** Login is right below this screen, so finishing returns there. */
    private fun endAndReturnToLogin(message: Int) {
        PendingOtp.clear()
        showToast(message)
        finish()
    }

    override fun onDestroy() {
        // Leaving this screen for good (Back or finish) voids the code, per US-03.
        if (isFinishing) PendingOtp.clear()
        super.onDestroy()
    }
}
