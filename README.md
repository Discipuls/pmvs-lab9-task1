# WeatherApp

Cross-platform weather app on Compose Multiplatform.
Targets: Android, iOS, Desktop (Windows/Linux/macOS), Web (wasmJs).

Author: Ivan Hontarau, group 11.

## Build

```
./gradlew composeApp:assembleDebug                     # Android
./gradlew composeApp:run                               # Desktop
./gradlew composeApp:wasmJsBrowserDevelopmentRun       # Web
./gradlew composeApp:linkDebugFrameworkIosSimulatorArm64   # iOS (macOS only)
```

## API key

Set your OpenWeatherMap API key in:
`composeApp/src/commonMain/kotlin/com/hontarau/weather/WeatherApi.kt`
(constant `API_KEY`).

Get free key at https://openweathermap.org/api .
