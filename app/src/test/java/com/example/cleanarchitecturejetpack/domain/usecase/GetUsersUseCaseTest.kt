package com.example.cleanarchitecturejetpack.domain.usecase

import com.example.cleanarchitecturejetpack.domain.model.User
import com.example.cleanarchitecturejetpack.domain.repository.UserRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test


class FakeUserRepository(
    private val result: Result<List<User>>
): UserRepository{
    override suspend fun getUsers(): Result<List<User>> =
        result
}

class GetUsersUseCaseTest {

    private fun user(
        id: Int,
        lastName: String,
        isActive: Boolean
    ) = User(
        id = id,
        firstName = "First$id",
        lastName = lastName,
        email = "user$id@example.com",
        avatarUrl = "",
        jobTitle = "Job",
        isActive = isActive
    )



    @Test
    fun `returns active users first, then sorted by last name`() = runBlocking {

        //Arrange
        val users  = listOf(
            user(id = 1, lastName = "Zeta",  isActive = true),
            user(id = 2, lastName = "Alpha", isActive = false),
            user(id = 3, lastName = "Beta",  isActive = true),
            user(id = 4, lastName = "Gamma", isActive = false),
        )

        //Act
        val useCase =
            GetUsersUseCase(FakeUserRepository(Result.success(users)))
        val result = useCase()
        //Assert
        assertEquals(
            listOf(3,1,2,4),
            result.getOrThrow().map { it.id }
        )
    }

    @Test
    fun `returns failure when repository fails`() = runBlocking(){

        //Arrange
        var error = Exception("boom")
        val useCase = GetUsersUseCase(FakeUserRepository(Result.failure(error)))

        // Act
        val result = useCase()

        //Assert
        assertTrue(result.isFailure)
        assertEquals(error, result.exceptionOrNull())

    }

}