package com.hontarau.weather

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.russhwolf.settings.Settings
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val jsonParser = Json { ignoreUnknownKeys = true }

@Composable
fun App() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            WeatherScreen()
        }
    }
}

@Composable
fun WeatherScreen() {
    var city by remember { mutableStateOf("") }
    var weather by remember { mutableStateOf<WeatherResponse?>(null) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val api = remember { WeatherApi() }
    val settings = remember { Settings() }

    LaunchedEffect(Unit) {
        val cached = settings.getStringOrNull("cached_weather")
        if (cached != null) {
            try {
                weather = jsonParser.decodeFromString<WeatherResponse>(cached)
                city = settings.getStringOrNull("cached_city") ?: ""
            } catch (_: Exception) { }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Weather App",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("City name") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    if (city.isNotBlank()) {
                        loading = true
                        errorMsg = ""
                        scope.launch {
                            try {
                                val result = api.getWeather(city.trim())
                                weather = result
                                settings.putString("cached_weather", jsonParser.encodeToString(result))
                                settings.putString("cached_city", city.trim())
                            } catch (e: Exception) {
                                errorMsg = e.message ?: "Unknown error"
                            }
                            loading = false
                        }
                    }
                },
                enabled = !loading
            ) {
                Text("Search")
            }
        }

        Spacer(Modifier.height(16.dp))

        if (loading) {
            CircularProgressIndicator()
        }

        if (errorMsg.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    errorMsg,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        weather?.let { w ->
            WeatherCard(w)
        }
    }
}

@Composable
fun WeatherCard(w: WeatherResponse) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                w.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))

            val desc = w.weather.firstOrNull()?.description ?: "N/A"
            val icon = getWeatherEmoji(w.weather.firstOrNull()?.main ?: "")

            Text(
                "$icon $desc",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))

            Text(
                "${w.main.temp}°C",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text("Feels like: ${w.main.feelsLike}°C")

            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Humidity", style = MaterialTheme.typography.labelMedium)
                    Text("${w.main.humidity}%", style = MaterialTheme.typography.bodyLarge)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Wind speed", style = MaterialTheme.typography.labelMedium)
                    Text("${w.wind.speed} m/s", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

fun getWeatherEmoji(main: String): String {
    return when (main.lowercase()) {
        "clear" -> "\u2600\uFE0F"
        "clouds" -> "\u2601\uFE0F"
        "rain", "drizzle" -> "\uD83C\uDF27\uFE0F"
        "thunderstorm" -> "\u26C8\uFE0F"
        "snow" -> "\u2744\uFE0F"
        "mist", "fog", "haze" -> "\uD83C\uDF2B\uFE0F"
        else -> "\uD83C\uDF24\uFE0F"
    }
}
