package com.example.cleanarchitecturejetpack

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import com.example.cleanarchitecturejetpack.domain.usecase.GetUsersUseCase
import com.example.cleanarchitecturejetpack.ui.theme.CleanArchitectureJetpackTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var getUsersUseCase: GetUsersUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {}
        lifecycleScope.launch {
            getUsersUseCase()
                .onSuccess { users ->
                    Log.d("UsersTest", "Got ${users.size} users: ${users.map { it.fullName }}")
                }
                .onFailure { e ->
                    Log.e("UsersTest", "Failed", e)
                }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CleanArchitectureJetpackTheme {
        Greeting("Android")
    }
}