package com.example.ev2rinconsur.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ev2rinconsur.data.repository.Feriado
import com.example.ev2rinconsur.data.repository.FeriadosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FeriadosUiState(
    val cargando: Boolean = false,
    val feriados: List<Feriado> = emptyList(),
    val error: String? = null
)

/** Estado de la tarjeta de feriados del Home (IE 3.1.4). */
class FeriadosViewModel(
    private val repository: FeriadosRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeriadosUiState())
    val uiState: StateFlow<FeriadosUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        if (_uiState.value.cargando) return
        _uiState.value = _uiState.value.copy(cargando = true, error = null)
        viewModelScope.launch {
            repository.proximos().fold(
                onSuccess = { lista ->
                    _uiState.value = FeriadosUiState(cargando = false, feriados = lista)
                },
                onFailure = {
                    _uiState.value = FeriadosUiState(
                        cargando = false,
                        error = "No se pudieron cargar los feriados. Revisa tu conexión."
                    )
                }
            )
        }
    }
}
