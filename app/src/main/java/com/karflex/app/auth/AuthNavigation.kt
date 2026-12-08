package com.karflex.app.auth

import android.app.Activity
import android.content.Intent
import com.karflex.app.home.HomeActivity

/** Opens Home as the only screen in the task, so Back cannot return to Login/OTP (US-04). */
fun Activity.openHomeClearingTask() = openClearingTask(HomeActivity::class.java)

/** Opens Login as the only screen in the task, so Back cannot return to Home (US-08). */
fun Activity.openLoginClearingTask() = openClearingTask(LoginActivity::class.java)

private fun Activity.openClearingTask(target: Class<out Activity>) {
    startActivity(Intent(this, target).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    finish()
}
