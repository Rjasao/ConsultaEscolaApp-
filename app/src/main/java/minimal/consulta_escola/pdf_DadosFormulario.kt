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

// Importamos a classe Usuario que você já tem, pois vamos reutilizá-la
import minimal.consulta_escola.model.Usuario

/**
 * Representa um "pacote" com todos os dados necessários para preencher o PDF.
 */
data class pdf_DadosFormulario(
    val usuarios: List<Usuario>,
    val tipoPercurso: TipoPercurso,
    val data: String,
    val horarioSaida: String,
    val horarioRetorno: String,
    val destinos: List<String>,
    val justificativa: String,
    val observacoes: String,
    val nomeArquivo: String
)

/**
 * Enum para representar de forma segura o tipo de percurso selecionado.
 * Isso é melhor do que usar Strings como "Ida e Volta".
 */
enum class TipoPercurso {
    IDA_E_VOLTA,
    SO_IDA,
    SO_VOLTA,
    NENHUM // Caso nenhum seja selecionado
}
