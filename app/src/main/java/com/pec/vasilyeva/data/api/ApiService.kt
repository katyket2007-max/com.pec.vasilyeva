package com.pec.vasilyeva.data.api

import com.pec.vasilyeva.data.models.LoginRequest
import com.pec.vasilyeva.data.models.Student
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface ApiService {
    @POST("login")
    suspend fun login(@Body request: LoginRequest): Student

    @Multipart
    @POST("student/{code}/avatar")
    suspend fun uploadAvatar(
        @Path("code") code: String,
        @Part image: MultipartBody.Part
    ): Map<String, Any>
}
