package com.example.cleanarchitecturejetpack.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(

    val id : Int,

    @SerialName("first_name")
    val firstName: String,

    @SerialName("last_name")
    val lastName: String,

    val email: String,

    @SerialName("avatar_url")
    val avatarUrl: String? = null,

    @SerialName("job_title")
    val jobTitle: String? = null,

    @SerialName("is_active")
    val isActive: Boolean,

)