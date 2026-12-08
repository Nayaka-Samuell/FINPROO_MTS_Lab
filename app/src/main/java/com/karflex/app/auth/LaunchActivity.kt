package com.karflex.app.auth

import android.annotation.SuppressLint
import android.database.sqlite.SQLiteException
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.karflex.app.core.session.SessionManager
import com.karflex.app.data.db.KarFlexDbHelper
import com.karflex.app.data.user.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * App entry point with no layout of its own. Shows the splash only while it checks the session,
 * then routes to Home (valid session, user still exists) or Login (US-11).
 *
 * Lint's CustomSplashScreen check is a name heuristic. This activity uses the platform SplashScreen API
 * via core-splashscreen and draws no splash UI itself, which is the pattern that check recommends.
 */
@SuppressLint("CustomSplashScreen")
class LaunchActivity : AppCompatActivity() {
    private var routing = true

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setKeepOnScreenCondition { routing }
        super.onCreate(savedInstanceState)

        val sessionManager = SessionManager(this)
        val session = sessionManager.currentValid(System.currentTimeMillis())
        if (session == null) {
            route(loggedIn = false)
            return
        }
        lifecycleScope.launch {
            val userExists =
                withContext(Dispatchers.IO) {
                    try {
                        UserRepository(KarFlexDbHelper.getInstance(this@LaunchActivity)).exists(session.userId)
                    } catch (_: SQLiteException) {
                        false
                    }
                }
            if (!userExists) sessionManager.clear()
            route(loggedIn = userExists)
        }
    }

    private fun route(loggedIn: Boolean) {
        routing = false
        if (loggedIn) openHomeClearingTask() else openLoginClearingTask()
    }
}
