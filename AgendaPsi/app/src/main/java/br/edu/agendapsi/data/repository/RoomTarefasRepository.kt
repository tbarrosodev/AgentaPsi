package br.edu.agendapsi.data.repository

import br.edu.agendapsi.data.local.TarefaDao
import br.edu.agendapsi.data.local.TarefaEntity
import br.edu.agendapsi.data.remote.TarefaDemo
import br.edu.agendapsi.data.remote.TarefasApi
import kotlinx.coroutines.CancellationException

// Mesmo fluxo do AulaPRMO: consulta remota, gravação local e fallback para o banco.
class RoomTarefasRepository(
    private val localDataSource: TarefaDao,
    private val remoteDataSource: TarefasApi
) : TarefasRepository {
    override suspend fun consultarTarefas(): ConsultaTarefas {
        val tarefas = try {
            remoteDataSource.consultarTarefas()
        } catch (erro: CancellationException) {
            throw erro
        } catch (erro: Exception) {
            val salvas = localDataSource.consultarTodas()
            // Sem uma cópia anterior, a tela precisa oferecer uma nova tentativa.
            if (salvas.isEmpty()) throw erro
            return ConsultaTarefas(
                salvas.map { TarefaDemo(it.texto, it.concluida) },
                usandoCache = true
            )
        }
        localDataSource.substituirTodas(tarefas.mapIndexed { indice, tarefa ->
            TarefaEntity(indice, tarefa.descricao, tarefa.concluida)
        })
        return ConsultaTarefas(tarefas)
    }
}
