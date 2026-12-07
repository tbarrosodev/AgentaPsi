package br.edu.agendapsi.data.repository

import br.edu.agendapsi.data.remote.TarefaDemo

data class ConsultaTarefas(
    val tarefas: List<TarefaDemo>,
    val usandoCache: Boolean = false
)

interface TarefasRepository {
    suspend fun consultarTarefas(): ConsultaTarefas
}
