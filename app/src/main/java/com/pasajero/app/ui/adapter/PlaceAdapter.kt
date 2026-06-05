package com.pasajero.app.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pasajero.app.R
import com.pasajero.app.data.model.Place
import com.pasajero.app.data.model.PlaceType
import com.pasajero.app.databinding.ItemPlaceBinding

/** Renders search results, quick-access and recent places. */
class PlaceAdapter(
    private val onClick: (Place) -> Unit
) : ListAdapter<Place, PlaceAdapter.PlaceVH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlaceVH {
        val binding = ItemPlaceBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PlaceVH(binding)
    }

    override fun onBindViewHolder(holder: PlaceVH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PlaceVH(private val binding: ItemPlaceBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(place: Place) {
            binding.tvPlaceTitle.text = place.title
            binding.tvPlaceSubtitle.text = place.subtitle
            binding.ivPlaceIcon.setImageResource(iconFor(place.type))
            binding.root.setOnClickListener { onClick(place) }
        }

        private fun iconFor(type: PlaceType): Int = when (type) {
            PlaceType.HOME -> R.drawable.ic_home
            PlaceType.WORK -> R.drawable.ic_work
            PlaceType.RECENT -> R.drawable.ic_clock
            PlaceType.FAVORITE -> R.drawable.ic_star
            PlaceType.SEARCH -> R.drawable.ic_marker
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Place>() {
            override fun areItemsTheSame(a: Place, b: Place) = a.id == b.id
            override fun areContentsTheSame(a: Place, b: Place) = a == b
        }
    }
}
