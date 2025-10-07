package com.india.weatherapp_nafisa.data.remote.api


import com.india.weatherapp_nafisa.data.model.WeatherResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface WeatherApiService {

    @GET("fivedaysforcast")
    suspend fun getFiveDayForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("lang") language: String = "EN",
        @Header("x-rapidapi-key") apiKey: String,
        @Header("x-rapidapi-host") apiHost: String = "open-weather13.p.rapidapi.com"
    ): Response<WeatherResponse>
}