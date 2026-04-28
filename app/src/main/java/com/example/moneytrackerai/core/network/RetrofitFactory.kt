package com.example.moneytrackerai.core.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitFactory {

    fun create(
        okHttpClient: OkHttpClient,
        baseUrl: String = ApiConstants.BASE_URL,
    ): Retrofit {
        require(baseUrl.isNotBlank()) {
            "API_BASE_URL is missing. Add API_BASE_URL to local.properties."
        }

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
