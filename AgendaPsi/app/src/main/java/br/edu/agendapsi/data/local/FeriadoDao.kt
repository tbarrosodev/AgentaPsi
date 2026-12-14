package br.edu.agendapsi.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import br.edu.agendapsi.data.model.Feriado

@Dao
interface FeriadoDao {

    @Upsert
    suspend fun upsertAll(feriados: List<Feriado>)

    @Query("SELECT * FROM feriados WHERE date LIKE :ano || '%' ORDER BY date")
    suspend fun buscarPorAno(ano: String): List<Feriado>
}
