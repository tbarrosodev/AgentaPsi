package br.edu.agendapsi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface TarefaDao {
    @Query("SELECT * FROM tarefas_demo ORDER BY ordem")
    suspend fun consultarTodas(): List<TarefaEntity>

    @Insert
    suspend fun inserirTodas(tarefas: List<TarefaEntity>)

    @Query("DELETE FROM tarefas_demo")
    suspend fun limpar()

    // A troca inteira é atômica: uma falha não deixa o cache pela metade.
    @Transaction
    suspend fun substituirTodas(tarefas: List<TarefaEntity>) {
        limpar()
        inserirTodas(tarefas)
    }
}
