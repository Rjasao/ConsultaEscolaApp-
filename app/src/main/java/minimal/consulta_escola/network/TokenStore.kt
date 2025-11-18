/*
 * Copyright (c) 2025 Ricardo T. Bela. All rights reserved.
 *
 * Este arquivo é parte do projeto Consulta Escola, idealizado e desenvolvido por
 * Arquiteto Master Prof. Ricardo T. Bela.
 *
 * Autor: Arquiteto Master Prof. Ricardo T. Bela
 * Data de Criação: 07/11/2025
 */
package minimal.consulta_escola.network

import android.content.Context

object TokenStore {
    // 🔧 Troque pelos nomes que você realmente usa ao salvar o token na MainActivity
    private const val PREFERENCES_NAME = "APP_PREFS"
    private const val KEY_TOKEN = "AUTH_TOKEN"

    fun getToken(context: Context): String? {
        val prefsCandidates = listOf(PREFERENCES_NAME, "prefs", "auth_prefs")
        val keyCandidates   = listOf(KEY_TOKEN, "auth_token", "token", "ACCESS_TOKEN")
        for (p in prefsCandidates) {
            val sp = context.getSharedPreferences(p, Context.MODE_PRIVATE)
            for (k in keyCandidates) {
                val v = sp.getString(k, null)
                if (!v.isNullOrBlank()) return v
            }
        }
        return null
    }
}
