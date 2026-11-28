package com.example.carrentapp.presentation.cars

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.carrentapp.R
import com.example.carrentapp.databinding.ItemCarBinding
import com.example.carrentapp.databinding.ItemSectionHeaderBinding
import com.example.carrentapp.domain.model.Car
import com.example.carrentapp.domain.model.CarListItem
import com.example.carrentapp.domain.model.CarSection

class CarsAdapter(
    private val onCarClick: (Car) -> Unit
) : ListAdapter<CarListItem, RecyclerView.ViewHolder>(DiffCallback) {

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is CarListItem.Header -> TYPE_HEADER
        is CarListItem.CarRow -> TYPE_CAR
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderViewHolder(ItemSectionHeaderBinding.inflate(inflater, parent, false))
            TYPE_CAR -> CarViewHolder(ItemCarBinding.inflate(inflater, parent, false), onCarClick)
            else -> error("Unknown viewType $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is CarListItem.Header -> (holder as HeaderViewHolder).bind(item.section)
            is CarListItem.CarRow -> (holder as CarViewHolder).bind(item.car)
        }
    }

    private class HeaderViewHolder(
        private val binding: ItemSectionHeaderBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(section: CarSection) {
            val context = binding.root.context
            binding.title.text = when (section) {
                CarSection.ELECTRIC -> context.getString(R.string.cars_section_electric)
                CarSection.FUEL -> context.getString(R.string.cars_section_fuel)
            }
        }
    }

    private class CarViewHolder(
        private val binding: ItemCarBinding,
        private val onCarClick: (Car) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(car: Car) = with(binding) {
            val context = root.context

            model.text = car.model
            price.text = context.getString(R.string.car_price_per_minute, car.pricePerMinute)

            Glide.with(image)
                .load(car.imageUrl)
                .placeholder(R.drawable.ic_car)
                .error(R.drawable.ic_car)
                .centerCrop()
                .into(image)

            root.setOnClickListener { onCarClick(car) }
        }
    }

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_CAR = 1

        val DiffCallback = object : DiffUtil.ItemCallback<CarListItem>() {
            override fun areItemsTheSame(oldItem: CarListItem, newItem: CarListItem): Boolean = when {
                oldItem is CarListItem.Header && newItem is CarListItem.Header ->
                    oldItem.section == newItem.section
                oldItem is CarListItem.CarRow && newItem is CarListItem.CarRow ->
                    oldItem.car.id == newItem.car.id
                else -> false
            }

            override fun areContentsTheSame(oldItem: CarListItem, newItem: CarListItem): Boolean =
                oldItem == newItem
        }
    }
}
