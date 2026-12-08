package com.karflex.app.history

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.widget.TextViewCompat
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.ImageLoader
import com.karflex.app.R
import com.karflex.app.core.util.Formatters
import com.karflex.app.data.db.DbContract
import com.karflex.app.data.model.RentalWithVehicle
import com.karflex.app.databinding.ItemHistoryBinding
import com.karflex.app.home.myrental.RentalDiff
import com.karflex.app.home.myrental.bind

/** Rental History rows (US-09). Status is shown as text plus a colored dot: Active green, Completed gray. */
class HistoryAdapter(
    private val imageLoader: ImageLoader,
) : ListAdapter<RentalWithVehicle, HistoryAdapter.ViewHolder>(RentalDiff) {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ) = ViewHolder(ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int,
    ) = holder.bind(getItem(position))

    inner class ViewHolder(
        private val binding: ItemHistoryBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(rental: RentalWithVehicle) {
            val context = binding.root.context
            val resources = context.resources
            binding.historyName.text = rental.vehicle.modelName
            binding.historyBrand.text = rental.vehicle.brand
            binding.historyDates.text =
                resources.getString(
                    R.string.rental_date_range,
                    Formatters.date(rental.startDate),
                    Formatters.date(rental.lastDay),
                )
            binding.historyDuration.text =
                resources.getQuantityString(R.plurals.rental_duration_days, rental.durationDays, rental.durationDays)
            binding.historyThumbnail.bind(rental, imageLoader)

            val active = rental.status == DbContract.Rentals.STATUS_ACTIVE
            val color = ContextCompat.getColor(context, if (active) R.color.status_active else R.color.status_completed)
            binding.historyStatus.setText(if (active) R.string.status_active else R.string.status_completed)
            binding.historyStatus.setTextColor(color)
            TextViewCompat.setCompoundDrawableTintList(binding.historyStatus, ColorStateList.valueOf(color))
        }
    }
}
