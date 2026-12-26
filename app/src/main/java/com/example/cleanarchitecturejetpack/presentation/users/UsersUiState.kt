package com.example.cleanarchitecturejetpack.presentation.users

import android.os.Message
import com.example.cleanarchitecturejetpack.domain.model.User

sealed interface UsersUiState {


    data object Loading: UsersUiState
    data class Success(val users: List<User>): UsersUiState
    data class Error (val message: String): UsersUiState

}