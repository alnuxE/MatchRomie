package com.example.proyecto.ViewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto.Model.DepartamentoModel
import com.example.proyecto.Repository.DepartamentoRepository
import kotlinx.coroutines.launch

class DetallesViewModel : ViewModel() {

    private val repository = DepartamentoRepository()

    // Estado para la UI
    var departamento by mutableStateOf<DepartamentoModel?>(null)
        private set

    // Estado para errores (opcional pero recomendado)
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun getDepartamentoById(id: String) {
        viewModelScope.launch {
            val result = repository.getDepartamentoById(id)

            result.onSuccess { deptoEncontrado ->
                departamento = deptoEncontrado
                if (deptoEncontrado == null) {
                    errorMessage = "No se encontró el departamento."
                }
            }.onFailure { exception ->
                errorMessage = exception.message ?: "Error desconocido al cargar"
            }
        }
    }
}