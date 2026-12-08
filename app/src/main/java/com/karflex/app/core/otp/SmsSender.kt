package com.karflex.app.core.otp

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager

/** Thin wrapper over SmsManager. Caller must already hold SEND_SMS. */
class SmsSender(
    private val context: Context,
) {
    /** Returns false if the device cannot send SMS or the platform rejects the request. */
    fun send(
        phoneNumber: String,
        message: String,
    ): Boolean {
        if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY_MESSAGING)) return false
        val smsManager = smsManager() ?: return false
        return try {
            smsManager.sendTextMessage(phoneNumber, null, message, null, null)
            true
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        } catch (_: UnsupportedOperationException) {
            false
        }
    }

    private fun smsManager(): SmsManager? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(SmsManager::class.java)
        } else {
            @Suppress("DEPRECATION") // getDefault() is the only option below API 31.
            SmsManager.getDefault()
        }
}
