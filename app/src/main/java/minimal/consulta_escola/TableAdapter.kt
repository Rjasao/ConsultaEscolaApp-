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
class TableAdapter(private var data: List<Pair<String, String>>
) : RecyclerView.Adapter<TableAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvChave: TextView = view.findViewById(R.id.tv_chave)
        val tvValor: TextView = view.findViewById(R.id.tv_valor)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tabela_linha, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = data[position]
        holder.tvChave.text = item.first
        holder.tvValor.text = item.second
    }

    override fun getItemCount() = data.size

    fun updateData(newData: List<Pair<String, String>>) {
        this.data = newData
        notifyDataSetChanged()
    }
}
