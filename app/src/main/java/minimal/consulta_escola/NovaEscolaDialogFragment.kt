package minimal.consulta_escola

import android.R
import android.os.Bundle
import android.text.InputFilter // ✅ IMPORT NECESSÁRIO
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import minimal.consulta_escola.databinding.DialogNovaEscolaBinding
import minimal.consulta_escola.model.EscolaLocal
import kotlin.random.Random

class NovaEscolaDialogFragment : DialogFragment() {

    private var _binding: DialogNovaEscolaBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogNovaEscolaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

        gerarCodigoAutomatico()
        configurarDropdowns()
        setupListeners()

        // ✅ INÍCIO DA CORREÇÃO DEFINITIVA
        // Aplica um filtro que força todos os caracteres a serem maiúsculos.
        // Esta abordagem é mais robusta que o inputType do XML.
        val allCapsFilter = InputFilter.AllCaps()
        binding.etNovoNomeEscola.filters = arrayOf(allCapsFilter)
        binding.etNovoEnderecoEscola.filters = arrayOf(allCapsFilter)
        binding.etNovoBairroEscola.filters = arrayOf(allCapsFilter)
        // ✅ FIM DA CORREÇÃO DEFINITIVA
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun gerarCodigoAutomatico() {
        val codigoAleatorio = Random.nextInt(100000, 999999).toString()
        binding.etNovoCodigoEscola.setText(codigoAleatorio)
    }

    private fun configurarDropdowns() {
        val listaTipoEsc = listOf(
            "EMEI", "EMEF", "EMEFM", "EMEBS", "MOVA", "CEU EMEI", "CEU CEI",
            "CEU CEMEI", "CEMEI", "CEU EMEF", "CEU AT COM", "CCI/CIPS",
            "CECI", "CEI DIRET", "CEI INDIR", "CIEJA", "CMCT", "CR.P.CONV",
            "DIR EDUC", "EMEF P FOM", "EMEI P FOM", "ESP CONV"
        )
        val tipoEscAdapter = ArrayAdapter(requireContext(), R.layout.simple_dropdown_item_1line, listaTipoEsc)
        binding.actvNovoTipoesc.setAdapter(tipoEscAdapter)

        val listaDres = listOf(
            "BT", "CL", "CS", "FB", "G", "IP", "IQ", "JT",
            "MP", "PE", "PJ", "SA", "SM"
        )
        val dreAdapter = ArrayAdapter(requireContext(), R.layout.simple_dropdown_item_1line, listaDres)
        binding.actvNovoDre.setAdapter(dreAdapter)

        val listaRede = listOf("DIR", "INDIR", "CONV")
        val redeAdapter = ArrayAdapter(requireContext(), R.layout.simple_dropdown_item_1line, listaRede)
        binding.actvNovoRede.setAdapter(redeAdapter)
    }

    private fun setupListeners() {
        binding.btnCancelarNovaEscola.setOnClickListener {
            dismiss()
        }

        binding.btnSalvarNovaEscola.setOnClickListener {
            val codesc = binding.etNovoCodigoEscola.text.toString()
            val tipoesc = binding.actvNovoTipoesc.text.toString().trim()
            val nomesc = binding.etNovoNomeEscola.text.toString().trim()
            val endereco = binding.etNovoEnderecoEscola.text.toString().trim()
            val bairro = binding.etNovoBairroEscola.text.toString().trim()
            val numero = binding.etNovoNumeroEscola.text.toString().trim()
            val dres = binding.actvNovoDre.text.toString().trim()
            val rede = binding.actvNovoRede.text.toString().trim()

            if (nomesc.isEmpty() || tipoesc.isEmpty() || dres.isEmpty() || rede.isEmpty()) {
                Toast.makeText(requireContext(), "Preencha todos os campos obrigatórios (*).", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val novaEscola = EscolaLocal(
                codesc = codesc,
                tipoesc = tipoesc,
                nomesc = nomesc,
                endereco = endereco.ifEmpty { null },
                bairro = bairro.ifEmpty { null },
                numero = numero.ifEmpty { null },
                dres = dres,
                rede = rede
            )

            setFragmentResult("request_key", bundleOf("nova_escola" to novaEscola))

            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "NovaEscolaDialog"
        fun newInstance(): NovaEscolaDialogFragment {
            return NovaEscolaDialogFragment()
        }
    }
}
