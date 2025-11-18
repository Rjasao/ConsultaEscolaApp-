package minimal.consulta_escola

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import minimal.consulta_escola.model.EscolaLocal

/**
 * ViewModel compartilhado entre os Fragments (Abas).
 * Ele serve como uma "fonte da verdade" central para dados que precisam ser
 * acessíveis por múltiplas telas, como a lista de escolas.
 */
class SharedViewModel : ViewModel() {

    // Usamos MutableLiveData para que os Fragments possam "observar"
    // qualquer mudança na lista de escolas e reagir automaticamente.
    val listaDeEscolas = MutableLiveData<MutableList<EscolaLocal>>()

    // Função para inicializar ou atualizar a lista de escolas.
    // Será chamada pelo AdmFragment depois que ele carregar o JSON.
    fun carregarListaDeEscolas(escolas: MutableList<EscolaLocal>) {
        listaDeEscolas.value = escolas
    }
}
