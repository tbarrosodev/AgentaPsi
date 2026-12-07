package br.edu.agendapsi.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET

interface TarefasApi {
    @GET("tarefas")
    suspend fun consultarTarefas(): List<TarefaDemo>
}

@Serializable
data class TarefaDemo(val descricao: String, val concluida: Boolean)
