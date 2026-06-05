package com.pasajero.app.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pasajero.app.data.model.Driver
import com.pasajero.app.databinding.ItemDriverBinding
import com.pasajero.app.util.clpFormat
import com.pasajero.app.util.formatKm

/** Lists simulated nearby drivers with single-selection highlighting. */
class DriverAdapter(
    private val onClick: (Driver) -> Unit
) : ListAdapter<Driver, DriverAdapter.DriverVH>(DIFF) {

    private var selectedId: String? = null

    fun setSelected(id: String?) {
        val old = selectedId
        selectedId = id
        notifyItemRangeChanged(0, itemCount)
        if (old != id) { /* visuals refreshed above */ }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DriverVH {
        val binding = ItemDriverBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DriverVH(binding)
    }

    override fun onBindViewHolder(holder: DriverVH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class DriverVH(private val binding: ItemDriverBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(driver: Driver) {
            binding.tvDriverName.text = driver.name
            binding.tvDriverMeta.text =
                "${driver.rating} · ${driver.vehicleModel} · ${driver.vehicleType.label}"
            binding.tvDriverPrice.text = driver.priceClp.clpFormat()
            binding.tvDriverEta.text = "${driver.etaMinutes} min · ${driver.distanceKm.formatKm()} km"
            binding.driverCard.isChecked = driver.id == selectedId
            binding.root.setOnClickListener { onClick(driver) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Driver>() {
            override fun areItemsTheSame(a: Driver, b: Driver) = a.id == b.id
            override fun areContentsTheSame(a: Driver, b: Driver) = a == b
        }
    }
}
