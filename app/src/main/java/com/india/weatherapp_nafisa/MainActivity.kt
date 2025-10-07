package com.india.weatherapp_nafisa

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.india.weatherapp_nafisa.databinding.ActivityMainBinding
import com.india.weatherapp_nafisa.domain.WeatherState
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: WeatherViewModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var weatherAdapter: WeatherAdapter

    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true -> {
                getCurrentLocationAndFetchWeather()
            }
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true -> {
                getCurrentLocationAndFetchWeather()
            }
            else -> {
                Toast.makeText(
                    this,
                    "Location permission is required to show weather",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        viewModel = ViewModelProvider(this)[WeatherViewModel::class.java]

        setupRecyclerView()
        setupObservers()
        checkLocationPermissionAndFetchWeather()

        binding.swipeRefresh.setOnRefreshListener {
            checkLocationPermissionAndFetchWeather()
        }
    }

    private fun setupRecyclerView() {
        weatherAdapter = WeatherAdapter()
        binding.recyclerViewWeather.apply {
            adapter = weatherAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    private fun setupObservers() {
        viewModel.weatherState.observe(this) { state ->
            binding.swipeRefresh.isRefreshing = false
            when (state) {
                is WeatherState.Loading -> {
                    binding.progressBar.visibility = android.view.View.VISIBLE
                    binding.textError.visibility = android.view.View.GONE
                }
                is WeatherState.Success -> {
                    binding.progressBar.visibility = android.view.View.GONE
                    binding.textError.visibility = android.view.View.GONE
                    binding.textCity.text = state.data.city.name
                    binding.textCountry.text = state.data.city.country
                    weatherAdapter.submitList(state.data.list)
                }
                is WeatherState.Error -> {
                    binding.progressBar.visibility = android.view.View.GONE
                    binding.textError.visibility = android.view.View.VISIBLE
                    binding.textError.text = state.message
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun checkLocationPermissionAndFetchWeather() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                getCurrentLocationAndFetchWeather()
            }
            else -> {
                locationPermissionRequest.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    private fun getCurrentLocationAndFetchWeather() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            CancellationTokenSource().token
        ).addOnSuccessListener { location: Location? ->
            if (location != null) {
                viewModel.fetchWeather(location.latitude, location.longitude)
            } else {
                Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Error getting location: ${it.message}", Toast.LENGTH_LONG).show()
        }
    }
}