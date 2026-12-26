package com.example.cleanarchitecturejetpack.presentation.users

import androidx.lifecycle.ViewModel
import com.example.cleanarchitecturejetpack.domain.usecase.GetUsersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch


@HiltViewModel
class UsersViewModel @Inject constructor (
    private val getUsersUseCase: GetUsersUseCase
): ViewModel()
{

    private val _uiState = MutableStateFlow<UsersUiState>(UsersUiState.Loading)
    val uiState: StateFlow<UsersUiState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers(){
        _uiState.value = UsersUiState.Loading
        viewModelScope.launch {
            _uiState.value = getUsersUseCase().fold(
                onSuccess = { users -> UsersUiState.Success(users) },
                onFailure = { error -> UsersUiState.Error(error.message ?: "Unknown error") }
            )
        }
    }

}