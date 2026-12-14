package br.edu.agendapsi.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feriados")
data class Feriado(
    @PrimaryKey
    val date: String = "",
    val name: String = "",
    val weekday: String? = null
)
