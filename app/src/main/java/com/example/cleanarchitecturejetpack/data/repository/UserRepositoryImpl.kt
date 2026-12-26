package com.example.cleanarchitecturejetpack.data.repository

import com.example.cleanarchitecturejetpack.data.mapper.toDomain
import com.example.cleanarchitecturejetpack.data.remote.UserApiService
import com.example.cleanarchitecturejetpack.domain.model.User
import com.example.cleanarchitecturejetpack.domain.repository.UserRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class UserRepositoryImpl @Inject constructor(
    private val api: UserApiService
) : UserRepository {

    override suspend fun getUsers(): Result<List<User>> =
       try{
           val users = api.getUsers().map {
               it.toDomain()
           }
           Result.success(users)
       }catch (e: CancellationException){
           throw e
       }catch (e: Exception){
           Result.failure(e)
       }

}
