package com.example.appmovil.retrofit

import com.example.appmovil.BuildConfig
import com.google.gson.GsonBuilder
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Cliente unico de red. El backend local se ve como 10.0.2.2 desde el emulador.
 * Para un telefono fisico hay que cambiar API_BASE_URL a la IP del PC.
 */
object ApiClient {

    private val gson = GsonBuilder().setLenient().create()

    private val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val httpClient = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private fun retrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(httpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    val induztek: InduztekApi by lazy {
        retrofit(BuildConfig.API_BASE_URL).create(InduztekApi::class.java)
    }

    val openMeteo: OpenMeteoApi by lazy {
        retrofit(BuildConfig.OPEN_METEO_URL).create(OpenMeteoApi::class.java)
    }

    val geocoding: GeocodingApi by lazy {
        retrofit(BuildConfig.GEOCODING_URL).create(GeocodingApi::class.java)
    }
}
