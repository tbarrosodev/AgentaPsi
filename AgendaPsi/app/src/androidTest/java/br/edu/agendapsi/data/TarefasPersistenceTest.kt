package br.edu.agendapsi.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import br.edu.agendapsi.data.local.ClinicaDatabase
import br.edu.agendapsi.data.local.TarefaEntity
import br.edu.agendapsi.data.remote.TarefaDemo
import br.edu.agendapsi.data.remote.TarefasApi
import br.edu.agendapsi.data.repository.RoomTarefasRepository
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TarefasPersistenceTest {
    private val contexto: Context = ApplicationProvider.getApplicationContext()

    @Test fun tarefasContinuamDisponiveisSemApiAposReabrirBanco() = runBlocking<Unit> {
        val nome = "tarefas-${UUID.randomUUID()}.db"
        val tarefas = listOf(TarefaDemo("Preparar sala", false), TarefaDemo("Conferir agenda", true))
        try {
            val banco = Room.databaseBuilder(contexto, ClinicaDatabase::class.java, nome).build()
            try {
                val api = object : TarefasApi {
                    override suspend fun consultarTarefas() = tarefas
                }
                RoomTarefasRepository(banco.tarefaDao(), api).consultarTarefas()
            } finally { banco.close() }

            val reaberto = Room.databaseBuilder(contexto, ClinicaDatabase::class.java, nome).build()
            try {
                val offline = object : TarefasApi {
                    override suspend fun consultarTarefas(): List<TarefaDemo> = throw IOException("Sem conexão")
                }
                val resultado = RoomTarefasRepository(reaberto.tarefaDao(), offline).consultarTarefas()
                assertEquals(tarefas, resultado.tarefas)
                assertTrue(resultado.usandoCache)
            } finally { reaberto.close() }
        } finally { contexto.deleteDatabase(nome) }
    }

    @Test fun substituicaoComFalhaPreservaCopiaAnterior() = runBlocking<Unit> {
        val banco = Room.inMemoryDatabaseBuilder(contexto, ClinicaDatabase::class.java).build()
        try {
            val dao = banco.tarefaDao()
            val anterior = listOf(TarefaEntity(0, "Tarefa salva", false))
            dao.substituirTodas(anterior)
            try {
                dao.substituirTodas(listOf(TarefaEntity(0, "Nova", true), TarefaEntity(0, "ID repetido", false)))
                fail("Deveria rejeitar a chave repetida")
            } catch (_: android.database.sqlite.SQLiteConstraintException) {
                assertEquals(anterior, dao.consultarTodas())
            }
        } finally { banco.close() }
    }

    @Test fun migracaoDaVersao3PreservaProfissionaisEAvisosEAdicionaTarefas() = runBlocking<Unit> {
        val nome = "migracao-tarefas-${UUID.randomUUID()}.db"
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val schema = assets.open("br.edu.agendapsi.data.local.ClinicaDatabase/3.json")
            .bufferedReader().use { JSONObject(it.readText()).getJSONObject("database") }
        try {
            contexto.openOrCreateDatabase(nome, Context.MODE_PRIVATE, null).use { antigo ->
                val entidades = schema.getJSONArray("entities")
                for (i in 0 until entidades.length()) {
                    val entidade = entidades.getJSONObject(i)
                    val tabela = entidade.getString("tableName")
                    antigo.execSQL(entidade.getString("createSql").replace("\${TABLE_NAME}", tabela))
                    val indices = entidade.getJSONArray("indices")
                    for (j in 0 until indices.length()) {
                        antigo.execSQL(indices.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", tabela))
                    }
                }
                val queries = schema.getJSONArray("setupQueries")
                for (i in 0 until queries.length()) antigo.execSQL(queries.getString(i))
                antigo.execSQL("INSERT INTO profissionais (id, nome) VALUES (99, 'Profissional preservado')")
                antigo.execSQL("INSERT INTO avisos (id, titulo, mensagem, data) VALUES (99, 'Aviso preservado', 'Mensagem', '2026-12-07')")
                antigo.version = 3
            }
            val atualizado = Room.databaseBuilder(contexto, ClinicaDatabase::class.java, nome).build()
            try {
                assertEquals(99L, atualizado.profissionalDao().buscarId("Profissional preservado"))
                assertEquals("Aviso preservado", atualizado.avisoDao().listarTodos().single().titulo)
                assertTrue(atualizado.tarefaDao().consultarTodas().isEmpty())
                val tarefa = TarefaEntity(0, "Após migração", true)
                atualizado.tarefaDao().substituirTodas(listOf(tarefa))
                assertEquals(listOf(tarefa), atualizado.tarefaDao().consultarTodas())
            } finally { atualizado.close() }
        } finally { contexto.deleteDatabase(nome) }
    }
}
