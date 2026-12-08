package com.karflex.app.core.ui

import android.content.Context
import com.karflex.app.R
import com.karflex.app.core.validation.DurationError
import com.karflex.app.core.validation.Validators

/** User-facing copy for a rental duration error (Vehicle Detail and My Rental share it). */
fun DurationError.toMessage(context: Context): String =
    when (this) {
        DurationError.EMPTY -> {
            context.getString(R.string.error_duration_empty)
        }

        DurationError.NOT_POSITIVE_NUMBER -> {
            context.getString(R.string.error_duration_not_positive)
        }

        DurationError.TOO_LONG -> {
            context.resources.getQuantityString(
                R.plurals.error_duration_too_long,
                Validators.DURATION_MAX_DAYS,
                Validators.DURATION_MAX_DAYS,
            )
        }
    }
