package com.example.proyecto.View

import android.app.Activity
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto.Repository.AuthRepository
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch


sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}
class LoginViewModel : ViewModel() {
    private val repository = AuthRepository()

    var state by mutableStateOf<LoginState>(LoginState.Idle)
        private set

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            state = LoginState.Error("Por favor llena todos los campos")
            return
        }
        state = LoginState.Loading
        viewModelScope.launch {
            val result = repository.login(email, pass)

            state = if (result.isSuccess) {
                LoginState.Success
            } else {
                LoginState.Error(
                    result.exceptionOrNull()?.message ?: "Error al iniciar sesión"
                )
            }
        }
    }

    fun loginWithGoogle(context: Context, webClientId: String) {
        state = LoginState.Loading

        val credentialManager = CredentialManager.create(context)

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        viewModelScope.launch {
            try {
                val result = credentialManager.getCredential(
                    request = request,
                    context = context
                )

                val googleCredential =
                    GoogleIdTokenCredential.createFrom(result.credential.data)

                val loginResult =
                    repository.loginWithGoogle(googleCredential.idToken)

                state = if (loginResult.isSuccess) {
                    LoginState.Success
                } else {
                    LoginState.Error(
                        loginResult.exceptionOrNull()?.localizedMessage
                            ?: "Error desconocido en backend"
                    )
                }

            } catch (e: androidx.credentials.exceptions.GetCredentialCancellationException) {
                // 👤 El usuario canceló explícitamente
                state = LoginState.Error("Inicio de sesión cancelado por el usuario")

            } catch (e: androidx.credentials.exceptions.NoCredentialException) {
                // ❌ No hay cuentas de Google disponibles
                state = LoginState.Error("No se encontró ninguna cuenta de Google")

            } catch (e: androidx.credentials.exceptions.GetCredentialException) {
                // ⚠️ Error general del Credential Manager
                state = LoginState.Error(
                    "Error de credenciales: ${e.errorMessage ?: e.message}"
                )

            } catch (e: Exception) {
                // 🧨 Cualquier otro error inesperado
                state = LoginState.Error(
                    "Error inesperado: ${e.localizedMessage ?: e::class.java.simpleName}"
                )
            }
        }

    }

    fun loginWithGitHub(activity: Activity) {
        state = LoginState.Loading

        viewModelScope.launch {
            val result = repository.loginWithGitHub(activity)

            state = if (result.isSuccess) {
                LoginState.Success
            } else {
                LoginState.Error(
                    result.exceptionOrNull()?.localizedMessage
                        ?: "Error al iniciar sesión con GitHub"
                )
            }
        }
    }


    fun resetState() {
        state = LoginState.Idle
    }
}