package com.example.cleanarchitecturejetpack.data.remote

import com.example.cleanarchitecturejetpack.data.remote.dto.UserDto
import retrofit2.http.GET

interface UserApiService {

    @GET("api/users")
    suspend fun getUsers(): List<UserDto>


}