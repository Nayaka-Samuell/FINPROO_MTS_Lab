package com.karflex.app.auth

import android.content.Context
import com.karflex.app.R
import com.karflex.app.core.validation.ValidationError
import com.karflex.app.core.validation.Validators

private fun Context.plural(
    id: Int,
    count: Int,
): String = resources.getQuantityString(id, count, count)

/** Maps a pure validation error to user-facing copy (docs/DESIGN.md: what is wrong + how to fix). */
fun ValidationError.toMessage(context: Context): String =
    when (this) {
        ValidationError.USERNAME_EMPTY -> {
            context.getString(R.string.error_username_empty)
        }

        ValidationError.USERNAME_LENGTH -> {
            context.resources.getQuantityString(
                R.plurals.error_username_length,
                Validators.USERNAME_MAX,
                Validators.USERNAME_MIN,
                Validators.USERNAME_MAX,
            )
        }

        ValidationError.USERNAME_CHARACTERS -> {
            context.getString(R.string.error_username_characters)
        }

        ValidationError.PASSWORD_EMPTY -> {
            context.getString(R.string.error_password_empty)
        }

        ValidationError.PASSWORD_TOO_SHORT -> {
            context.plural(R.plurals.error_password_too_short, Validators.PASSWORD_MIN)
        }

        ValidationError.PASSWORD_TOO_LONG -> {
            context.plural(R.plurals.error_password_too_long, Validators.PASSWORD_MAX)
        }

        ValidationError.PHONE_EMPTY -> {
            context.getString(R.string.error_phone_empty)
        }

        ValidationError.PHONE_FORMAT -> {
            context.getString(R.string.error_phone_format)
        }

        ValidationError.PHONE_TOO_SHORT -> {
            context.plural(R.plurals.error_phone_too_short, Validators.PHONE_MIN_DIGITS)
        }

        ValidationError.PHONE_TOO_LONG -> {
            context.plural(R.plurals.error_phone_too_long, Validators.PHONE_MAX_DIGITS)
        }
    }
