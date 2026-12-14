package br.edu.agendapsi.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitApiHelper {

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://brasilapi.com.br/api/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val feriadosApi: RemoteFeriadosApiDataSource =
        retrofit.create(RemoteFeriadosApiDataSource::class.java)
}
