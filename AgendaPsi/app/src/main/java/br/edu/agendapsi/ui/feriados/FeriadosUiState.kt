package br.edu.agendapsi.ui.feriados

import br.edu.agendapsi.data.model.Feriado

data class FeriadosUiState(
    val carregando: Boolean = false,
    val erro: Boolean = false,
    val mensagemErro: String = "",
    val ano: Int = 0,
    val feriados: List<Feriado> = emptyList()
)
