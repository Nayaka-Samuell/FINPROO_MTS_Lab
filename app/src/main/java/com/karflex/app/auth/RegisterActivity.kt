package com.karflex.app.auth

import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputLayout
import com.karflex.app.R
import com.karflex.app.core.security.PasswordHasher
import com.karflex.app.core.ui.applySystemBarsAndImePadding
import com.karflex.app.core.ui.showToast
import com.karflex.app.core.ui.textValue
import com.karflex.app.core.validation.Field
import com.karflex.app.core.validation.ValidationError
import com.karflex.app.core.validation.Validators
import com.karflex.app.data.db.KarFlexDbHelper
import com.karflex.app.data.user.RegisterResult
import com.karflex.app.data.user.UserRepository
import com.karflex.app.databinding.ActivityRegisterBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** US-01: create an account, then return to Login. */
class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.registerRoot.applySystemBarsAndImePadding()
        userRepository = UserRepository(KarFlexDbHelper.getInstance(this))

        binding.registerButton.setOnClickListener { submit() }
        binding.registerPhoneInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit()
                true
            } else {
                false
            }
        }
        // Login is always below this screen in the back stack, so going "back to Login" is just finish().
        binding.registerLoginLink.setOnClickListener { finish() }
    }

    private fun submit() {
        if (!binding.registerButton.isEnabled) return
        clearFieldErrors()

        val username = Validators.normalizeUsername(binding.registerUsernameInput.textValue())
        val password = binding.registerPasswordInput.textValue()
        val phone = Validators.normalizePhone(binding.registerPhoneInput.textValue())

        val error = Validators.validateRegistration(username, password, phone)
        if (error != null) {
            showValidationError(error)
            return
        }

        setLoading(true)
        lifecycleScope.launch {
            val result =
                withContext(Dispatchers.IO) {
                    val passwordChars = password.toCharArray()
                    try {
                        userRepository.register(username, PasswordHasher.hash(passwordChars), phone)
                    } catch (_: SQLiteException) {
                        null
                    } finally {
                        passwordChars.fill('\u0000')
                    }
                }
            setLoading(false)
            when (result) {
                is RegisterResult.Success -> {
                    showToast(R.string.register_success)
                    finish()
                }

                RegisterResult.UsernameTaken -> {
                    showFieldError(binding.registerUsernameLayout, getString(R.string.error_username_taken))
                }

                null -> {
                    showToast(R.string.error_generic)
                }
            }
        }
    }

    private fun showValidationError(error: ValidationError) {
        val layout =
            when (error.field) {
                Field.USERNAME -> binding.registerUsernameLayout
                Field.PASSWORD -> binding.registerPasswordLayout
                Field.PHONE -> binding.registerPhoneLayout
            }
        showFieldError(layout, error.toMessage(this))
    }

    /** The case requires a Toast for every error; the field is marked too so users see where. */
    private fun showFieldError(
        layout: TextInputLayout,
        message: String,
    ) {
        layout.error = message
        layout.editText?.requestFocus()
        showToast(message)
    }

    private fun clearFieldErrors() {
        binding.registerUsernameLayout.error = null
        binding.registerPasswordLayout.error = null
        binding.registerPhoneLayout.error = null
    }

    private fun setLoading(loading: Boolean) {
        binding.registerButton.isEnabled = !loading
        binding.registerButton.setText(if (loading) R.string.register_action_loading else R.string.register_action)
        binding.registerUsernameInput.isEnabled = !loading
        binding.registerPasswordInput.isEnabled = !loading
        binding.registerPhoneInput.isEnabled = !loading
        binding.registerLoginLink.isEnabled = !loading
    }
}
