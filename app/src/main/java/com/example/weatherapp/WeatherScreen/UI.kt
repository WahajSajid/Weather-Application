package com.example.weatherapp.WeatherScreen


import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherapp.R
import com.example.weatherapp.ui.theme.WeatherAppTheme
import kotlinx.coroutines.NonCancellable.isActive
import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresPermission
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalGraphicsContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.weatherapp.Backend.DailyWeather
import com.example.weatherapp.Backend.WeatherViewModel
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.util.Calendar


//Composable function to fetch the user location
@SuppressLint("MissingPermission")
@Composable
fun FetchWeatherByLocation(stateViewModel: WeatherViewModel = viewModel()) {
    val context = LocalContext.current
    val activity = context as Activity
    val viewModel: WeatherViewModel = viewModel()

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }


    val enableLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // User enabled location, now fetch location
            fetchLocation(fusedLocationClient, viewModel)
        }
    }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fine = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarse = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (fine || coarse) {
            checkLocationEnabledAndFetch(
                fusedLocationClient,
                viewModel,
                activity,
                enableLocationLauncher
            )
        } else {
            Toast.makeText(context, "Location permission is required.", Toast.LENGTH_LONG).show()
        }
    }

    // Trigger check on launch
    LaunchedEffect(Unit) {
        val fineGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            checkLocationEnabledAndFetch(
                fusedLocationClient,
                viewModel,
                activity,
                enableLocationLauncher
            )
        }
    }
}


// Function to check if device location is enabled
@SuppressLint("MissingPermission")
fun checkLocationEnabledAndFetch(
    fusedLocationClient: FusedLocationProviderClient,
    viewModel: WeatherViewModel,
    activity: Activity,
    enableLocationLauncher: ActivityResultLauncher<IntentSenderRequest>
) {
    val context = activity.applicationContext

    val locationRequest = LocationRequest.create().apply {
        priority = Priority.PRIORITY_HIGH_ACCURACY
    }

    val builder = LocationSettingsRequest.Builder()
        .addLocationRequest(locationRequest)
        .setAlwaysShow(true)

    val settingsClient = LocationServices.getSettingsClient(context)
    val task = settingsClient.checkLocationSettings(builder.build())

    task.addOnSuccessListener {
        //Fetch the location, as the location is ON
        fetchLocation(fusedLocationClient, viewModel)
    }

    task.addOnCanceledListener {
        Toast.makeText(context, "Location is required", Toast.LENGTH_SHORT).show()
    }

    task.addOnFailureListener { exception ->
        if (exception is ResolvableApiException) {
            try {
                val intentSenderRequest =
                    IntentSenderRequest.Builder(exception.resolution).build()
                // Launch location enable dialog
                enableLocationLauncher.launch(intentSenderRequest)

            } catch (sendEx: Exception) {
                Toast.makeText(context, "Unable to enable location", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Location is required", Toast.LENGTH_SHORT).show()
        }
    }
}


//Function to fetch the location of the user
@RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
fun fetchLocation(
    fusedLocationClient: FusedLocationProviderClient,
    viewModel: WeatherViewModel
) {
    val cancellationTokenSource = CancellationTokenSource()
    fusedLocationClient.getCurrentLocation(
        Priority.PRIORITY_HIGH_ACCURACY,
        cancellationTokenSource.token
    ).addOnSuccessListener { location ->
        location?.let {
            Log.d("Location Longitude", it.longitude.toString())
            Log.d("Location Latitude", it.latitude.toString())
            viewModel.fetchWeather(it.latitude, it.longitude)
        }
    }
}

//Function to define the phase of the current day
fun getDayPhase(hour: Int): String {
    return when (hour) {
        in 0..5 -> "Night"
        in 6..7 -> "Sunrise"
        in 8..16 -> "Day"
        in 17..19 -> "Evening"
        in 20..23 -> "Night"
        else -> "Unknown"
    }
}

//Main Screen
@SuppressLint("MissingPermission")
@Composable
fun WeatherForecastScreen(
    modifier: Modifier = Modifier
) {
    val viewModel: WeatherViewModel = viewModel()
    //Fetching Weather by location
    FetchWeatherByLocation()


    val forecastData by viewModel.forecast.collectAsState()
    val dummyData = viewModel.loadDummyData()
    Log.d("===Data Check===", forecastData.size.toString())


    //Get the current hour of the day
    val calendar = Calendar.getInstance()
    val hour = calendar.get(Calendar.HOUR_OF_DAY) // 0-23


    var currentDay by rememberSaveable { mutableStateOf("") }

    if (forecastData.isNotEmpty()) {
        currentDay = forecastData[0].condition
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Background image
        Image(
            painter = painterResource(changeBackgroundImage(currentDay)),
            contentDescription = "Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Dim overlay to improve text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x33000000),
                            Color(0x55000000)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 32.dp, bottom = 24.dp)
        ) {
            // Title
            Text(
                text = "5 Day Forcast",
                color = Color.White,
                fontSize = 18.sp,
                fontFamily = PoppinsBold,
                modifier = Modifier.padding(start = 20.dp, bottom = 12.dp)
            )


            HorizontalDivider(
                modifier = Modifier
                    .padding(bottom = 20.dp)
                    .background(color = Color.Gray)
                    .fillMaxWidth(),
                thickness = DividerDefaults.Thickness, color = Color.LightGray
            )




            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = 12.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                itemsIndexed(forecastData.ifEmpty { dummyData }) { index, item ->
                    ForecastCard(item, hour, index = index)
                }
            }
        }
    }
}

