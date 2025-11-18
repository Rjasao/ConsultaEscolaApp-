// Arquivo: AdmFragment.kt
/*
 * Copyright (c) 2025 Ricardo T. Bela. All rights reserved.
 */
package minimal.consulta_escola

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import minimal.consulta_escola.databinding.FragmentAdmBinding
import minimal.consulta_escola.model.EscolaJson
import minimal.consulta_escola.model.EscolaLocal
import minimal.consulta_escola.model.Usuario
import minimal.consulta_escola.model.toEscolaLocal
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger

class AdmFragment : Fragment() {

    // --- VARIÁVEIS DE BINDING E REPOSITÓRIOS ---
    private var _binding: FragmentAdmBinding? = null
    private val binding get() = _binding!!

    private val sharedViewModel: SharedViewModel by activityViewModels()
    private lateinit var usuarioRepository: UsuarioRepository

    // --- VARIÁVEIS PARA O CRUD DE USUÁRIOS ---
    private val listaDeUsuarios = mutableListOf<Usuario>()
    private lateinit var usuarioAdapter: UsuarioAdapter
    private val idCounter = AtomicInteger(0)

    // --- VARIÁVEIS PARA A BUSCA DE ESCOLAS ---
    private var listaDeEscolasLocais: MutableList<EscolaLocal> = mutableListOf()

    // ===================================================================================
    // CICLO DE VIDA DO FRAGMENT
    // ===================================================================================

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdmBinding.inflate(inflater, container, false)
        usuarioRepository = UsuarioRepository(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // 1. Configura o CRUD de Usuários
        setupUsuarioCRUD()
        // 2. Configura a Busca de Escolas
        setupBuscaEscolas()
        // 3. Configura o Listener para o Dialog de Nova Escola
        setupFragmentResultListener()
        // 4. Configura o Listener para escolas editadas
        setupEditResultListener()

        setupConfirmationResultListener()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null // Previne vazamento de memória
    }

    // ===================================================================================
    // SEÇÃO 1: CRUD DE USUÁRIOS (RESTAURADO E FUNCIONAL)
    // ===================================================================================

    private fun setupUsuarioCRUD() {
        setupRecyclerView()
        setupListeners() // Essencial para máscaras e botões
        loadUsuarios()
    }

    private fun setupRecyclerView() {
        usuarioAdapter = UsuarioAdapter(listaDeUsuarios) { usuarioParaDeletar ->
            deletarUsuario(usuarioParaDeletar)
        }
        binding.recyclerViewUsuarios.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewUsuarios.adapter = usuarioAdapter
    }

    private fun loadUsuarios() {
        val usuariosSalvos = usuarioRepository.carregarUsuarios()
        listaDeUsuarios.clear()
        listaDeUsuarios.addAll(usuariosSalvos)
        val maxId = usuariosSalvos.maxOfOrNull { it.id } ?: 0
        idCounter.set(maxId)
        usuarioAdapter.notifyDataSetChanged()
    }

    private fun inserirUsuario(usuario: Usuario) {
        listaDeUsuarios.add(0, usuario)
        usuarioAdapter.notifyItemInserted(0)
        usuarioRepository.salvarUsuarios(listaDeUsuarios)
        binding.recyclerViewUsuarios.scrollToPosition(0)
    }

    private fun deletarUsuario(usuario: Usuario) {
        val position = listaDeUsuarios.indexOf(usuario)
        if (position != -1) {
            listaDeUsuarios.removeAt(position)
            usuarioAdapter.notifyItemRemoved(position)
            usuarioRepository.salvarUsuarios(listaDeUsuarios)
        }
    }

