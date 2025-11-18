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
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import minimal.consulta_escola.R
import minimal.consulta_escola.model.Usuario
import com.google.android.material.chip.Chip

class UsuarioAdapter(
    private var usuarios: List<Usuario>,
    private val onDeleteClicked: (Usuario) -> Unit // Função que será chamada ao clicar no "X"
) : RecyclerView.Adapter<UsuarioAdapter.UsuarioViewHolder>() {

    // Cria a view para cada item da lista (chamado poucas vezes)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsuarioViewHolder {
        val chip = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_usuario_cadastrado, parent, false) as Chip
        return UsuarioViewHolder(chip)
    }

    // Pega um item da lista e o exibe na view correspondente (chamado muitas vezes)
    override fun onBindViewHolder(holder: UsuarioViewHolder, position: Int) {
        val usuario = usuarios[position]
        holder.bind(usuario, onDeleteClicked)
    }

    // Retorna a quantidade total de itens na lista
    override fun getItemCount(): Int = usuarios.size

    // Função para atualizar a lista de usuários no adapter
    fun updateData(newUsuarios: List<Usuario>) {
        this.usuarios = newUsuarios
        notifyDataSetChanged() // Avisa o RecyclerView para redesenhar a lista
    }

    // Classe interna que representa a view de cada item
    class UsuarioViewHolder(private val chip: Chip) : RecyclerView.ViewHolder(chip) {
        fun bind(usuario: Usuario, onDeleteClicked: (Usuario) -> Unit) {
            // Formata o texto do chip
            chip.text = "${usuario.nome.uppercase()} | RF: ${usuario.rf} | Tel: ${usuario.telefone ?: "N/A"}"

            // Define a ação de clique no ícone de fechar (o "X")
            chip.setOnCloseIconClickListener {
                onDeleteClicked(usuario)
            }
        }
    }
}
