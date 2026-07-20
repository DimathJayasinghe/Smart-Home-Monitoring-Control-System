package com.smarthome.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smarthome.app.data.ALERTS_TOPIC
import com.smarthome.app.data.FirebaseModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed interface LoginState {
    data object Idle : LoginState
    data object Loading : LoginState
    data object Success : LoginState
    data class Error(val message: String) : LoginState
}

class AuthViewModel : ViewModel() {
    private val _state = MutableStateFlow<LoginState>(LoginState.Idle)
    val state: StateFlow<LoginState> = _state

    fun signIn(email: String, password: String) {
        _state.value = LoginState.Loading
        viewModelScope.launch {
            try {
                FirebaseModule.auth.signInWithEmailAndPassword(email, password).await()
                FirebaseModule.messaging.subscribeToTopic(ALERTS_TOPIC).await()
                _state.value = LoginState.Success
            } catch (e: Exception) {
                _state.value = LoginState.Error(e.message ?: "Sign-in failed")
            }
        }
    }
}
