package com.india.weatherapp_nafisa

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.india.weatherapp_nafisa.data.model.WeatherData
import com.india.weatherapp_nafisa.databinding.ItemWeatherBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WeatherAdapter : ListAdapter<WeatherData, WeatherAdapter.WeatherViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WeatherViewHolder {
        val binding = ItemWeatherBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return WeatherViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WeatherViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class WeatherViewHolder(private val binding: ItemWeatherBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(weather: WeatherData) {
            val dateFormat = SimpleDateFormat("EEE, MMM dd HH:mm", Locale.getDefault())
            val date = Date(weather.dt * 1000)

            binding.textDateTime.text = dateFormat.format(date)
            binding.textTemperature.text = "${weather.main.temp.toInt()}°C"
            binding.textDescription.text = weather.weather.firstOrNull()?.description ?: ""
            binding.textHumidity.text = "Humidity: ${weather.main.humidity}%"
            binding.textWind.text = "Wind: ${weather.wind.speed} m/s"
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<WeatherData>() {
        override fun areItemsTheSame(oldItem: WeatherData, newItem: WeatherData): Boolean {
            return oldItem.dt == newItem.dt
        }

        override fun areContentsTheSame(oldItem: WeatherData, newItem: WeatherData): Boolean {
            return oldItem == newItem
        }
    }
}