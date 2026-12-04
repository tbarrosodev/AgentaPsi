package br.edu.agendapsi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PacienteDao {
    @Query("SELECT id FROM pacientes WHERE nome = :nome ORDER BY id LIMIT 1 OFFSET :indice")
    suspend fun buscarId(nome: String, indice: Int): Long?
    @Insert suspend fun inserir(paciente: PacienteEntity): Long
}
