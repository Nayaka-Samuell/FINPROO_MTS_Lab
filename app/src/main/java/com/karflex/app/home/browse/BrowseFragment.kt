package com.karflex.app.home.browse

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.karflex.app.R
import com.karflex.app.core.network.VolleyProvider
import com.karflex.app.data.db.KarFlexDbHelper
import com.karflex.app.data.model.BrowseVehicle
import com.karflex.app.data.rental.RentalRepository
import com.karflex.app.data.vehicle.VehicleRemoteSource
import com.karflex.app.data.vehicle.VehicleRepository
import com.karflex.app.databinding.FragmentBrowseBinding
import com.karflex.app.vehicle.VehicleDetailActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * US-05 Browse. Vehicles come from SQLite; the JSON is fetched with Volley only while the table is empty.
 */
class BrowseFragment : Fragment() {
    private var binding: FragmentBrowseBinding? = null
    private var adapter: VehicleAdapter? = null
    private var pulse: ObjectAnimator? = null
    private var hasLoadedOnce = false

    private lateinit var vehicleRepository: VehicleRepository
    private lateinit var rentalRepository: RentalRepository
    private lateinit var remoteSource: VehicleRemoteSource

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val viewBinding = FragmentBrowseBinding.inflate(inflater, container, false)
        binding = viewBinding
        return viewBinding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        val context = requireContext()
        val dbHelper = KarFlexDbHelper.getInstance(context)
        vehicleRepository = VehicleRepository(dbHelper)
        rentalRepository = RentalRepository(dbHelper)
        remoteSource = VehicleRemoteSource(context)

        val vehicleAdapter =
            VehicleAdapter(VolleyProvider.imageLoader(context)) { vehicle ->
                startActivity(VehicleDetailActivity.intent(context, vehicle.id))
            }
        adapter = vehicleAdapter
        binding?.browseList?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = vehicleAdapter
        }
        binding?.browseState?.stateAction?.setOnClickListener { load(showLoading = true) }
        load(showLoading = true)
    }

    override fun onResume() {
        super.onResume()
        // Coming back (e.g. after renting in S-05): refresh from the DB quietly.
        if (hasLoadedOnce) load(showLoading = false)
    }

    private fun load(showLoading: Boolean) {
        if (showLoading) showLoadingState()
        viewLifecycleOwner.lifecycleScope.launch {
            var vehicles = readLocal()
            if (vehicles == null) {
                showErrorState()
                return@launch
            }
            if (vehicles.isEmpty()) {
                val fetched = remoteSource.fetch()
                if (fetched == null) {
                    showErrorState()
                    return@launch
                }
                vehicles =
                    withContext(Dispatchers.IO) {
                        try {
                            vehicleRepository.insertAll(fetched)
                            readLocalBlocking()
                        } catch (_: SQLiteException) {
                            null
                        }
                    }
            }
            when {
                vehicles == null -> showErrorState()
                vehicles.isEmpty() -> showEmptyState()
                else -> showList(vehicles)
            }
        }
    }

    private suspend fun readLocal(): List<BrowseVehicle>? =
        withContext(Dispatchers.IO) {
            try {
                readLocalBlocking()
            } catch (_: SQLiteException) {
                null
            }
        }

    private fun readLocalBlocking(): List<BrowseVehicle> {
        rentalRepository.completeExpired(LocalDate.now())
        return vehicleRepository.getAllForBrowse()
    }

    private fun showLoadingState() {
        val viewBinding = binding ?: return
        viewBinding.browseLoading.isVisible = true
        viewBinding.browseList.isVisible = false
        viewBinding.browseState.root.isVisible = false
        startPulse(viewBinding.browseLoading)
    }

    private fun showList(vehicles: List<BrowseVehicle>) {
        val viewBinding = binding ?: return
        hasLoadedOnce = true
        stopPulse()
        adapter?.submitList(vehicles)
        viewBinding.browseLoading.isVisible = false
        viewBinding.browseState.root.isVisible = false
        viewBinding.browseList.isVisible = true
    }

    private fun showErrorState() = showMessageState(R.drawable.ic_cloud_off, R.string.browse_error_title, R.string.browse_error_body)

    private fun showEmptyState() = showMessageState(R.drawable.ic_directions_car, R.string.browse_empty_title, R.string.browse_empty_body)

    private fun showMessageState(
        icon: Int,
        title: Int,
        body: Int,
    ) {
        val viewBinding = binding ?: return
        // A quiet refresh that fails keeps the list already on screen.
        if (viewBinding.browseList.isVisible) return
        stopPulse()
        viewBinding.browseState.stateIcon.setImageResource(icon)
        viewBinding.browseState.stateTitle.setText(title)
        viewBinding.browseState.stateBody.setText(body)
        viewBinding.browseLoading.isVisible = false
        viewBinding.browseState.root.isVisible = true
    }

    /** Slow fade on the skeleton. Skipped when the user turned animations off. */
    private fun startPulse(target: View) {
        stopPulse()
        if (!ValueAnimator.areAnimatorsEnabled()) return
        pulse =
            ObjectAnimator.ofFloat(target, View.ALPHA, 1f, PULSE_MIN_ALPHA).apply {
                duration = resources.getInteger(R.integer.motion_pulse).toLong()
                repeatMode = ValueAnimator.REVERSE
                repeatCount = ValueAnimator.INFINITE
                start()
            }
    }

    private fun stopPulse() {
        pulse?.cancel()
        pulse = null
        binding?.browseLoading?.alpha = 1f
    }

    override fun onDestroyView() {
        stopPulse()
        binding?.browseList?.adapter = null
        adapter = null
        binding = null
        super.onDestroyView()
    }

    private companion object {
        const val PULSE_MIN_ALPHA = 0.4f
    }
}
