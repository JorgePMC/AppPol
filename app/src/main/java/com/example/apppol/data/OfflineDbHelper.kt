package com.example.apppol.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class MaterialOffline(
    val id: Int,
    val titulo: String,
    val unidad: String,
    val descripcion: String,
    val rutaLocal: String
)

class OfflineDbHelper(context: Context) : SQLiteOpenHelper(context, "offline_carabineros.db", null, 3) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE materiales_offline (
                id INTEGER PRIMARY KEY,
                titulo TEXT,
                unidad TEXT,
                descripcion TEXT,
                ruta_local TEXT
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS materiales_offline")
        onCreate(db)
    }

    suspend fun descargarYGuardar(context: Context, material: MaterialDto): MaterialOffline? = withContext(Dispatchers.IO) {
        try {
            val tituloSeguro = material.titulo?.takeIf { it.isNotBlank() } ?: "Documento_Estudio"
            val unidadSegura = material.unidad?.takeIf { it.isNotBlank() } ?: "Unidad General"
            val descSegura = material.descripcion?.takeIf { it.isNotBlank() } ?: "Material oficial"
            val urlSegura = material.url_pdf?.trim().orEmpty()

            if (!urlSegura.startsWith("http") || urlSegura.contains("w3.org")) {
                return@withContext null
            }

            // Detectar extensión real desde la URL devuelta por Django (/media/materiales/...)
            val extUrl = urlSegura.substringBefore("?").substringAfterLast(".", "").lowercase()
            val extension = if (extUrl in listOf("pdf", "jpg", "jpeg", "png", "webp", "doc", "docx")) {
                extUrl
            } else {
                "pdf"
            }

            val nombreLimpio = tituloSeguro.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val nombreArchivo = "${nombreLimpio}_${material.id}.$extension"

            if (!context.filesDir.exists()) context.filesDir.mkdirs()
            val archivoLocal = File(context.filesDir, nombreArchivo)

            // 1. Descargar el archivo real desde tu servidor Django
            val conexion = (URL(urlSegura).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 20000
                instanceFollowRedirects = true
            }

            if (conexion.responseCode != HttpURLConnection.HTTP_OK) {
                return@withContext null
            }

            conexion.inputStream.use { input ->
                archivoLocal.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            if (!archivoLocal.exists() || archivoLocal.length() == 0L) {
                return@withContext null
            }

            // 2. Copiar también a la carpeta pública "Descargas/AulaPolicial" del celular
            guardarEnDescargasPublicas(context, archivoLocal, nombreArchivo, extension)

            // 3. Guardar en la Biblioteca Offline (SQLite)
            val db = writableDatabase
            val values = ContentValues().apply {
                put("id", material.id)
                put("titulo", tituloSeguro)
                put("unidad", unidadSegura)
                put("descripcion", descSegura)
                put("ruta_local", archivoLocal.absolutePath)
            }
            db.insertWithOnConflict("materiales_offline", null, values, SQLiteDatabase.CONFLICT_REPLACE)

            MaterialOffline(
                id = material.id,
                titulo = tituloSeguro,
                unidad = unidadSegura,
                descripcion = descSegura,
                rutaLocal = archivoLocal.absolutePath
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun guardarEnDescargasPublicas(context: Context, origen: File, nombreArchivo: String, extension: String) {
        try {
            val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension) ?: "application/octet-stream"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, nombreArchivo)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/AulaPolicial")
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        origen.inputStream().use { input -> input.copyTo(out) }
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                val dirDescargas = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!dirDescargas.exists()) dirDescargas.mkdirs()
                val destinoPublico = File(dirDescargas, nombreArchivo)
                origen.inputStream().use { input ->
                    FileOutputStream(destinoPublico).use { output -> input.copyTo(output) }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun obtenerDescargados(): List<MaterialOffline> {
        val lista = mutableListOf<MaterialOffline>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM materiales_offline", null)
        while (cursor.moveToNext()) {
            val ruta = cursor.getString(4) ?: continue
            if (File(ruta).exists()) {
                lista.add(
                    MaterialOffline(
                        id = cursor.getInt(0),
                        titulo = cursor.getString(1) ?: "Documento",
                        unidad = cursor.getString(2) ?: "Unidad",
                        descripcion = cursor.getString(3) ?: "",
                        rutaLocal = ruta
                    )
                )
            }
        }
        cursor.close()
        return lista
    }
}