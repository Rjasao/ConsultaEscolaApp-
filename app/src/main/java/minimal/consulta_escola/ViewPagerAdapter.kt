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

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class ViewPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> TabFragment.newInstance("Conteúdo da Aba Alunos")
            1 -> TabFragment.newInstance("Conteúdo da Aba Turmas")
            2 -> TabFragment.newInstance("Conteúdo da Aba Notas")
            else -> throw IllegalStateException("Posição inválida")
        }
    }
}
