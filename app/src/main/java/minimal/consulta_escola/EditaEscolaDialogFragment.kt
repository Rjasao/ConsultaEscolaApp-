package minimal.consulta_escola

import android.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import minimal.consulta_escola.databinding.DialogEditaEscolaBinding
import minimal.consulta_escola.model.EscolaLocal

class EditaEscolaDialogFragment : DialogFragment() {

    private var _binding: DialogEditaEscolaBinding? = null
    private val binding get() = _binding!!

    private var escolaOriginal: EscolaLocal? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        escolaOriginal = arguments?.getParcelable(ARG_ESCOLA)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogEditaEscolaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupDropdowns()
        preencherDadosIniciais()
        setupActionButtons()
    }

    override fun onStart() {
        super.onStart()
        // Define a largura do dialog para corresponder ao pai (com margens) e a altura para se ajustar ao conteúdo.
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun setupDropdowns() {
        val tiposEscola = listOf("EMEI", "EMEF", "EMEFM", "EMEBS", "MOVA", "CEU EMEI", "CEU CEI", "CEU CEMEI", "CEU EMEI", "CEMEI", "CEU EMEF", "CEU AT COM", "CCI/CIPS", "CECI", "CEI DIRET", "CEI INDIR", "CIEJA", "CMCT", "CR.P.CONV", "DIR EDUC", "EMEF P FOM", "EMEI P FOM", "ESP CONV")
        val dresEscola = listOf("BT", "CL", "CS", "FB", "G", "IP", "IQ", "JT", "MP", "PE", "PJ", "SA", "SM")
        val redesEscola = listOf("DIR", "INDIR", "CONV")

        val tipoAdapter = ArrayAdapter(requireContext(), R.layout.simple_dropdown_item_1line, tiposEscola)
        val dreAdapter = ArrayAdapter(requireContext(), R.layout.simple_dropdown_item_1line, dresEscola)
        val redeAdapter = ArrayAdapter(requireContext(), R.layout.simple_dropdown_item_1line, redesEscola)

        binding.actvEditarTipoescEscola.setAdapter(tipoAdapter)
        binding.actvEditarDresEscola.setAdapter(dreAdapter)
        binding.actvEditarRedeEscola.setAdapter(redeAdapter)
    }

    private fun preencherDadosIniciais() {
        escolaOriginal?.let { escola ->
            binding.tvEditarCodescEscola.text = escola.codesc
            binding.actvEditarTipoescEscola.setText(escola.tipoesc, false)
            binding.etEditarNomeEscola.setText(escola.nomesc)
            binding.etEditarEnderecoEscola.setText(escola.endereco)
            binding.etEditarBairroEscola.setText(escola.bairro)
            binding.etEditarNumeroEscola.setText(escola.numero)
            binding.actvEditarDresEscola.setText(escola.dres, false)
            binding.actvEditarRedeEscola.setText(escola.rede, false)
        }
    }

    private fun setupActionButtons() {
        binding.btnCancelarEdicao.setOnClickListener {
            dismiss() // Apenas fecha o dialog
        }

        binding.btnSalvarEdicao.setOnClickListener {
            val escolaAtualizada = construirEscolaAtualizada()
            // Envia o resultado (a escola editada) de volta para o AdmFragment
            setFragmentResult(REQUEST_KEY, bundleOf(KEY_ESCOLA_ATUALIZADA to escolaAtualizada))
            dismiss() // Fecha o dialog
        }
    }

    private fun construirEscolaAtualizada(): EscolaLocal? {
        val nomescNovo = binding.etEditarNomeEscola.text.toString().trim()
        if (nomescNovo.isBlank()) {
            binding.etEditarNomeEscola.error = "O nome é obrigatório"
            return null
        }

        return escolaOriginal?.copy(
            tipoesc = binding.actvEditarTipoescEscola.text.toString(),
            nomesc = nomescNovo,
            // ... adicione aqui a leitura dos outros campos (endereço, bairro, etc.)
            dres = binding.actvEditarDresEscola.text.toString(),
            rede = binding.actvEditarRedeEscola.text.toString()
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "EditaEscolaDialog"
        const val REQUEST_KEY = "edita_escola_request"
        const val KEY_ESCOLA_ATUALIZADA = "escola_atualizada"
        private const val ARG_ESCOLA = "arg_escola"

        // Método estático para criar uma nova instância deste dialog, passando a escola como argumento
        fun newInstance(escola: EscolaLocal): EditaEscolaDialogFragment {
            return EditaEscolaDialogFragment().apply {
                arguments = bundleOf(ARG_ESCOLA to escola)
            }
        }
    }
}
