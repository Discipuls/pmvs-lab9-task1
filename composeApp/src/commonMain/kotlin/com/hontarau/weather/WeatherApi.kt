package com.hontarau.weather

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class WeatherApi {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
            })
        }
    }

    companion object {
        const val API_KEY = "a154961ece3dfeb2759cbbb54292e620"
        const val BASE_URL = "https://api.openweathermap.org/data/2.5/weather"
    }

    suspend fun getWeather(city: String): WeatherResponse {
        val resp = client.get(BASE_URL) {
            parameter("q", city)
            parameter("appid", API_KEY)
            parameter("units", "metric")
        }
        return resp.body()
    }
}
