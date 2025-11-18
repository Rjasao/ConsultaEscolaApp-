/*
 * Arquiteto Master Prof. Ricardo T. Bela.
 *
 * Autor: Arquiteto Master Prof. Ricardo T. Bela
 * Data de Criação: 07/11/2025
 */
package minimal.consulta_escola

import minimal.consulta_escola.network.RetrofitClient
import kotlinx.coroutines.launch
import retrofit2.Response
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.launch
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import minimal.consulta_escola.databinding.FragmentAquisicaoVeiculosBinding
import minimal.consulta_escola.model.SharedViewModel
import minimal.consulta_escola.model.Usuario
import minimal.consulta_escola.model.VeiculoEscolaItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Collections
import java.util.Locale
import java.util.TimeZone
import kotlin.text.format

class AquisicaoVeiculosFragment : Fragment() {

    private var _binding: FragmentAquisicaoVeiculosBinding? = null
    private val binding get() = _binding!!

    // --- Variáveis para os dados ---
    private val sharedViewModel: SharedViewModel by activityViewModels()
    private var listaCompletaEscolas: List<VeiculoEscolaItem> = listOf()
    private val escolasSelecionadas = mutableListOf<VeiculoEscolaItem>()
    private val usuariosVisualmenteAdicionados = mutableListOf<Usuario>()

