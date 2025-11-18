package minimal.consulta_escola.model

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import minimal.consulta_escola.EscolaRepository
import minimal.consulta_escola.UsuarioRepository

class SharedViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository = UsuarioRepository(application.applicationContext)
    private val _usuarios = MutableLiveData<List<Usuario>>()
    val usuarios: LiveData<List<Usuario>> = _usuarios

    private val escolaRepository = EscolaRepository(application.applicationContext)
    private val _listaDeEscolas = MutableLiveData<MutableList<EscolaLocal>>()
    val listaDeEscolas: LiveData<MutableList<EscolaLocal>> = _listaDeEscolas

    init {
        carregarUsuarios()
        atualizarListaDeEscolas()
    }

    private fun carregarUsuarios() {
        val listaDeUsuarios = usuarioRepository.carregarUsuarios()
        _usuarios.value = listaDeUsuarios
    }

    /**
     * Função PÚBLICA que o AdmFragment chama para forçar a releitura
     * dos dados do arquivo JSON e notificar todos os observadores.
     */
    fun atualizarListaDeEscolas() {
        val escolas = escolaRepository.carregarEscolas()
        _listaDeEscolas.value = escolas
    }
}
