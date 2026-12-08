package com.karflex.app.home.browse

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.ImageLoader
import com.karflex.app.R
import com.karflex.app.core.util.Formatters
import com.karflex.app.data.model.BrowseVehicle
import com.karflex.app.data.model.Vehicle
import com.karflex.app.databinding.ItemVehicleBinding

/** Vehicle cards for Browse. A rented-out vehicle gets the solid red card from docs/DESIGN.md. */
class VehicleAdapter(
    private val imageLoader: ImageLoader,
    private val onVehicleClick: (Vehicle) -> Unit,
) : ListAdapter<BrowseVehicle, VehicleAdapter.ViewHolder>(Diff) {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ) = ViewHolder(ItemVehicleBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int,
    ) = holder.bind(getItem(position))

    inner class ViewHolder(
        private val binding: ItemVehicleBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: BrowseVehicle) {
            val vehicle = item.vehicle
            val context = binding.root.context

            fun color(id: Int) = ContextCompat.getColor(context, id)

            binding.vehicleName.text = vehicle.modelName
            binding.vehicleBrand.text = vehicle.brand
            binding.vehicleTransmissionChip.text = vehicle.transmission
            binding.vehicleTypeChip.text = vehicle.type
            binding.vehiclePrice.text = Formatters.rupiah(vehicle.pricePerDay)

            binding.vehicleImagePlaceholderIcon.setImageResource(
                if (vehicle.isMotorcycle) R.drawable.ic_two_wheeler else R.drawable.ic_directions_car,
            )
            binding.vehicleImage.contentDescription = vehicle.modelName
            binding.vehicleImage.setImageUrl(vehicle.image, imageLoader)

            // Rented state: red background + white text + "Rented out" label, so it is not color-only.
            binding.vehicleCard.setOnClickListener { onVehicleClick(vehicle) }

            val rented = item.isRentedOut
            binding.vehicleRentedLabel.isVisible = rented
            binding.vehicleCard.setCardBackgroundColor(color(if (rented) R.color.rented else R.color.surface))
            binding.vehicleCard.strokeColor = color(if (rented) R.color.rented else R.color.divider)
            val primaryText = color(if (rented) R.color.on_rented else R.color.text_primary)
            val secondaryText = color(if (rented) R.color.on_rented else R.color.text_secondary)
            binding.vehicleName.setTextColor(primaryText)
            binding.vehiclePrice.setTextColor(primaryText)
            binding.vehicleBrand.setTextColor(secondaryText)
            binding.vehiclePriceSuffix.setTextColor(secondaryText)
        }
    }

    private object Diff : DiffUtil.ItemCallback<BrowseVehicle>() {
        override fun areItemsTheSame(
            oldItem: BrowseVehicle,
            newItem: BrowseVehicle,
        ) = oldItem.vehicle.id == newItem.vehicle.id

        override fun areContentsTheSame(
            oldItem: BrowseVehicle,
            newItem: BrowseVehicle,
        ) = oldItem == newItem
    }
}
