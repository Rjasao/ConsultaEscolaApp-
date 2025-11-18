/*
 * Copyright (c) 2025 Ricardo T. Bela. All rights reserved.
 *
 * Este arquivo é parte do projeto Consulta Escola, idealizado e desenvolvido por
 * Arquiteto Master Prof. Ricardo T. Bela.
 *
 * Autor: Arquiteto Master Prof. Ricardo T. Bela
 * Data de Criação: 07/11/2025
 *
 * Descrição: Este fragmento é o coração do aplicativo, responsável por
 * gerenciar a busca, a exibição da lista de escolas, os detalhes de uma
 * escola específica e a navegação entre os dados secundários.
 */
package minimal.consulta_escola

import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.method.LinkMovementMethod
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import minimal.consulta_escola.model.Escola
import minimal.consulta_escola.network.RetrofitClient
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.gson.JsonParser
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.style.ClickableSpan
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import minimal.consulta_escola.R
import minimal.consulta_escola.network.TokenStore
import com.google.gson.JsonArray
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Locale


class ConsultaEscolaFragment : Fragment() {

    // --- Componentes da UI Principal ---
    private lateinit var editTextBusca: AutoCompleteTextView
    private lateinit var btnApagarBusca: MaterialButton
    private lateinit var recyclerViewEscolas: RecyclerView
    private lateinit var progressBar: ProgressBar // ProgressBar principal (tela cheia)
    private lateinit var statusContainer: LinearLayout
    private lateinit var statusImage: ImageView
    private lateinit var statusText: TextView
    private lateinit var progressBuscaEscola: ProgressBar // ✅ NOVO: ProgressBar ao lado do campo de busca

    // --- Componentes do Card de Detalhes da Escola ---
    private lateinit var cardDetalheEscola: MaterialCardView
    private lateinit var tvDetalhesCompletos: TextView
    private lateinit var btnDetalheCopiar: MaterialButton
    private lateinit var btnDetalheCopiarEnd: MaterialButton
    private lateinit var btnDetalheMaps: MaterialButton
    private var escolaSelecionadaAtual: Escola? = null

    // --- Componentes do Card Secundário (Tabela de Dados) ---
    private lateinit var cardDadosSecundarios: MaterialCardView
    private lateinit var progressDadosSecundarios: ProgressBar
    private lateinit var tvTituloDadosSecundarios: TextView
    private lateinit var tvMensagemDadosSecundarios: TextView // Para erros e "não encontrado"
    private lateinit var recyclerViewTabelaDados: RecyclerView
    private lateinit var tableAdapter: TableAdapter

    // --- Adapters e Controle de Busca ---
    private lateinit var resultsAdapter: EscolaAdapter
    // ✅ A LINHA CORRETA:
    // A LINHA ERRADA (PROVAVELMENTE ESTÁ ASSIM):
    // ✅ LINHA 49 (CORRETO)
    // ✅ LINHA CORRETA:
    private lateinit var dropdownAdapter: EscolaApiDropdownAdapter

    private var searchJob: Job? = null
    private val debounceMs = 350L
    private lateinit var textWatcher: TextWatcher

    // Mapeia o ID do CheckBox ao seu respectivo "path" e título do card.
    private val endpointMap: Map<Int, Pair<String, String>> = mapOf(
        R.id.chk_alunos to Pair("alunosserieturno", "Alunos/Série/Turno"),
        R.id.chk_ambientes_da_escola to Pair("ambientesbyescola", "Ambientes da escola"),
        R.id.chk_modalidades to Pair("modalidades", "Modalidades"),
        R.id.chk_series to Pair("seriesestudantes", "Séries estudantes"),
        R.id.chk_servico to Pair("servatuacao", "Serviço e atuação"),
        R.id.chk_servidores to Pair("servidores", "Servidores"),
        R.id.chk_total_servidores_atuacao to Pair("totservatuacao", "Total de servidores/atuação"),
        R.id.chk_total_servidores_escolarizacao to Pair("totservescolarizacao", "Total de servidores/escolarização"),
        R.id.chk_total_vagas to Pair("totvagmatbyserie", "Total vagas/matrículas por série"),
        R.id.chk_turma to Pair("turmaserieturno", "Turma/Série/Turno")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_consulta_escola, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initializeViews(view)
        setupAdapters()
        setupListeners()
        showWelcomeState()
        carregarDataAtualizacaoDoRodapé()
    }


