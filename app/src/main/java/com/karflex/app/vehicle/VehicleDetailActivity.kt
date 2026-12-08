package com.karflex.app.vehicle

import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.activity.enableEdgeToEdge
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.karflex.app.R
import com.karflex.app.auth.AuthenticatedActivity
import com.karflex.app.core.network.VolleyProvider
import com.karflex.app.core.ui.applySystemBarsAndImePadding
import com.karflex.app.core.ui.showFieldError
import com.karflex.app.core.ui.showToast
import com.karflex.app.core.ui.textValue
import com.karflex.app.core.util.Formatters
import com.karflex.app.core.validation.DurationError
import com.karflex.app.core.validation.DurationInput
import com.karflex.app.core.validation.Validators
import com.karflex.app.data.db.KarFlexDbHelper
import com.karflex.app.data.model.BrowseVehicle
import com.karflex.app.data.model.Vehicle
import com.karflex.app.data.rental.RentResult
import com.karflex.app.data.rental.RentalRepository
import com.karflex.app.data.vehicle.VehicleRepository
import com.karflex.app.databinding.ActivityVehicleDetailBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/** US-06: vehicle details and renting. Only the vehicle id comes in the Intent; the user id comes from the session. */
class VehicleDetailActivity : AuthenticatedActivity() {
    private lateinit var binding: ActivityVehicleDetailBinding
    private lateinit var vehicleRepository: VehicleRepository
    private lateinit var rentalRepository: RentalRepository
    private var vehicle: Vehicle? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityVehicleDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.detailRoot.applySystemBarsAndImePadding()

        val vehicleId = intent.getLongExtra(EXTRA_VEHICLE_ID, -1)
        if (vehicleId <= 0) {
            finish()
            return
        }
        val dbHelper = KarFlexDbHelper.getInstance(this)
        vehicleRepository = VehicleRepository(dbHelper)
        rentalRepository = RentalRepository(dbHelper)

        binding.detailToolbar.setNavigationOnClickListener { finish() }
        binding.detailRentButton.setOnClickListener { rent() }
        binding.detailDurationInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                rent()
                true
            } else {
                false
            }
        }
        binding.detailDurationInput.doAfterTextChanged { updateTotal() }

        load(vehicleId)
    }

    private fun load(vehicleId: Long) {
        lifecycleScope.launch {
            val item =
                withContext(Dispatchers.IO) {
                    try {
                        rentalRepository.completeExpired(LocalDate.now())
                        vehicleRepository.findForDetail(vehicleId)
                    } catch (_: SQLiteException) {
                        null
                    }
                }
            if (item == null) {
                showToast(R.string.detail_not_found)
                finish()
                return@launch
            }
            bind(item)
        }
    }

    private fun bind(item: BrowseVehicle) {
        val v = item.vehicle
        vehicle = v
        binding.detailName.text = v.modelName
        binding.detailBrand.text = v.brand
        binding.detailTypeChip.text = v.type
        binding.detailTransmissionChip.text = v.transmission
        binding.detailPrice.text = Formatters.rupiah(v.pricePerDay)
        binding.detailDescription.text = v.description
        binding.detailImagePlaceholderIcon.setImageResource(
            if (v.isMotorcycle) R.drawable.ic_two_wheeler else R.drawable.ic_directions_car,
        )
        binding.detailImage.contentDescription = v.modelName
        binding.detailImage.setImageUrl(v.image, VolleyProvider.imageLoader(this))
        showRentedOut(item.isRentedOut)
        binding.detailContent.isVisible = true
        binding.detailBottomBar.isVisible = true
    }

    private fun showRentedOut(rentedOut: Boolean) {
        binding.detailRentForm.isVisible = !rentedOut
        binding.detailRentedNotice.isVisible = rentedOut
    }

    /** Live "Total: Rp … for N days" while typing; hidden while the input is not a valid duration. */
    private fun updateTotal() {
        val v = vehicle ?: return
        val input = Validators.parseDuration(binding.detailDurationInput.textValue())
        binding.detailTotal.isVisible = input is DurationInput.Valid
        if (input is DurationInput.Valid) {
            binding.detailTotal.text =
                resources.getQuantityString(
                    R.plurals.detail_total,
                    input.days,
                    Formatters.rupiah(v.pricePerDay * input.days),
                    input.days,
                )
        }
    }

    private fun rent() {
        val v = vehicle ?: return
        if (!binding.detailRentButton.isEnabled) return
        binding.detailDurationLayout.error = null

        val days =
            when (val input = Validators.parseDuration(binding.detailDurationInput.textValue())) {
                is DurationInput.Valid -> {
                    input.days
                }

                is DurationInput.Invalid -> {
                    showFieldError(binding.detailDurationLayout, durationMessage(input.error))
                    return
                }
            }
        val userId = requireUserId() ?: return

        setLoading(true)
        lifecycleScope.launch {
            val result =
                withContext(Dispatchers.IO) {
                    try {
                        rentalRepository.rent(v.id, userId, days, LocalDate.now())
                    } catch (_: SQLiteException) {
                        null
                    }
                }
            setLoading(false)
            when (result) {
                is RentResult.Success -> {
                    hideKeyboard()
                    binding.detailDurationInput.text = null
                    showToast(resources.getQuantityString(R.plurals.detail_rent_success, days, days))
                    showRentedOut(true)
                }

                RentResult.AlreadyRented -> {
                    hideKeyboard()
                    showToast(R.string.detail_already_rented)
                    showRentedOut(true)
                }

                null -> {
                    showToast(R.string.error_generic)
                }
            }
        }
    }

    private fun durationMessage(error: DurationError): String =
        when (error) {
            DurationError.EMPTY -> {
                getString(R.string.error_duration_empty)
            }

            DurationError.NOT_POSITIVE_NUMBER -> {
                getString(R.string.error_duration_not_positive)
            }

            DurationError.TOO_LONG -> {
                resources.getQuantityString(
                    R.plurals.error_duration_too_long,
                    Validators.DURATION_MAX_DAYS,
                    Validators.DURATION_MAX_DAYS,
                )
            }
        }

    private fun setLoading(loading: Boolean) {
        binding.detailRentButton.isEnabled = !loading
        binding.detailRentButton.setText(if (loading) R.string.detail_rent_action_loading else R.string.detail_rent_action)
        binding.detailDurationInput.isEnabled = !loading
    }

    private fun hideKeyboard() {
        getSystemService(InputMethodManager::class.java)?.hideSoftInputFromWindow(binding.root.windowToken, 0)
        binding.detailDurationInput.clearFocus()
    }

    companion object {
        private const val EXTRA_VEHICLE_ID = "com.karflex.app.extra.VEHICLE_ID"

        fun intent(
            context: Context,
            vehicleId: Long,
        ): Intent = Intent(context, VehicleDetailActivity::class.java).putExtra(EXTRA_VEHICLE_ID, vehicleId)
    }
}