    private fun setupListeners() {

        // --- BOTÃO INSERIR USUÁRIO (COM O ID CORRETO) ---
        // O ID no XML é "btn_inserir_usuario", então usamos binding.btnInserirUsuario
        binding.btnInserirUsuario.setOnClickListener {
            val nome = binding.etNomeUsuario.text.toString().trim()
            val rf = binding.etRfUsuario.text.toString().filter { it.isDigit() }
            val telefone = binding.etTelefoneUsuario.text.toString().trim()

            if (nome.isNotEmpty() && rf.isNotEmpty()) {
                val novoId = idCounter.incrementAndGet()
                val novoUsuario = Usuario(novoId, nome, rf, telefone)

                // Salva o novo usuário
                inserirUsuario(novoUsuario)

                // Exibe a mensagem de sucesso e informa sobre o reinício
                Toast.makeText(context, "Usuário '$nome' inserido. Reiniciando...", Toast.LENGTH_LONG).show()

                // Chama a função para reiniciar o aplicativo
                reiniciarApp()

            } else {
                Toast.makeText(context, "Nome e RF são obrigatórios.", Toast.LENGTH_SHORT).show()
            }
        }

        // --- MÁSCARA PARA O CAMPO RF ---
        // --- MÁSCARA PARA O CAMPO RF (COM O ID CORRETO E NOVA REGRA) ---
        binding.etRfUsuario.addTextChangedListener(object : TextWatcher {
            private var isUpdating = false
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (isUpdating) return
                isUpdating = true

                // 1. Pega apenas os dígitos
                var str = s.toString().filter { it.isDigit() }

                // 2. Limita a um máximo de 8 dígitos (7 + 1)
                if (str.length > 7) {
                    str = str.substring(0, 7)
                }

                // 3. Aplica o formato "999999-9"
                val formatted = if (str.length > 6) {
                    str.substring(0, 6) + "-" + str.substring(6)
                } else {
                    str
                }

                binding.etRfUsuario.setText(formatted)
                binding.etRfUsuario.setSelection(formatted.length)
                isUpdating = false
            }
        })

