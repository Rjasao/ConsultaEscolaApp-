package minimal.consulta_escola

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

// Definições dos destinos (sem mudanças)
object AuthDestinations {
    const val EMAIL_SIGN_IN = "email_sign_in"
    const val VERIFY_EMAIL = "verify_email/{email}"
}

@Composable
fun AuthScreen(
    authViewModel: AuthViewModel = viewModel(),
    onUserVerified: () -> Unit // Função para navegar para a MainActivity
) {
    val navController = rememberNavController()
    val uiState by authViewModel.uiState.collectAsState()
    val context = LocalContext.current

    // ATUALIZADO: LaunchedEffect agora lida com LoginSuccess também
    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is AuthUiState.VerificationEmailSent -> {
                // Navega para a tela de verificação
                val route = "verify_email/${state.email}"
                navController.navigate(route) {
                    popUpTo(AuthDestinations.EMAIL_SIGN_IN) { inclusive = true }
                }
                authViewModel.resetState()
            }
            is AuthUiState.LoginSuccess -> {
                // Se o login foi bem-sucedido, chama o callback para ir para o app principal
                onUserVerified()
                authViewModel.resetState()
            }
            is AuthUiState.Error -> {
                // Mostra a mensagem de erro vinda do ViewModel
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                authViewModel.resetState()
            }
            else -> {} // Outros estados não precisam de ação de navegação
        }
    }

    NavHost(
        navController = navController,
        startDestination = AuthDestinations.EMAIL_SIGN_IN
    ) {
        composable(AuthDestinations.EMAIL_SIGN_IN) {
            // Passa o ViewModel para a tela de login/cadastro
            EmailSignInScreen(authViewModel = authViewModel)
        }

        composable(AuthDestinations.VERIFY_EMAIL) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: "seu e-mail"
            VerifyEmailScreen(
                email = email,
                auth = Firebase.auth,
                authViewModel = authViewModel,
                onCheckVerification = onUserVerified
            )
        }
    }
}

