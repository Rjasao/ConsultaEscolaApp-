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

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

// @Parcelize permite que objetos desta classe sejam passados entre componentes (ex: Activities, Fragments)
@Parcelize
data class Escola(

    // @SerializedName garante que o campo do JSON seja mapeado para a propriedade correta,
    // mesmo que os nomes fossem diferentes.

    @SerializedName("codesc")
    val codesc: String?,

    @SerializedName("email")
    val email: String? = null,

    @SerializedName("dre")
    val dre: String? = null,

    @SerializedName("tipoesc")
    val tipoesc: String? = null,

    @SerializedName("nomesc")
    val nomesc: String? = null,

    @SerializedName("diretoria")
    val diretoria: String? = null,

    @SerializedName("subpref")
    val subpref: String? = null,

    @SerializedName("endereco")
    val endereco: String? = null,

    @SerializedName("numero")
    val numero: String? = null,

    @SerializedName("bairro")
    val bairro: String? = null,

    @SerializedName("cep")
    val cep: String? = null,

    @SerializedName("tel1")
    val tel1: String? = null,

    @SerializedName("tel2")
    val tel2: String? = null,

    @SerializedName("situacao")
    val situacao: String? = null,

    @SerializedName("coddist")
    val coddist: String? = null,

    @SerializedName("distrito")
    val distrito: String? = null,

    @SerializedName("setor")
    val setor: String? = null,

    @SerializedName("codinep")
    val codinep: String? = null,

    @SerializedName("cd_cie")
    val cd_cie: String? = null,

    @SerializedName("eh")
    val eh: String? = null,

    @SerializedName("fx_etaria")
    val fx_etaria: String? = null,

    @SerializedName("dt_criacao")
    val dt_criacao: String? = null,

    @SerializedName("ato_criacao")
    val ato_criacao: String? = null,

    @SerializedName("om_criacao")
    val om_criacao: String? = null,

    @SerializedName("dt_ini_conv")
    val dt_ini_conv: String? = null,

    @SerializedName("dt_ini_func")
    val dt_ini_func: String? = null,

    @SerializedName("dt_autoriza")
    val dt_autoriza: String? = null,

    @SerializedName("dt_extintao")
    val dt_extintao: String? = null,

    @SerializedName("nome_ant")
    val nome_ant: String? = null,

    @SerializedName("rede")
    val rede: String? = null,

    @SerializedName("latitude")
    val latitude: String? = null,

    @SerializedName("longitude")
    val longitude: String? = null,

    @SerializedName("database")
    val database: String? = null,

    @SerializedName("dom_criacao")
    val dom_criacao: String? = null,

    @SerializedName("ceu")
    val ceu: String? = null,

    @SerializedName("nomescofi")
    val nomescofi: String? = null,

    // ✅ ADICIONE ESTA PROPRIEDADE AQUI
    @SerializedName("dt_atualizacao")
    val dt_atualizacao: String? = null


) : Parcelable
