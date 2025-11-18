// Arquivo: EscolaDropdownAdapter.kt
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

class EscolaDropdownAdapter(
    context: Context,
    private val escolas: List<EscolaLocal>
) : ArrayAdapter<EscolaLocal>(context, 0, escolas) {

    // Esta lista conterá os resultados após o filtro
    private var escolasFiltradas: List<EscolaLocal> = escolas

    override fun getCount(): Int = escolasFiltradas.size

    override fun getItem(position: Int): EscolaLocal? = escolasFiltradas[position]

    // Esta é a função principal que desenha cada item
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.dropdown_item_escola, parent, false)

        val nomeEscolaTextView = view.findViewById<TextView>(R.id.tv_dropdown_nome_escola)
        val tipoRedeTextView = view.findViewById<TextView>(R.id.tv_dropdown_tipo_rede_escola)

        getItem(position)?.let { escola ->
            nomeEscolaTextView.text = escola.nomesc ?: ""
            tipoRedeTextView.text = "${escola.tipoesc ?: ""} / ${escola.rede ?: ""}"
        }

        return view
    }

    // Lógica de filtro para o AutoCompleteTextView
    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val query = constraint?.toString()?.trim()?.lowercase() ?: ""

                val sugestoes = if (query.isEmpty()) {
                    // Não mostra nada se o campo estiver vazio
                    emptyList()
                } else {
                    // Filtra a lista original
                    escolas.filter {
                        it.nomesc?.lowercase()?.contains(query) == true
                    }
                }

                return FilterResults().apply {
                    values = sugestoes
                    count = sugestoes.size
                }
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                // Atualiza a lista filtrada
                escolasFiltradas = if (results?.values is List<*>) {
                    @Suppress("UNCHECKED_CAST")
                    results.values as List<EscolaLocal>
                } else {
                    emptyList()
                }
                notifyDataSetChanged()
            }

            // Isso define o texto que aparece no campo após o clique
            override fun convertResultToString(resultValue: Any?): CharSequence {
                return (resultValue as? EscolaLocal)?.nomesc ?: ""
            }
        }
    }
}
