package com.karflex.app.core.ui

import android.content.Context
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

fun Context.showToast(
    @StringRes message: Int,
) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

fun Context.showToast(message: CharSequence) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

/** Current text of an input, never null. */
fun EditText.textValue(): String = text?.toString().orEmpty()

/**
 * Edge-to-edge helper: keeps the view's own padding and adds the system bar insets,
 * plus the keyboard height at the bottom so forms stay scrollable above the IME.
 */
fun View.applySystemBarsAndImePadding() {
    val start = paddingStart
    val top = paddingTop
    val end = paddingEnd
    val bottom = paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
        view.updatePadding(
            left = start + bars.left,
            top = top + bars.top,
            right = end + bars.right,
            bottom = bottom + maxOf(bars.bottom, ime.bottom),
        )
        insets
    }
}
