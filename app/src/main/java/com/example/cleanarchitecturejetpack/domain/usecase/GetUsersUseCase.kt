package com.example.cleanarchitecturejetpack.domain.usecase

import android.util.Log
import com.example.cleanarchitecturejetpack.domain.model.User
import com.example.cleanarchitecturejetpack.domain.repository.UserRepository

class GetUsersUseCase(
    private val repository: UserRepository
) {

    suspend operator fun invoke(): Result<List<User>> =
        repository.getUsers().map{
            users ->
            users.sortedWith(
                compareBy (
                    {!it.isActive},
                    {it.lastName}
                )
            )
        }


}