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

import android.R
import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import minimal.consulta_escola.model.Escola

class EscolaAdapter(
    private var escolas: List<Escola>,
    private val onItemClicked: (Escola) -> Unit
) : RecyclerView.Adapter<EscolaAdapter.EscolaViewHolder>() {



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EscolaViewHolder {
        // Se tiver um layout custom (ex.: R.layout.item_escola_resultado), troque aqui:
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.simple_list_item_2, parent, false)
        return EscolaViewHolder(view)
    }

    override fun onBindViewHolder(holder: EscolaViewHolder, position: Int) {
        holder.bind(escolas[position], onItemClicked)
    }

    override fun getItemCount(): Int = escolas.size

    // ViewHolder que representa cada item da lista
    class EscolaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nomeEscolaTextView: TextView = itemView.findViewById(R.id.text1) // Exemplo, ajuste o ID se usar um layout customizado

        fun bind(escola: Escola, onItemClicked: (Escola) -> Unit) {
            // Formata o nome da escola para exibição
            val textoExibicao = "${escola.tipoesc ?: ""} ${escola.nomesc ?: ""}".trim()
            nomeEscolaTextView.text = textoExibicao

            // Define o listener de clique para o item
            itemView.setOnClickListener {
                onItemClicked(escola)
            }
        }
    }
    /** Chame isto no fragment para atualizar a lista */
    @SuppressLint("NotifyDataSetChanged")
    fun updateData(novaLista: List<Escola>) {
        this.escolas = novaLista
        notifyDataSetChanged()
    }

}