    // --- Adapters e Constantes ---
    private lateinit var buscaAdapter: VeiculoBuscaAdapter
    private val MAX_ESCOLAS = 4

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAquisicaoVeiculosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState) // Boa prática: chamar super no início

        // 1. Carrega dados assíncronos que alimentam a UI
        carregarEscolasDoJson()
        setupSpinnerResponsaveis() // Configura o spinner que depende dos usuários do ViewModel

        // 2. Configura os componentes da UI e seus listeners
        setupRecyclerView()
        setupSearchTextWatcher()
        setupCardSaida()
        setupPdfButton() // Configura a ação do botão "SALVAR PDF"
        setupEnviarPdfButton() // Configura a ação do botão "ENVIAR PDF"
        setupErrorWatchers() // Adiciona listeners para limpar erros de validação

        // 3. Garante que o estado inicial da UI esteja correto
        atualizarLabelsDeEscolas()
    }
    private fun carregarEscolasDoJson() {
        // Observa a lista de escolas vinda do SharedViewModel.
        // O `viewLifecycleOwner` garante que a observação só acontece quando a tela está ativa.
        sharedViewModel.listaDeEscolas.observe(viewLifecycleOwner) { listaAtualizada ->
            if (listaAtualizada != null) {
                // Converte a lista de `EscolaLocal` para `VeiculoEscolaItem`
                this.listaCompletaEscolas = listaAtualizada.map { escolaLocal ->
                    VeiculoEscolaItem(
                        codigo = escolaLocal.codesc,
                        nomesc = escolaLocal.nomesc ?: "",
                        tipoesc = escolaLocal.tipoesc ?: "",
                        rede = escolaLocal.rede ?: "",
                        dre = escolaLocal.dres ?: "",
                        endereco = escolaLocal.endereco ?: "",
                        numero = escolaLocal.numero ?: "",
                        bairro = escolaLocal.bairro ?: ""
                    )
                }
            } else {
                this.listaCompletaEscolas = emptyList()
            }
        }
    }

    private fun setupRecyclerView() {
        buscaAdapter = VeiculoBuscaAdapter { escolaSelecionadaPeloUsuario ->
            val jaExiste = escolasSelecionadas.any { it.codigo == escolaSelecionadaPeloUsuario.codigo }
            when {
                jaExiste -> {
                    Toast.makeText(context, "Esta escola já foi adicionada.", Toast.LENGTH_SHORT).show()
                }
                escolasSelecionadas.size >= MAX_ESCOLAS -> {
                    Toast.makeText(context, "Limite de $MAX_ESCOLAS escolas atingido.", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    escolasSelecionadas.add(escolaSelecionadaPeloUsuario)
                    atualizarLabelsDeEscolas()
                }
            }
            binding.editTextUnidadeEscolar.setText("")
            binding.cardResultadosBusca.isVisible = false // Esconde o card flutuante
            hideKeyboard()
        }
        binding.recyclerViewResultados.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = buscaAdapter
        }
    }

    private fun setupSearchTextWatcher() {
        binding.editTextUnidadeEscolar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val query = s.toString()
                // Determina a lista de resultados com base no tamanho da query
                val resultados = if (query.length >= 3) {
                    listaCompletaEscolas.filter {
                        it.nomesc.contains(query, ignoreCase = true)
                    }
                } else {
                    emptyList()
                }
                // Atualiza o adapter e a visibilidade do card flutuante de uma só vez
                buscaAdapter.submitList(resultados)
                binding.cardResultadosBusca.isVisible = resultados.isNotEmpty()
            }
        })
    }

    private fun setupSpinnerResponsaveis() {
        sharedViewModel.usuarios.observe(viewLifecycleOwner) { listaDeTodosOsUsuarios ->
            if (listaDeTodosOsUsuarios.isNotEmpty()) {
                val listaComPrompt = mutableListOf("Selecione um usuário...")
                listaComPrompt.addAll(listaDeTodosOsUsuarios.map { it.nome })

                val adapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    listaComPrompt
                )
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spinnerResponsaveis.adapter = adapter
                binding.spinnerResponsaveis.isEnabled = true

                binding.spinnerResponsaveis.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        if (position > 0) {
                            val usuarioParaAdicionar = listaDeTodosOsUsuarios[position - 1]
                            val jaExiste = usuariosVisualmenteAdicionados.any { it.rf == usuarioParaAdicionar.rf }
                            if (jaExiste) {
                                Toast.makeText(context, "Usuário já adicionado.", Toast.LENGTH_SHORT).show()
                            } else {
                                adicionarViewUsuarioSelecionado(usuarioParaAdicionar)
                            }
                            binding.spinnerResponsaveis.setSelection(0)
                        }
                    }
                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }
            } else {
                binding.spinnerResponsaveis.adapter = null
                binding.spinnerResponsaveis.isEnabled = false
            }
        }
    }

    private fun adicionarViewUsuarioSelecionado(usuario: Usuario) {
        usuariosVisualmenteAdicionados.add(usuario)
        val inflater = LayoutInflater.from(requireContext())
        val itemUsuarioView = inflater.inflate(R.layout.item_usuario_selecionado, binding.linearLayoutUsuariosSelecionados, false)

        val nomeTextView = itemUsuarioView.findViewById<TextView>(R.id.textView_nome_usuario)
        val detalhesTextView = itemUsuarioView.findViewById<TextView>(R.id.textView_rf_telefone_usuario)
        val botaoRemover = itemUsuarioView.findViewById<View>(R.id.button_remover_usuario)

        nomeTextView.text = usuario.nome
        detalhesTextView.text = "RF: ${usuario.rf}  /  Telefone: ${usuario.telefone}"

        botaoRemover.setOnClickListener {
            binding.linearLayoutUsuariosSelecionados.removeView(itemUsuarioView)
            usuariosVisualmenteAdicionados.remove(usuario)
        }
        binding.linearLayoutUsuariosSelecionados.addView(itemUsuarioView)
    }

    private fun atualizarLabelsDeEscolas() {
        if (_binding == null) return
        binding.linearLayoutEscolasSelecionadas.removeAllViews()
        escolasSelecionadas.forEachIndexed { index, escola ->
            val labelView = LayoutInflater.from(requireContext()).inflate(
                R.layout.veiculo_label_escola_selecionada,
                binding.linearLayoutEscolasSelecionadas,
                false
            )
            val infoTextView = labelView.findViewById<TextView>(R.id.textView_info_completa_item)
            val deleteIcon = labelView.findViewById<View>(R.id.imageView_delete_escola)
            val upIcon = labelView.findViewById<View>(R.id.imageView_arrow_up)
            val downIcon = labelView.findViewById<View>(R.id.imageView_arrow_down)
            infoTextView.text = """
                ${escola.tipoesc} ${escola.rede} ${escola.nomesc}
                End.: ${escola.endereco}, ${escola.numero} - ${escola.bairro} / ${escola.dre}
            """.trimIndent()

            // --- Lógica dos botões de reordenação e deleção ---
            upIcon.isVisible = index > 0
            downIcon.isVisible = index < escolasSelecionadas.size - 1

            deleteIcon.setOnClickListener {
                escolasSelecionadas.removeAt(index)
                atualizarLabelsDeEscolas()
            }
            upIcon.setOnClickListener {
                if (index > 0) {
                    Collections.swap(escolasSelecionadas, index, index - 1)
                    atualizarLabelsDeEscolas()
                }
            }
            downIcon.setOnClickListener {
                if (index < escolasSelecionadas.size - 1) {
                    Collections.swap(escolasSelecionadas, index, index + 1)
                    atualizarLabelsDeEscolas()
                }
            }
            binding.linearLayoutEscolasSelecionadas.addView(labelView)
        }
    }

    // --- Funções Auxiliares (validação, UI, etc.) ---

    private fun setupPdfButton() {
        // Esta função deve conter a lógica para o botão "SALVAR PDF"
        binding.botaoSalvaPdf.setOnClickListener {
            Toast.makeText(context, "Lógica para 'Salvar PDF' ainda a ser implementada.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupEnviarPdfButton() {
        // Esta função deve conter a lógica para o botão "ENVIAR PDF"
        binding.botaoEnviaPdf.setOnClickListener {
            Toast.makeText(context, "Lógica para 'Enviar PDF' ainda a ser implementada.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupCardSaida() {
        binding.editTextDataSaida.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Selecione a data")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build()
            datePicker.addOnPositiveButtonClickListener { selection ->
                val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                calendar.timeInMillis = selection
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                binding.editTextDataSaida.setText(dateFormat.format(calendar.time))
            }
            datePicker.show(childFragmentManager, "DATE_PICKER")
        }

        val timePickerListener = View.OnClickListener { view ->
            val isSaida = view.id == binding.editTextHorarioSaida.id
            val title = if (isSaida) "Horário de Saída" else "Horário de Retorno"
            val timePicker = MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(12)
                .setMinute(0)
                .setTitleText(title)
                .build()

            timePicker.addOnPositiveButtonClickListener {
                val formattedTime = String.format(Locale.getDefault(), "%02d:%02d", timePicker.hour, timePicker.minute)
                if (isSaida) {
                    binding.editTextHorarioSaida.setText(formattedTime)
                } else {
                    binding.editTextHorarioRetorno.setText(formattedTime)
                }
            }
            timePicker.show(childFragmentManager, "TIME_PICKER")
        }
        binding.editTextHorarioSaida.setOnClickListener(timePickerListener)
        binding.editTextHorarioRetorno.setOnClickListener(timePickerListener)
    }

    private fun setupErrorWatchers() {
        // Implemente aqui a lógica para limpar erros quando o usuário digitar
    }

    private fun hideKeyboard() {
        val imm = requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view?.windowToken, 0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null // Previne memory leaks
    }
}
