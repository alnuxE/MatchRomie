package com.example.proyecto.ui.event

sealed class UiEvent {
    data class ShowSnackbar(val message: String) : UiEvent()
}