        // --- MÁSCARA PARA O CAMPO TELEFONE ---
        binding.etTelefoneUsuario.addTextChangedListener(object : TextWatcher {
            private var isUpdating = false
            private var old = ""
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val str = s.toString().replace(Regex("[^\\d]"), "")
                if (isUpdating || str == old) return
                isUpdating = true
                val mask = if (str.length > 10) "(##) #####-####" else "(##) ####-####"
                var formatted = ""
                var i = 0
                for (m in mask.toCharArray()) {
                    if (i >= str.length) break
                    if (m == '#') formatted += str[i++] else formatted += m
                }
                binding.etTelefoneUsuario.setText(formatted)
                binding.etTelefoneUsuario.setSelection(formatted.length)
                old = str
                isUpdating = false
            }
        })
    }

    // ===================================================================================
    // SEÇÃO 2: BUSCA DE ESCOLAS (CORRIGIDA E FUNCIONAL)
    // ===================================================================================
    private fun setupExcluiEscolas() {
        // Assume que o ID do botão/ícone no seu layout é 'btn_excluir_escola'
        binding.btnExcluirEscola.setOnClickListener {
            // 1. Pega o nome da escola que está atualmente no campo de busca.
            val nomeEscolaParaExcluir = binding.actvEscola.text.toString()
            if (nomeEscolaParaExcluir.isBlank()) {
                Toast.makeText(context, "Nenhuma escola selecionada para excluir.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Em vez de excluir diretamente, abre o dialog de confirmação.
            ConfirmacaoExclusaoDialogFragment.newInstance()
                .show(parentFragmentManager, ConfirmacaoExclusaoDialogFragment.TAG)
        }
    }


    private fun setupBuscaEscolas() {
        // 1. Carrega os dados do arquivo para a variável local deste fragmento.
        // Esta variável continua sendo a fonte de verdade para o AdmFragment.
        listaDeEscolasLocais = carregarEConverterEscolas()

        // Isso garante que ele use o Repository, como planejado.
        // 5. ATRIBUI DIRETAMENTE a lista local atualizada ao LiveData do SharedViewModel.
        sharedViewModel.listaDeEscolas.value = listaDeEscolasLocais

        // 3. Continua a configuração da UI usando a lista local, como já estava funcionando.
        configurarDropdownEscolas()
        configurarSelecaoDeEscola()
        configurarBotaoInserirEscola()
        setupExcluiEscolas()
        configurarBotaoEditar()
        binding.cardDetalhesEscola.isVisible = false
    }

    private fun carregarEConverterEscolas(): MutableList<EscolaLocal> {
        // Define o caminho para o nosso arquivo editável no armazenamento interno.
        val arquivoInterno = File(requireContext().filesDir, "cadue.json")

        // Verifica se o arquivo interno NÃO existe.
        if (!arquivoInterno.exists()) {
            try {
                // Se não existe, é a primeira execução. Copiamos o arquivo original de 'assets'.
                val inputStream = requireContext().assets.open("cadue.json")
                val outputStream = arquivoInterno.outputStream()
                inputStream.copyTo(outputStream)
                inputStream.close()
                outputStream.close()
                Toast.makeText(context, "Lista inicial de escolas carregada.", Toast.LENGTH_SHORT).show()
            } catch (e: IOException) {
                e.printStackTrace()
                Toast.makeText(context, "Falha ao criar a lista de escolas local.", Toast.LENGTH_LONG).show()
                return mutableListOf() // Retorna lista vazia em caso de falha.
            }
        }

        // A partir deste ponto, o arquivo 'arquivoInterno' com certeza existe.
        // Carregamos os dados a partir dele.
        try {
            val jsonString = arquivoInterno.readText()
            val listType = object : TypeToken<List<EscolaJson>>() {}.type
            // Usamos EscolaJson aqui porque o formato do arquivo é o mesmo.
            val escolasFromJson: List<EscolaJson> = Gson().fromJson(jsonString, listType) ?: emptyList()
            return escolasFromJson.mapNotNull { it.toEscolaLocal() }.toMutableList()
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(context, "Erro ao ler a lista de escolas salva.", Toast.LENGTH_LONG).show()
            return mutableListOf()
        }
    }

    // --- COMENTÁRIO ---
// Esta nova função será responsável por salvar a lista atualizada no arquivo interno.
    private fun salvarListaDeEscolas() {
        val arquivoInterno = File(requireContext().filesDir, "cadue.json")
        try {
            // Converte a lista atual (listaDeEscolasLocais) para o formato JSON.
            // É importante converter de volta para um formato que o Gson entenda na próxima leitura,
            // então usamos uma estrutura similar a EscolaJson, mas podemos simplificar.
            val listaParaSalvar = listaDeEscolasLocais.map {
                EscolaJson(
                    codesc = it.codesc,
                    tipoesc = it.tipoesc,
                    rede = it.rede,
                    nomesc = it.nomesc,
                    endereco = it.endereco,
                    numero = it.numero,
                    bairro = it.bairro,
                    dres = it.dres
                )
            }
            val jsonString = Gson().toJson(listaParaSalvar)
            // Sobrescreve o arquivo no armazenamento interno com a nova lista.
            arquivoInterno.writeText(jsonString)
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(context, "Erro ao salvar a nova escola.", Toast.LENGTH_LONG).show()
        }
    }

    private fun configurarDropdownEscolas() {
        binding.actvEscola.threshold = 3
        val adapter = DropdownEscolaAdapter(requireContext(), listaDeEscolasLocais)
        binding.actvEscola.setAdapter(adapter)
    }

    private fun configurarSelecaoDeEscola() {
        binding.actvEscola.setOnItemClickListener { parent, _, position, _ ->
            val escolaSelecionada = parent.getItemAtPosition(position) as? EscolaLocal
            escolaSelecionada?.let {
                exibirDetalhesDaEscola(it)
                binding.actvEscola.clearFocus() // Opcional: esconde o teclado
            }
        }
    }

    private fun exibirDetalhesDaEscola(escola: EscolaLocal) {
        binding.cardDetalhesEscola.isVisible = true
        binding.tvNomeEscola.text = escola.nomesc
        binding.tvCodigoEscola.text = "Código: ${escola.codesc}"
        binding.tvEnderecoEscola.text = "Endereço: ${escola.endereco ?: "N/A"}, ${escola.numero ?: ""}"
        binding.tvBairroDreEscola.text = "Bairro: ${escola.bairro ?: "N/A"} - DRE: ${escola.dres}"
    }

    private fun configurarBotaoInserirEscola() {
        binding.btnInserirEscola.setOnClickListener {
            NovaEscolaDialogFragment.newInstance().show(parentFragmentManager, NovaEscolaDialogFragment.TAG)
        }
    }

    private fun setupFragmentResultListener() {
        parentFragmentManager.setFragmentResultListener("request_key", this) { _, bundle ->
            val novaEscola = bundle.getParcelable("nova_escola") as EscolaLocal?
            novaEscola?.let { escolaRecebida ->
                // 1. Atualiza a lista local
                listaDeEscolasLocais.add(0, escolaRecebida)

                // 2. Notifica o ViewModel sobre a mudança
                // 5. ATRIBUI DIRETAMENTE a lista local atualizada ao LiveData do SharedViewModel.
                sharedViewModel.listaDeEscolas.value = listaDeEscolasLocais

                // 3. Persiste a mudança no arquivo
                salvarListaDeEscolas()

                // 4. Atualiza a UI
                val novoAdapter = DropdownEscolaAdapter(requireContext(), listaDeEscolasLocais)
                binding.actvEscola.setAdapter(novoAdapter)

                Toast.makeText(requireContext(), "${escolaRecebida.nomesc} foi adicionado(a) e salvo!", Toast.LENGTH_LONG).show()
                binding.actvEscola.setText(escolaRecebida.nomesc, false)
                exibirDetalhesDaEscola(escolaRecebida)
            }
        }
    }
    private fun configurarBotaoEditar() {
        binding.btnEditarEscola.setOnClickListener {
            val nomeEscola = binding.actvEscola.text.toString()
            val escolaParaEditar = listaDeEscolasLocais.firstOrNull { it.nomesc == nomeEscola }

            if (escolaParaEditar != null) {
                // Abre o dialog flutuante, passando a escola que será editada
                EditaEscolaDialogFragment.newInstance(escolaParaEditar)
                    .show(parentFragmentManager, EditaEscolaDialogFragment.TAG)
            } else {
                Toast.makeText(context, "Selecione uma escola válida para editar.", Toast.LENGTH_SHORT).show()
            }
        }
    }
    // Adicione esta nova função ao seu AdmFragment
    private fun setupEditResultListener() {
        parentFragmentManager.setFragmentResultListener(EditaEscolaDialogFragment.REQUEST_KEY, this) { _, bundle ->
            val escolaAtualizada = bundle.getParcelable<EscolaLocal>(EditaEscolaDialogFragment.KEY_ESCOLA_ATUALIZADA)

            escolaAtualizada?.let { escola ->
                // Lógica para salvar a escola atualizada (que já tínhamos)
                val index = listaDeEscolasLocais.indexOfFirst { it.codesc == escola.codesc }
                if (index != -1) {
                    listaDeEscolasLocais[index] = escola
                    salvarListaDeEscolas()
                    sharedViewModel.listaDeEscolas.value = listaDeEscolasLocais

                    // Atualiza a UI para refletir a mudança
                    binding.actvEscola.setText(escola.nomesc, false)
                    exibirDetalhesDaEscola(escola)

                    Toast.makeText(context, "Escola '${escola.nomesc}' atualizada com sucesso.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // 1. Adicione esta nova função de "ouvinte" ao seu AdmFragment
    private fun setupConfirmationResultListener() {
        parentFragmentManager.setFragmentResultListener(ConfirmacaoExclusaoDialogFragment.REQUEST_KEY, this) { _, bundle ->
            val confirmado = bundle.getBoolean(ConfirmacaoExclusaoDialogFragment.KEY_CONFIRMADO)

            if (confirmado) {
                // O usuário confirmou. Agora sim, executamos a lógica de exclusão.
                val nomeEscolaParaExcluir = binding.actvEscola.text.toString()
                val escolaParaExcluir = listaDeEscolasLocais.firstOrNull { it.nomesc == nomeEscolaParaExcluir }

                escolaParaExcluir?.let {
                    // 1. Remove a escola da lista local.
                    listaDeEscolasLocais.remove(it)

                    // 2. Salva a lista atualizada no arquivo JSON.
                    salvarListaDeEscolas()

                    // 3. Notifica o SharedViewModel.
                    sharedViewModel.listaDeEscolas.value = listaDeEscolasLocais

                    Toast.makeText(context, "'${it.nomesc}' foi excluído(a). Reiniciando...", Toast.LENGTH_LONG).show()

                    // 4. Reinicia o aplicativo para recarregar tudo do zero.
                    reiniciarApp()
                }
            }
        }
    }

    // 2. Crie esta função auxiliar para reiniciar o app
    private fun reiniciarApp() {
        val context = requireActivity().applicationContext
        val packageManager = context.packageManager
        val intent = packageManager.getLaunchIntentForPackage(context.packageName)
        val componentName = intent!!.component
        val mainIntent = Intent.makeRestartActivityTask(componentName)
        context.startActivity(mainIntent)
        Runtime.getRuntime().exit(0)
    }



}
