package com.example.apppol.network

import com.example.apppol.data.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("api/auth/registro")
    suspend fun registrar(@Body request: RegistroRequest): Response<Unit>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/materiales")
    suspend fun getMateriales(@Header("Authorization") token: String): Response<List<MaterialDto>>

    @POST("api/materiales")
    suspend fun crearMaterial(
        @Header("Authorization") token: String,
        @Body request: CrearMaterialRequest
    ): Response<MaterialDto>

    @GET("api/mensajes")
    suspend fun getMensajes(@Header("Authorization") token: String): Response<List<MensajeDto>>

    @POST("api/mensajes")
    suspend fun enviarMensaje(
        @Header("Authorization") token: String,
        @Body request: CrearMensajeRequest
    ): Response<MensajeDto>

    @PATCH("api/mensajes/{id}/responder")
    suspend fun responderMensaje(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: ResponderMensajeRequest
    ): Response<MensajeDto>

    @GET("api/progreso")
    suspend fun getProgreso(@Header("Authorization") token: String): Response<ProgresoResponse>

    @POST("api/progreso")
    suspend fun marcarProgreso(
        @Header("Authorization") token: String,
        @Body request: MarcarProgresoRequest
    ): Response<Unit>
}