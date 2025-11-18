package minimal.consulta_escola

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.TextView
import minimal.consulta_escola.R
import minimal.consulta_escola.model.Escola

class EscolaApiDropdownAdapter(
    context: Context,
    escolas: MutableList<Escola>
) : ArrayAdapter<Escola>(context, 0, escolas) {

    private var escolasExibidas: List<Escola> = escolas

    override fun getCount(): Int = escolasExibidas.size
    override fun getItem(position: Int): Escola? = escolasExibidas.getOrNull(position)

    /**
     * ✅ ESTA É A FUNÇÃO QUE RESOLVE O ERRO ORIGINAL.
     * Recebe a nova lista de escolas da API e notifica o adapter para redesenhar o dropdown.
     */
    fun updateData(newEscolas: List<Escola>) {
        escolasExibidas = newEscolas
        notifyDataSetChanged()
    }

    override fun clear() {
        escolasExibidas = emptyList()
        notifyDataSetChanged()
    }

    // Esta função desenha cada item do dropdown.
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // Reutiliza o layout 'dropdown_item_escola.xml' que já deve existir.
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.dropdown_item_escola, parent, false)

        val nomeEscolaTextView = view.findViewById<TextView>(R.id.tv_dropdown_nome_escola)
        val tipoRedeTextView = view.findViewById<TextView>(R.id.tv_dropdown_tipo_rede_escola)

        getItem(position)?.let { escola ->
            nomeEscolaTextView.text = escola.nomesc ?: ""
            tipoRedeTextView.text = "${escola.tipoesc ?: ""} / DRE: ${escola.dre ?: ""}"
        }

        return view
    }

    // O filtro para a busca via API é "passivo", pois a filtragem real ocorre no servidor.
    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                return FilterResults() // Não faz nada, a busca é externa.
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                // Não faz nada, a atualização vem pelo método updateData().
            }

            override fun convertResultToString(resultValue: Any?): CharSequence {
                return (resultValue as? Escola)?.nomesc ?: ""
            }
        }
    }
}