    private fun copiarParaClipboard(label: String, texto: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, texto)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(requireContext(), "$label copiado!", Toast.LENGTH_SHORT).show()
    }

    private fun initializeViews(view: View) {
        // Componentes da UI Principal
        editTextBusca = view.findViewById(R.id.edit_text_busca)
        btnApagarBusca = view.findViewById(R.id.btn_apagar_busca)
        recyclerViewEscolas = view.findViewById(R.id.recycler_view_escolas)
        progressBar = view.findViewById(R.id.progress_bar)
        statusContainer = view.findViewById(R.id.status_container)
        statusImage = view.findViewById(R.id.status_image)
        statusText = view.findViewById(R.id.status_text)
        progressBuscaEscola = view.findViewById(R.id.progress_busca_escola) // ✅ INICIALIZADO

        // Componentes do Card de Detalhes
        cardDetalheEscola = view.findViewById(R.id.card_detalhe_escola)
        tvDetalhesCompletos = view.findViewById(R.id.tv_detalhes_completos)
        btnDetalheCopiar = view.findViewById(R.id.btn_detalhe_copiar)
        btnDetalheCopiarEnd = view.findViewById(R.id.btn_detalhe_copiar_end)
        btnDetalheMaps = view.findViewById(R.id.btn_detalhe_maps)

        // Componentes do Card Secundário (Tabela)
        cardDadosSecundarios = view.findViewById(R.id.card_dados_secundarios)
        progressDadosSecundarios = view.findViewById(R.id.progress_dados_secundarios)
        tvTituloDadosSecundarios = view.findViewById(R.id.tv_titulo_dados_secundarios)
        tvMensagemDadosSecundarios = view.findViewById(R.id.tv_mensagem_dados_secundarios)
        recyclerViewTabelaDados = view.findViewById(R.id.recycler_view_tabela_dados)

        // Configura a RecyclerView da tabela
        tableAdapter = TableAdapter(emptyList())
        recyclerViewTabelaDados.layoutManager = LinearLayoutManager(requireContext())
        recyclerViewTabelaDados.adapter = tableAdapter
    }

    fun esconderCardDadosSecundarios() {
        if (::cardDadosSecundarios.isInitialized) {
            cardDadosSecundarios.visibility = View.GONE
        }
    }

    private fun setupAdapters() {
        resultsAdapter = EscolaAdapter(emptyList()) { escola ->
            (activity as? MainActivity)?.navigateToDetalhe(escola)
        }
        recyclerViewEscolas.layoutManager = LinearLayoutManager(requireContext())
        recyclerViewEscolas.adapter = resultsAdapter


        dropdownAdapter = EscolaApiDropdownAdapter(requireContext(), mutableListOf())
        editTextBusca.setAdapter(dropdownAdapter)

    }

    private fun setupListeners() {


            btnApagarBusca.setOnClickListener {
            editTextBusca.text?.clear()
            resultsAdapter.updateData(emptyList())
            dropdownAdapter.clear()
            cardDetalheEscola.visibility = View.GONE
            cardDadosSecundarios.visibility = View.GONE
            showWelcomeState()
        }

        textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString()?.trim()
                searchJob?.cancel()

                if (query.isNullOrBlank() || query.length < 3) {
                    dropdownAdapter.clear()
                    dropdownAdapter.notifyDataSetChanged()
                    progressBuscaEscola.visibility = View.GONE // ✅ GARANTE QUE ESTEJA ESCONDIDO
                    return
                }

                progressBuscaEscola.visibility = View.VISIBLE // ✅ MOSTRA O LOADING DA BUSCA

                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(debounceMs)
                    buscarEscolas(query, buscaCompleta = false)
                }
            }
        }
        editTextBusca.addTextChangedListener(textWatcher)

        editTextBusca.setOnItemClickListener { parent, _, position, _ ->
            val selectedSchool = parent.getItemAtPosition(position) as? Escola ?: return@setOnItemClickListener
            this.escolaSelecionadaAtual = selectedSchool
            val textoFormatado = "${selectedSchool.tipoesc ?: ""} ${selectedSchool.nomesc ?: ""}".trim()
            editTextBusca.removeTextChangedListener(textWatcher)
            editTextBusca.setText(textoFormatado, false)
            editTextBusca.addTextChangedListener(textWatcher)
            hideKeyboard()
            exibirDetalhesNoCard(selectedSchool)
        }

        btnDetalheCopiar.setOnClickListener {
            escolaSelecionadaAtual?.let { escola ->
                val textoLimpoParaCopia = formatarParaClipboard(escola)
                copiarParaClipboard("Detalhes da Escola", textoLimpoParaCopia)
            }
        }

        btnDetalheCopiarEnd.setOnClickListener {
            escolaSelecionadaAtual?.let { escola ->
                val cepFormatado = escola.cep?.toString()?.padStart(8, '0')?.let {
                    if (it.length == 8) "${it.substring(0, 5)}-${it.substring(5)}" else it
                } ?: "Não informado"
                val textoFormatadoParaCopia =
                    "${escola.tipoesc?.trim() ?: ""} ${escola.nomesc?.trim() ?: ""} / ${escola.dre?.trim() ?: ""} - " +
                            "End: ${escola.endereco?.trim() ?: ""} nº: ${escola.numero?.trim() ?: ""} - " +
                            "${escola.bairro?.trim() ?: ""}, $cepFormatado, São Paulo - SP"
                copiarParaClipboard("Endereço Formatado", textoFormatadoParaCopia)
            }
        }

        btnDetalheMaps.setOnClickListener {
            escolaSelecionadaAtual?.let { escola ->
                val hasCoordinates = !escola.latitude.isNullOrBlank() && !escola.longitude.isNullOrBlank()
                val geoUri = if (hasCoordinates) {
                    "geo:${escola.latitude},${escola.longitude}?q=${escola.latitude},${escola.longitude}(${Uri.encode(escola.nomesc)})"
                } else {
                    val enderecoQuery = Uri.encode("${escola.endereco}, ${escola.numero}, ${escola.bairro}, São Paulo")
                    "geo:0,0?q=$enderecoQuery"
                }
                val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse(geoUri))
                mapIntent.setPackage("com.google.android.apps.maps")
                if (mapIntent.resolveActivity(requireActivity().packageManager) != null) {
                    startActivity(mapIntent)
                } else {
                    Toast.makeText(requireContext(), "Google Maps não instalado.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showLoadingState(isLoading: Boolean) {
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        if (isLoading) {
            recyclerViewEscolas.visibility = View.GONE
            statusContainer.visibility = View.GONE
            cardDetalheEscola.visibility = View.GONE
            cardDadosSecundarios.visibility = View.GONE
        }
    }

    private fun showWelcomeState() {
        recyclerViewEscolas.visibility = View.GONE
        progressBar.visibility = View.GONE
        progressBuscaEscola.visibility = View.GONE // ✅ ESCONDE O LOADING NO ESTADO INICIAL
        cardDetalheEscola.visibility = View.GONE
        cardDadosSecundarios.visibility = View.GONE
        statusContainer.visibility = View.VISIBLE
        statusImage.setImageResource(R.drawable.ic_school_welcome)
        statusText.text = "Bem-vindo!\nUse a busca para encontrar uma escola."
    }

    private fun showEmptyOrErrorState(message: String, isError: Boolean = false) {
        recyclerViewEscolas.visibility = View.GONE
        progressBar.visibility = View.GONE
        cardDetalheEscola.visibility = View.GONE
        cardDadosSecundarios.visibility = View.GONE
        statusContainer.visibility = View.VISIBLE
        statusImage.setImageResource(if (isError) R.drawable.ic_error else R.drawable.ic_search_off)
        statusText.text = message
    }

    // ... (O restante das funções como showResults, exibirDetalhesNoCard, etc. não precisam de mudança para esta lógica)

    private fun showResults(escolas: List<Escola>) {
        statusContainer.visibility = View.GONE
        progressBar.visibility = View.GONE
        cardDetalheEscola.visibility = View.GONE
        cardDadosSecundarios.visibility = View.GONE
        recyclerViewEscolas.visibility = View.VISIBLE
        resultsAdapter.updateData(escolas)
    }

    private fun exibirDetalhesNoCard(escola: Escola) {
        escolaSelecionadaAtual = escola
        // Oculta e mostra os cards corretos
        recyclerViewEscolas.visibility = View.GONE
        statusContainer.visibility = View.GONE
        progressBar.visibility = View.GONE
        cardDadosSecundarios.visibility = View.GONE

        // Usa a função formatarParaClipboard para obter a string de texto puro
        val textoPuro = formatarParaClipboard(escola)
        val spannableString = SpannableString(textoPuro)

        // Lista de telefones para procurar no texto
        val telefones = listOf(
            escola.tel1?.trim(),
            escola.tel2?.trim()
        ).filterNot { it.isNullOrBlank() } // Pega apenas os telefones que existem

        telefones.forEach { telefone ->
            // Encontra a posição exata do número de telefone no texto
            val startIndex = textoPuro.indexOf(telefone.toString()) // ✅ CORREÇÃO
            if (startIndex != -1) {
                val endIndex = startIndex + (telefone?.length ?: 0)

                // Cria o objeto de clique (ClickableSpan)
                val clickableSpan = object : ClickableSpan() {
                    override fun onClick(widget: View) {
                        // Ação a ser executada ao clicar: abrir o discador
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$telefone"))
                        try {
                            context?.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Não foi possível abrir o discador.", Toast.LENGTH_SHORT).show()
                        }
                    }

                    // (Opcional) Estiliza o texto clicável para parecer um link
                    override fun updateDrawState(ds: TextPaint) {
                        super.updateDrawState(ds)
                        ds.isUnderlineText = true // Adiciona sublinhado
                        // A cor será a cor de link padrão do tema (geralmente azul)
                    }
                }

                // Aplica o span (comportamento de clique) ao trecho de texto do telefone
                spannableString.setSpan(clickableSpan, startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }

        // Define o texto com os spans no TextView
        tvDetalhesCompletos.text = spannableString
        // ESSENCIAL: Torna os links no TextView clicáveis
        tvDetalhesCompletos.movementMethod = LinkMovementMethod.getInstance()

        cardDetalheEscola.visibility = View.VISIBLE
    }
    private fun formatarParaExibicao(escola: Escola): String {
        val cepFormatado = escola.cep?.toString()?.padStart(8, '0')?.let {
            if (it.length == 8) "${it.substring(0, 5)}-${it.substring(5)}" else it
        } ?: "Não informado"
        return """
<b>Nome da UE:</b> ${escola.tipoesc?.trim() ?: ""} ${escola.nomesc?.trim() ?: ""} / ${escola.dre?.trim() ?: ""}<br>
<b>Diretoria:</b> ${escola.dre?.trim() ?: "Não informado"}  Distrito: ${escola.distrito?.trim() ?: ""}<br>
<b>Código da UE:</b> ${escola.codesc?.toString()?.trim() ?: ""}  Situação: ${escola.situacao?.trim() ?: ""}   Rede: ${escola.rede?.trim() ?: ""}<br>
<br>
<b>Endereço:</b> ${escola.endereco?.trim() ?: ""}, nº: ${escola.numero?.trim() ?: ""} - ${escola.bairro?.trim() ?: ""}, $cepFormatado, São Paulo - SP<br>
<b>Telefone 1:</b> ${escola.tel1?.trim() ?: "Não informado"}<br>
<b>Telefone 2:</b> ${escola.tel2?.trim() ?: "Não informado"}<br>
<b>Email:</b> ${escola.email?.trim() ?: ""}<br>
<br>
<b>nomescofi:</b> ${escola.nomescofi?.trim() ?: ""}<br>
<b>coddist:</b> ${escola.coddist?.trim() ?: ""}<br>
<b>setor:</b> ${escola.setor?.trim() ?: ""}<br>
<b>codinep:</b> ${escola.codinep?.trim() ?: ""}<br>
<b>cd_cie:</b> ${escola.cd_cie?.trim() ?: ""}<br>
<b>eh:</b> ${escola.eh?.trim() ?: ""}<br>
<b>dt_criacao:</b> ${escola.dt_criacao?.trim() ?: ""}<br>
<b>ato_criacao:</b> ${escola.ato_criacao?.trim() ?: ""}<br>
<b>dom_criacao:</b> ${escola.dom_criacao?.trim() ?: ""}<br>
<b>dt_ini_conv:</b> ${escola.dt_ini_conv?.trim() ?: ""}<br>
<b>dt_ini_func:</b> ${escola.dt_ini_func?.trim() ?: ""}<br>
<b>dt_autoriza:</b> ${escola.dt_autoriza?.trim() ?: ""}<br>
<b>dt_extintao:</b> ${escola.dt_extintao?.trim() ?: ""}<br>
<b>nome_ant:</b> ${escola.nome_ant?.trim() ?: ""}<br>
<b>rede:</b> ${escola.rede?.trim() ?: ""}<br>
<b>latitude:</b> ${escola.latitude?.trim() ?: ""}<br>
<b>longitude:</b> ${escola.longitude?.trim() ?: ""}<br>
<b>database:</b> ${escola.database?.trim() ?: ""}<br>
<b>ceu:</b> ${escola.ceu?.trim() ?: ""}<br>
        """.trimIndent()
    }

    private fun formatarParaClipboard(escola: Escola): String {
        val cepFormatado = escola.cep?.toString()?.padStart(8, '0')?.let {
            if (it.length == 8) "${it.substring(0, 5)}-${it.substring(5)}" else it
        } ?: "Não informado"
        return """
Nome da UE: ${escola.tipoesc?.trim() ?: ""} ${escola.nomesc?.trim() ?: ""} / ${escola.dre?.trim() ?: ""}
Diretoria: ${escola.dre?.trim() ?: "Não informado"}  Distrito: ${escola.distrito?.trim() ?: ""}
Código da UE: ${escola.codesc?.toString()?.trim() ?: ""}  Situação: ${escola.situacao?.trim() ?: ""}   Rede: ${escola.rede?.trim() ?: ""}

Endereço: ${escola.endereco?.trim() ?: ""}, nº: ${escola.numero?.trim() ?: ""} - ${escola.bairro?.trim() ?: ""}, $cepFormatado, São Paulo - SP
Telefone 1: ${escola.tel1?.trim() ?: ""}
Telefone 2: ${escola.tel2?.trim() ?: ""}
Email: ${escola.email?.trim() ?: ""}

nomescofi: ${escola.nomescofi?.trim() ?: ""}
coddist: ${escola.coddist?.trim() ?: ""}
setor: ${escola.setor?.trim() ?: ""}
codinep: ${escola.codinep?.trim() ?: ""}
cd_cie: ${escola.cd_cie?.trim() ?: ""}
eh: ${escola.eh?.trim() ?: ""}
dt_criacao: ${escola.dt_criacao?.trim() ?: ""}
ato_criacao: ${escola.ato_criacao?.trim() ?: ""}
dom_criacao: ${escola.dom_criacao?.trim() ?: ""}
dt_ini_conv: ${escola.dt_ini_conv?.trim() ?: ""}
dt_ini_func: ${escola.dt_ini_func?.trim() ?: ""}
dt_autoriza: ${escola.dt_autoriza?.trim() ?: ""}
dt_extintao: ${escola.dt_extintao?.trim() ?: ""}
nome_ant: ${escola.nome_ant?.trim() ?: ""}
rede: ${escola.rede?.trim() ?: ""}
latitude: ${escola.latitude?.trim() ?: ""}
longitude: ${escola.longitude?.trim() ?: ""}
database: ${escola.database?.trim() ?: ""}
ceu: ${escola.ceu?.trim() ?: ""}
    """.trimIndent()
    }


    private fun buildSchoolDetailsString(escola: Escola): String {
        val cepFormatado = escola.cep?.toString()?.padStart(8, '0')?.let {
            if (it.length == 8) "${it.substring(0, 5)}-${it.substring(5)}" else it
        } ?: "Não informado"

        // Usamos uma lista de pares para facilitar a montagem e evitar "null" no texto
        val detailsList = listOf(
            "<b>Nome da UE</b>" to "${escola.tipoesc?.trim() ?: ""} ${escola.nomesc?.trim() ?: ""} / ${escola.dre?.trim() ?: ""}",
            "<b>Diretoria</b>" to "${escola.dre?.trim() ?: "Não informado"}  Distrito: ${escola.distrito?.trim() ?: ""}",
            "<b>Código da UE</b>" to "${escola.codesc?.toString()?.trim() ?: ""}  Situação: ${escola.situacao?.trim() ?: ""}   Rede: ${escola.rede?.trim() ?: ""}",
            "" to "", // Linha em branco
            "<b>Endereço</b>" to "${escola.endereco?.trim() ?: ""}, nº: ${escola.numero?.trim() ?: ""} - ${escola.bairro?.trim() ?: ""}, $cepFormatado, São Paulo - SP",
            "<b>Telefone 1</b>" to (escola.tel1?.trim() ?: "Não informado"),
            "<b>Telefone 2</b>" to (escola.tel2?.trim() ?: "Não informado"),
            "<b>Email</b>" to (escola.email?.trim() ?: ""),
            "" to "", // Linha em branco
            "nomescofi" to (escola.nomescofi?.trim() ?: ""),
            "coddist" to (escola.coddist?.trim() ?: ""),
            "setor" to (escola.setor?.trim() ?: ""),
            "codinep" to (escola.codinep?.trim() ?: ""),
            "cd_cie" to (escola.cd_cie?.trim() ?: ""),
            "eh" to (escola.eh?.trim() ?: ""),
            "dt_criacao" to (escola.dt_criacao?.trim() ?: ""),
            "ato_criacao" to (escola.ato_criacao?.trim() ?: ""),
            "dom_criacao" to (escola.dom_criacao?.trim() ?: ""),
            "dt_ini_conv" to (escola.dt_ini_conv?.trim() ?: ""),
            "dt_ini_func" to (escola.dt_ini_func?.trim() ?: ""),
            "dt_autoriza" to (escola.dt_autoriza?.trim() ?: ""),
            "dt_extintao" to (escola.dt_extintao?.trim() ?: ""),
            "nome_ant" to (escola.nome_ant?.trim() ?: ""),
            "rede" to (escola.rede?.trim() ?: ""),
            "latitude" to (escola.latitude?.trim() ?: ""),
            "longitude" to (escola.longitude?.trim() ?: ""),
            "database" to (escola.database?.trim() ?: ""),
            "ceu" to (escola.ceu?.trim() ?: "")
        )

        // Monta a string final a partir da lista
        return detailsList.joinToString("\n") { (key, value) ->
            if (key.isBlank()) "" else if (key.startsWith("<b>")) "$key: $value" else "$key: $value"
        }.replace("<b>:","<b>") // Correção para as chaves com negrito
            .replace(Regex("^<b>(.*?)</b>: (.*)"), "<b>$1:</b> $2") // Garante que os dois pontos fiquem fora do negrito

    }


    private fun buscarEscolas(query: String, buscaCompleta: Boolean) {
        viewLifecycleOwner.lifecycleScope.launch {
            // Bloco de código para mostrar o loading (não precisa mudar)
            if (!buscaCompleta) {
                progressBuscaEscola.visibility = View.VISIBLE
            } else {
                showLoadingState(true)
            }

            try {
                // ✅ CORREÇÃO: Usando TokenStore para buscar o token.
                val token = TokenStore.getToken(requireContext())

                if (token.isNullOrBlank()) {
                    // Lógica de erro de token (não precisa mudar)
                    if (buscaCompleta) {
                        showEmptyOrErrorState("Token de acesso não encontrado. Por favor, reinicie o app.", isError = true)
                    } else {
                        // Para o dropdown, podemos apenas logar o erro e parar
                        Log.w("BuscaEscola", "Token nulo, busca de dropdown cancelada.")
                    }
                    return@launch
                }

                // A chamada de rede permanece a mesma
                val response = RetrofitClient.prefeituraApiInstance.searchEscolas(
                    token = "Bearer $token",
                    searchTerm = query
                )

                // Toda a lógica de sucesso ou erro da resposta permanece a mesma
                if (response.isSuccessful) {
                    val schools = response.body()?.results ?: emptyList()
                    if (schools.isNotEmpty()) {
                        if (buscaCompleta) {
                            showResults(schools)
                        } else {
                            dropdownAdapter.updateData(schools)
                        }
                    } else {
                        if (buscaCompleta) {
                            showEmptyOrErrorState("Nenhuma escola encontrada para '$query'.")
                        } else {
                            dropdownAdapter.clear()
                        }
                    }
                } else {
                    if (buscaCompleta) {
                        showEmptyOrErrorState("Erro ${response.code()} ao buscar escolas.", isError = true)
                    }
                }
            } catch (e: Exception) {
                // Lógica de exceção permanece a mesma
                Log.e("BuscaEscola", "Falha na requisição: ${e.message}")
                if (buscaCompleta) {
                    showEmptyOrErrorState("Falha na conexão. Verifique sua internet.", isError = true)
                }
            } finally {
                // Bloco para esconder o loading (não precisa mudar)
                if (!buscaCompleta) {
                    progressBuscaEscola.visibility = View.GONE
                } else {
                    showLoadingState(false)
                }
            }
        }
    }


    // ... (O restante das funções como parseJsonToTableData, buscarDadosSecundarios, etc. não precisam de mudança)

    private fun parseJsonToTableData(jsonString: String): List<Pair<String, String>> {
        val tableData = mutableListOf<Pair<String, String>>()
        val jsonElement = JsonParser.parseString(jsonString)
        var jsonArray: JsonArray

        try {
            jsonArray = jsonElement.asJsonArray
        } catch (e: IllegalStateException) {
            if (jsonElement.isJsonObject) {
                val jsonObject = jsonElement.asJsonObject
                val keyWithArray = jsonObject.entrySet().find { it.value.isJsonArray }

                if (keyWithArray != null) {
                    jsonArray = keyWithArray.value.asJsonArray
                } else {
                    jsonObject.entrySet().forEach { entry ->
                        val chave = entry.key.replace("_", " ").replaceFirstChar { it.uppercase() }
                        val valor = if (!entry.value.isJsonNull) entry.value.asString else "N/A"
                        tableData.add(Pair(chave, valor))
                    }
                    return tableData
                }
            } else {
                return emptyList()
            }
        } catch (e: Exception) {
            Log.e("JsonParse", "Erro fatal ao converter JSON", e)
            tableData.add(Pair("Erro de Parsing", e.message ?: "Erro desconhecido"))
            return tableData
        }

        if (jsonArray.size() == 0) return emptyList()

        jsonArray.forEachIndexed { index, element ->
            if (index > 0) {
                tableData.add(Pair("----", ""))
            }
            if (element.isJsonObject) {
                element.asJsonObject.entrySet().forEach { entry ->
                    val chave = entry.key.replace("_", " ").replaceFirstChar { it.uppercase() }
                    val valorOriginal = if (!entry.value.isJsonNull) entry.value.asString else "N/A"
                    val valorFormatado = if (valorOriginal != "N/A" && valorOriginal.isNotEmpty()) {
                        valorOriginal.lowercase().replaceFirstChar { it.uppercase() }
                    } else {
                        valorOriginal
                    }
                    tableData.add(Pair(chave, valorFormatado))
                }
            }
        }
        return tableData
    }

    fun buscarDadosSecundarios(checkedId: Int) {
        val escola = escolaSelecionadaAtual
        val endpointInfo = endpointMap[checkedId]

        if (escola == null || escola.codesc == null || endpointInfo == null) {
            Log.w("DadosSecundarios", "Busca abortada: Escola não selecionada ou endpoint inválido.")
            Toast.makeText(requireContext(), "Por favor, selecione uma escola primeiro.", Toast.LENGTH_SHORT).show()
            cardDadosSecundarios.visibility = View.GONE
            return
        }

        val (path, title) = endpointInfo
        val codesc = escola.codesc.toString()

        val prefs = requireActivity().getSharedPreferences("AUTH_PREFS", Context.MODE_PRIVATE)
        val token = prefs.getString("accessToken", null)

        if (token.isNullOrBlank()) {
            Toast.makeText(requireContext(), "Erro de autenticação. Tente novamente.", Toast.LENGTH_SHORT).show()
            return
        }

        cardDadosSecundarios.visibility = View.VISIBLE
        progressDadosSecundarios.visibility = View.VISIBLE
        recyclerViewTabelaDados.visibility = View.GONE
        tvMensagemDadosSecundarios.visibility = View.GONE
        tvTituloDadosSecundarios.text = title

        lifecycleScope.launch {
            try {
                val response = if (path == "servidores") {
                    RetrofitClient.prefeituraApiInstance.getDetailsDataWithSlash("Bearer $token", path, codesc)
                } else {
                    RetrofitClient.prefeituraApiInstance.getDetailsData("Bearer $token", path, codesc)
                }

                if (response.isSuccessful && response.body() != null) {
                    val tableData = parseJsonToTableData(response.body().toString())

                    if (tableData.isNotEmpty()) {
                        tableAdapter.updateData(tableData)
                        recyclerViewTabelaDados.visibility = View.VISIBLE
                    } else {
                        tvMensagemDadosSecundarios.text = "Nenhum dado encontrado para este item."
                        tvMensagemDadosSecundarios.visibility = View.VISIBLE
                    }
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Erro desconhecido"
                    tvMensagemDadosSecundarios.text = "Erro ${response.code()}:\n$errorBody"
                    tvMensagemDadosSecundarios.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                e.printStackTrace()
                tvMensagemDadosSecundarios.text = "Falha na conexão: ${e.message}"
                tvMensagemDadosSecundarios.visibility = View.VISIBLE
            } finally {
                progressDadosSecundarios.visibility = View.GONE
            }
        }
    }

    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view?.windowToken, 0)
    }

// Em ConsultaEscolaFragment.kt

    private fun carregarDataAtualizacaoDoRodapé() {
        lifecycleScope.launch {
            val token = TokenStore.getToken(requireContext())

            if (token.isNullOrBlank()) {
                view?.findViewById<TextView>(R.id.textView_data_atualizacao)?.text = "Token de acesso não encontrado."
                return@launch
            }

            try {
                val response = RetrofitClient.prefeituraApiInstance.getDtaAtualizacao("Bearer $token")

                if (response.isSuccessful && response.body() != null) {
                    val firstResult: Escola? = response.body()?.results?.firstOrNull()

                    // ✅ CORREÇÃO FINAL: Usamos a propriedade correta que acabamos de adicionar.
                    val dataDaApi: String? = firstResult?.dt_atualizacao

                    if (dataDaApi != null) {
                        // O resto da sua lógica de formatação já está perfeito e vai funcionar.
                        val dataFormatada = try {
                            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                            val dataObj = parser.parse(dataDaApi)
                            formatter.format(dataObj)
                        } catch (e: Exception) {
                            dataDaApi
                        }
                        view?.findViewById<TextView>(R.id.textView_data_atualizacao)?.text = "Dados atualizados em: $dataFormatada"
                    } else {
                        view?.findViewById<TextView>(R.id.textView_data_atualizacao)?.text = "Formato de data inesperado."
                    }
                } else {
                    view?.findViewById<TextView>(R.id.textView_data_atualizacao)?.text = "Falha ao obter data (cod: ${response.code()})"
                }
            } catch (e: Exception) {
                view?.findViewById<TextView>(R.id.textView_data_atualizacao)?.text = "Erro de conexão ao buscar data."
                e.printStackTrace()
            }
        }
    }


}
