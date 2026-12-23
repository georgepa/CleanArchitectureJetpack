package com.example.cleanarchitecturejetpack

import com.example.cleanarchitecturejetpack.data.remote.UserApiService
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class UserApiIntegrationTest {

    private val json = Json { ignoreUnknownKeys = true }

    private val api: UserApiService = Retrofit.Builder()
        .baseUrl("http://172.31.129.146:3004/")
        .addConverterFactory(
            json.asConverterFactory(
                "application/json".toMediaType()))
        .build()
        .create(UserApiService::class.java)


    @Test
    fun fetchesUsersFromMockoon() = runBlocking {
        //Act
        val users = api.getUsers()

        //Assert
        assertEquals(5, users.size)
        assertEquals("Maria", users.first().firstName)
    }

}