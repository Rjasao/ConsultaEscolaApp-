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

import com.google.gson.annotations.SerializedName

/**
 * Representa a resposta JSON da API de autenticação da Prefeitura.
 * Esta classe serve como o "contrato" de dados. A biblioteca Gson a utiliza
 * para converter o JSON recebido em um objeto Kotlin.
 */
data class AuthResponse(
    // A API real retorna "access_token". Esta anotação mapeia
    // o campo do JSON para a nossa propriedade "accessToken".
    @SerializedName("access_token")
    val accessToken: String?,

    // Mapeia o campo "error" do JSON, caso a requisição falhe.
    @SerializedName("error")
    val error: String?,

    // Campos adicionais que a API da prefeitura retorna
    @SerializedName("scope")
    val scope: String?,

    @SerializedName("token_type")
    val tokenType: String?,

    @SerializedName("expires_in")
    val expiresIn: Int?
)
    