package br.edu.agendapsi.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfissionalDao {
    @Query("SELECT * FROM profissionais ORDER BY nome, id")
    fun observarTodos(): Flow<List<ProfissionalEntity>>
    @Query("SELECT COUNT(*) FROM profissionais")
    suspend fun contar(): Int
    @Query("SELECT id FROM profissionais WHERE nome = :nome ORDER BY id LIMIT 1")
    suspend fun buscarId(nome: String): Long?
    @Insert suspend fun inserir(valor: ProfissionalEntity): Long
}
