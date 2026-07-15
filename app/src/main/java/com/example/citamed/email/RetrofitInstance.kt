package com.example.citamed.email

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    val resendApi: ResendApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.resend.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ResendApi::class.java)
    }
}