package com.example.proyecto.Model

import java.util.Date

data class DepartamentoModel(
    val id: String = "",
    val userId: String? = "",
    val direccion: String = "",
    val precio: String = "",
    val mascotas: Boolean = false,
    val servicios: Boolean = false,
    val amueblado: Boolean = false,
    val imagenPath: String? = "",
    val descripcion : String = ""

)