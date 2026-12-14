package br.edu.agendapsi.ui.avisos

import br.edu.agendapsi.data.local.AvisoEntity

data class AvisosUiState(
    val carregando: Boolean = false,
    val erro: Boolean = false,
    val avisos: List<AvisoEntity> = emptyList()
)
