package com.example.appmovil.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmovil.repository.data.AppDatabase
import com.example.appmovil.repository.models.CondicionesAmbientales
import com.example.appmovil.repository.models.Informe
import com.example.appmovil.retrofit.SyncManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

// Historial de protocolos emitidos: el técnico registra el informe al generarlo
// y el administrador lo revisa, edita o elimina desde su panel.
class InformeViewModel(application: Application) : AndroidViewModel(application) {

    private val informeDao = AppDatabase.getDatabase(application).informeDao()
    private val syncManager = SyncManager(application)

    val informes: StateFlow<List<Informe>> = informeDao.getAllInformes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun registrar(
        medicionId: Long,
        empresaId: Long,
        sucursalId: Long,
        maquinaId: Long,
        usuarioId: Long,
        codigo: String,
        categoria: String,
        valores: String,
        observaciones: String,
        precio: Double?,
        fechaHora: String,
        pdfPath: String,
        previaValores: String? = null,
        previaFecha: String? = null,
        fotoPath: String? = null,
        condiciones: CondicionesAmbientales = CondicionesAmbientales()
    ) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val existente = informeDao.getInformeByMedicion(medicionId)
                if (existente != null) {
                    // Si se vuelve a emitir el protocolo de la misma medición,
                    // se reemplaza el PDF anterior para no dejar archivos huérfanos.
                    informeDao.updateInforme(
                        existente.copy(
                            empresaId = empresaId,
                            sucursalId = sucursalId,
                            maquinaId = maquinaId,
                            usuarioId = usuarioId,
                            codigo = codigo,
                            categoria = categoria,
                            valores = valores,
                            observaciones = observaciones,
                            precio = precio,
                            fechaHora = fechaHora,
                            pdfPath = pdfPath,
                            previaValores = previaValores,
                            previaFecha = previaFecha,
                            fotoPath = fotoPath,
                            condiciones = condiciones
                        )
                    )
                    if (existente.pdfPath != pdfPath) {
                        runCatching { File(existente.pdfPath).delete() }
                    }
                } else {
                    informeDao.insertInforme(
                        Informe(
                            medicionId = medicionId,
                            empresaId = empresaId,
                            sucursalId = sucursalId,
                            maquinaId = maquinaId,
                            usuarioId = usuarioId,
                            codigo = codigo,
                            categoria = categoria,
                            valores = valores,
                            observaciones = observaciones,
                            precio = precio,
                            fechaHora = fechaHora,
                            pdfPath = pdfPath,
                            previaValores = previaValores,
                            previaFecha = previaFecha,
                            fotoPath = fotoPath,
                            condiciones = condiciones
                        )
                    )
                }
            }
        }
    }

    fun actualizar(informe: Informe) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                informeDao.updateInforme(informe)
            }
        }
    }

    fun eliminar(informe: Informe, onEliminado: () -> Unit = {}) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                runCatching { File(informe.pdfPath).delete() }
                informeDao.deleteInforme(informe.id)
                syncManager.eliminarInforme(informe.id)
            }
            onEliminado()
        }
    }

    suspend fun getInforme(id: Long): Informe? = withContext(Dispatchers.IO) {
        informeDao.getInformeById(id)
    }

    suspend fun getInformePorMedicion(medicionId: Long): Informe? = withContext(Dispatchers.IO) {
        informeDao.getInformeByMedicion(medicionId)
    }
}
