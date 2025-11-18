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
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.TextView
import minimal.consulta_escola.R
import minimal.consulta_escola.model.EscolaLocal

class DropdownEscolaAdapter(
    context: Context,
    // ✅ MUDANÇA 1: A lista original é guardada aqui, mas não é passada para o super construtor.
    private val todasAsEscolas: List<EscolaLocal>
) : ArrayAdapter<EscolaLocal>(context, 0, mutableListOf<EscolaLocal>()) { // ✅ Passa uma lista VAZIA para o pai.

    private val inflater: LayoutInflater = LayoutInflater.from(context)
    // A lista de sugestões que será realmente exibida.
    private var sugestoes: MutableList<EscolaLocal> = mutableListOf()

    // O adapter agora conta os itens da lista de sugestões.
    override fun getCount(): Int = sugestoes.size
    override fun getItem(position: Int): EscolaLocal? = sugestoes.getOrNull(position)

    private class ViewHolder {
        lateinit var nomeTextView: TextView
        lateinit var detalhesTextView: TextView
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            view = inflater.inflate(R.layout.dropdown_item_escola, parent, false)
            holder = ViewHolder()
            holder.nomeTextView = view.findViewById(R.id.tv_dropdown_nome_escola)
            holder.detalhesTextView = view.findViewById(R.id.tv_dropdown_tipo_rede_escola)
            view.tag = holder
        } else {
            view = convertView
            holder = convertView.tag as ViewHolder
        }

        getItem(position)?.let { escola ->
            holder.nomeTextView.text = escola.nomesc
            holder.detalhesTextView.text = "${escola.tipoesc} / ${escola.rede}"
        }

        return view
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val query = constraint?.toString()?.trim()?.uppercase()
                val filterResults = FilterResults()

                filterResults.values = if (query.isNullOrEmpty() || query.length < 3) {
                    // Se a busca for inválida, retorna uma lista vazia
                    emptyList<EscolaLocal>()
                } else {
                    // Filtra a partir da lista original completa
                    todasAsEscolas.filter {
                        it.nomesc.uppercase().contains(query)
                    }
                }
                return filterResults
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                // ✅ MUDANÇA 2: Lógica de publicação corrigida
                // Limpa a lista de sugestões interna.
                sugestoes.clear()
                if (results?.values is List<*>) {
                    // Adiciona os novos resultados.
                    sugestoes.addAll(results.values as List<EscolaLocal>)
                }
                // Notifica o adapter que os dados mudaram.
                notifyDataSetChanged()
            }

            override fun convertResultToString(resultValue: Any?): CharSequence {
                return (resultValue as? EscolaLocal)?.nomesc ?: ""
            }
        }
    }
}
