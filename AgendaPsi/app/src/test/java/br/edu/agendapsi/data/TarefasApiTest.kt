package br.edu.agendapsi.data

import br.edu.agendapsi.data.remote.TarefasApi
import com.sun.net.httpserver.HttpServer
import java.io.File
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import okhttp3.MediaType.Companion.toMediaType
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class TarefasApiTest {
    @Test fun consultaRotaTarefasEDecodificaListaDoDbJson() = runBlocking<Unit> {
        // Gradle executa a partir de app; a validação direta usa a raiz do repositório.
        val arquivo = listOf(File("../../db.json"), File("db.json")).first { it.isFile }
        val json = Json { ignoreUnknownKeys = true }
        val tarefasJson = json.parseToJsonElement(arquivo.readText()).jsonObject.getValue("tarefas")
        val caminho = AtomicReference<String>()
        val servidor = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        servidor.createContext("/dbfake/test/agenda/tarefas") { chamada ->
            caminho.set(chamada.requestURI.path)
            val corpo = tarefasJson.toString().toByteArray(Charsets.UTF_8)
            chamada.responseHeaders.add("Content-Type", "application/json; charset=utf-8")
            chamada.sendResponseHeaders(200, corpo.size.toLong())
            chamada.responseBody.use { it.write(corpo) }
        }
        servidor.start()
        try {
            val api = Retrofit.Builder()
                .baseUrl("http://127.0.0.1:${servidor.address.port}/dbfake/test/agenda/")
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build().create(TarefasApi::class.java)
            val tarefas = api.consultarTarefas()
            assertEquals("/dbfake/test/agenda/tarefas", caminho.get())
            assertEquals(3, tarefas.size)
            assertEquals("Confirmar os horários de amanhã", tarefas.first().descricao)
            assertTrue(tarefas.first().concluida)
            assertFalse(tarefas.last().concluida)
        } finally { servidor.stop(0) }
    }
}
