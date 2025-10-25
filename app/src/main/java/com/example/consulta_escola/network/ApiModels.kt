package com.example.consulta_escola.network

import com.google.gson.annotations.SerializedName

// Modelo de dados que será enviado (RequestBody) para a API
data class AuthRequest(
    @SerializedName("consumer_key") val consumerKey: String,
    @SerializedName("consumer_secret") val consumerSecret: String,
    @SerializedName("api_base") val apiBase: String = "https://gateway.apilib.prefeitura.sp.gov.br/sme/EscolaAberta/v1",
    @SerializedName("grant_type") val grantType: String = "client_credentials"
)

// Modelo de dados esperado na resposta (ResponseBody) da API
data class AuthResponse(
    @SerializedName("ok") val isOk: Boolean,
    @SerializedName("access_token") val accessToken: String?,
    @SerializedName("error") val error: String?,
    @SerializedName("expires_in") val expiresIn: Int?
)
    