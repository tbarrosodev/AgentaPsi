package br.edu.agendapsi.ui.feriados

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.agendapsi.data.repository.FeriadoRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FeriadosViewModel(
    private val feriadoRepository: FeriadoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeriadosUiState(ano = LocalDate.now().year))

    val uiState: StateFlow<FeriadosUiState> = _uiState.asStateFlow()

    init {
        buscarFeriados()
    }

    fun buscarFeriados() {
        viewModelScope.launch {
            _uiState.update { estadoAtual ->
                estadoAtual.copy(carregando = true, erro = false)
            }

            try {
                val feriados = feriadoRepository.buscarPorAno(_uiState.value.ano)
                _uiState.update { estadoAtual ->
                    estadoAtual.copy(feriados = feriados, carregando = false)
                }
            } catch (e: Exception) {
                _uiState.update { estadoAtual ->
                    estadoAtual.copy(
                        carregando = false,
                        erro = true,
                        mensagemErro = "Não foi possível buscar os feriados. Verifique a internet."
                    )
                }
            }
        }
    }

    fun anoAnterior() {
        _uiState.update { estadoAtual -> estadoAtual.copy(ano = estadoAtual.ano - 1) }
        buscarFeriados()
    }

    fun proximoAno() {
        _uiState.update { estadoAtual -> estadoAtual.copy(ano = estadoAtual.ano + 1) }
        buscarFeriados()
    }
}
