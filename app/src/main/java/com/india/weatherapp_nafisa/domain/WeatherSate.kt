package com.india.weatherapp_nafisa.domain

import com.india.weatherapp_nafisa.data.model.WeatherResponse

sealed class WeatherState {
    object Loading : WeatherState()
    data class Success(val data: WeatherResponse) : WeatherState()
    data class Error(val message: String) : WeatherState()
}