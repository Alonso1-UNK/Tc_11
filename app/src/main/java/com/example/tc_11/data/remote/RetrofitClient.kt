package com.example.tc_11.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://sx7o28c6kc.execute-api.us-east-1.amazonaws.com/"

    fun createMascotasService(): MascotasApiService {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MascotasApiService::class.java)
    }
}
