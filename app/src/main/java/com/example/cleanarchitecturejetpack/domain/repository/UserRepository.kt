package com.example.cleanarchitecturejetpack.domain.repository

import com.example.cleanarchitecturejetpack.domain.model.User

interface UserRepository {

    suspend fun getUsers() : Result<List<User>>


}