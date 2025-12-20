package com.uas.uas_map_kelompok_i.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

data class PredictionRequest(val text: String)

data class PredictionResponse(
    val label: String,
    val is_toxic: Boolean
)

interface MlApiService {
    @POST("/predict")
    suspend fun checkToxicity(@Body request: PredictionRequest): PredictionResponse
}

object RetrofitClient {
    // Ganti pakai IPv4 laptop masing masing
    private const val BASE_URL = "http://192.168.106.1:5000/"

    val instance: MlApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MlApiService::class.java)
    }
}