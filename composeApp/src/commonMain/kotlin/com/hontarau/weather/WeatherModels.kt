package com.hontarau.weather

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    val weather: List<WeatherInfo> = emptyList(),
    val main: MainInfo = MainInfo(),
    val wind: WindInfo = WindInfo(),
    val name: String = ""
)

@Serializable
data class WeatherInfo(
    val id: Int = 0,
    val main: String = "",
    val description: String = "",
    val icon: String = ""
)

@Serializable
data class MainInfo(
    val temp: Double = 0.0,
    val humidity: Int = 0,
    @SerialName("feels_like")
    val feelsLike: Double = 0.0
)

@Serializable
data class WindInfo(
    val speed: Double = 0.0
)
