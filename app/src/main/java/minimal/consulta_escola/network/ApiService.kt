/*
 * Copyright (c) 2025 Ricardo T. Bela. All rights reserved.
 *
 * Este arquivo é parte do projeto Consulta Escola, idealizado e desenvolvido por
 * Arquiteto Master Prof. Ricardo T. Bela.
 *
 * Autor: Arquiteto Master Prof. Ricardo T. Bela
 * Data de Criação: 07/11/2025
 *
 * Descrição: Este fragmento é o coração do aplicativo, responsável por
 * gerenciar a busca, a exibição da lista de escolas, os detalhes de uma
 * escola específica e a navegação entre os dados secundários.
 */
package minimal.consulta_escola.network

import minimal.consulta_escola.model.ApiResponse
import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ✅ ESTA É A FUNÇÃO QUE ESTAVA FALTANDO
    @GET("api/escolas/")
    suspend fun searchEscolas(
        @Header("Authorization") token: String,
        @Query("search") searchTerm: String
    ): Response<ApiResponse>

    // Função padrão para a maioria dos detalhes
    @GET("api/{path}/{codesc}")
    suspend fun getDetailsData(
        @Header("Authorization") token: String,
        @Path("path") path: String,
        @Path("codesc") codesc: String
    ): Response<JsonElement>

    // Função especial para o endpoint que precisa de uma barra no final
    @GET("api/{path}/{codesc}/")
    suspend fun getDetailsDataWithSlash(
        @Header("Authorization") token: String,
        @Path("path") path: String,
        @Path("codesc") codesc: String
    ): Response<JsonElement>

    @GET("api/dtatualizacao/")
    suspend fun getDtaAtualizacao(
        @Header("Authorization") token: String
    ): Response<ApiResponse>

}
