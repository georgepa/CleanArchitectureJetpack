package com.example.cleanarchitecturejetpack.data

import com.example.cleanarchitecturejetpack.data.remote.UserApiService
import com.example.cleanarchitecturejetpack.data.remote.dto.UserDto
import com.example.cleanarchitecturejetpack.data.repository.UserRepositoryImpl
import kotlinx.coroutines.runBlocking
import okio.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeUserApiService(
    private val users: List<UserDto> = emptyList(),
    private val error: Exception? = null
): UserApiService{
    override suspend fun getUsers(): List<UserDto> {
        if(error != null)
            throw error
        return users

    }
}

class UserRepositoryImplTest {

    private fun userDto(id: Int = 1) = UserDto(
        id = id,
        firstName = "Maria",
        lastName = "Papadopoulou",
        email = "maria@example.com",
        avatarUrl = "https://example.com/a.png",
        jobTitle = "Android Developer",
        isActive = true
    )

    @Test
    fun returnMappedUsersOnSuccess() = runBlocking{
        //Arrange
        val dto = userDto()
        val repository = UserRepositoryImpl(
            FakeUserApiService(users = listOf(dto))
        )

        //Act
        var result = repository.getUsers()

        //Assert
        assertTrue(result.isSuccess)
        val users = result.getOrThrow()
        assertEquals(1, users.size)
        assertEquals(dto.id, users[0].id)
        assertEquals(dto.firstName, users[0].firstName)
        assertEquals(dto.lastName, users[0].lastName)
    }


    @Test
    fun `returns failure when api throws`() = runBlocking{
        //Arrange
        val error = IOException("No network")
        val repository = UserRepositoryImpl(FakeUserApiService(error = error))

        //ACT
        val result = repository.getUsers()

        //Assert
        assertTrue(result.isFailure)
        assertEquals(error, result.exceptionOrNull())

    }

}