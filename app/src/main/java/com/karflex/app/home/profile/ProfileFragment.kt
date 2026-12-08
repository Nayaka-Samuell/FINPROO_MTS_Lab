package com.karflex.app.home.profile

import android.content.Intent
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.karflex.app.R
import com.karflex.app.auth.openLoginClearingTask
import com.karflex.app.core.session.SessionManager
import com.karflex.app.data.db.KarFlexDbHelper
import com.karflex.app.data.model.User
import com.karflex.app.data.user.UserRepository
import com.karflex.app.databinding.FragmentProfileBinding
import com.karflex.app.history.RentalHistoryActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** US-08: account info plus the way to Rental History, Store Location (S-08) and Log out. */
class ProfileFragment : Fragment() {
    private var binding: FragmentProfileBinding? = null
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val viewBinding = FragmentProfileBinding.inflate(inflater, container, false)
        binding = viewBinding
        return viewBinding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        val viewBinding = binding ?: return
        viewBinding.profileMenuHistory.setOnClickListener {
            startActivity(Intent(requireContext(), RentalHistoryActivity::class.java))
        }
        // Store location opens the map screen once it lands in S-08.
        viewBinding.profileMenuLogout.setOnClickListener { confirmLogout() }
        loadUser()
    }

    private fun loadUser() {
        val userId = sessionManager.currentValid(System.currentTimeMillis())?.userId ?: return
        val repository = UserRepository(KarFlexDbHelper.getInstance(requireContext()))
        viewLifecycleOwner.lifecycleScope.launch {
            val user =
                withContext(Dispatchers.IO) {
                    try {
                        repository.findById(userId)
                    } catch (_: SQLiteException) {
                        null
                    }
                }
            if (user == null) {
                // The account behind this session is gone: the session is meaningless now.
                logout()
            } else {
                bind(user)
            }
        }
    }

    private fun bind(user: User) {
        val viewBinding = binding ?: return
        viewBinding.profileAvatar.text = initialOf(user.username)
        viewBinding.profileUsername.text = user.username
        viewBinding.profilePhone.text = user.phoneNumber
        viewBinding.profileHeader.isVisible = true
    }

    private fun confirmLogout() {
        val context = requireContext()
        val dialog =
            MaterialAlertDialogBuilder(context)
                .setTitle(R.string.dialog_logout_title)
                .setMessage(R.string.dialog_logout_body)
                .setPositiveButton(R.string.dialog_logout_confirm) { _, _ -> logout() }
                .setNegativeButton(R.string.dialog_logout_keep, null)
                .show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(ContextCompat.getColor(context, R.color.error))
    }

    /** Clears the session and opens Login as the only screen, so Back cannot return to Home (US-08). */
    private fun logout() {
        sessionManager.clear()
        activity?.openLoginClearingTask()
    }

    override fun onDestroyView() {
        binding = null
        super.onDestroyView()
    }

    private companion object {
        /** First character of the username, uppercased; safe for emoji/surrogate pairs. */
        fun initialOf(username: String): String {
            if (username.isEmpty()) return ""
            val end = username.offsetByCodePoints(0, 1)
            return username.substring(0, end).uppercase()
        }
    }
}
