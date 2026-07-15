package com.example.citamed.email

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface ResendApi {
    @POST("emails")
    suspend fun enviarCorreo(
        @Header("Authorization") auth: String,
        @Body body: ResendEmailRequest
    ): Response<ResendEmailResponse>
}