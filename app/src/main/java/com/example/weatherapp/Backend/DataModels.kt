package com.example.weatherapp.Backend

data class ForecastResponse(
    val list: List<WeatherItem>
)

data class WeatherItem(
    val dt_txt: String,
    val main: Main,
    val weather: List<WeatherDescription>
)

data class Main(val temp: Double)

data class WeatherDescription(val main: String)
