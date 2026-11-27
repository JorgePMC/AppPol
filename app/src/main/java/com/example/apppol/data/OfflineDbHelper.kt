package com.example.apppol.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL

data class MaterialOffline(
    val id: Int,
    val titulo: String,
    val unidad: String,
    val descripcion: String,
    val rutaLocal: String
)

class OfflineDbHelper(context: Context) : SQLiteOpenHelper(context, "offline_carabineros.db", null, 1) {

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

    suspend fun descargarYGuardar(context: Context, material: MaterialDto): Boolean = withContext(Dispatchers.IO) {
        try {
            val archivoLocal = File(context.filesDir, "material_${material.id}.pdf")
            URL(material.url_pdf).openStream().use { input ->
                archivoLocal.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            val db = writableDatabase
            val values = ContentValues().apply {
                put("id", material.id)
                put("titulo", material.titulo)
                put("unidad", material.unidad)
                put("descripcion", material.descripcion)
                put("ruta_local", archivoLocal.absolutePath)
            }
            db.insertWithOnConflict("materiales_offline", null, values, SQLiteDatabase.CONFLICT_REPLACE)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun obtenerDescargados(): List<MaterialOffline> {
        val lista = mutableListOf<MaterialOffline>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM materiales_offline", null)
        while (cursor.moveToNext()) {
            val ruta = cursor.getString(4)
            if (File(ruta).exists()) {
                lista.add(
                    MaterialOffline(
                        id = cursor.getInt(0),
                        titulo = cursor.getString(1),
                        unidad = cursor.getString(2),
                        descripcion = cursor.getString(3),
                        rutaLocal = ruta
                    )
                )
            }
        }
        cursor.close()
        return lista
    }
}