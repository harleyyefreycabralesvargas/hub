package com.arley.hub.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Guarda un valor serializable en un archivo JSON dentro de la carpeta privada de la app (no sale del celular).
 * Escritura segura: primero a un temporal y luego se renombra, y se conserva una copia ".bak" por si el archivo
 * principal se daña. Se expone como StateFlow para que la pantalla se actualice sola.
 */
class Almacen<T>(
    ctx: Context,
    nombre: String,
    private val serializador: KSerializer<T>,
    private val inicial: T,
) {
    private val archivo = File(ctx.filesDir, "$nombre.json")
    private val copia = File(ctx.filesDir, "$nombre.json.bak")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; coerceInputValues = true }
    private val candado = Mutex()
    private val _estado = MutableStateFlow(inicial)
    val estado: StateFlow<T> = _estado
    private var cargado = false

    val valor: T get() = _estado.value

    suspend fun cargar() = withContext(Dispatchers.IO) {
        candado.withLock {
            if (cargado) return@withLock
            _estado.value = leer(archivo) ?: leer(copia) ?: inicial
            cargado = true
        }
    }

    private fun leer(f: File): T? = runCatching {
        if (!f.isFile || f.length() == 0L) null else json.decodeFromString(serializador, f.readText())
    }.getOrNull()

    /** Aplica un cambio y lo guarda. Devuelve el nuevo valor. */
    suspend fun cambiar(f: (T) -> T): T = withContext(Dispatchers.IO) {
        candado.withLock {
            val nuevo = f(_estado.value)
            if (nuevo == _estado.value) return@withLock nuevo
            val tmp = File(archivo.parentFile, archivo.name + ".tmp")
            tmp.writeText(json.encodeToString(serializador, nuevo))
            if (archivo.isFile) runCatching { archivo.copyTo(copia, overwrite = true) }
            if (!tmp.renameTo(archivo)) { archivo.delete(); tmp.renameTo(archivo) }
            _estado.value = nuevo
            nuevo
        }
    }

    /** Texto JSON actual (para exportar una copia de respaldo). */
    fun comoTexto(): String = json.encodeToString(serializador, _estado.value)

    /** Reemplaza todo con un JSON de respaldo. Devuelve false si el texto no es válido. */
    suspend fun restaurar(texto: String): Boolean {
        val v = runCatching { json.decodeFromString(serializador, texto) }.getOrNull() ?: return false
        cambiar { v }
        return true
    }
}
