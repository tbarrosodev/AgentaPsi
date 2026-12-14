package br.edu.agendapsi.data.remote

import br.edu.agendapsi.data.model.Feriado
import retrofit2.http.GET
import retrofit2.http.Path

interface RemoteFeriadosApiDataSource {

    @GET("feriados/v1/{ano}")
    suspend fun listarFeriados(@Path("ano") ano: Int): List<Feriado>
}
