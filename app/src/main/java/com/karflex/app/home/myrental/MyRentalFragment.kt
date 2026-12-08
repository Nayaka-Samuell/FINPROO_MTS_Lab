package com.karflex.app.home.myrental

import android.content.DialogInterface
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
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.karflex.app.R
import com.karflex.app.core.network.VolleyProvider
import com.karflex.app.core.session.SessionManager
import com.karflex.app.core.ui.showFieldError
import com.karflex.app.core.ui.showToast
import com.karflex.app.core.ui.textValue
import com.karflex.app.core.ui.toMessage
import com.karflex.app.core.validation.DurationInput
import com.karflex.app.core.validation.Validators
import com.karflex.app.data.db.KarFlexDbHelper
import com.karflex.app.data.model.RentalWithVehicle
import com.karflex.app.data.rental.RentalRepository
import com.karflex.app.data.rental.UpdateDurationResult
import com.karflex.app.databinding.DialogDurationBinding
import com.karflex.app.databinding.FragmentMyRentalBinding
import com.karflex.app.home.HomeActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.Locale

/** US-07: the logged-in user's Active rentals, with Update duration and Cancel. */
class MyRentalFragment : Fragment() {
    private var binding: FragmentMyRentalBinding? = null
    private var adapter: MyRentalAdapter? = null
    private lateinit var rentalRepository: RentalRepository
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val viewBinding = FragmentMyRentalBinding.inflate(inflater, container, false)
        binding = viewBinding
        return viewBinding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        val context = requireContext()
        rentalRepository = RentalRepository(KarFlexDbHelper.getInstance(context))
        sessionManager = SessionManager(context)

        val rentalAdapter =
            MyRentalAdapter(VolleyProvider.imageLoader(context), ::showUpdateDialog, ::showCancelDialog)
        adapter = rentalAdapter
        binding?.myRentalList?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = rentalAdapter
        }
    }

    override fun onResume() {
        super.onResume()
        load()
    }

    /** The session guard in HomeActivity handles an expired session; here we just stop. */
    private fun currentUserId(): Long? = sessionManager.currentValid(System.currentTimeMillis())?.userId

    private fun load() {
        val userId = currentUserId() ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val rentals =
                withContext(Dispatchers.IO) {
                    try {
                        rentalRepository.getActiveForUser(userId, LocalDate.now())
                    } catch (_: SQLiteException) {
                        null
                    }
                }
            when {
                rentals == null -> showErrorState()
                rentals.isEmpty() -> showEmptyState()
                else -> showList(rentals)
            }
        }
    }

    private fun showList(rentals: List<RentalWithVehicle>) {
        val viewBinding = binding ?: return
        adapter?.submitList(rentals)
        viewBinding.myRentalState.root.isVisible = false
        viewBinding.myRentalList.isVisible = true
    }

    private fun showEmptyState() {
        val state = binding?.myRentalState ?: return
        adapter?.submitList(emptyList())
        state.stateIcon.setImageResource(R.drawable.ic_event_available)
        state.stateTitle.setText(R.string.my_rental_empty_title)
        state.stateBody.setText(R.string.my_rental_empty_body)
        state.stateAction.setText(R.string.my_rental_browse_action)
        state.stateAction.setOnClickListener { (activity as? HomeActivity)?.selectTab(R.id.nav_browse) }
        binding?.myRentalList?.isVisible = false
        state.root.isVisible = true
    }

    private fun showErrorState() {
        val state = binding?.myRentalState ?: return
        state.stateIcon.setImageResource(R.drawable.ic_cloud_off)
        state.stateTitle.setText(R.string.my_rental_error_title)
        state.stateBody.setText(R.string.my_rental_error_body)
        state.stateAction.setText(R.string.action_try_again)
        state.stateAction.setOnClickListener { load() }
        binding?.myRentalList?.isVisible = false
        state.root.isVisible = true
    }

    private fun showUpdateDialog(rental: RentalWithVehicle) {
        val dialogBinding = DialogDurationBinding.inflate(layoutInflater)
        // ASCII digits on purpose: the duration field and parser only accept 0-9.
        dialogBinding.dialogDurationInput.setText(String.format(Locale.ROOT, "%d", rental.durationDays))
        dialogBinding.dialogDurationInput.setSelection(dialogBinding.dialogDurationInput.length())
        val dialog =
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_update_title)
                .setView(dialogBinding.root)
                .setPositiveButton(R.string.dialog_update_save, null)
                .setNegativeButton(R.string.dialog_update_dismiss, null)
                .show()
        // Replace the default click so an invalid value keeps the dialog open.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            when (val input = Validators.parseDuration(dialogBinding.dialogDurationInput.textValue())) {
                is DurationInput.Valid -> {
                    dialog.dismiss()
                    updateDuration(rental, input.days)
                }

                is DurationInput.Invalid -> {
                    requireContext().showFieldError(dialogBinding.dialogDurationLayout, input.error.toMessage(requireContext()))
                }
            }
        }
    }

    private fun updateDuration(
        rental: RentalWithVehicle,
        days: Int,
    ) {
        val userId = currentUserId() ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val result =
                withContext(Dispatchers.IO) {
                    try {
                        rentalRepository.updateDuration(rental.rentalId, userId, days, LocalDate.now())
                    } catch (_: SQLiteException) {
                        null
                    }
                }
            val context = context ?: return@launch
            when (result) {
                is UpdateDurationResult.Updated -> {
                    context.showToast(if (result.stillActive) R.string.rental_updated else R.string.rental_now_completed)
                }

                UpdateDurationResult.NotActive -> {
                    context.showToast(R.string.rental_not_active)
                }

                null -> {
                    context.showToast(R.string.error_generic)
                }
            }
            load()
        }
    }

    private fun showCancelDialog(rental: RentalWithVehicle) {
        val dialog =
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_cancel_title)
                .setMessage(getString(R.string.dialog_cancel_body, rental.vehicle.modelName))
                .setPositiveButton(R.string.dialog_cancel_confirm) { _: DialogInterface, _: Int -> cancel(rental) }
                .setNegativeButton(R.string.dialog_cancel_keep, null)
                .show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(ContextCompat.getColor(requireContext(), R.color.error))
    }

    private fun cancel(rental: RentalWithVehicle) {
        val userId = currentUserId() ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val cancelled =
                withContext(Dispatchers.IO) {
                    try {
                        rentalRepository.cancel(rental.rentalId, userId)
                    } catch (_: SQLiteException) {
                        null
                    }
                }
            context?.showToast(
                when (cancelled) {
                    true -> R.string.rental_cancelled
                    false -> R.string.rental_not_active
                    null -> R.string.error_generic
                },
            )
            load()
        }
    }

    override fun onDestroyView() {
        binding?.myRentalList?.adapter = null
        adapter = null
        binding = null
        super.onDestroyView()
    }
}
