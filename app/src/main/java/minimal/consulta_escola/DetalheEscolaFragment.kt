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

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import minimal.consulta_escola.R
import minimal.consulta_escola.model.Escola

/**
 * Fragmento responsável por exibir os detalhes completos de uma única escola.
 * Ele recebe os dados da escola através de 'arguments'.
 */
class DetalheEscolaFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // "Infla" (cria) a view para este fragmento usando o nosso novo arquivo de layout
        return inflater.inflate(R.layout.fragment_detalhe_escola, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Tenta recuperar o objeto 'Escola' que foi passado pela MainActivity.
        // O objeto Escola precisa ser Parcelable para isso funcionar.
        val escola = arguments?.getParcelable<Escola>("ESCOLA_SELECIONADA")

        // Encontra os componentes de texto (TextViews) no layout
        val nomeTextView: TextView = view.findViewById(R.id.tv_detalhe_nome)
        val detalhesCompletosTextView: TextView = view.findViewById(R.id.tv_detalhe_completo)

        // Preenche os TextViews com os dados da escola, somente se ela não for nula
        escola?.let {
            // Define o título da Activity (opcional, mas melhora a UX)
            activity?.title = it.nomesc?.trim() ?: "Detalhes da Escola"

            nomeTextView.text = it.nomesc?.trim()
            detalhesCompletosTextView.text = formatarDetalhes(it)
        }
    }

    /**
     * Função auxiliar para formatar todos os detalhes da escola em uma única String
     * para fácil exibição.
     */
    private fun formatarDetalhes(escola: Escola): String {
        // Formata o CEP para o padrão 00000-000 de forma segura
        val cepFormatado = escola.cep?.toString()?.padStart(8, '0')?.let {
            if (it.length == 8) "${it.substring(0, 5)}-${it.substring(5)}" else it
        } ?: "Não informado"

        return """
            Diretoria: ${escola.diretoria?.trim() ?: "Não informado"}
            Endereço: ${escola.endereco?.trim() ?: ""}, ${escola.numero?.trim() ?: ""}
            Bairro: ${escola.bairro?.trim() ?: "Não informado"}
            CEP: $cepFormatado
            Telefone: ${escola.tel1?.trim() ?: "Não informado"}
            Email: ${escola.email?.trim() ?: "Não informado"}
            Código da UE: ${escola.codesc?.trim() ?: "Não informado"}
            Situação: ${escola.situacao?.trim() ?: "Não informado"}
            Rede: ${escola.rede?.trim() ?: "Não informado"}
        """.trimIndent()
    }
}
