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
package minimal.consulta_escola.model

import com.google.gson.annotations.SerializedName

/**
 * Modelo de dados para representar uma única escola do arquivo JSON.
 */
data class VeiculoEscolaItem(
    @SerializedName("CODESC")
    val codigo: String,

    @SerializedName("TIPOESC")
    val tipoesc: String, // <-- CORRIGIDO DE 'tipo' PARA 'tipoesc'

    @SerializedName("REDE")
    val rede: String,

    @SerializedName("NOMESC")
    val nomesc: String, // <-- CORRIGIDO DE 'nome' PARA 'nomesc'

    @SerializedName("ENDERECO")
    val endereco: String,

    @SerializedName("NUMERO")
    val numero: String,

    @SerializedName("BAIRRO")
    val bairro: String,

    @SerializedName("DREs")
    val dre: String
) {
    /**
     * Propriedade computada que formata os detalhes completos da escola
     * para exibição na interface do usuário.
     */
    val detalhesFormatados: String
        get() = """
            TIPO: $tipoesc
            REDE: $rede
            NOMESC: $nomesc
            End.: $endereco, $numero - $bairro / $dre
        """.trimIndent()
}