@Composable
fun ForecastCard(item: DailyWeather, currentHour: Int, index: Int) {
    Card(
        elevation = CardDefaults.cardElevation(8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardColors(
            containerColor = Color.White,
            contentColor = Color.Black,
            disabledContentColor = Color.Black,
            disabledContainerColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(horizontal = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(
                        text = item.day,
                        fontSize = 16.sp,
                        fontFamily = PoppinsSemiBold,
                        color = Color(0xFF0E1720)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Weather Icon
                    Image(
                        painter = painterResource(
                            id = when (index) {
                                0 -> {
                                    val phaseOfTheDay = getDayPhase(currentHour)
                                    getWeatherImageForPhase(phaseOfTheDay, item.condition)
                                }

                                else -> getGenericWeatherImage(item.condition)
                            }
                        ),
                        contentDescription = "Weather condition icon", // Improved for accessibility
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape) // Keeps the circular shape
                    )
                }
            }

            // Temperature on the right
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = if (item.temp == 0.0) "--" else "${item.temp.toInt()}",
                    fontSize = 36.sp,
                    fontFamily = PoppinsBold,
                    color = Color(0xFF0E1720)
                )
                Text(
                    text = "°",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0E1720),
                    modifier = Modifier.offset(x = (-4).dp, y = (-8).dp)
                )
            }
        }
    }
}


//helper function to change the background image
fun changeBackgroundImage(condition: String): Int {
    return when (condition) {
        "Rain" -> R.drawable.rainy
        "Clear" -> R.drawable.sunny
        "Clouds" -> R.drawable.cloudy
        else -> R.drawable.sunny
    }
}

// Helper function for the generic case, for the other days
@DrawableRes
fun getGenericWeatherImage(condition: String): Int {
    return when (condition) {
        "Rain" -> R.drawable.property_1_06_rainyday_light
        "Clouds" -> R.drawable.property_1_07_mostly_cloud_light
        "Clear" -> R.drawable.property_1_01_sun_light
        else -> R.drawable.property_1_01_sun_light
    }
}


// Helper function to determine the image based on the phase of the day and condition
@DrawableRes
fun getWeatherImageForPhase(phase: String, condition: String): Int {
    return when (phase) {
        "Night" -> when (condition) {
            "Rain" -> R.drawable.property_1_14_heavy_snowfall_light
            "Clouds" -> R.drawable.property_1_10_cloudy_night_light
            "Clear" -> R.drawable.property_1_09_half_moon_light
            else -> R.drawable.property_1_09_half_moon_light
        }

        "Sunrise" -> when (condition) {
            "Rain" -> R.drawable.property_1_20_rain_light
            "Clouds" -> R.drawable.property_1_11_mostly_cloudy_light
            "Clear" -> R.drawable.property_1_03_sunrise_light
            else -> R.drawable.property_1_03_sunrise_light
        }

        "Day" -> when (condition) {
            "Rain" -> R.drawable.property_1_06_rainyday_light
            "Clouds" -> R.drawable.property_1_05_partial_cloudy_light
            "Clear" -> R.drawable.property_1_01_sun_light
            else -> R.drawable.property_1_01_sun_light
        }

        "Evening" -> when (condition) {
            "Rain" -> R.drawable.property_1_06_rainyday_light
            "Clouds" -> R.drawable.property_1_05_partial_cloudy_light
            "Clear" -> R.drawable.property_1_02_sunset_light
            else -> R.drawable.property_1_02_sunset_light
        }

        else -> R.drawable.property_1_01_sun_light
    }
}

//@Preview(showBackground = true, widthDp = 360, heightDp = 800)
//@Composable
//fun PreviewWeatherForecast() {
//    WeatherAppTheme {
//        WeatherForecastScreen()
//    }
//}

