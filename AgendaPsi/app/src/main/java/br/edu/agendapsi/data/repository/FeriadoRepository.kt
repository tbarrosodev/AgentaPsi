package br.edu.agendapsi.data.repository

import br.edu.agendapsi.data.local.FeriadoDao
import br.edu.agendapsi.data.model.Feriado
import br.edu.agendapsi.data.remote.RemoteFeriadosApiDataSource

class FeriadoRepository(
    private val localFeriadoDataSource: FeriadoDao,
    private val remoteFeriadoDataSource: RemoteFeriadosApiDataSource,
) {

    suspend fun buscarPorAno(ano: Int): List<Feriado> {
        var feriados = emptyList<Feriado>()

        try {
            feriados = remoteFeriadoDataSource.listarFeriados(ano)
            localFeriadoDataSource.upsertAll(feriados)
        } catch (e: Exception) {
            feriados = localFeriadoDataSource.buscarPorAno(ano.toString())
            if (feriados.isEmpty()) throw e
        }

        return feriados
    }
}
