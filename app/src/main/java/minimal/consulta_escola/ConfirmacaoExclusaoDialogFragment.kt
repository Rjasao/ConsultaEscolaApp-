package minimal.consulta_escola

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import minimal.consulta_escola.databinding.DialogConfirmacaoExclusaoBinding

class ConfirmacaoExclusaoDialogFragment : DialogFragment() {

    private var _binding: DialogConfirmacaoExclusaoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogConfirmacaoExclusaoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCancelarExclusao.setOnClickListener {
            dismiss() // Apenas fecha o dialog, não faz nada
        }

        binding.btnConfirmarExclusao.setOnClickListener {
            // Envia um resultado positivo de volta para quem o chamou
            setFragmentResult(REQUEST_KEY, bundleOf(KEY_CONFIRMADO to true))
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "ConfirmacaoExclusaoDialog"
        const val REQUEST_KEY = "confirmacao_exclusao_request"
        const val KEY_CONFIRMADO = "exclusao_confirmada"

        fun newInstance(): ConfirmacaoExclusaoDialogFragment {
            return ConfirmacaoExclusaoDialogFragment()
        }
    }
}
