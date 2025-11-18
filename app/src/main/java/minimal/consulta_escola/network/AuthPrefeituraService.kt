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

import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * Interface dedicada exclusivamente para a autenticação na API da Prefeitura.
 * Ela segue as regras do comando cURL:
 * - @POST("token"): O endpoint específico para obter o token.
 * - @FormUrlEncoded: Indica que o corpo da requisição será no formato "key=value".
 * - @Field("grant_type"): Define o campo no corpo da requisição.
 * - @Header("Authorization"): Envia o cabeçalho de autorização Basic.
 */
interface AuthPrefeituraService {
    @FormUrlEncoded
    @POST("token")
    suspend fun getAccessToken(
        @Header("Authorization") authorization: String,
        @Field("grant_type") grantType: String = "client_credentials"
    ): Response<AuthResponse> // Podemos reutilizar nossa classe AuthResponse se o JSON de resposta tiver um campo "accessToken"
}
