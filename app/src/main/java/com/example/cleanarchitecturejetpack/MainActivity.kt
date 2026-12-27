package com.example.cleanarchitecturejetpack

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.motionEventSpy
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.cleanarchitecturejetpack.domain.usecase.GetUsersUseCase
import com.example.cleanarchitecturejetpack.presentation.users.UsersRoute
import com.example.cleanarchitecturejetpack.presentation.users.UsersViewModel
import com.example.cleanarchitecturejetpack.ui.theme.CleanArchitectureJetpackTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject


@AndroidEntryPoint
class MainActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CleanArchitectureJetpackTheme {

                Scaffold(modifier = Modifier.fillMaxSize()) {
                    innerPadding ->
                    UsersRoute(modifier = Modifier.padding((innerPadding)))
                }
            }
        }

    }
}
