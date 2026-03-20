package com.pec.vasilyeva.data.api

import com.pec.vasilyeva.data.models.LoginRequest
import com.pec.vasilyeva.data.models.Student
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("login")
    suspend fun login(@Body request: LoginRequest): Student
}
