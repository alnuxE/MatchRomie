package com.example.proyecto.ViewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.proyecto.Repository.AuthRepository
import com.google.firebase.auth.FirebaseUser

data class UserProfile(
    val email: String = "",
    val displayName: String? = null,
    val photoUrl: String? = null,
    val providerId: String = "",
    val isEmailVerified: Boolean = false
)

class PerfilViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    var userProfile by mutableStateOf<UserProfile?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun loadUserProfile() {
        isLoading = true
        val user = authRepository.getCurrentUser()
        
        if (user != null) {
            userProfile = UserProfile(
                email = user.email ?: "",
                displayName = user.displayName,
                photoUrl = user.photoUrl?.toString(),
                providerId = getProviderName(user),
                isEmailVerified = user.isEmailVerified
            )
        }
        isLoading = false
    }

    private fun getProviderName(user: FirebaseUser): String {
        return when {
            user.providerData.any { it.providerId == "google.com" } -> "Google"
            user.providerData.any { it.providerId == "github.com" } -> "GitHub"
            user.providerData.any { it.providerId == "password" } -> "Email"
            else -> "Desconocido"
        }
    }

    fun getCurrentUserEmail(): String {
        return authRepository.getCurrentUser()?.email ?: ""
    }
}
