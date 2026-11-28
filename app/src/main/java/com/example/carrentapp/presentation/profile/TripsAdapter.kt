package com.example.carrentapp.presentation.profile

import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.carrentapp.R
import com.example.carrentapp.databinding.ItemTripBinding
import com.example.carrentapp.domain.model.Trip

class TripsAdapter : ListAdapter<Trip, TripsAdapter.TripViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TripViewHolder =
        TripViewHolder(ItemTripBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: TripViewHolder, position: Int) =
        holder.bind(getItem(position))

    class TripViewHolder(
        private val binding: ItemTripBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(trip: Trip) {
            val context = binding.root.context

            binding.carModel.text = trip.carModel
            binding.date.text = DateUtils.formatDateTime(
                context,
                trip.startedAt,
                DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_MONTH
            )

            val minutes = ((trip.finishedAt - trip.startedAt) / 60_000).coerceAtLeast(1)
            binding.duration.text = context.getString(R.string.trip_duration_min, minutes)
            binding.cost.text = context.getString(R.string.trip_cost, trip.cost)
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Trip>() {
        override fun areItemsTheSame(old: Trip, new: Trip) = old.id == new.id
        override fun areContentsTheSame(old: Trip, new: Trip) = old == new
    }
}
