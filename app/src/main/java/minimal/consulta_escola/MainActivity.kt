/*
 * Copyright (c) 2025 Ricardo T. Bela. All rights reserved.
 *
 * Este arquivo é parte do projeto Consulta Escola, idealizado e desenvolvido por
 * Arquiteto Master Prof. Ricardo T. Bela.
 *
 * Autor: Arquiteto Master Prof. Ricardo T. Bela
 * Data de Criação: 07/11/2025
 */
package minimal.consulta_escola

import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import android.text.Html
import android.widget.TextView
import android.util.Base64
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.graphics.drawable.DrawerArrowDrawable
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import minimal.consulta_escola.databinding.ActivityMainBinding
import minimal.consulta_escola.model.Escola
import minimal.consulta_escola.R
import minimal.consulta_escola.network.RetrofitClient
import com.google.android.material.navigation.NavigationView
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    // Constantes para SharedPreferences
    companion object {
        private const val PREFS_NAME = "AUTH_PREFS"
        private const val KEY_IS_FIRST_RUN = "isFirstRun"
        private const val KEY_CONSUMER_CHAVE = "consumerChave"
        private const val KEY_CONSUMER_SEGREDO = "consumerSegredo"
        private const val KEY_ACCESS_TOKEN = "accessToken"
    }

    // Views e Componentes de UI
    private lateinit var binding: ActivityMainBinding
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var leftToggle: ActionBarDrawerToggle
    private lateinit var rightDrawerIcon: ImageView
    private lateinit var rightArrow: DrawerArrowDrawable

    // Views do Formulário (Drawer Direita)
    private lateinit var editChave: EditText
    private lateinit var editSegredo: EditText
    private lateinit var editToken: EditText
    private lateinit var btnSalvarChaves: Button
    private lateinit var btnApagarChave: Button
    private lateinit var btnApagarSegredo: Button
    private lateinit var btnApagarToken: Button
    private lateinit var btnConectar: Button
    private lateinit var checkboxes: List<CheckBox>


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        drawerLayout = binding.drawerLayout

        setupToolbar()
        //setupDrawerIconsAndListeners() // Esta linha já está corretamente comentada.

        // CORREÇÃO: Comente ou delete esta linha.
        // Ela está em conflito com a lógica da `setupBottomNav` e
        // faz com que o ícone da direita apareça em todas as telas.
        // setupToolbarAndDrawers()

        setupBottomNav()
        setupBackButton()

        val navViewLeft = findViewById<NavigationView>(R.id.nav_view_left)
        navViewLeft.setNavigationItemSelectedListener(this)

        // Inicializa as views do formulário da gaveta direita
        val navViewRight = findViewById<NavigationView>(R.id.nav_view_right)
        val headerView = navViewRight.getHeaderView(0)
        if (headerView != null && initializeFormViews(headerView)) {
            setupFormListeners()
            loadSavedData()
            updateConnectButtonState()
            setupSingleChoiceCheckboxes()
        } else {
            Toast.makeText(this, "Erro crítico: Não foi possível carregar o formulário da gaveta.", Toast.LENGTH_LONG).show()
        }

        refreshTokenIfNeeded()

        // Seleciona o primeiro fragmento se for a primeira vez que a Activity é criada
        if (savedInstanceState == null) {
            binding.bottomNavigation.selectedItemId = R.id.nav_consulta_escola
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            // Case 1: Botão Início (Home)

            // Case 2: Botão Administração
            R.id.nav_adm -> {
                replaceFragment(AdmFragment())
            }
            // Case 3: Botão Sobre (UNIFICADO AQUI)
            R.id.nav_sobre -> {
                mostrarDialogoSobre()
            }
        }
        // Fecha a gaveta após a seleção.
        drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    // --- MÉTODOS DE CONFIGURAÇÃO DA UI ---
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
    }

    private fun setupDrawerIconsAndListeners() {
        leftToggle = ActionBarDrawerToggle(
            this, drawerLayout, binding.toolbar,
            R.string.navigation_drawer_open, R.string.navigation_drawer_close
        )
        leftToggle.drawerArrowDrawable.color = ContextCompat.getColor(this, android.R.color.white)

        rightDrawerIcon = findViewById(R.id.right_drawer_icon)
        rightArrow = DrawerArrowDrawable(this)
        rightArrow.color = ContextCompat.getColor(this, android.R.color.white)
        rightDrawerIcon.setImageDrawable(rightArrow)

        rightDrawerIcon.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.closeDrawer(GravityCompat.END)
            } else {
                drawerLayout.openDrawer(GravityCompat.END)
            }
        }

        drawerLayout.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerSlide(drawerView: View, slideOffset: Float) {
                if (drawerView.id == R.id.nav_view_left) {
                    rightArrow.progress = slideOffset
                } else if (drawerView.id == R.id.nav_view_right) {
                    leftToggle.onDrawerSlide(drawerView, slideOffset)
                }
            }

            override fun onDrawerClosed(drawerView: View) {
                leftToggle.onDrawerSlide(drawerView, 0f)
                rightArrow.progress = 0f
            }
        })
        leftToggle.syncState()
    }

    // Em MainActivity.kt

    private fun setupBottomNav() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val selectedFragment: Fragment = when (item.itemId) {
                R.id.nav_consulta_escola -> {
                    // Comportamento desejado:
                    // 1. Garante que os ícones da barra de ferramentas apareçam.
                    setupDrawerIconsAndListeners()
                    // 2. DESTRAVA a gaveta direita, permitindo que seja aberta.
                    drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED, GravityCompat.END)

                    ConsultaEscolaFragment()
                }
                R.id.nav_aquisicao_veiculos -> {
                    // Comportamento desejado:
                    // 1. TRAVA a gaveta direita para que não possa ser aberta.
                    drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED, GravityCompat.END)

                    AquisicaoVeiculosFragment()
                }
                R.id.nav_adm -> {
                    // Comportamento para ADM (se ainda existir na barra inferior)
                    drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED, GravityCompat.END)
                    AdmFragment()
                }
                else -> {
                    // Comportamento padrão
                    drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED, GravityCompat.END)
                    ConsultaEscolaFragment()
                }
            }
            replaceFragment(selectedFragment)
            true
        }
    }


    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction().replace(R.id.fragment_container, fragment).commit()
    }

     private fun setupBackButton() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    drawerLayout.isDrawerOpen(GravityCompat.START) -> drawerLayout.closeDrawer(GravityCompat.START)
                    drawerLayout.isDrawerOpen(GravityCompat.END) -> drawerLayout.closeDrawer(GravityCompat.END)
                    else -> {
                        if (isEnabled) {
                            isEnabled = false
                            try {
                                onBackPressedDispatcher.onBackPressed()
                            } finally {
                                isEnabled = true
                            }
                        }
                    }
                }
            }
        })
    }

    // --- MÉTODOS DE INICIALIZAÇÃO E LISTENERS DO FORMULÁRIO ---

    private fun initializeFormViews(headerView: View): Boolean {
        try {
            editChave = headerView.findViewById(R.id.edit_chave_consumidor)
            editSegredo = headerView.findViewById(R.id.edit_segredo_consumidor)
            editToken = headerView.findViewById(R.id.edit_token_acesso)
            btnSalvarChaves = headerView.findViewById(R.id.btn_salvar_chaves)
            btnApagarChave = headerView.findViewById(R.id.btn_apagar_chave)
            btnApagarSegredo = headerView.findViewById(R.id.btn_apagar_segredo)
            btnApagarToken = headerView.findViewById(R.id.btn_apagar_token)
            btnConectar = headerView.findViewById(R.id.btn_conectado)

            val checkboxIds = listOf(
                R.id.chk_alunos,
                R.id.chk_ambientes_da_escola, // ✅ ID ADICIONADO
                R.id.chk_modalidades,
                R.id.chk_series,
                R.id.chk_servico,
                R.id.chk_servidores,
                R.id.chk_total_servidores_atuacao, // ✅ ID JÁ EXISTIA, MAS CONFIRMADO
                R.id.chk_total_servidores_escolarizacao,
                R.id.chk_total_vagas,
                R.id.chk_turma
            )
            checkboxes = checkboxIds.map { id -> headerView.findViewById<CheckBox>(id) }
            return ::btnSalvarChaves.isInitialized
        } catch (e: Exception) {
            Log.e("FormInitError", "Falha ao inicializar as views do formulário.", e)
            return false
        }
    }

    private fun setupFormListeners() {
        btnSalvarChaves.setOnClickListener { saveApiKeys(editChave.text.toString(), editSegredo.text.toString()) }
        btnApagarChave.setOnClickListener { editChave.setText("") }
        btnApagarSegredo.setOnClickListener { editSegredo.setText("") }
        btnApagarToken.setOnClickListener { editToken.setText(""); saveToken("") }
        btnConectar.setOnClickListener { handleConnection() }

        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) { updateConnectButtonState() }
        }
        editChave.addTextChangedListener(textWatcher)
        editSegredo.addTextChangedListener(textWatcher)
    }

