package com.example.consulta_escola

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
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
import com.example.consulta_escola.databinding.ActivityMainBinding
import com.example.consulta_escola.network.AuthRequest
import com.example.consulta_escola.network.RetrofitClient
import com.google.android.material.navigation.NavigationView
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var drawerLayout: DrawerLayout

    // --- MUDANÇA 1: Ícones e Toggle ---
    // Precisamos de referências para o toggle da esquerda e para o ícone/drawable da direita
    private lateinit var leftToggle: ActionBarDrawerToggle
    private lateinit var rightArrow: DrawerArrowDrawable
    private lateinit var rightDrawerIcon: ImageView

    companion object {
        const val PREFS_NAME = "ApiPrefs"
        const val KEY_CONSUMER_CHAVE = "consumer_chave"
        const val KEY_CONSUMER_SEGREDO = "consumer_segredo"
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_IS_FIRST_RUN = "isFirstRun"
    }

    private val createDocumentLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/python")
    ) { uri: android.net.Uri? ->
        uri?.let { saveScriptToUri(it) }
    }

    // Componentes do formulário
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
        // --- MUDANÇA 2: Nova ordem de chamada ---
        setupDrawerIconsAndListeners() // Nova função centralizada
        setupBottomNav()
        setupBackButton()
        exportBackendScriptIfNeeded()

        // Lógica de inicialização segura do formulário
        drawerLayout.post {
            val rightNavView: NavigationView = findViewById(R.id.nav_view_right)
            val headerView = rightNavView.getHeaderView(0)
            if (initializeFormViews(headerView)) {
                setupFormListeners()
                loadSavedData()
                updateConnectButtonState()
                setupSingleChoiceCheckboxes()
            } else {
                Toast.makeText(this, "Erro crítico: Não foi possível carregar o formulário da gaveta.", Toast.LENGTH_LONG).show()
            }
        }

        if (savedInstanceState == null) {
            binding.bottomNavigation.selectedItemId = R.id.nav_consulta_escola
        }
    }

    // --- MUDANÇA 3: Função Centralizadora para os Ícones ---
    private fun setupDrawerIconsAndListeners() {
        // 1. Configura o ícone/toggle da ESQUERDA
        leftToggle = ActionBarDrawerToggle(
            this, drawerLayout, binding.toolbar,
            R.string.navigation_drawer_open, R.string.navigation_drawer_close
        )
        leftToggle.drawerArrowDrawable.color = ContextCompat.getColor(this, android.R.color.white)

        // 2. Configura o ícone da DIREITA
        rightDrawerIcon = findViewById(R.id.right_drawer_icon)
        rightArrow = DrawerArrowDrawable(this)
        rightArrow.color = ContextCompat.getColor(this, android.R.color.white)
        rightDrawerIcon.setImageDrawable(rightArrow)

        // 3. Listener para o clique no ícone da direita
        rightDrawerIcon.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.closeDrawer(GravityCompat.END)
            } else {
                drawerLayout.openDrawer(GravityCompat.END)
            }
        }

        // 4. O Listener principal que coordena TUDO
        drawerLayout.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerSlide(drawerView: View, slideOffset: Float) {
                // Pega a gaveta que está se movendo
                val movingDrawer = drawerView as NavigationView

                if (movingDrawer.id == R.id.nav_view_left) {
                    // Gaveta esquerda está se movendo: anima o ícone direito
                    rightArrow.progress = slideOffset
                } else if (movingDrawer.id == R.id.nav_view_right) {
                    // Gaveta direita está se movendo: anima o ícone esquerdo
                    leftToggle.onDrawerSlide(drawerView, slideOffset)
                }
            }

            override fun onDrawerClosed(drawerView: View) {
                // Ao fechar, garante que ambos os ícones voltem ao estado de "hambúrguer"
                leftToggle.onDrawerSlide(drawerView, 0f)
                rightArrow.progress = 0f
            }
        })

        // Sincroniza o estado do toggle esquerdo (importante)
        leftToggle.syncState()
    }


    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
    }

    // As funções setupNavigationDrawer e setupRightDrawerIcon foram mescladas em setupDrawerIconsAndListeners
    // e podem ser removidas se existirem separadamente.

    // O resto do seu código permanece exatamente o mesmo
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
                R.id.chk_alunos, R.id.chk_ambientes, R.id.chk_modalidades, R.id.chk_series, R.id.chk_servico,
                R.id.chk_servidores, R.id.chk_total_servidores_atuacao, R.id.chk_total_servidores_escolarizacao,
                R.id.chk_total_vagas, R.id.chk_turma
            )
            checkboxes = checkboxIds.map { id -> headerView.findViewById<CheckBox>(id) }
            return ::btnSalvarChaves.isInitialized
        } catch (e: Exception) {
            return false
        }
    }

    private fun getBackendPythonCode(): String {
        return """
# -*- coding: utf-8 -*-
from flask import Flask, jsonify, request

app = Flask(__name__)

DADOS_API = {
    'chave_exemplo': 'segredo_exemplo',
    'token_acesso': 'token_gerado_aqui_123456'
}

@app.route('/')
def index():
    return "Servidor Flask da API está rodando!"

@app.route('/auth', methods=['POST'])
def autenticar():
    try:
        dados_req = request.get_json()
        if not dados_req:
            return jsonify({'isOk': False, 'error': 'Requisição sem corpo JSON.'}), 400

        consumer_key = dados_req.get('consumer_key')
        consumer_secret = dados_req.get('consumer_secret')

        if not consumer_key or not consumer_secret:
            return jsonify({'isOk': False, 'error': 'consumer_key ou consumer_secret ausentes.'}), 400

        if consumer_key == DADOS_API['chave_exemplo'] and consumer_secret == DADOS_API['segredo_exemplo']:
            return jsonify({
                'isOk': True,
                'accessToken': DADOS_API['token_acesso'],
                'error': ''
            }), 200
        else:
            return jsonify({'isOk': False, 'error': 'Credenciais inválidas.'}), 401

    except Exception as e:
        return jsonify({'isOk': False, 'error': f'Erro interno no servidor: {str(e)}'}), 500

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
""".trimIndent()
    }
    private fun exportBackendScriptIfNeeded() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isFirstRun = prefs.getBoolean(KEY_IS_FIRST_RUN, true)
        if (isFirstRun) {
            createDocumentLauncher.launch("app.py")
            prefs.edit().putBoolean(KEY_IS_FIRST_RUN, false).apply()
        }
    }
    private fun saveScriptToUri(uri: android.net.Uri) {
        try {
            contentResolver.openOutputStream(uri)?.use { it.write(getBackendPythonCode().toByteArray()) }
            Toast.makeText(this, "Script 'app.py' salvo com sucesso!", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Falha ao salvar o script: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupBottomNav() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val selectedFragment: Fragment = when (item.itemId) {
                R.id.nav_consulta_escola -> ConsultaEscolaFragment()
                R.id.nav_aquisicao_veiculos -> AquisicaoVeiculosFragment()
                R.id.nav_adm -> AdmFragment()
                else -> ConsultaEscolaFragment()
            }
            replaceFragment(selectedFragment)
            true
        }
    }
    private fun replaceFragment(fragment: Fragment) { supportFragmentManager.beginTransaction().replace(R.id.fragment_container, fragment).commit() }
    private fun setupFormListeners() {
        btnSalvarChaves.setOnClickListener { saveApiKeys(editChave.text.toString(), editSegredo.text.toString()) }
        btnApagarChave.setOnClickListener { editChave.setText("") }
        btnApagarSegredo.setOnClickListener { editSegredo.setText("") }
        btnApagarToken.setOnClickListener { editToken.setText(""); saveToken(""); updateConnectButtonState() }
        btnConectar.setOnClickListener { handleConnection() }
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) { updateConnectButtonState() }
        }
        editChave.addTextChangedListener(textWatcher)
        editSegredo.addTextChangedListener(textWatcher)
    }
    private fun setupSingleChoiceCheckboxes() {
        checkboxes.forEach { clickedCheckbox ->
            clickedCheckbox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) checkboxes.filter { it != clickedCheckbox }.forEach { it.isChecked = false }
            }
        }
    }
    private fun handleConnection() {
        lifecycleScope.launch {
            setLoadingState(true)
            try {
                val request = AuthRequest(editChave.text.toString(), editSegredo.text.toString())
                val response = RetrofitClient.instance.connect(request)
                if (response.isSuccessful && response.body()?.isOk == true) {
                    val accessToken = response.body()?.accessToken
                    if (accessToken != null) {
                        editToken.setText(accessToken); saveToken(accessToken)
                        showConnectionStatus("Sucesso, conectado", isError = false)
                    } else handleApiError("Falha ao obter token.")
                } else handleApiError(response.body()?.error ?: "Erro desconhecido na API.")
            } catch (e: Exception) { handleApiError("API não conectado: ${e.message}") }
            finally { setLoadingState(false); updateConnectButtonState() }
        }
    }
    private fun setLoadingState(isLoading: Boolean) {
        btnConectar.isEnabled = !isLoading; btnSalvarChaves.isEnabled = !isLoading
        btnConectar.text = if (isLoading) "Conectando..." else "Conectar"
    }
    private fun handleApiError(message: String) { editToken.setText(""); saveToken(""); showConnectionStatus(message, isError = true) }

    private fun updateConnectButtonState() {
        val hasToken = editToken.text.isNotEmpty()
        val hasCredentials = editChave.text.isNotEmpty() && editSegredo.text.isNotEmpty()

        if (hasToken) {
            btnConectar.text = "Conectado"
            btnConectar.isEnabled = false
            // ✅ APLICA A COR VERDE USANDO TINT (FORMA CORRETA)
            btnConectar.backgroundTintList = ContextCompat.getColorStateList(this, R.color.verde_sucesso)
        } else {
            btnConectar.text = "Conectar"
            btnConectar.isEnabled = hasCredentials
            // ✅ RESTAURA A COR LARANJA DO TEMA (colorPrimary) USANDO TINT
            // Esta é a forma correta de re-aplicar a cor primária do tema.
            btnConectar.backgroundTintList = ContextCompat.getColorStateList(this, R.color.laranja_principal)
        }
    }

    private fun setupBackButton() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    drawerLayout.isDrawerOpen(GravityCompat.START) -> drawerLayout.closeDrawer(GravityCompat.START)
                    drawerLayout.isDrawerOpen(GravityCompat.END) -> drawerLayout.closeDrawer(GravityCompat.END)
                    else -> { if (isEnabled) { isEnabled = false; try { onBackPressedDispatcher.onBackPressed() } finally { isEnabled = true } } }
                }
            }
        })
    }
    private fun showConnectionStatus(message: String, isError: Boolean) { Toast.makeText(this, message, Toast.LENGTH_LONG).show() }
    private fun saveApiKeys(chave: String, segredo: String) {
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_CONSUMER_CHAVE, chave).putString(KEY_CONSUMER_SEGREDO, segredo).apply()
        Toast.makeText(this, "Chaves salvas com sucesso!", Toast.LENGTH_SHORT).show()
    }
    private fun saveToken(token: String) { getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString(KEY_ACCESS_TOKEN, token).apply() }
    private fun loadSavedData() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        editChave.setText(prefs.getString(KEY_CONSUMER_CHAVE, "")); editSegredo.setText(prefs.getString(KEY_CONSUMER_SEGREDO, ""))
        editToken.setText(prefs.getString(KEY_ACCESS_TOKEN, ""))
    }
}
