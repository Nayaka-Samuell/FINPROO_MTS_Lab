package com.karflex.app.home.myrental

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.ImageLoader
import com.karflex.app.R
import com.karflex.app.core.util.Formatters
import com.karflex.app.data.model.RentalWithVehicle
import com.karflex.app.databinding.ItemMyRentalBinding
import com.karflex.app.databinding.ViewVehicleThumbnailBinding

/** Active rental cards with Update and Cancel actions (US-07). */
class MyRentalAdapter(
    private val imageLoader: ImageLoader,
    private val onUpdate: (RentalWithVehicle) -> Unit,
    private val onCancel: (RentalWithVehicle) -> Unit,
) : ListAdapter<RentalWithVehicle, MyRentalAdapter.ViewHolder>(RentalDiff) {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ) = ViewHolder(ItemMyRentalBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int,
    ) = holder.bind(getItem(position))

    inner class ViewHolder(
        private val binding: ItemMyRentalBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(rental: RentalWithVehicle) {
            val resources = binding.root.resources
            binding.rentalName.text = rental.vehicle.modelName
            binding.rentalBrand.text = rental.vehicle.brand
            binding.rentalDates.text =
                resources.getString(
                    R.string.rental_date_range,
                    Formatters.date(rental.startDate),
                    Formatters.date(rental.lastDay),
                )
            binding.rentalDuration.text =
                resources.getQuantityString(R.plurals.rental_duration_days, rental.durationDays, rental.durationDays)
            binding.rentalThumbnail.bind(rental, imageLoader)
            binding.rentalUpdateButton.setOnClickListener { onUpdate(rental) }
            binding.rentalCancelButton.setOnClickListener { onCancel(rental) }
        }
    }
}

/** Shared by My Rental and Rental History cards. */
internal fun ViewVehicleThumbnailBinding.bind(
    rental: RentalWithVehicle,
    imageLoader: ImageLoader,
) {
    thumbnailPlaceholderIcon.setImageResource(
        if (rental.vehicle.isMotorcycle) R.drawable.ic_two_wheeler else R.drawable.ic_directions_car,
    )
    thumbnailImage.contentDescription = rental.vehicle.modelName
    thumbnailImage.setImageUrl(rental.vehicle.image, imageLoader)
}

internal object RentalDiff : DiffUtil.ItemCallback<RentalWithVehicle>() {
    override fun areItemsTheSame(
        oldItem: RentalWithVehicle,
        newItem: RentalWithVehicle,
    ) = oldItem.rentalId == newItem.rentalId

    override fun areContentsTheSame(
        oldItem: RentalWithVehicle,
        newItem: RentalWithVehicle,
    ) = oldItem == newItem
}
