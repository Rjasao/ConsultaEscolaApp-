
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
 */package minimal.consulta_escola.network

import android.content.Context
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val context: Context) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val prefs = context.getSharedPreferences("AUTH_PREFS", Context.MODE_PRIVATE)
        val token = prefs.getString("accessToken", null)

        val originalRequest = chain.request()

        if (token.isNullOrBlank()) {
            return chain.proceed(originalRequest)
        }

        // Adiciona o cabeçalho de autorização a todas as requisições
        val newRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        return chain.proceed(newRequest)
    }
}
    