package com.example.cleanarchitecturejetpack.data

import com.example.cleanarchitecturejetpack.data.mapper.toDomain
import com.example.cleanarchitecturejetpack.data.remote.dto.UserDto
import junit.framework.TestCase.assertEquals
import org.junit.Test

class UserMapperTest {

    @Test
    fun mapsAllFields(){
        //Arrange
        val userDto = UserDto(
            id = 1,
            firstName = "alex",
            lastName = "alexis",
            avatarUrl = "123",
            jobTitle = "developer",
            email = "alex@gmail.com",
            isActive = true
        )

        //Act
        val user = userDto.toDomain()

        assertEquals(userDto.firstName, user.firstName)
        assertEquals(userDto.lastName, user.lastName)
        assertEquals(userDto.email, user.email)
        assertEquals(userDto.id, user.id)
        assertEquals(userDto.isActive, user.isActive)
    }

}

