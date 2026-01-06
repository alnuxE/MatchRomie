package com.example.proyecto.ViewModel

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto.Model.DepartamentoModel
import com.example.proyecto.Repository.AuthRepository
import com.example.proyecto.Repository.DepartamentoRepository
import kotlinx.coroutines.launch
import java.io.File

class MisDepartamentosViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private val depRepository = DepartamentoRepository()

    var departamentos by mutableStateOf<List<DepartamentoModel>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isDeleted by mutableStateOf(false)
        private set

    var isUpdated by mutableStateOf(false)
        private set

    var departamentoToEdit by mutableStateOf<DepartamentoModel?>(null)

    fun loadMisDepartamentos() {
        val userId = authRepository.getCurrentUser()?.uid
        if (userId == null) {
            errorMessage = "Usuario no autenticado"
            return
        }

        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            depRepository.getDepartamentosByUserId(userId)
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

    fun deleteDepartamento(depId: String) {
        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            depRepository.deleteDepartamento(depId)
                .onSuccess {
                    isDeleted = true
                    isLoading = false
                    loadMisDepartamentos() // Recargar la lista
                }
                .onFailure { error ->
                    errorMessage = error.message ?: "Error al eliminar departamento"
                    isLoading = false
                }
        }
    }

    fun updateDepartamento(
        depId: String,
        direccion: String,
        precio: String,
        descripcion: String,
        mascotas: Boolean,
        servicios: Boolean,
        amueblado: Boolean,
        imagenPath: String?
    ) {
        val userId = authRepository.getCurrentUser()?.uid
        if (userId == null) {
            errorMessage = "Usuario no autenticado"
            return
        }

        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            val updatedDep = DepartamentoModel(
                id = depId,
                userId = userId,
                direccion = direccion,
                precio = precio,
                descripcion = descripcion,
                mascotas = mascotas,
                servicios = servicios,
                amueblado = amueblado,
                imagenPath = imagenPath
            )

            depRepository.updateDepartamento(updatedDep)
                .onSuccess {
                    isUpdated = true
                    isLoading = false
                    loadMisDepartamentos() // Recargar la lista
                }
                .onFailure { error ->
                    errorMessage = error.message ?: "Error al actualizar departamento"
                    isLoading = false
                }
        }
    }

    fun resetDeleteState() {
        isDeleted = false
    }

    fun resetUpdateState() {
        isUpdated = false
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
}
