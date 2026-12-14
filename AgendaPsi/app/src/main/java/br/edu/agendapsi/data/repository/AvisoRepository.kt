package br.edu.agendapsi.data.repository

import br.edu.agendapsi.data.local.AvisoDao
import br.edu.agendapsi.data.local.AvisoEntity
import br.edu.agendapsi.data.local.avisosDeExemplo

class AvisoRepository(
    private val localAvisoDataSource: AvisoDao
) {

    suspend fun listarAvisos(): List<AvisoEntity> {
        if (localAvisoDataSource.contar() == 0) {
            localAvisoDataSource.inserirTodos(avisosDeExemplo)
        }
        return localAvisoDataSource.listarTodos()
    }
}