// Em MainActivity.kt

    private fun setupSingleChoiceCheckboxes() {
        checkboxes.forEach { clickedCheckbox ->
            clickedCheckbox.setOnCheckedChangeListener { _, isChecked ->

                // Encontra o fragmento atual DE QUALQUER FORMA, pois a ação pode ser
                // tanto para mostrar quanto para esconder.
                val fragment = supportFragmentManager.findFragmentById(R.id.fragment_container) as? ConsultaEscolaFragment

                if (isChecked) {
                    // 1. Garante que apenas o checkbox clicado permaneça marcado
                    checkboxes.filter { it != clickedCheckbox }.forEach { it.isChecked = false }

                    // 2. Se for o fragmento de consulta, chama a função para buscar os dados
                    if (fragment != null) {
                        Log.d("CheckboxClick", "Chamando buscarDadosSecundarios para o ID: ${clickedCheckbox.id}")
                        fragment.buscarDadosSecundarios(clickedCheckbox.id)

                        // 3. Fecha a gaveta para o usuário ver o resultado
                        drawerLayout.closeDrawer(GravityCompat.END)
                    } else {
                        Log.w("CheckboxClick", "Fragmento de Consulta não encontrado para MOSTRAR dados.")
                    }
                } else {
                    // ✅ CORREÇÃO: Bloco executado quando um CheckBox é DESMARCADO.
                    if (fragment != null) {
                        Log.d("CheckboxClick", "Chamando esconderCardDadosSecundarios.")
                        // 4. Chama a função pública no fragmento para esconder o card.
                        fragment.esconderCardDadosSecundarios()
                    } else {
                        Log.w("CheckboxClick", "Fragmento de Consulta não encontrado para ESCONDER dados.")
                    }
                }
            }
        }
    }

    private fun handleConnection() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(currentFocus?.windowToken, 0)

        val consumerKey = editChave.text.toString().trim()
        val consumerSecret = editSegredo.text.toString().trim()

        if (consumerKey.isEmpty() || consumerSecret.isEmpty()) {
            Toast.makeText(this, "Por favor, preencha a Chave e o Segredo.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            setLoadingState(true)
            try {
                // 1. Preparar a autenticação "Basic" como o cURL exige
                val credentials = "$consumerKey:$consumerSecret"
                val base64Credentials = Base64.encodeToString(credentials.toByteArray(), Base64.NO_WRAP)
                val authHeader = "Basic $base64Credentials"

                Log.d("AUTH_REAL", "Enviando requisição para a API de Token da Prefeitura...")

                // 2. Chamar a instância de autenticação da prefeitura
                val response = RetrofitClient.prefeituraAuthInstance.getAccessToken(
                    authorization = authHeader
                )

                if (response.isSuccessful && response.body() != null) {
                    val authResponse = response.body()!!

                    // --- LÓGICA DE EXTRAÇÃO CORRIGIDA E SIMPLIFICADA ---
                    // Acessamos diretamente a propriedade "accessToken" da nossa classe
                    // AuthResponse, pois o Gson já fez todo o trabalho para nós.
                    val token = authResponse.accessToken

                    if (!token.isNullOrBlank()) {
                        Log.i("AUTH_REAL_SUCCESS", "Token REAL recebido: $token")
                        editToken.setText(token)
                        saveToken(token) // Salva o token no SharedPreferences
                        Toast.makeText(this@MainActivity, "Conectado com sucesso!", Toast.LENGTH_SHORT).show()
                    } else {
                        // O servidor respondeu 200 OK, mas o corpo JSON não continha o token.
                        val errorMessage = authResponse.error ?: "Resposta válida, mas sem token."
                        Log.e("AUTH_REAL_ERROR", "Falha de lógica da API: $errorMessage")
                        handleApiError(errorMessage)
                    }
                } else {
                    // Erro de rede (4xx, 5xx)
                    val errorCode = response.code()
                    val errorBody = response.errorBody()?.string() ?: "Nenhuma mensagem de erro."
                    Log.e("AUTH_REAL_ERROR", "Erro de rede ($errorCode): $errorBody")
                    handleApiError("Erro ($errorCode): Verifique as credenciais ou a conexão.")
                }
            } catch (e: Exception) {
                // Falha de conexão (sem internet, servidor offline, etc.)
                Log.e("AUTH_REAL_CRITICAL", "Exceção de conexão: ${e.message}", e)
                handleApiError("Falha na conexão: ${e.message ?: "erro desconhecido"}")
            } finally {
                setLoadingState(false)
            }
        }
    }


    private fun setLoadingState(isLoading: Boolean) {
        if (!::btnConectar.isInitialized) return
        btnConectar.isEnabled = !isLoading
        if (isLoading) {
            btnConectar.text = "Conectando..."
        } else {
            btnConectar.text = "Conectar"
        }
    }

    private fun handleApiError(message: String) {
        if (!::editToken.isInitialized) return
        editToken.setText("")
        saveToken("")
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun updateConnectButtonState() {
        if (!::btnConectar.isInitialized) return
        val hasCredentials = editChave.text.isNotEmpty() && editSegredo.text.isNotEmpty()
        val hasToken = editToken.text.isNotEmpty()
        btnConectar.isEnabled = hasCredentials
        btnConectar.backgroundTintList = if (hasToken) {
            ContextCompat.getColorStateList(this, R.color.verde_sucesso)
        } else {
            ContextCompat.getColorStateList(this, R.color.laranja_principal)
        }
    }

    // --- MÉTODOS DE PERSISTÊNCIA DE DADOS (SharedPreferences) ---

    private fun saveApiKeys(chave: String, segredo: String) {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
            .putString(KEY_CONSUMER_CHAVE, chave)
            .putString(KEY_CONSUMER_SEGREDO, segredo)
            .apply()
        Toast.makeText(this, "Chaves salvas com sucesso!", Toast.LENGTH_SHORT).show()
    }

    private fun saveToken(token: String) {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
            .putString(KEY_ACCESS_TOKEN, token)
            .apply()
        // Compatibilidade com o TokenStore antigo para o Fragment de Consulta
        getSharedPreferences("APP_PREFS", MODE_PRIVATE).edit()
            .putString("AUTH_TOKEN", token)
            .apply()
        updateConnectButtonState()
    }

    private fun loadSavedData() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        editChave.setText(prefs.getString(KEY_CONSUMER_CHAVE, ""))
        editSegredo.setText(prefs.getString(KEY_CONSUMER_SEGREDO, ""))
        editToken.setText(prefs.getString(KEY_ACCESS_TOKEN, ""))
    }



    /**
     * ✨ VERSÃO APRIMORADA DA FUNÇÃO DE RECARGA DE TOKEN ✨
     *
     * Agora, além de recarregar o token, ela também atualiza a UI
     * com o novo token e exibe uma mensagem de sucesso, como você pediu.
     */
    private fun refreshTokenIfNeeded() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val consumerKey = prefs.getString(KEY_CONSUMER_CHAVE, null)
        val consumerSecret = prefs.getString(KEY_CONSUMER_SEGREDO, null)

        // Só tenta recarregar se JÁ tivermos as credenciais salvas.
        if (consumerKey.isNullOrBlank() || consumerSecret.isNullOrBlank()) {
            Log.d("AuthRefresh", "Credenciais não encontradas. Pular recarga automática de token.")
            return
        }

        Log.d("AuthRefresh", "Credenciais encontradas. Tentando recarregar o token...")

        lifecycleScope.launch { // Esta corrotina já executa na thread principal, o que é seguro para a UI.
            try {
                val credentials = "$consumerKey:$consumerSecret"
                val base64Credentials = Base64.encodeToString(credentials.toByteArray(), Base64.NO_WRAP)
                val authHeader = "Basic $base64Credentials"

                val response = RetrofitClient.prefeituraAuthInstance.getAccessToken(
                    authorization = authHeader
                )

                if (response.isSuccessful && response.body() != null) {
                    val newAccessToken = response.body()!!.accessToken
                    if (!newAccessToken.isNullOrBlank()) {
                        // Salva o novo token
                        saveToken(newAccessToken)

                        // --- ✨ ATUALIZAÇÕES DE UI ADICIONADAS AQUI ✨ ---
                        // 1. Coloca o novo token no campo de texto para o usuário ver.
                        editToken.setText(newAccessToken)
                        // 2. Mostra a mensagem de sucesso.
                        Toast.makeText(this@MainActivity, "Conectado com sucesso!", Toast.LENGTH_SHORT).show()

                        Log.i("AuthRefresh", "Token recarregado com sucesso e UI atualizada.")
                    } else {
                        Log.w("AuthRefresh", "API retornou sucesso, mas o novo token está vazio.")
                    }
                } else {
                    Log.e("AuthRefresh", "Falha ao recarregar o token silenciosamente. Código: ${response.code()}.")
                }
            } catch (e: Exception) {
                Log.e("AuthRefresh", "Exceção ao tentar recarregar o token.", e)
            }
        }
    }

    private fun setupToolbarAndDrawers() {
       // Listener para cliques nos itens da gaveta esquerda
        binding.navViewLeft.setNavigationItemSelectedListener { menuItem ->
            // Verifica qual item do menu foi clicado
            when (menuItem.itemId) {
                // Se for o item com o ID 'nav_sobre'...
                R.id.nav_sobre -> mostrarDialogoSobre() // ...chama a nossa função!
            }
            // Fecha a gaveta após o clique
            drawerLayout.closeDrawer(GravityCompat.START)
            true // Indica que o clique foi tratado
        }
    }

    private fun mostrarDialogoSobre() {
        // 1. Inflar (carregar) o layout customizado que criamos
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_sobre, null)

        // 2. Construir o AlertDialog usando nosso layout
        val builder = AlertDialog.Builder(this)
            .setView(dialogView)

        // 3. Criar e exibir o diálogo
        val alertDialog = builder.create()

        alertDialog.show()

        // 4. Configurar o texto da assinatura com formatação HTML
        val textoAssinatura = dialogView.findViewById<TextView>(R.id.assinatura_texto)
        val sobreMensagem = """
        Versão: 1.0.0
        <br><br>
        Idealizado para facilitar o acesso público a informações da rede de ensino.
        <br><br>
        ---
        <br><br>
        <b>Arquitetura e Desenvolvimento:</b>
        <br>
        Arquiteto IA Master Prof. Ricardo T. Bela
        <br><br>
        © 2025 - Todos os direitos reservados.
    """.trimIndent()
        textoAssinatura.text = Html.fromHtml(sobreMensagem, Html.FROM_HTML_MODE_COMPACT)

        // 5. Configurar a ação do botão "Fechar" que está dentro do nosso layout
        val botaoFechar = dialogView.findViewById<Button>(R.id.botao_fechar_dialog)
        botaoFechar.setOnClickListener {
            alertDialog.dismiss() // Fecha o diálogo
        }
    }
    fun navigateToDetalhe(escola: Escola) {
        // 1. Cria uma nova instância do fragmento de detalhes.
        //    (Assumindo que você já tem ou criará um DetalheEscolaFragment).
        val detalheFragment = DetalheEscolaFragment()

        // 2. Cria um "pacote" (Bundle) para passar os dados da escola selecionada.
        //    O objeto Escola precisa implementar a interface Parcelable para isso funcionar.
        val args = Bundle().apply {
            putParcelable("ESCOLA_SELECIONADA", escola)
        }
        detalheFragment.arguments = args

        // 3. Executa a transação para substituir o fragmento atual pelo de detalhes.
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, detalheFragment) // Certifique-se que o ID do seu container está correto
            .addToBackStack(null) // Essencial para que o botão "Voltar" retorne à lista.
            .commit()
    }
}
