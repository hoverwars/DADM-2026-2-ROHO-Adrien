package com.example.reto_12_roho_a.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reto_12_roho_a.BuildConfig
import com.example.reto_12_roho_a.auth.AuthError
import com.example.reto_12_roho_a.auth.AuthResult
import com.example.reto_12_roho_a.auth.GoogleAuthClient
import com.example.reto_12_roho_a.auth.GoogleUser
import kotlinx.coroutines.launch

sealed interface AuthState {
    data object SignedOut : AuthState
    data object SigningIn : AuthState
    data class SignedIn(val user: GoogleUser) : AuthState
    data class Failed(val error: AuthError, val detail: String?) : AuthState
}

/** The session only lives here, in memory: nothing is written to the device. */
class AuthViewModel : ViewModel() {
    private val client = GoogleAuthClient(BuildConfig.GOOGLE_WEB_CLIENT_ID)

    var state by mutableStateOf<AuthState>(AuthState.SignedOut)
        private set

    /** The context is only used for the duration of the request, it is not kept. */
    fun signIn(activityContext: Context) {
        if (state == AuthState.SigningIn) return
        state = AuthState.SigningIn
        viewModelScope.launch {
            state = when (val result = client.signIn(activityContext)) {
                is AuthResult.Success -> AuthState.SignedIn(result.user)
                is AuthResult.Failure -> AuthState.Failed(result.error, result.detail)
            }
        }
    }

    fun signOut(context: Context) {
        val appContext = context.applicationContext
        state = AuthState.SignedOut
        viewModelScope.launch { client.signOut(appContext) }
    }

    /** Leaves the failure message. */
    fun dismissFailure() {
        if (state is AuthState.Failed) state = AuthState.SignedOut
    }
}
