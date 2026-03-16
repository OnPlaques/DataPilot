package com.datapilot.network

import com.datapilot.core.config.AppConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

// Models for Api requests/responses
data class RegistrationRequest(val deviceId: String)
data class RegistrationResponse(val token: String)

interface DataPilotApiService {
    @POST("/api/device/register")
    suspend fun registerDevice(@Body request: RegistrationRequest): RegistrationResponse
    
    @POST("/api/device/upload")
    suspend fun uploadLogs(@Body payload: Map<String, Any>)
}

object ApiClient {
    private val client = OkHttpClient.Builder().build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(AppConfig.SERVER_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService: DataPilotApiService = retrofit.create(DataPilotApiService::class.java)
}
