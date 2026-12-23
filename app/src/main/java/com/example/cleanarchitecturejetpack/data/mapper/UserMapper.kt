package com.example.cleanarchitecturejetpack.data.mapper

import com.example.cleanarchitecturejetpack.data.remote.dto.UserDto
import com.example.cleanarchitecturejetpack.domain.model.User

fun UserDto.toDomain(): User = User(
    id = id,
    firstName = firstName,
    lastName = lastName,
    email = email,
    avatarUrl = avatarUrl,
    jobTitle = jobTitle,
    isActive = isActive,
)