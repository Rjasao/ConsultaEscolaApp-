/*
 * Copyright (c) 2025 Ricardo T. Bela. All rights reserved.
 *
 * Este arquivo é parte do projeto Consulta Escola, idealizado e desenvolvido por
 * Arquiteto Master Prof. Ricardo T. Bela.
 *
 * Autor: Arquiteto Master Prof. Ricardo T. Bela
 * Data de Criação: 07/11/2025
 */
package minimal.consulta_escola

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import minimal.consulta_escola.R

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Aguarda 1.5 segundos para a splash screen
        Handler(Looper.getMainLooper()).postDelayed({
            // Sempre navega para a MainActivity com a instrução de se (re)conectar.
            navigateToMainAndConnect()
        }, 1500)
    }

    private fun navigateToMainAndConnect() {
        val intent = Intent(this, MainActivity::class.java).apply {
            // Usaremos uma nova flag mais clara: "AUTO_CONNECT_ON_START"
            putExtra("AUTO_CONNECT_ON_START", true)
        }
        startActivity(intent)
        finish() // Finaliza a SplashActivity para não poder voltar a ela
    }
}
