package com.india.weatherapp_nafisa

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.india.weatherapp_nafisa.domain.WeatherRepository
import com.india.weatherapp_nafisa.domain.WeatherState
import dagger.Lazy
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherRepository: Lazy<WeatherRepository>
) :
    ViewModel() {


    private val _weatherState = MutableLiveData<WeatherState>()
    val weatherState: LiveData<WeatherState> = _weatherState

    fun fetchWeather(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            _weatherState.value = WeatherState.Loading
            try {
                val response = weatherRepository.get().getFiveDayForecast(latitude, longitude)
                if (response.isSuccessful && response.body() != null) {
                    _weatherState.value = WeatherState.Success(response.body()!!)
                } else {
                    _weatherState.value = WeatherState.Error("Failed to fetch weather data")
                }
            } catch (e: Exception) {
                _weatherState.value = WeatherState.Error(e.message ?: "Unknown error occurred")
            }
        }
    }
}