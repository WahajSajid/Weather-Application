package com.example.weatherapp

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.weatherapp.Backend.WeatherViewModel
import com.example.weatherapp.R
import com.example.weatherapp.WeatherScreen.changeBackgroundImage
import com.example.weatherapp.WeatherScreen.getDayPhase
import com.example.weatherapp.WeatherScreen.getGenericWeatherImage
import com.example.weatherapp.WeatherScreen.getWeatherImageForPhase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test


class WeatherScreenUtilitiesTest {

    //Tests for current day phase

    @Test
    fun `getDayPhase should return 'Night' for night hours`() {
        assertEquals("Night", getDayPhase(0))
        assertEquals("Night", getDayPhase(5))
        assertEquals("Night", getDayPhase(20))
        assertEquals("Night", getDayPhase(23))
    }

    @Test
    fun `getDayPhase should return 'Sunrise' for sunrise hours`() {
        assertEquals("Sunrise", getDayPhase(6))
        assertEquals("Sunrise", getDayPhase(7))
    }

    @Test
    fun `getDayPhase should return 'Day' for daytime hours`() {
        assertEquals("Day", getDayPhase(8))
        assertEquals("Day", getDayPhase(12))
        assertEquals("Day", getDayPhase(16))
    }

    @Test
    fun `getDayPhase should return 'Evening' for evening hours`() {
        assertEquals("Evening", getDayPhase(17))
        assertEquals("Evening", getDayPhase(19))
    }

    @Test
    fun `getDayPhase should return 'Unknown' for an invalid hour`() {
        assertEquals("Unknown", getDayPhase(24))
        assertEquals("Unknown", getDayPhase(-1))
    }


    //Tests for WeatherImage of other days
    @Test
    fun `getGenericWeatherImage should return correct drawable for known conditions`() {
        assertEquals(R.drawable.property_1_06_rainyday_light, getGenericWeatherImage("Rain"))
        assertEquals(R.drawable.property_1_07_mostly_cloud_light, getGenericWeatherImage("Clouds"))
        assertEquals(R.drawable.property_1_01_sun_light, getGenericWeatherImage("Clear"))
    }

    @Test
    fun `getGenericWeatherImage should return default drawable for unknown conditions`() {
        // Tests the 'else' case with an unknown weather condition
        assertEquals(R.drawable.property_1_01_sun_light, getGenericWeatherImage("Snow"))
        assertEquals(R.drawable.property_1_01_sun_light, getGenericWeatherImage("Fog"))
        assertEquals(R.drawable.property_1_01_sun_light, getGenericWeatherImage("Windy"))
    }


    //Tests for WeatherImage of current day phase

    @Test
    fun `getWeatherImageForPhase should return correct drawables for 'Day' phase`() {
        assertEquals(
            R.drawable.property_1_06_rainyday_light,
            getWeatherImageForPhase("Day", "Rain")
        )
        assertEquals(
            R.drawable.property_1_05_partial_cloudy_light,
            getWeatherImageForPhase("Day", "Clouds")
        )
        assertEquals(R.drawable.property_1_01_sun_light, getWeatherImageForPhase("Day", "Clear"))
        assertEquals(
            R.drawable.property_1_01_sun_light,
            getWeatherImageForPhase("Day", "UnknownCondition")
        )
    }

    @Test
    fun `getWeatherImageForPhase should return correct drawables for 'Night' phase`() {
        assertEquals(
            R.drawable.property_1_14_heavy_snowfall_light,
            getWeatherImageForPhase("Night", "Rain")
        )
        assertEquals(
            R.drawable.property_1_10_cloudy_night_light,
            getWeatherImageForPhase("Night", "Clouds")
        )
        assertEquals(
            R.drawable.property_1_09_half_moon_light,
            getWeatherImageForPhase("Night", "Clear")
        )
        assertEquals(
            R.drawable.property_1_09_half_moon_light,
            getWeatherImageForPhase("Night", "UnknownCondition")
        )
    }

    @Test
    fun `getWeatherImageForPhase should return correct drawables for 'Sunrise' phase`() {
        assertEquals(
            R.drawable.property_1_20_rain_light,
            getWeatherImageForPhase("Sunrise", "Rain")
        )
        assertEquals(
            R.drawable.property_1_11_mostly_cloudy_light,
            getWeatherImageForPhase("Sunrise", "Clouds")
        )
        assertEquals(
            R.drawable.property_1_03_sunrise_light,
            getWeatherImageForPhase("Sunrise", "Clear")
        )
        assertEquals(
            R.drawable.property_1_03_sunrise_light,
            getWeatherImageForPhase("Sunrise", "UnknownCondition")
        )
    }


    //Tests for the background image change
    @Test
    fun testBackgroundImageChange() = runTest{
        val weatherViewModel = WeatherViewModel()
        weatherViewModel.loadDummyData()

        assertEquals(R.drawable.cloudy, changeBackgroundImage("Clouds"))
        assertEquals(R.drawable.rainy, changeBackgroundImage("Rain"))
        assertEquals(R.drawable.sunny, changeBackgroundImage("Clear"))
    }




    @Test
    fun `getWeatherImageForPhase should return correct drawables for 'Evening' phase`() {
        assertEquals(
            R.drawable.property_1_06_rainyday_light,
            getWeatherImageForPhase("Evening", "Rain")
        )
        assertEquals(
            R.drawable.property_1_05_partial_cloudy_light,
            getWeatherImageForPhase("Evening", "Clouds")
        )
        assertEquals(
            R.drawable.property_1_02_sunset_light,
            getWeatherImageForPhase("Evening", "Clear")
        )
        assertEquals(
            R.drawable.property_1_02_sunset_light,
            getWeatherImageForPhase("Evening", "UnknownCondition")
        )
    }

    @Test
    fun `getWeatherImageForPhase should return default drawable for unknown phase`() {
        // Tests for the final 'else' case for the phase
        assertEquals(R.drawable.property_1_01_sun_light, getWeatherImageForPhase("Midday", "Clear"))
        assertEquals(
            R.drawable.property_1_01_sun_light,
            getWeatherImageForPhase("RandomPhase", "Rain")
        )
    }
}
