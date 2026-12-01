package com.example.appmovil.retrofit

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SyncUiState(
    val sincronizando: Boolean = false,
    val mensaje: String? = null,
    val error: Boolean = false,
    val resumen: SyncResumen? = null
)

class SyncViewModel(application: Application) : AndroidViewModel(application) {

    private val manager = SyncManager(application)

    private val _uiState = MutableStateFlow(SyncUiState())
    val uiState: StateFlow<SyncUiState> = _uiState.asStateFlow()

    fun sincronizar() {
        if (_uiState.value.sincronizando) return
        viewModelScope.launch {
            _uiState.update { it.copy(sincronizando = true, mensaje = null, error = false) }
            val resultado = manager.sincronizar()
            _uiState.update {
                resultado.fold(
                    onSuccess = { resumen ->
                        it.copy(
                            sincronizando = false,
                            resumen = resumen,
                            error = false,
                            mensaje = resumen.mensaje()
                        )
                    },
                    onFailure = { error ->
                        it.copy(
                            sincronizando = false,
                            error = true,
                            mensaje = "No se pudo sincronizar: ${error.message ?: "backend no disponible"}"
                        )
                    }
                )
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null, error = false) }
    }
}
