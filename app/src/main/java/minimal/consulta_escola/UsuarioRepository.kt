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

import android.content.Context
import android.util.Log
import minimal.consulta_escola.model.Usuario
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.IOException

class UsuarioRepository(private val context: Context) {

    private val gson = Gson()
    private val fileName = "usuarios.json"

    // Função para salvar a lista de usuários no arquivo JSON
    fun salvarUsuarios(usuarios: List<Usuario>) {
        try {
            val file = File(context.filesDir, fileName)
            val jsonString = gson.toJson(usuarios)
            file.writeText(jsonString)
            Log.d("UsuarioRepository", "Usuários salvos com sucesso em $fileName")
        } catch (e: IOException) {
            Log.e("UsuarioRepository", "Erro ao salvar usuários no JSON.", e)
        }
    }

    // Função para carregar a lista de usuários do arquivo JSON
    fun carregarUsuarios(): List<Usuario> {
        return try {
            val file = File(context.filesDir, fileName)
            if (!file.exists()) {
                Log.w("UsuarioRepository", "$fileName não encontrado. Retornando lista vazia.")
                return emptyList()
            }
            val jsonString = file.readText()
            if (jsonString.isBlank()) {
                return emptyList()
            }
            // Define o tipo da lista para que o Gson saiba como converter
            val listType = object : TypeToken<List<Usuario>>() {}.type
            gson.fromJson(jsonString, listType)
        } catch (e: IOException) {
            Log.e("UsuarioRepository", "Erro ao carregar usuários do JSON.", e)
            emptyList()
        } catch (e: Exception) {
            Log.e("UsuarioRepository", "Erro de parsing do JSON.", e)
            emptyList() // Retorna lista vazia se o JSON estiver mal formatado
        }
    }
}
