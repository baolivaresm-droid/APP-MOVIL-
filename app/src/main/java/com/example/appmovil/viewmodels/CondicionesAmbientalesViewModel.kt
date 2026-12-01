package com.example.appmovil.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmovil.repository.models.CondicionesAmbientales
import com.example.appmovil.retrofit.OpenMeteoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CondicionesUiState(
    val cargando: Boolean = false,
    val comuna: String? = null,
    val condiciones: CondicionesAmbientales? = null,
    val error: String? = null
)

class CondicionesAmbientalesViewModel : ViewModel() {

    private val repository = OpenMeteoRepository()

    private val _uiState = MutableStateFlow(CondicionesUiState())
    val uiState: StateFlow<CondicionesUiState> = _uiState.asStateFlow()

    fun cargar(comuna: String, forzar: Boolean = false) {
        val limpia = comuna.trim()
        if (limpia.isBlank()) {
            _uiState.update {
                it.copy(
                    comuna = null,
                    condiciones = null,
                    error = "La sucursal no tiene comuna configurada"
                )
            }
            return
        }
        val actual = _uiState.value
        if (!forzar && actual.comuna == limpia && actual.condiciones != null) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    cargando = true,
                    comuna = limpia,
                    error = null,
                    // Conserva las condiciones anteriores mientras refresca.
                    condiciones = if (actual.comuna == limpia) actual.condiciones else null
                )
            }
            val resultado = repository.obtener(limpia, forzar)
            _uiState.update {
                resultado.fold(
                    onSuccess = { condiciones ->
                        it.copy(cargando = false, condiciones = condiciones, error = null)
                    },
                    onFailure = { error ->
                        it.copy(
                            cargando = false,
                            error = error.message ?: "No se pudieron obtener las condiciones ambientales"
                        )
                    }
                )
            }
        }
    }

    fun fijarCondiciones(condiciones: CondicionesAmbientales?) {
        _uiState.update { it.copy(condiciones = condiciones, error = null) }
    }

    fun limpiar() {
        _uiState.value = CondicionesUiState()
    }
}
