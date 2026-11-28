package com.example.apppol.data

// --- AUTENTICACIÓN ---
data class LoginRequest(
    val correo: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val nombreCompleto: String,
    val rol: String,
    val correo: String
)

data class RegistroRequest(
    val nombreCompleto: String,
    val correo: String,
    val password: String,
    val rol: String
)

// --- MATERIALES POR UNIDAD (Blindado contra nulos del JSON) ---
data class MaterialDto(
    val id: Int = 0,
    val titulo: String? = "Documento de Estudio",
    val unidad: String? = "Unidad General",
    val ramo: String? = "Asignatura Policial",
    val descripcion: String? = "Material académico institucional",
    val url_pdf: String? = ""
)

data class CrearMaterialRequest(
    val titulo: String,
    val unidad: String,
    val ramo: String,
    val descripcion: String,
    val url_pdf: String
)

// --- MENSAJES DOCENTE <-> ESTUDIANTE ---
data class MensajeDto(
    val id: Int,
    val remitente_nombre: String,
    val rol_remitente: String,
    val asignatura: String,
    val pregunta: String,
    val respuesta: String,
    val respondido: Boolean
)

data class CrearMensajeRequest(
    val remitente_nombre: String,
    val rol_remitente: String,
    val asignatura: String,
    val pregunta: String
)

data class ResponderMensajeRequest(
    val respuesta: String
)

// --- PROGRESO DEL ESTUDIANTE ---
data class ProgresoResponse(
    val total: Int,
    val completados: Int,
    val porcentaje: Float,
    val idsCompletados: List<Int>
)

data class MarcarProgresoRequest(
    val material_id: Int
)