@Composable
fun EmailSignInScreen(authViewModel: AuthViewModel) {
    // ... (coleta de estados do ViewModel permanece a mesma)
    val email by authViewModel.email.collectAsState()
    val password by authViewModel.password.collectAsState()
    val authMode by authViewModel.authMode.collectAsState()
    val isEmailValid by authViewModel.isEmailValid.collectAsState()
    val uiState by authViewModel.uiState.collectAsState()
    val isLoading = uiState is AuthUiState.Loading
    val context = LocalContext.current

    // Fundo da tela preto
    Surface(modifier = Modifier.fillMaxSize(), color = Color.Black) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Card flutuante laranja
            val laranjaSME = Color(0xFFF29100)
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = laranjaSME
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // Logo
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "Logo da Empresa",
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .padding(bottom = 24.dp)
                    )

                    // Título e Subtítulo
                    Text(
                        text = if (authMode == AuthMode.SIGN_UP) "Controle de Acesso" else "Fazer Login",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Por favor, insira seu e-mail institucional para continuar.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    val textFieldColors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.LightGray.copy(alpha = 0.3f),
                        unfocusedContainerColor = Color.LightGray.copy(alpha = 0.3f),
                        disabledContainerColor = Color.LightGray.copy(alpha = 0.2f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.7f),
                        focusedBorderColor = Color.White,
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.White.copy(alpha = 0.8f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    )

                    // Campo de E-mail
                    OutlinedTextField(
                        value = email,
                        onValueChange = { authViewModel.onEmailChange(it) },
                        label = { Text("E-mail Institucional") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = !isEmailValid && email.isNotEmpty(),
                        colors = textFieldColors
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Campo de Senha e "Esqueci minha senha" - SÓ APARECE NO MODO LOGIN
                    AnimatedVisibility(visible = authMode == AuthMode.SIGN_IN) {
                        Column(horizontalAlignment = Alignment.End) {
                            OutlinedTextField(
                                value = password,
                                onValueChange = { authViewModel.onPasswordChange(it) },
                                label = { Text("Senha") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                colors = textFieldColors
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            // BOTÃO "ESQUECI MINHA SENHA" - NO LUGAR CORRETO
                            TextButton(
                                onClick = {
                                    if (!isEmailValid) {
                                        Toast.makeText(context, "Por favor, insira um e-mail válido.", Toast.LENGTH_SHORT).show()
                                        return@TextButton
                                    }
                                    authViewModel.resendVerificationEmail(
                                        onSuccess = { message ->
                                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                        },
                                        onFailure = { errorMessage ->
                                            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                                        }
                                    )
                                },
                                enabled = !isLoading && email.isNotEmpty(),
                                colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                            ) {
                                Text("Esqueci minha senha")
                            }
                        }
                    }

                    if (authMode == AuthMode.SIGN_IN) {
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Botão Principal
                    Button(
                        onClick = { authViewModel.onPrimaryButtonClicked() },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading && isEmailValid,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black.copy(alpha = 0.8f),
                            disabledContainerColor = Color.Gray.copy(alpha = 0.5f)
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        } else {
                            Text(
                                text = if (authMode == AuthMode.SIGN_UP) "CRIAR CONTA / ENVIAR LINK" else "LOGIN",
                                color = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // =========================================================
                    // == BOTÃO DE ALTERNÂNCIA DE MODO - DE VOLTA AO LUGAR CERTO
                    // =========================================================
                    TextButton(
                        onClick = { authViewModel.toggleAuthMode() },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                    ) {
                        Text(
                            text = if (authMode == AuthMode.SIGN_UP) "Já tem uma conta? Faça Login"
                            else "Não tem uma conta? Cadastre-se"
                        )
                    }
                }
            }
        }
    }
}


// A função VerifyEmailScreen com o novo visual
@Composable
fun VerifyEmailScreen(
    email: String,
    auth: FirebaseAuth,
    authViewModel: AuthViewModel,
    onCheckVerification: () -> Unit
) {
    val context = LocalContext.current
    var isChecking by remember { mutableStateOf(false) }
    var isResending by remember { mutableStateOf(false) }

    // --- MUDANÇA 1: FUNDO DA TELA PRETO ---
    Surface(modifier = Modifier.fillMaxSize(), color = Color.Black) {
        // Column para centralizar o Card
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // --- MUDANÇA 2: CARD FLUTUANTE LARANJA ---
            val laranjaSME = Color(0xFFF29100)
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = laranjaSME
                )
            ) {
                // Column com o conteúdo do card
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Verifique seu E-mail",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        color = Color.White // Garante texto branco
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Enviamos um link de confirmação para o endereço:",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = Color.White // Garante texto branco
                    )
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = Color.White // Garante texto branco
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Por favor, clique no link para concluir o seu cadastro. A entrega pode levar alguns minutos. Verifique sua caixa de spam.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = Color.White // Garante texto branco
                    )
                    Spacer(modifier = Modifier.height(32.dp))

                    // --- MUDANÇA 3: CORES DOS BOTÕES ---
                    Button(
                        onClick = {
                            isChecking = true
                            checkEmailVerificationStatus(
                                auth = auth,
                                onSuccess = onCheckVerification,
                                onFailure = {
                                    isChecking = false
                                    Toast.makeText(context, "Seu e-mail ainda não foi verificado.", Toast.LENGTH_SHORT).show()
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isChecking && !isResending,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black.copy(alpha = 0.8f) // Cor do botão
                        )
                    ) {
                        if (isChecking) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        } else {
                            Text("JÁ VERIFIQUEI, CONTINUAR", color = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = {
                            isResending = true
                            authViewModel.resendVerificationEmail(
                                onSuccess = { message ->
                                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                    isResending = false
                                },
                                onFailure = { errorMessage ->
                                    Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                                    isResending = false
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isChecking && !isResending,
                        border = BorderStroke(1.dp, Color.White) // Borda branca
                        // O parâmetro 'colors' foi removido para resolver o conflito.
                    ) {
                        if (isResending) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        } else {
                            // A cor é aplicada diretamente no Text, que é a forma correta.
                            Text(
                                text = "REENVIAR E-MAIL",
                                color = Color.White
                            )
                        }
                    }

                }
            }
        }
    }
}

// CORREÇÃO: ADICIONANDO A FUNÇÃO FALTANTE
private fun checkEmailVerificationStatus(
    auth: FirebaseAuth,
    onSuccess: () -> Unit,
    onFailure: () -> Unit
) {
    auth.currentUser?.reload()?.addOnCompleteListener { reloadTask ->
        if (reloadTask.isSuccessful) {
            if (auth.currentUser?.isEmailVerified == true) {
                onSuccess()
            } else {
                onFailure()
            }
        } else {
            onFailure()
        }
    }
}
