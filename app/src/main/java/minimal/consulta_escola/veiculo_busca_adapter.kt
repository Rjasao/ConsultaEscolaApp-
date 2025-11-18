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

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import minimal.consulta_escola.R
import minimal.consulta_escola.model.VeiculoEscolaItem // <-- PASSO 1: ADICIONAR O IMPORT

class VeiculoBuscaAdapter(
    private val onItemClicked: (VeiculoEscolaItem) -> Unit
) : RecyclerView.Adapter<VeiculoBuscaAdapter.ViewHolder>() {

    private var escolas: List<VeiculoEscolaItem> = listOf()

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nomeEscola: TextView = itemView.findViewById(R.id.textView_nome_escola)
        private val tipoRedeEscola: TextView = itemView.findViewById(R.id.textView_tipo_rede_escola)

        // PASSO 2: CORRIGIR AS PROPRIEDADES DENTRO DA FUNÇÃO BIND
        fun bind(escola: VeiculoEscolaItem) {
            nomeEscola.text = escola.nomesc // Use 'nomesc' em vez de 'nome'
            tipoRedeEscola.text = "${escola.tipoesc} / ${escola.rede}" // Use 'tipoesc' em vez de 'tipo'
            itemView.setOnClickListener { onItemClicked(escola) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.veiculo_item_resultado_busca, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(escolas[position])
    }

    override fun getItemCount(): Int = escolas.size

    fun submitList(newEscolas: List<VeiculoEscolaItem>) {
        escolas = newEscolas
        notifyDataSetChanged() // Usando notifyDataSetChanged para simplicidade, como no seu código original
    }
}
