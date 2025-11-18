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
 * Representa o corpo da requisição de autenticação.
 * É crucial que as anotações @SerializedName correspondam exatamente
 * às chaves que o servidor Python (app.py) espera receber no JSON.
 */
data class AuthRequest(

    // Esta variável Kotlin "consumerKey" será convertida para a chave JSON "consumer_key"
    @SerializedName("consumer_key")
    val consumerKey: String,

    // Esta variável Kotlin "consumerSecret" será convertida para a chave JSON "consumer_secret"
    @SerializedName("consumer_secret")
    val consumerSecret: String
)
