package com.example.cleanarchitecturejetpack.domain.usecase

import com.example.cleanarchitecturejetpack.domain.model.User
import com.example.cleanarchitecturejetpack.domain.repository.UserRepository
import javax.inject.Inject

class GetUsersUseCase @Inject constructor(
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