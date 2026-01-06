package com.example.proyecto.ViewModel

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.proyecto.Model.DepartamentoModel
import com.example.proyecto.Repository.AuthRepository
import com.example.proyecto.Repository.DepartamentoRepository
import kotlinx.coroutines.launch
import java.io.File

class HomeViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private val depRepository = DepartamentoRepository()

    // ───────────── Estados existentes ─────────────
    var isSaved by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(false)
        private set

    // ───────────── NUEVO: Feed de departamentos ─────────────
    var departamentos by mutableStateOf<List<DepartamentoModel>>(emptyList())
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun resetSaveState() {
        isSaved = false
    }

    // ───────────── Auth ─────────────
    fun signOut(navController: NavController) {
        authRepository.logout()
        navController.navigate("Login") {
            popUpTo("Home") { inclusive = true }
        }
    }

    // ───────────── Crear departamento ─────────────
    fun newDep(
        direccion: String,
        precio: String,
        mascotas: Boolean,
        servicios: Boolean,
        amueblado: Boolean,
        imagenPath: String?,
        descripcion: String
    ) {
        val userId = authRepository.getCurrentUser()?.uid
        isLoading = true

        viewModelScope.launch {
            val newDep = DepartamentoModel(
                direccion = direccion,
                precio = precio,
                mascotas = mascotas,
                servicios = servicios,
                amueblado = amueblado,
                imagenPath = imagenPath,
                descripcion = descripcion
            )

            val result = depRepository.saveDepartamento(newDep, userId)
            result.onSuccess {
                isSaved = true
                isLoading = false
                loadDepartamentos() // refresca el feed
            }.onFailure {
                isLoading = false
            }
        }
    }

    // ───────────── NUEVO: Cargar feed inicial ─────────────
    fun loadDepartamentos() {
        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            depRepository.getAllDepartamentos()
                .onSuccess { deps ->
                    departamentos = deps
                    isLoading = false
                }
                .onFailure { error ->
                    errorMessage = error.message
                    isLoading = false
                }
        }
    }

    fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
        val inputStream = context.contentResolver.openInputStream(uri)
        val fileName = "dep_${System.currentTimeMillis()}.jpg"
        val file = File(context.filesDir, fileName)

        return try {
            inputStream?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getCurrentUserEmail(): String {
        return authRepository.getCurrentUser()?.email ?: ""
    }
}
