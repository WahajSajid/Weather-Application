package com.example.weatherapp.Backend

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.time.Duration.Companion.days

data class DailyWeather(
    val day: String,
    val temp: Double,
    val condition: String
)

class WeatherViewModel : ViewModel() {

    //Load Dummy Data, if the actual data has not been retrieved
    private val _weatherData = loadDummyData().toMutableStateList()
    var weatherData = _weatherData

    //States for the alert dialog
    private val _alertDialogTextHeading = mutableStateOf("")
    var alertDialogTextHeading = _alertDialogTextHeading

    private val _alertDialogText = mutableStateOf("")
    var alertDialogText = _alertDialogText

    private val _alertDialogButtonText = mutableStateOf("")
    var alertDialogButtonText = _alertDialogButtonText

    private val _alertDialogState = mutableStateOf(false)
    var alertDialogState = _alertDialogState

    private val _giveAccessButtonClicked = mutableStateOf(false)
    var giveAccessButtonClicked = _giveAccessButtonClicked

    private val _enabledButtonClicked = mutableStateOf(false)
    var enabledButtonClicked = _enabledButtonClicked


    private val _forecast = MutableStateFlow<List<DailyWeather>>(emptyList())
    val forecast = _forecast.asStateFlow()

    fun fetchWeather(lat: Double, lon: Double) {
        viewModelScope.launch {
            try {
                val forecastData = async { RetrofitInstance.api.getFiveDayForecast(lat, lon) }

                val forecastResponse = forecastData.await()

                // 1. Process current day's weather (real-time)
                val today = Calendar.getInstance()
                val dayName = SimpleDateFormat("EEEE", Locale.getDefault()).format(today.time)
                val currentDayData = forecastResponse.list[0]
                val currentDayWeather = DailyWeather(
                    day = dayName,
                    temp = currentDayData.main.temp,
                    condition = currentDayData.weather.firstOrNull()?.main ?: "Unknown"
                )

                // 2. Process the forecast for the next 4 days
                // Group forecast entries by day, excluding today
                val todayDateString =
                    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val groupedByDay = forecastResponse.list.groupBy { it.dt_txt.substringBefore(" ") }
                    .filterKeys { it != todayDateString }

                val forecastList = groupedByDay.map { (dateString, entries) ->
                    val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        .parse(dateString) ?: Date()
                    val nextDayName = SimpleDateFormat("EEEE", Locale.getDefault()).format(date)

                    // Calculate average temperature for the day
                    val avgTemp = entries.map { it.main.temp }.average()

                    // Find the most frequent weather condition for the day
                    val dominantCondition = entries
                        .map { it.weather.firstOrNull()?.main ?: "Clear" }
                        .groupingBy { it }
                        .eachCount()
                        .maxByOrNull { it.value }?.key ?: "Unknown"

                    DailyWeather(
                        day = nextDayName,
                        temp = avgTemp,
                        condition = dominantCondition
                    )
                }

                // 3. Combine current day and forecast, and update the state
                val finalWeatherList = mutableListOf(currentDayWeather)
                finalWeatherList.addAll(forecastList.take(4)) // Add the next 4 days

                _forecast.value = finalWeatherList
                Log.d("Data Size: ", _forecast.value.size.toString())

            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("==Data Fetch Error==: ", e.message.toString())
            }
        }
    }


    //Function to load the dummy data
    fun loadDummyData(): List<DailyWeather> {
        val data = listOf(
            DailyWeather(day = "Monday", temp = 0.0, condition = "Clear"),
            DailyWeather(day = "Tuesday", temp = 0.0, condition = "Clear"),
            DailyWeather(day = "Wednesday", temp = 0.0, condition = "Clear"),
            DailyWeather(day = "Thursday", temp = 0.0, condition = "Clear"),
            DailyWeather(day = "Friday", temp = 0.0, condition = "Clear"),
        )
        return data
    }
}