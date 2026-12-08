package com.karflex.app.core.validation

/** Which input a validation error belongs to, so the UI can highlight the right field. */
enum class Field { USERNAME, PASSWORD, PHONE }

enum class ValidationError(
    val field: Field,
) {
    USERNAME_EMPTY(Field.USERNAME),
    USERNAME_LENGTH(Field.USERNAME),
    USERNAME_CHARACTERS(Field.USERNAME),
    PASSWORD_EMPTY(Field.PASSWORD),
    PASSWORD_TOO_SHORT(Field.PASSWORD),
    PASSWORD_TOO_LONG(Field.PASSWORD),
    PHONE_EMPTY(Field.PHONE),
    PHONE_FORMAT(Field.PHONE),
    PHONE_TOO_SHORT(Field.PHONE),
    PHONE_TOO_LONG(Field.PHONE),
}

enum class DurationError { EMPTY, NOT_POSITIVE_NUMBER, TOO_LONG }

sealed interface DurationInput {
    data class Valid(
        val days: Int,
    ) : DurationInput

    data class Invalid(
        val error: DurationError,
    ) : DurationInput
}

/**
 * Pure input rules (no Android imports) so they can be unit tested on the JVM.
 * Limits are agreed in docs/PRD.md US-01 and the S-01 plan.
 */
object Validators {
    const val USERNAME_MIN = 3
    const val USERNAME_MAX = 30
    const val PASSWORD_MIN = 6
    const val PASSWORD_MAX = 64
    const val PHONE_MIN_DIGITS = 10
    const val PHONE_MAX_DIGITS = 15
    const val DURATION_MIN_DAYS = 1
    const val DURATION_MAX_DAYS = 365

    private val usernamePattern = Regex("^[A-Za-z0-9_.]+$")
    private val phonePattern = Regex("^\\+?[0-9]+$")
    private val phoneSeparators = Regex("[\\s-]")

    fun normalizeUsername(raw: String): String = raw.trim()

    /** Drops spaces and dashes, so "0812-3456 7890" becomes "081234567890". */
    fun normalizePhone(raw: String): String = raw.replace(phoneSeparators, "")

    /** Expects an already normalized username. */
    fun validateUsername(username: String): ValidationError? =
        when {
            username.isEmpty() -> ValidationError.USERNAME_EMPTY
            username.length !in USERNAME_MIN..USERNAME_MAX -> ValidationError.USERNAME_LENGTH
            !usernamePattern.matches(username) -> ValidationError.USERNAME_CHARACTERS
            else -> null
        }

    /** Password is never trimmed; length counts Unicode code points, not UTF-16 units. */
    fun validatePassword(password: String): ValidationError? {
        val length = password.codePointCount(0, password.length)
        return when {
            password.isBlank() -> ValidationError.PASSWORD_EMPTY
            length < PASSWORD_MIN -> ValidationError.PASSWORD_TOO_SHORT
            length > PASSWORD_MAX -> ValidationError.PASSWORD_TOO_LONG
            else -> null
        }
    }

    /** Expects an already normalized phone number. */
    fun validatePhone(phone: String): ValidationError? {
        if (phone.isEmpty()) return ValidationError.PHONE_EMPTY
        if (!phonePattern.matches(phone)) return ValidationError.PHONE_FORMAT
        val digits = phone.removePrefix("+").length
        return when {
            digits < PHONE_MIN_DIGITS -> ValidationError.PHONE_TOO_SHORT
            digits > PHONE_MAX_DIGITS -> ValidationError.PHONE_TOO_LONG
            else -> null
        }
    }

    /** Checks fields in on-screen order and returns the first problem, or null if all valid. */
    fun validateRegistration(
        username: String,
        password: String,
        phone: String,
    ): ValidationError? = validateUsername(username) ?: validatePassword(password) ?: validatePhone(phone)

    /**
     * Login only checks for empty fields. Format rules are deliberately not applied here:
     * any other problem must surface as the single generic "invalid username or password".
     */
    fun validateLogin(
        username: String,
        password: String,
    ): ValidationError? =
        when {
            username.isEmpty() -> ValidationError.USERNAME_EMPTY
            password.isEmpty() -> ValidationError.PASSWORD_EMPTY
            else -> null
        }

    /**
     * Rental duration in days (US-06/US-07): digits only, 1–365. Parsed without toInt() overflow,
     * so "99999999999" is "too long", not a crash; "007" is 7.
     */
    fun parseDuration(raw: String): DurationInput {
        val text = raw.trim()
        if (text.isEmpty()) return DurationInput.Invalid(DurationError.EMPTY)
        if (!text.all { it in '0'..'9' }) return DurationInput.Invalid(DurationError.NOT_POSITIVE_NUMBER)
        val significant = text.trimStart('0')
        if (significant.isEmpty()) return DurationInput.Invalid(DurationError.NOT_POSITIVE_NUMBER)
        if (significant.length > DURATION_MAX_DAYS.toString().length) {
            return DurationInput.Invalid(DurationError.TOO_LONG)
        }
        val days = significant.toInt()
        return if (days > DURATION_MAX_DAYS) DurationInput.Invalid(DurationError.TOO_LONG) else DurationInput.Valid(days)
    }
}
