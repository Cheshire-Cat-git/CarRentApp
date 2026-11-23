package com.example.carrentapp.presentation.cars

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.carrentapp.R
import com.example.carrentapp.data.model.Car
import com.example.carrentapp.data.model.CarListItem
import com.example.carrentapp.data.model.CarSection
import com.example.carrentapp.databinding.ItemCarBinding
import com.example.carrentapp.databinding.ItemSectionHeaderBinding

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
            else -> CarViewHolder(ItemCarBinding.inflate(inflater, parent, false), onCarClick)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is CarListItem.Header -> (holder as HeaderViewHolder).bind(item)
            is CarListItem.CarRow -> (holder as CarViewHolder).bind(item.car)
        }
    }

    class HeaderViewHolder(
        private val binding: ItemSectionHeaderBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CarListItem.Header) {
            binding.title.setText(
                when (item.section) {
                    CarSection.ELECTRIC -> R.string.cars_section_electric
                    CarSection.FUEL -> R.string.cars_section_fuel
                }
            )
        }
    }

    class CarViewHolder(
        private val binding: ItemCarBinding,
        private val onCarClick: (Car) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(car: Car) {
            binding.model.text = car.model
            binding.price.text =
                binding.root.context.getString(R.string.car_price_per_minute, car.pricePerMinute)

            Glide.with(binding.image)
                .load(car.imageUrl)
                .placeholder(R.drawable.ic_car)
                .error(R.drawable.ic_car)
                .centerCrop()
                .into(binding.image)

            binding.root.setOnClickListener { onCarClick(car) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<CarListItem>() {
        override fun areItemsTheSame(old: CarListItem, new: CarListItem) = when {
            old is CarListItem.Header && new is CarListItem.Header -> old.section == new.section
            old is CarListItem.CarRow && new is CarListItem.CarRow -> old.car.id == new.car.id
            else -> false
        }

        override fun areContentsTheSame(old: CarListItem, new: CarListItem) = old == new
    }

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_CAR = 1
    }
}