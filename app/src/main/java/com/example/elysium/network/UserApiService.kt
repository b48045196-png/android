package com.example.elysium.network

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface UserApiService {

    @POST("api/users")
    fun register(@Body body: RegisterRequest): Call<UserResponse>

    @POST("api/users/login")
    fun login(@Body body: LoginRequest): Call<UserResponse>

    @GET("api/users/{id}")
    fun getUser(@Path("id") id: Long): Call<UserResponse>

    @PUT("api/users/{id}")
    fun updateUser(@Path("id") id: Long, @Body body: UserUpdateRequest): Call<UserResponse>
}
