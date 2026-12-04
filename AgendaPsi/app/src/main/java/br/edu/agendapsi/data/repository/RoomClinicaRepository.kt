package br.edu.agendapsi.data.repository

import androidx.room.withTransaction
import br.edu.agendapsi.data.local.*
import br.edu.agendapsi.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime

class RoomClinicaRepository(private val db: ClinicaDatabase, private val clock: Clock) : ClinicaRepository {
    private val pacientes = db.pacienteDao()
    private val profissionais = db.profissionalDao()
    private val agendamentos = db.agendamentoDao()

    private suspend fun inicializar() {
        db.withTransaction {
            val bancoNovo = profissionais.contar() == 0
            val ana = profissionais.buscarId("Ana Costa")
                ?: profissionais.inserir(ProfissionalEntity(nome = "Ana Costa"))
            val bruno = profissionais.buscarId("Bruno Lima")
                ?: profissionais.inserir(ProfissionalEntity(nome = "Bruno Lima"))
            val ids = listOf(
                pacienteDeExemplo("Marina Alves"),
                pacienteDeExemplo("João Silva"),
                pacienteDeExemplo("Clara Souza"),
                pacienteDeExemplo("João Silva", indice = 1)
            )
            val agora = LocalDateTime.now(clock)
            val hoje = agora.toLocalDate()
            val inicio = LocalDate.of(2026, 12, 3)
            val fim = LocalDate.of(2026, 12, 7)
            val dias = generateSequence(inicio) { it.plusDays(1) }
                .takeWhile { it <= fim }.toMutableList()
            if (bancoNovo && hoje !in inicio..fim) dias.add(hoje)
            dias.forEach { dia -> inserirAtendimentos(dia, agora, ana, bruno, ids) }
        }
    }

    private suspend fun pacienteDeExemplo(nome: String, indice: Int = 0): Long =
        pacientes.buscarId(nome, indice) ?: pacientes.inserir(PacienteEntity(nome = nome))

    private suspend fun inserirAtendimentos(
        dia: LocalDate,
        agora: LocalDateTime,
        ana: Long,
        bruno: Long,
        ids: List<Long>
    ) {
        val diaEpoch = dia.toEpochDay()
        listOf(8, 9, 10, 11, 13, 14, 16, 17).forEachIndexed { i, hora ->
            val profissionalId = if (i % 2 == 0) ana else bruno
            val inicioMinutos = hora * 60
            val duracaoMinutos = 50
            if (agendamentos.temSobreposicao(
                    diaEpoch, profissionalId, inicioMinutos, inicioMinutos + duracaoMinutos
                )
            ) return@forEachIndexed

            val encerrado = !agora.isBefore(dia.atTime(hora, duracaoMinutos))
            val status = when {
                i == 2 -> StatusAgendamento.CANCELADO
                encerrado && i == 1 -> StatusAgendamento.FALTOU
                encerrado -> StatusAgendamento.CONCLUIDO
                i % 2 == 0 -> StatusAgendamento.CONFIRMADO
                else -> StatusAgendamento.AGENDADO
            }
            agendamentos.inserir(AgendamentoEntity(
                pacienteId = ids[i % ids.size],
                profissionalId = profissionalId,
                diaEpoch = diaEpoch,
                inicioMinutos = inicioMinutos,
                duracaoMinutos = duracaoMinutos,
                modalidade = if (i % 2 == 0) Modalidade.PRESENCIAL else Modalidade.ONLINE,
                status = status
            ))
        }
    }

    // Todas as entradas aguardam a carga inicial. Uma falha reverte a transação e permite tentar de novo.
    override fun observarAgenda(dia: Long, profissionalId: Long?): Flow<List<AgendamentoResumo>> =
        agendamentos.observarAgenda(dia, profissionalId).onStart { inicializar() }
    override fun observarProfissionais(): Flow<List<ProfissionalEntity>> =
        profissionais.observarTodos().onStart { inicializar() }
}
