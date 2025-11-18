package minimal.consulta_escola

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

// NOVO: Enum para definir o modo da tela
enum class AuthMode {
    SIGN_IN, // Modo Login
    SIGN_UP  // Modo Cadastro
}

// NOVO: Estado para quando o login é bem-sucedido
sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class VerificationEmailSent(val email: String) : AuthUiState()
    object LoginSuccess : AuthUiState() // <-- NOVO ESTADO
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel : ViewModel() {

    private val actionCodeSettings = com.google.firebase.auth.ActionCodeSettings.newBuilder()
        .setUrl("https://consulta-escola.firebaseapp.com")
        .setHandleCodeInApp(true)
        .setAndroidPackageName("minimal.consulta_escola", true, "1")
        .build()

    private val auth: FirebaseAuth = Firebase.auth

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()

    private val _isEmailValid = MutableStateFlow(false)
    val isEmailValid = _isEmailValid.asStateFlow()

    // NOVO: StateFlow para a senha
    private val _password = MutableStateFlow("")
    val password = _password.asStateFlow()

    // NOVO: StateFlow para controlar o modo (Login vs. Cadastro)
    private val _authMode = MutableStateFlow(AuthMode.SIGN_UP) // Começa no modo Cadastro
    val authMode = _authMode.asStateFlow()

    fun onEmailChange(newEmail: String) {
        _email.value = newEmail
        _isEmailValid.value = newEmail.isNotBlank() && newEmail.endsWith("@sme.prefeitura.sp.gov.br")
    }

    // NOVO: Função para atualizar a senha
    fun onPasswordChange(newPassword: String) {
        _password.value = newPassword
    }

    // NOVO: Função para alternar entre os modos
    fun toggleAuthMode() {
        _authMode.value = if (_authMode.value == AuthMode.SIGN_UP) AuthMode.SIGN_IN else AuthMode.SIGN_UP
    }

    /**
     * NOVO: Lida com a ação principal do botão (Login ou Cadastro).
     */
    fun onPrimaryButtonClicked() {
        if (_authMode.value == AuthMode.SIGN_UP) {
            // Se estiver no modo Cadastro, chama a função de criar conta
            sendVerificationEmail()
        } else {
            // Se estiver no modo Login, chama a função de login
            signInWithEmailAndPassword()
        }
    }

    /**
     * NOVO: Função para fazer login de um usuário existente.
     */
    private fun signInWithEmailAndPassword() {
        if (!_isEmailValid.value || _password.value.isBlank()) {
            _uiState.value = AuthUiState.Error("E-mail e senha devem ser preenchidos.")
            return
        }
        _uiState.value = AuthUiState.Loading

        auth.signInWithEmailAndPassword(_email.value, _password.value)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = task.result?.user
                    if (user != null && user.isEmailVerified) {
                        // SUCESSO E E-MAIL VERIFICADO: Vai para o app
                        _uiState.value = AuthUiState.LoginSuccess
                    } else {
                        // SUCESSO, MAS E-MAIL NÃO VERIFICADO: Vai para a tela de verificação
                        _uiState.value = AuthUiState.VerificationEmailSent(_email.value)
                    }
                } else {
                    // FALHA NO LOGIN: Senha incorreta, usuário não existe, etc.
                    _uiState.value = AuthUiState.Error(task.exception?.message ?: "Falha no login.")
                }
            }
    }

    /**
     * Tenta criar um usuário (lógica de cadastro).
     */
    private fun sendVerificationEmail() {
        if (!_isEmailValid.value) return
        _uiState.value = AuthUiState.Loading

        val userEmail = _email.value
        // Para o cadastro, a senha é aleatória, pois será definida pelo usuário no link.
        val randomPassword = UUID.randomUUID().toString()

        auth.createUserWithEmailAndPassword(userEmail, randomPassword)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    task.result?.user?.sendEmailVerification(actionCodeSettings)
                        ?.addOnCompleteListener {
                            _uiState.value = AuthUiState.VerificationEmailSent(userEmail)
                        }
                } else if (task.exception?.message?.contains("email address is already in use") == true) {
                    _uiState.value = AuthUiState.Error("Este e-mail já está cadastrado. Tente fazer o login.")
                } else {
                    _uiState.value = AuthUiState.Error(task.exception?.message ?: "Erro desconhecido.")
                }
            }
    }

    // Função de reenviar e-mail (sem mudanças)
    fun resendVerificationEmail(
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val emailToResend = _email.value
        if (emailToResend.isEmpty()) {
            onFailure("E-mail não encontrado.")
            return
        }
        auth.sendPasswordResetEmail(emailToResend, actionCodeSettings)
            .addOnSuccessListener {
                onSuccess("Um link de recuperação/verificação foi enviado para o seu e-mail.")
            }
            .addOnFailureListener { e ->
                onFailure("Falha ao enviar o link: ${e.message}")
            }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
