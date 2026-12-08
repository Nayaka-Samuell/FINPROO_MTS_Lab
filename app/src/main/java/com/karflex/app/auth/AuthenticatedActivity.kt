package com.karflex.app.auth

import androidx.appcompat.app.AppCompatActivity
import com.karflex.app.core.session.SessionManager

/**
 * Base for every screen after login (ARCHITECTURE "Auth" → Guard). Each time the screen comes to the
 * front the session limits are re-checked; an invalid session sends the user to Login with a clean task.
 */
abstract class AuthenticatedActivity : AppCompatActivity() {
    protected val sessionManager: SessionManager by lazy { SessionManager(this) }

    override fun onResume() {
        super.onResume()
        val now = System.currentTimeMillis()
        if (sessionManager.currentValid(now) == null) {
            openLoginClearingTask()
            return
        }
        sessionManager.touch(now)
    }

    /**
     * The logged-in user's id, always taken from the session and never from an Intent (THREAT_MODEL T-06).
     * Returns null and goes to Login if the session expired in the meantime.
     */
    protected fun requireUserId(): Long? {
        val session = sessionManager.currentValid(System.currentTimeMillis())
        if (session == null) openLoginClearingTask()
        return session?.userId
    }
}
