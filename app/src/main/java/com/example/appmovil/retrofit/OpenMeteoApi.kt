package com.example.appmovil.retrofit

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoApi {
    @GET("v1/forecast")
    suspend fun actual(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = VARIABLES_ACTUALES,
        @Query("timezone") timezone: String = "America/Santiago"
    ): WeatherResponse

    companion object {
        const val VARIABLES_ACTUALES =
            "temperature_2m,relative_humidity_2m,dew_point_2m,surface_pressure," +
                "pressure_msl,wind_speed_10m,wind_direction_10m,wind_gusts_10m,weather_code"
    }
}

interface GeocodingApi {
    @GET("v1/search")
    suspend fun buscar(
        @Query("name") name: String,
        @Query("count") count: Int = 1,
        @Query("language") language: String = "es",
        @Query("format") format: String = "json"
    ): GeocodingResponse
}

data class GeocodingResponse(
    val results: List<GeocodingResult>? = null
)

data class GeocodingResult(
    val id: Long? = null,
    val name: String? = null,
    val latitude: Double,
    val longitude: Double,
    val elevation: Double? = null,
    val country: String? = null,
    val admin1: String? = null
)

data class WeatherResponse(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val elevation: Double? = null,
    val timezone: String? = null,
    val current: CurrentWeather? = null
)

data class CurrentWeather(
    @SerializedName("temperature_2m")
    val temperatura: Double? = null,
    @SerializedName("relative_humidity_2m")
    val humedad: Double? = null,
    @SerializedName("dew_point_2m")
    val puntoRocio: Double? = null,
    @SerializedName("surface_pressure")
    val presionSuperficial: Double? = null,
    @SerializedName("pressure_msl")
    val presionNivelMar: Double? = null,
    @SerializedName("wind_speed_10m")
    val viento: Double? = null,
    @SerializedName("wind_direction_10m")
    val direccionViento: Double? = null,
    @SerializedName("wind_gusts_10m")
    val rafagas: Double? = null,
    @SerializedName("weather_code")
    val codigoClima: Int? = null,
    val time: String? = null
)
