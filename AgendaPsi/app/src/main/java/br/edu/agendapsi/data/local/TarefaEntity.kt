package br.edu.agendapsi.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// A API de demonstração não fornece IDs. A posição preserva a ordem da resposta.
@Entity(tableName = "tarefas_demo")
data class TarefaEntity(
    @PrimaryKey val ordem: Int,
    val texto: String,
    val concluida: Boolean
)
