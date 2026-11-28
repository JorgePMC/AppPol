package com.example.apppol.ui.viewmodels

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apppol.data.*
import com.example.apppol.network.RetrofitClient
import com.example.apppol.ui.navegation.ScreenIn
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class MainViewModel : ViewModel() {

    private val PnavigationEvents = MutableSharedFlow<NavigationEvent>()
    val navigationEvents: SharedFlow<NavigationEvent> = PnavigationEvents.asSharedFlow()

    private val PantallaActual = MutableStateFlow<ScreenIn>(ScreenIn.Inicio)
    val pantallaActual: StateFlow<ScreenIn> = PantallaActual.asStateFlow()

    fun sincronizarPantallaActual(screen: ScreenIn) {
        PantallaActual.value = screen
    }

    fun navigateTo(route: ScreenIn) {
        PantallaActual.value = route
        viewModelScope.launch {
            PnavigationEvents.emit(NavigationEvent.NavigateTo(route))
        }
    }

    private val Ptoken = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = Ptoken.asStateFlow()

    private val PesDocente = MutableStateFlow(false)
    val esDocente: StateFlow<Boolean> = PesDocente.asStateFlow()

    private val PloginExitoso = MutableStateFlow(false)
    val loginExitoso: StateFlow<Boolean> = PloginExitoso.asStateFlow()

    private val PnombreUsuario = MutableStateFlow("")
    val nombreUsuario: StateFlow<String> = PnombreUsuario.asStateFlow()

    private val PcorreoUsuario = MutableStateFlow("")
    val correoUsuario: StateFlow<String> = PcorreoUsuario.asStateFlow()

    private val PisLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = PisLoading.asStateFlow()

    private val PmensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = PmensajeError.asStateFlow()

    private val PlistaMateriales = MutableStateFlow<List<MaterialDto>>(emptyList())
    val listaMateriales: StateFlow<List<MaterialDto>> = PlistaMateriales.asStateFlow()

    private val PmaterialesOffline = MutableStateFlow<List<MaterialOffline>>(emptyList())
    val materialesOffline: StateFlow<List<MaterialOffline>> = PmaterialesOffline.asStateFlow()

    private val PlistaConsultas = MutableStateFlow<List<MensajeDto>>(emptyList())
    val listaConsultas: StateFlow<List<MensajeDto>> = PlistaConsultas.asStateFlow()

    private val Pprogreso = MutableStateFlow(ProgresoResponse(0, 0, 0f, emptyList()))
    val progreso: StateFlow<ProgresoResponse> = Pprogreso.asStateFlow()

    private val PramosEvaluados = MutableStateFlow(hashMapOf("" to ""))
    val ramosEvaluados = PramosEvaluados.asStateFlow()

    private val PramosInscritos = MutableStateFlow(
        setOf(
            "Procedimientos Policiales II",
            "Derechos Humanos y Uso de la Fuerza",
            "Derecho Penal y Procesal"
        )
    )
    val ramosInscritos: StateFlow<Set<String>> = PramosInscritos.asStateFlow()

    private val PcomunicadoTitulo = MutableStateFlow("COMUNICADO INSTITUCIONAL")
    val comunicadoTitulo: StateFlow<String> = PcomunicadoTitulo.asStateFlow()

    private val PcomunicadoCuerpo = MutableStateFlow(
        "Se recuerda a todos los funcionarios completar los módulos de Procedimientos Policiales II y rendir sus evaluaciones en línea."
    )
    val comunicadoCuerpo: StateFlow<String> = PcomunicadoCuerpo.asStateFlow()

    private val PcomunicadoAutor = MutableStateFlow("Dirección Académica")
    val comunicadoAutor: StateFlow<String> = PcomunicadoAutor.asStateFlow()

    fun registrarUsuario(
        nombre: String,
        correo: String,
        clave: String,
        rol: String,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            PisLoading.value = true
            try {
                val request = RegistroRequest(
                    nombreCompleto = nombre.trim(),
                    correo = correo.trim().lowercase(),
                    password = clave.trim(),
                    rol = rol
                )
                val response = RetrofitClient.apiService.registrar(request)
                if (response.isSuccessful) {
                    onExito()
                } else {
                    onError("Error al registrar (${response.code()}): verifica si el correo ya existe.")
                }
            } catch (e: Exception) {
                onError("Sin conexión con el servidor: ${e.localizedMessage}")
            } finally {
                PisLoading.value = false
            }
        }
    }

    fun iniciarSesion(correo: String, clave: String, onError: (String) -> Unit = {}) {
        viewModelScope.launch {
            PisLoading.value = true
            PmensajeError.value = null
            try {
                val request = LoginRequest(
                    correo = correo.trim().lowercase(),
                    password = clave.trim()
                )
                val response = RetrofitClient.apiService.login(request)
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!
                    Ptoken.value = "Bearer ${data.token}"
                    PnombreUsuario.value = data.nombreCompleto
                    PcorreoUsuario.value = data.correo
                    PesDocente.value = (data.rol == "DOCENTE")
                    PloginExitoso.value = true

                    cargarMateriales()
                    cargarMensajes()
                    if (data.rol != "DOCENTE") {
                        cargarProgreso()
                    }
                } else {
                    PloginExitoso.value = false
                    onError("Correo o contraseña incorrectos")
                }
            } catch (e: Exception) {
                PloginExitoso.value = false
                onError("Error de red: ${e.localizedMessage}")
            } finally {
                PisLoading.value = false
            }
        }
    }

    fun cerrarSesion() {
        Ptoken.value = null
        PloginExitoso.value = false
        PesDocente.value = false
        PnombreUsuario.value = ""
        PcorreoUsuario.value = ""
        PlistaMateriales.value = emptyList()
        PlistaConsultas.value = emptyList()
        PramosEvaluados.value = hashMapOf("" to "")
        PantallaActual.value = ScreenIn.Inicio
    }

    fun cargarMateriales() {
        val auth = Ptoken.value ?: return
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.getMateriales(auth)
                if (response.isSuccessful && response.body() != null) {
                    PlistaMateriales.value = response.body()!!
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Subida directa por Multipart a tu propio backend Django
    fun subirMaterialConArchivo(
        context: Context,
        uriArchivo: Uri?,
        titulo: String,
        unidad: String,
        ramo: String,
        descripcion: String,
        onResultado: (Boolean, String) -> Unit
    ) {
        val auth = Ptoken.value ?: return
        viewModelScope.launch {
            PisLoading.value = true
            try {
                val textoPlano = "text/plain".toMediaTypeOrNull()
                val tituloPart = titulo.trim().toRequestBody(textoPlano)
                val unidadPart = unidad.ifBlank { "Unidad 1" }.toRequestBody(textoPlano)
                val ramoPart = ramo.ifBlank { "Procedimientos Policiales II" }.toRequestBody(textoPlano)
                val descPart = descripcion.ifBlank { "Material oficial de estudio" }.toRequestBody(textoPlano)

                var archivoPart: MultipartBody.Part? = null
                if (uriArchivo != null) {
                    var nombreArchivo = "archivo_${System.currentTimeMillis()}.pdf"
                    context.contentResolver.query(uriArchivo, null, null, null, null)?.use { cursor ->
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (cursor.moveToFirst() && idx >= 0) {
                            nombreArchivo = cursor.getString(idx)
                        }
                    }
                    val mime = context.contentResolver.getType(uriArchivo) ?: "application/octet-stream"
                    val bytes = context.contentResolver.openInputStream(uriArchivo)?.use { it.readBytes() }
                    if (bytes != null) {
                        val reqFile = bytes.toRequestBody(mime.toMediaTypeOrNull())
                        archivoPart = MultipartBody.Part.createFormData("archivo", nombreArchivo, reqFile)
                    }
                }

                val response = RetrofitClient.apiService.crearMaterialMultipart(
                    token = auth,
                    titulo = tituloPart,
                    unidad = unidadPart,
                    ramo = ramoPart,
                    descripcion = descPart,
                    archivo = archivoPart
                )

                if (response.isSuccessful) {
                    cargarMateriales()
                    onResultado(true, "Archivo subido al servidor con éxito")
                } else {
                    val detalle = response.errorBody()?.string()?.take(120) ?: ""
                    onResultado(false, "Error (${response.code()}): $detalle")
                }
            } catch (e: Exception) {
                onResultado(false, "Error de conexión: ${e.localizedMessage}")
            } finally {
                PisLoading.value = false
            }
        }
    }

    fun descargarMaterialOffline(
        context: Context,
        material: MaterialDto,
        onResultado: (MaterialOffline?) -> Unit
    ) {
        viewModelScope.launch {
            val db = OfflineDbHelper(context)
            val guardado = db.descargarYGuardar(context, material)
            if (guardado != null) {
                PmaterialesOffline.value = db.obtenerDescargados()
            }
            onResultado(guardado)
        }
    }

    fun cargarMaterialesOffline(context: Context) {
        val db = OfflineDbHelper(context)
        PmaterialesOffline.value = db.obtenerDescargados()
    }

    fun cargarMensajes() {
        val auth = Ptoken.value ?: return
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.getMensajes(auth)
                if (response.isSuccessful && response.body() != null) {
                    val lista = response.body()!!
                    PlistaConsultas.value = lista
                    val ultimoAviso = lista.lastOrNull { it.asignatura.startsWith("AVISO:") }
                    if (ultimoAviso != null) {
                        PcomunicadoTitulo.value = ultimoAviso.asignatura.removePrefix("AVISO:").trim()
                        PcomunicadoCuerpo.value = ultimoAviso.pregunta
                        PcomunicadoAutor.value = ultimoAviso.remitente_nombre
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun enviarMensaje(asignatura: String, pregunta: String, onResultado: (Boolean) -> Unit) {
        val auth = Ptoken.value ?: return
        viewModelScope.launch {
            try {
                val req = CrearMensajeRequest(
                    remitente_nombre = PnombreUsuario.value,
                    rol_remitente = if (PesDocente.value) "DOCENTE" else "ESTUDIANTE",
                    asignatura = asignatura,
                    pregunta = pregunta.trim()
                )
                val response = RetrofitClient.apiService.enviarMensaje(auth, req)
                if (response.isSuccessful) {
                    cargarMensajes()
                    onResultado(true)
                } else {
                    onResultado(false)
                }
            } catch (e: Exception) {
                onResultado(false)
            }
        }
    }

    fun responderMensaje(id: Int, respuesta: String, onResultado: (Boolean) -> Unit) {
        val auth = Ptoken.value ?: return
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.responderMensaje(
                    token = auth,
                    id = id,
                    request = ResponderMensajeRequest(respuesta.trim())
                )
                if (response.isSuccessful) {
                    cargarMensajes()
                    onResultado(true)
                } else {
                    onResultado(false)
                }
            } catch (e: Exception) {
                onResultado(false)
            }
        }
    }

    fun publicarComunicadoInstitucional(titulo: String, cuerpo: String, onResultado: (Boolean) -> Unit) {
        val tituloFinal = titulo.ifBlank { "COMUNICADO INSTITUCIONAL" }.uppercase()
        PcomunicadoTitulo.value = tituloFinal
        PcomunicadoCuerpo.value = cuerpo.trim()
        PcomunicadoAutor.value = PnombreUsuario.value.ifBlank { "Docente Titular" }

        enviarMensaje(
            asignatura = "AVISO: $tituloFinal",
            pregunta = cuerpo.trim(),
            onResultado = onResultado
        )
    }

    fun inscribirRamo(nombreRamo: String) {
        PramosInscritos.value = PramosInscritos.value + nombreRamo
    }

    fun registrarEvaluacionCompletada(ramo: String, nota: String, porcentajeObtenido: Float) {
        val actualizado = HashMap(PramosEvaluados.value)
        actualizado.remove("")
        actualizado[ramo] = nota
        PramosEvaluados.value = actualizado

        val matRamo = PlistaMateriales.value.firstOrNull {
            it.ramo.orEmpty().equals(ramo, ignoreCase = true) && !Pprogreso.value.idsCompletados.contains(it.id)
        }
        if (matRamo != null) {
            marcarMaterialCompletado(matRamo.id)
        }
    }

    fun cargarProgreso() {
        val auth = Ptoken.value ?: return
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.getProgreso(auth)
                if (response.isSuccessful && response.body() != null) {
                    Pprogreso.value = response.body()!!
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun marcarMaterialCompletado(materialId: Int, onResultado: (Boolean) -> Unit = {}) {
        val auth = Ptoken.value ?: return
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.marcarProgreso(
                    token = auth,
                    request = MarcarProgresoRequest(materialId)
                )
                if (response.isSuccessful) {
                    cargarProgreso()
                    onResultado(true)
                } else {
                    onResultado(false)
                }
            } catch (e: Exception) {
                onResultado(false)
            }
        }
    }
}