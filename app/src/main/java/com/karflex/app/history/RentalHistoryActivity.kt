package com.karflex.app.history

import android.database.sqlite.SQLiteException
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.karflex.app.R
import com.karflex.app.auth.AuthenticatedActivity
import com.karflex.app.core.network.VolleyProvider
import com.karflex.app.core.rental.RentalSearch
import com.karflex.app.core.ui.applySystemBarsAndImePadding
import com.karflex.app.core.ui.textValue
import com.karflex.app.data.db.KarFlexDbHelper
import com.karflex.app.data.model.RentalWithVehicle
import com.karflex.app.data.rental.RentalRepository
import com.karflex.app.databinding.ActivityRentalHistoryBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/** US-09: all of the user's rentals, newest first, filterable by vehicle name. */
class RentalHistoryActivity : AuthenticatedActivity() {
    private lateinit var binding: ActivityRentalHistoryBinding
    private lateinit var adapter: HistoryAdapter
    private var allRentals: List<RentalWithVehicle> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRentalHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.historyRoot.applySystemBarsAndImePadding()

        binding.historyToolbar.setNavigationOnClickListener { finish() }
        adapter = HistoryAdapter(VolleyProvider.imageLoader(this))
        binding.historyList.layoutManager = LinearLayoutManager(this)
        binding.historyList.adapter = adapter
        binding.historySearchInput.doAfterTextChanged { render() }
        binding.historyState.stateAction.isVisible = false
    }

    override fun onResume() {
        super.onResume()
        load()
    }

    private fun load() {
        val userId = sessionManager.currentValid(System.currentTimeMillis())?.userId ?: return
        val repository = RentalRepository(KarFlexDbHelper.getInstance(this))
        lifecycleScope.launch {
            val rentals =
                withContext(Dispatchers.IO) {
                    try {
                        repository.getAllForUser(userId, LocalDate.now())
                    } catch (_: SQLiteException) {
                        null
                    }
                }
            if (rentals == null) {
                showState(R.drawable.ic_cloud_off, getString(R.string.my_rental_error_title), getString(R.string.my_rental_error_body))
                return@launch
            }
            allRentals = rentals
            render()
        }
    }

    /** Applies the search box to the loaded list and picks the right state. */
    private fun render() {
        val query = binding.historySearchInput.textValue()
        val shown = RentalSearch.filter(allRentals, query)
        adapter.submitList(shown)
        when {
            allRentals.isEmpty() -> {
                showState(R.drawable.ic_history, getString(R.string.history_empty_title), getString(R.string.history_empty_body))
            }

            shown.isEmpty() -> {
                showState(
                    R.drawable.ic_search,
                    getString(R.string.history_no_results_title, query.trim()),
                    getString(R.string.history_no_results_body),
                )
            }

            else -> {
                binding.historyState.root.isVisible = false
                binding.historyList.isVisible = true
            }
        }
    }

    private fun showState(
        icon: Int,
        title: String,
        body: String,
    ) {
        binding.historyState.stateIcon.setImageResource(icon)
        binding.historyState.stateTitle.text = title
        binding.historyState.stateBody.text = body
        binding.historyList.isVisible = false
        binding.historyState.root.isVisible = true
    }
}
