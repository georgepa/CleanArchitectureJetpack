package com.example.cleanarchitecturejetpack.presentation.users

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cleanarchitecturejetpack.domain.model.User
import com.example.cleanarchitecturejetpack.ui.theme.CleanArchitectureJetpackTheme
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.ui.focus.focusModifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle


@Composable
fun UsersRoute(
    modifier: Modifier = Modifier,
    viewModel: UsersViewModel = hiltViewModel()
){

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    UsersScreen(state = state, modifier = modifier)
}


@Composable
fun UserItem(user: User, modifier: Modifier = Modifier){

    Card(modifier = modifier.fillMaxWidth()) {

        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            UserAvatar(user = user)

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.fullName,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = user.jobTitle ?: "No job title",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = user.email,
                    style = MaterialTheme.typography.bodySmall
                )

                if(!user.isActive)
                    Text(
                        text = "Inactive",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
            }
        }

    }

}


@Composable
private fun UserAvatar(
    user: User,
    modifier : Modifier = Modifier
){

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ){
        Text(
            text = user.firstName.take(1) + user.lastName.take(1),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }

}



private val previewUsers = listOf(
    User(
        id = 1, firstName = "Maria", lastName = "Papadopoulou",
        email = "maria.p@example.com", avatarUrl = null,
        jobTitle = "Android Developer", isActive = true
    ),
    User(
        id = 2, firstName = "Nikos", lastName = "Georgiou",
        email = "nikos.g@example.com", avatarUrl = null,
        jobTitle = null, isActive = true
    ),
    User(
        id = 3, firstName = "Eleni", lastName = "Konstantinou",
        email = "eleni.k@example.com", avatarUrl = null,
        jobTitle = "Product Designer", isActive = false
    )
)


@Preview(showBackground = true)
@Composable
private fun UserItemPreview(){
    CleanArchitectureJetpackTheme {
        UserItem(user = previewUsers[2])
    }
}


@Composable
fun UsersList(users: List<User>, modifier: Modifier = Modifier){
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(26.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(
            users, key = {it.id}
        ){
            user ->
            UserItem(user = user)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun UsersListPreview(){
    CleanArchitectureJetpackTheme {
        UsersList(users = previewUsers)
    }
}

@Composable
fun UsersScreen(
    state: UsersUiState, modifier: Modifier = Modifier
){
    when (state){
        UsersUiState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is UsersUiState.Success -> {
            UsersList(users = state.users, modifier = modifier)
        }
        is  UsersUiState.Error -> {
            Box(
                modifier = modifier.fillMaxSize().padding(16.dp),
                contentAlignment = Alignment.Center
            ){
                Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun UsersScreenSuccessPreview(){
    CleanArchitectureJetpackTheme {
        UsersScreen(state = UsersUiState.Success(previewUsers))
    }
}

@Preview(showBackground = true)
@Composable
private fun UsersScreenErrorPreview() {
    CleanArchitectureJetpackTheme {
        UsersScreen(state = UsersUiState.Error("Failed to connect to /10.0.2.2:3004"))
    }
}

@Preview
@Composable
private fun UsersScreenLoadingPreview(){
    CleanArchitectureJetpackTheme {
        UsersScreen(state = UsersUiState.Loading)
    }
}

