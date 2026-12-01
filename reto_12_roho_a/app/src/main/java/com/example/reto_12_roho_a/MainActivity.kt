package com.example.reto_12_roho_a

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.Modifier
import com.example.reto_12_roho_a.ui.FailureScreen
import com.example.reto_12_roho_a.ui.LoginScreen
import com.example.reto_12_roho_a.ui.SuccessScreen
import com.example.reto_12_roho_a.viewmodel.AuthState
import com.example.reto_12_roho_a.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            ) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val modifier = Modifier.padding(innerPadding)
                    val signIn = { viewModel.signIn(this@MainActivity) }
                    // The screen follows the authentication state: no navigation can reach the
                    // success screen without an authenticated user
                    when (val state = viewModel.state) {
                        AuthState.SignedOut, AuthState.SigningIn -> LoginScreen(
                            signingIn = state == AuthState.SigningIn,
                            onSignIn = signIn,
                            onQuit = ::finish,
                            modifier = modifier,
                        )
                        is AuthState.SignedIn -> SuccessScreen(
                            user = state.user,
                            onSignOut = { viewModel.signOut(this@MainActivity) },
                            modifier = modifier,
                        )
                        is AuthState.Failed -> {
                            BackHandler(onBack = viewModel::dismissFailure)
                            FailureScreen(
                                error = state.error,
                                detail = state.detail,
                                onRetry = signIn,
                                onBack = viewModel::dismissFailure,
                                modifier = modifier,
                            )
                        }
                    }
                }
            }
        }
    }
}
