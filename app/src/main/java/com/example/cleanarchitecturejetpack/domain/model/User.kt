package com.example.cleanarchitecturejetpack.domain.model

data class User(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val email: String,
    val avatarUrl: String?,
    val jobTitle: String?,
    val isActive: Boolean
)
{

    val fullName: String
        get() = firstName +" "+lastName

}