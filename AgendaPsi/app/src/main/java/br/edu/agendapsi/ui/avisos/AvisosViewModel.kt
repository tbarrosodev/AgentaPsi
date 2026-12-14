package br.edu.agendapsi.ui.avisos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.agendapsi.data.repository.AvisoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AvisosViewModel(
    private val avisoRepository: AvisoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AvisosUiState())

    val uiState: StateFlow<AvisosUiState> = _uiState.asStateFlow()

    init {
        carregarAvisos()
    }

    fun carregarAvisos() {
        viewModelScope.launch {
            _uiState.update { estadoAtual ->
                estadoAtual.copy(carregando = true, erro = false)
            }

            try {
                val avisos = avisoRepository.listarAvisos()
                _uiState.update { estadoAtual ->
                    estadoAtual.copy(avisos = avisos, carregando = false)
                }
            } catch (e: Exception) {
                _uiState.update { estadoAtual ->
                    estadoAtual.copy(carregando = false, erro = true)
                }
            }
        }
    }
}
