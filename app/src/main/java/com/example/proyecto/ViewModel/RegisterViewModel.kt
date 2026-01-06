package com.example.proyecto.ViewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto.Repository.AuthRepository
import kotlinx.coroutines.launch

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    object Success : RegisterState()
    data class Error(val message: String) : RegisterState()
}
class RegisterViewModel : ViewModel() {

    private val repository = AuthRepository()

    var state by mutableStateOf<RegisterState>(RegisterState.Idle)
        private set

    fun register(email: String, pass: String, confirmPass: String) {
        // 1. Validaciones locales
        if (email.isBlank() || pass.isBlank() || confirmPass.isBlank()) {
            state = RegisterState.Error("Por favor llena todos los campos")
            return
        }

        if (pass != confirmPass) {
            state = RegisterState.Error("Las contraseñas no coinciden")
            return
        }

        if (pass.length < 6) {
            state = RegisterState.Error("La contraseña debe tener al menos 6 caracteres")
            return
        }

        // 2. Si todo está bien, llamamos a Firebase
        state = RegisterState.Loading
        viewModelScope.launch {
            val result = repository.register(email, pass)

            if (result.isSuccess) {
                state = RegisterState.Success
            } else {
                state = RegisterState.Error(
                    result.exceptionOrNull()?.message ?: "Error al registrar usuario"
                )
            }
        }
    }

    fun resetState() {
        state = RegisterState.Idle
    }

}