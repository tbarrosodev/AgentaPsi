package br.edu.agendapsi.data

import br.edu.agendapsi.data.local.TarefaDao
import br.edu.agendapsi.data.local.TarefaEntity
import br.edu.agendapsi.data.remote.TarefaDemo
import br.edu.agendapsi.data.remote.TarefasApi
import br.edu.agendapsi.data.repository.RoomTarefasRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class RoomTarefasRepositoryTest {
    private val tarefas = listOf(TarefaDemo("Conferir agenda", false), TarefaDemo("Preparar sala", true))

    @Test fun salvaRespostaERecuperaMesmasTarefasQuandoApiFalha() = runTest {
        val local = BancoTeste()
        var offline = false
        val repository = RoomTarefasRepository(local, api {
            if (offline) throw IOException("Sem conexão")
            tarefas
        })
        val online = repository.consultarTarefas()
        assertEquals(tarefas, online.tarefas)
        assertFalse(online.usandoCache)
        assertEquals(listOf(0, 1), local.registros.map { it.ordem })
        offline = true
        val cache = repository.consultarTarefas()
        assertEquals(tarefas, cache.tarefas)
        assertTrue(cache.usandoCache)
    }

    @Test fun respostaNovaSubstituiCacheInclusiveQuandoVazia() = runTest {
        val local = BancoTeste()
        var resposta = tarefas
        val repository = RoomTarefasRepository(local, api { resposta })
        repository.consultarTarefas()
        resposta = listOf(TarefaDemo("Nova tarefa", true))
        assertEquals(resposta, repository.consultarTarefas().tarefas)
        assertEquals(1, local.registros.size)
        assertEquals("Nova tarefa", local.registros.single().texto)
        resposta = emptyList()
        assertTrue(repository.consultarTarefas().tarefas.isEmpty())
        assertTrue(local.registros.isEmpty())
    }

    @Test fun falhaSemCachePropagaErroParaTelaOferecerNovaTentativa() = runTest {
        val erro = IOException("Sem conexão")
        try {
            RoomTarefasRepository(BancoTeste(), api { throw erro }).consultarTarefas()
            fail("Deveria propagar a falha")
        } catch (recebido: IOException) {
            assertSame(erro, recebido)
        }
    }

    @Test fun cancelamentoNaoConsultaNemAlteraCache() = runTest {
        val local = BancoTeste()
        local.registros = listOf(TarefaEntity(0, "Salva", false))
        val erro = CancellationException("Tela encerrada")
        try {
            RoomTarefasRepository(local, api { throw erro }).consultarTarefas()
            fail("Deveria respeitar o cancelamento")
        } catch (recebido: CancellationException) {
            assertSame(erro, recebido)
        }
        assertEquals(0, local.leituras)
        assertEquals("Salva", local.registros.single().texto)
    }

    @Test fun falhaAoSalvarNaoEApresentadaComoSucesso() = runTest {
        val local = BancoTeste()
        local.falharAoSalvar = true
        try {
            RoomTarefasRepository(local, api { tarefas }).consultarTarefas()
            fail("Deveria propagar a falha de persistência")
        } catch (_: IOException) {
            assertEquals(0, local.leituras)
        }
    }

    private fun api(responder: suspend () -> List<TarefaDemo>) = object : TarefasApi {
        override suspend fun consultarTarefas() = responder()
    }

    private class BancoTeste : TarefaDao {
        var registros = emptyList<TarefaEntity>()
        var leituras = 0
        var falharAoSalvar = false
        override suspend fun consultarTodas(): List<TarefaEntity> {
            leituras++
            return registros
        }
        override suspend fun inserirTodas(tarefas: List<TarefaEntity>) { registros = registros + tarefas }
        override suspend fun limpar() { registros = emptyList() }
        override suspend fun substituirTodas(tarefas: List<TarefaEntity>) {
            if (falharAoSalvar) throw IOException("Falha no banco")
            super.substituirTodas(tarefas)
        }
    }
}
