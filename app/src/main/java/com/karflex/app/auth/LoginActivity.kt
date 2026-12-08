package com.karflex.app.auth

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.karflex.app.R
import com.karflex.app.core.otp.OtpChallenge
import com.karflex.app.core.otp.OtpGenerator
import com.karflex.app.core.otp.PendingOtp
import com.karflex.app.core.otp.SmsSender
import com.karflex.app.core.ui.applySystemBarsAndImePadding
import com.karflex.app.core.ui.showFieldError
import com.karflex.app.core.ui.showToast
import com.karflex.app.core.ui.textValue
import com.karflex.app.core.validation.Field
import com.karflex.app.core.validation.Validators
import com.karflex.app.data.db.KarFlexDbHelper
import com.karflex.app.data.model.User
import com.karflex.app.data.user.UserRepository
import com.karflex.app.databinding.ActivityLoginBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** US-02: check credentials, then send a 4-digit OTP by SMS and open the OTP screen. */
class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var authenticator: LoginAuthenticator
    private lateinit var smsSender: SmsSender
    private val otpGenerator = OtpGenerator()

    // User whose password was verified while we wait for the SMS permission dialog.
    private var verifiedUser: User? = null

    private val smsPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val user = verifiedUser
            verifiedUser = null
            when {
                !granted -> showToast(R.string.login_sms_permission_denied)
                user != null -> sendOtp(user)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.loginRoot.applySystemBarsAndImePadding()

        val repository = UserRepository(KarFlexDbHelper.getInstance(this))
        authenticator = LoginAuthenticator(repository::findCredentials)
        smsSender = SmsSender(this)

        binding.loginButton.setOnClickListener { submit() }
        binding.loginPasswordInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit()
                true
            } else {
                false
            }
        }
        binding.loginRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun submit() {
        if (!binding.loginButton.isEnabled) return
        binding.loginUsernameLayout.error = null
        binding.loginPasswordLayout.error = null

        val username = Validators.normalizeUsername(binding.loginUsernameInput.textValue())
        val password = binding.loginPasswordInput.textValue()
        val error = Validators.validateLogin(username, password)
        if (error != null) {
            val layout = if (error.field == Field.USERNAME) binding.loginUsernameLayout else binding.loginPasswordLayout
            showFieldError(layout, error.toMessage(this))
            return
        }

        setLoading(true)
        lifecycleScope.launch {
            val outcome =
                withContext(Dispatchers.IO) {
                    val passwordChars = password.toCharArray()
                    try {
                        LoginOutcome.Checked(authenticator.authenticate(username, passwordChars))
                    } catch (_: SQLiteException) {
                        LoginOutcome.Failed
                    } finally {
                        passwordChars.fill('\u0000')
                    }
                }
            setLoading(false)
            when {
                outcome is LoginOutcome.Failed -> showToast(R.string.error_generic)
                outcome is LoginOutcome.Checked && outcome.user == null -> showToast(R.string.login_invalid_credentials)
                outcome is LoginOutcome.Checked && outcome.user != null -> requestSmsThenSend(outcome.user)
            }
        }
    }

    private fun requestSmsThenSend(user: User) {
        val granted =
            ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            sendOtp(user)
        } else {
            verifiedUser = user
            smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
        }
    }

    private fun sendOtp(user: User) {
        val code = otpGenerator.generate()
        if (!smsSender.send(user.phoneNumber, getString(R.string.otp_sms_message, code))) {
            showToast(R.string.login_sms_failed)
            return
        }
        PendingOtp.start(OtpChallenge.create(user.id, code, System.currentTimeMillis()))
        binding.loginPasswordInput.text = null
        startActivity(Intent(this, OtpActivity::class.java))
    }

    private fun setLoading(loading: Boolean) {
        binding.loginButton.isEnabled = !loading
        binding.loginButton.setText(if (loading) R.string.login_action_loading else R.string.login_action)
        binding.loginUsernameInput.isEnabled = !loading
        binding.loginPasswordInput.isEnabled = !loading
        binding.loginRegisterLink.isEnabled = !loading
    }

    private sealed interface LoginOutcome {
        data class Checked(
            val user: User?,
        ) : LoginOutcome

        data object Failed : LoginOutcome
    }
}
