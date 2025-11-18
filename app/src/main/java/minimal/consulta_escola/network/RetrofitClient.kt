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

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // URL para o nosso servidor de teste local (app.py)
    private const val LOCAL_AUTH_BASE_URL = "http://127.0.0.1:5000/"

    // URL base para a API REAL da prefeitura (para buscar escolas)
    private const val PREFEITURA_API_BASE_URL = "https://gateway.apilib.prefeitura.sp.gov.br/sme/EscolaAberta/v1/"

    // URL base para o endpoint de TOKEN REAL da prefeitura
    private const val PREFEITURA_TOKEN_BASE_URL = "https://gateway.apilib.prefeitura.sp.gov.br/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    // --- Nossas instâncias existentes ---

    // Instância para o SERVIDOR LOCAL (app.py)
    val localAuthInstance: ApiService by lazy {
        createRetrofitInstance(LOCAL_AUTH_BASE_URL).create(ApiService::class.java)
    }

    // Instância para a API DE CONSULTA DE ESCOLAS da prefeitura
    val prefeituraApiInstance: ApiService by lazy {
        createRetrofitInstance(PREFEITURA_API_BASE_URL).create(ApiService::class.java)
    }

    // --- NOVA INSTÂNCIA PARA AUTENTICAÇÃO REAL ---
    // Instância para a API DE TOKEN da prefeitura
    val prefeituraAuthInstance: AuthPrefeituraService by lazy {
        createRetrofitInstance(PREFEITURA_TOKEN_BASE_URL).create(AuthPrefeituraService::class.java)
    }

    // Função auxiliar para evitar repetição de código
    private fun createRetrofitInstance(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
