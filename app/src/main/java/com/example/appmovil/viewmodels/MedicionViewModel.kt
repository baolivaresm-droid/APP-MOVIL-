package com.example.appmovil.viewmodels

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmovil.repository.data.AppDatabase
import com.example.appmovil.repository.models.CondicionesAmbientales
import com.example.appmovil.repository.models.Medicion
import com.example.appmovil.retrofit.SyncManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class MedicionViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val medicionDao = db.medicionDao()
    private val informeDao = db.informeDao()
    private val syncManager = SyncManager(application)

    private val _maquinaId = MutableStateFlow(0L)

    // Historial de la máquina seleccionada
    val mediciones: StateFlow<List<Medicion>> = _maquinaId
        .flatMapLatest { id ->
            if (id <= 0L) flowOf(emptyList()) else medicionDao.getMedicionesByMaquina(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Foto de evidencia tomada en terreno. Se conserva en la medición para
    // poder regenerar el protocolo PDF al editarla o volver a emitirlo.
    private val _fotoEvidencia = MutableStateFlow<String?>(null)
    val fotoEvidencia: StateFlow<String?> = _fotoEvidencia.asStateFlow()

    fun observarMaquina(maquinaId: Long) {
        _maquinaId.value = maquinaId
    }

    fun setFotoEvidencia(uri: String?) {
        _fotoEvidencia.value = uri
    }

    fun limpiarFotoEvidencia() {
        _fotoEvidencia.value = null
    }

    fun guardarMedicion(
        maquinaId: Long,
        usuarioId: Long?,
        valores: String,
        observaciones: String,
        fechaHora: String,
        precio: Double? = null,
        fotoPath: String? = null,
        condiciones: CondicionesAmbientales = CondicionesAmbientales(),
        onGuardada: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = withContext(Dispatchers.IO) {
                medicionDao.insertMedicion(
                    Medicion(
                        maquinaId = maquinaId,
                        usuarioId = usuarioId?.takeIf { it > 0L },
                        valores = valores.trim(),
                        observaciones = observaciones.trim(),
                        fechaHora = fechaHora,
                        precio = precio,
                        fotoPath = fotoPath,
                        condiciones = condiciones
                    )
                )
            }
            onGuardada(id)
        }
    }

    // Edición de una medición: permite corregir valores, observaciones o precio.
    // La foto se conserva para poder regenerar el protocolo PDF.
    fun editarMedicion(
        medicionId: Long,
        valores: String,
        observaciones: String,
        fechaHora: String,
        precio: Double?,
        fotoPath: String? = null,
        condiciones: CondicionesAmbientales? = null
    ) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val actual = medicionDao.getMedicionById(medicionId) ?: return@withContext
                medicionDao.updateMedicion(
                    actual.copy(
                        valores = valores.trim(),
                        observaciones = observaciones.trim(),
                        fechaHora = fechaHora,
                        precio = precio,
                        fotoPath = fotoPath,
                        condiciones = condiciones ?: actual.condiciones
                    )
                )
            }
        }
    }

    // Elimina la medición, su foto de evidencia y el PDF del protocolo asociado.
    fun eliminarMedicion(medicionId: Long, onEliminada: () -> Unit = {}) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val medicion = medicionDao.getMedicionById(medicionId)
                informeDao.getInformeByMedicion(medicionId)?.let { informe ->
                    runCatching { File(informe.pdfPath).delete() }
                }
                borrarFoto(medicion?.fotoPath)
                medicionDao.deleteMedicion(medicionId)
                syncManager.eliminarMedicion(medicionId)
            }
            onEliminada()
        }
    }

    private fun borrarFoto(ruta: String?) {
        if (ruta.isNullOrBlank()) return
        val uri = Uri.parse(ruta)
        val archivo = when (uri.scheme) {
            "file" -> uri.path?.let { File(it) }
            null -> File(ruta)
            else -> null
        }
        archivo?.let { runCatching { it.delete() } }
    }

    // Lecturas puntuales para el informe del protocolo
    suspend fun getMedicion(id: Long): Medicion? = withContext(Dispatchers.IO) {
        medicionDao.getMedicionById(id)
    }

    suspend fun historialDe(maquinaId: Long): List<Medicion> = withContext(Dispatchers.IO) {
        medicionDao.getListaMedicionesByMaquina(maquinaId)
    }
}
