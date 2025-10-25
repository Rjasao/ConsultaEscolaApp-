package com.example.consulta_escola
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import com.example.consulta_escola.databinding.ActivityMainBinding
import com.example.consulta_escola.network.AuthRequest
import com.example.consulta_escola.network.RetrofitClient
import kotlinx.coroutines.launch

// A classe deve vir LOGO APÓS os imports
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var drawerLayout: DrawerLayout

    // --- NOVO: Constantes para salvar o Token ---
    companion object {
        const val PREFS_NAME = "ApiPrefs"
        const val KEY_CONSUMER_CHAVE = "consumer_chave"
        const val KEY_CONSUMER_SEGREDO = "consumer_segredo"
        const val KEY_ACCESS_TOKEN = "access_token" // Para o token
    }

    // --- NOVO: Referências para os componentes do formulário ---
    private lateinit var editChave: EditText
    private lateinit var editSegredo: EditText
    private lateinit var editToken: EditText
    private lateinit var btnSalvarChaves: Button
    private lateinit var btnApagarChave: Button
    private lateinit var btnApagarSegredo: Button
    private lateinit var btnApagarToken: Button
    private lateinit var btnConectar: Button

    // --- NOVO: Lançador para a ação de criar o arquivo (Abordagem Moderna SAF) ---
    private val createDocumentLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri: android.net.Uri? ->
       uri?.let {
            // Se o endereço for válido, chamamos a função para escrever o conteúdo.
            saveScriptToUri(it)
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        drawerLayout = binding.drawerLayout

        setupToolbar()
        setupNavigationDrawer()
        findFormViews()      // <-- NOVO: Encontra as views do formulário
        setupFormListeners() // <-- MODIFICADO: Configura TODOS os listeners
        loadSavedData()      // <-- MODIFICADO: Carrega chaves E token
        setupBackButton()
        exportBackendScriptIfNeeded()
    }

    // --- NOVO: Função para encontrar e guardar as referências das views ---
    private fun findFormViews() {
        val navView = binding.navViewRight
        editChave = navView.findViewById(R.id.edit_chave_consumidor)
        editSegredo = navView.findViewById(R.id.edit_segredo_consumidor)
        editToken = navView.findViewById(R.id.edit_token_acesso)
        btnSalvarChaves = navView.findViewById(R.id.btn_salvar_chaves)
        btnApagarChave = navView.findViewById(R.id.btn_apagar_chave)
        btnApagarSegredo = navView.findViewById(R.id.btn_apagar_segredo)
        btnApagarToken = navView.findViewById(R.id.btn_apagar_token)
        btnConectar = navView.findViewById(R.id.btn_conectado) // ID antigo, mas ok
    }

    // --- MODIFICADO: Configura todos os listeners, incluindo a lógica do botão conectar ---
    private fun setupFormListeners() {
        btnSalvarChaves.setOnClickListener {
            saveApiKeys(editChave.text.toString(), editSegredo.text.toString())
        }

        btnApagarChave.setOnClickListener { editChave.setText("") }
        btnApagarSegredo.setOnClickListener { editSegredo.setText("") }
        btnApagarToken.setOnClickListener {
            editToken.setText("")
            saveToken("") // Apaga o token salvo
            updateConnectButtonState() // Atualiza o estado do botão
        }

        // Listener para o clique no botão "Conectar"
        btnConectar.setOnClickListener {
            handleConnection()
        }

        // Listeners para os campos de texto para habilitar/desabilitar o botão Conectar
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                updateConnectButtonState()
            }
        }
        editChave.addTextChangedListener(textWatcher)
        editSegredo.addTextChangedListener(textWatcher)
    }

    // --- NOVO: Função que lida com a lógica de conexão ---
    private fun handleConnection() {
        val chave = editChave.text.toString()
        val segredo = editSegredo.text.toString()

        // Usa Coroutines para a chamada de rede
        lifecycleScope.launch {
            setLoadingState(true) // Desabilita botões e mostra estado de carga
            try {
                val request = AuthRequest(consumerKey = chave, consumerSecret = segredo)
                val response = RetrofitClient.instance.connect(request)

                if (response.isSuccessful && response.body()?.isOk == true) {
                    val accessToken = response.body()?.accessToken
                    if (accessToken != null) {
                        // Sucesso
                        editToken.setText(accessToken)
                        saveToken(accessToken)
                        showConnectionStatus("Sucesso, conectado", isError = false)
                    } else {
                        // Resposta com "ok", mas sem token
                        handleApiError("Falha ao obter token.")
                    }
                } else {
                    // Erro na chamada ou resposta da API com "ok: false"
                    val errorMsg = response.body()?.error ?: "Erro desconhecido na API."
                    handleApiError(errorMsg)
                }

            } catch (e: Exception) {
                // Erro de rede (não conseguiu conectar ao servidor)
                handleApiError("API não conectado")
            } finally {
                setLoadingState(false) // Reabilita os botões
                updateConnectButtonState()
            }
        }
    }

    // --- NOVO: Funções auxiliares para UI ---
    private fun setLoadingState(isLoading: Boolean) {
        btnConectar.isEnabled = !isLoading
        btnSalvarChaves.isEnabled = !isLoading
        if (isLoading) {
            btnConectar.text = "Conectando..."
        }
    }

    private fun handleApiError(message: String) {
        editToken.setText("")
        saveToken("")
        showConnectionStatus(message, isError = true)
    }

    private fun updateConnectButtonState() {
        val hasToken = editToken.text.isNotEmpty()
        val hasCredentials = editChave.text.isNotEmpty() && editSegredo.text.isNotEmpty()

        if (hasToken) {
            btnConectar.text = "Conectado"
            btnConectar.isEnabled = false // Desabilita se já está conectado
            btnConectar.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_green_light))
        } else {
            btnConectar.text = "Conectar"
            btnConectar.isEnabled = hasCredentials // Habilita apenas se chave e segredo estiverem preenchidos
            btnConectar.setBackgroundColor(ContextCompat.getColor(this, com.google.android.material.R.color.design_default_color_primary))
        }
    }

    private fun showConnectionStatus(message: String, isError: Boolean) {
        val color = if (isError) Color.RED else Color.GREEN
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        // Você poderia também usar um TextView para mostrar o status permanentemente.
    }

    // --- Funções de salvamento e carregamento (SharedPreferences) ---
    private fun saveApiKeys(chave: String, segredo: String) {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_CONSUMER_CHAVE, chave)
            .putString(KEY_CONSUMER_SEGREDO, segredo)
            .apply()
        Toast.makeText(this, "Chaves salvas com sucesso!", Toast.LENGTH_SHORT).show()
    }

    private fun saveToken(token: String) {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_ACCESS_TOKEN, token).apply()
    }

    private fun loadSavedData() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val chave = prefs.getString(KEY_CONSUMER_CHAVE, "")
        val segredo = prefs.getString(KEY_CONSUMER_SEGREDO, "")
        val token = prefs.getString(KEY_ACCESS_TOKEN, "")

        editChave.setText(chave)
        editSegredo.setText(segredo)
        editToken.setText(token)
        updateConnectButtonState() // Atualiza a UI com base nos dados carregados
    }

    // --- Funções de configuração da Activity (sem alterações) ---
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Consulta Escola"
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_open_right_drawer) {
            drawerLayout.openDrawer(GravityCompat.END)
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun setupNavigationDrawer() {
        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, binding.toolbar,
            R.string.navigation_drawer_open, R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        binding.navViewLeft.setNavigationItemSelectedListener { menuItem ->
            Toast.makeText(this, "Menu Esquerdo: ${menuItem.title}", Toast.LENGTH_SHORT).show()
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    private fun setupBackButton() {
        // Cria o objeto que vai lidar com o evento de "voltar"
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Se o menu da esquerda estiver aberto, apenas o feche.
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START)
                }
                // Se o menu da direita estiver aberto, apenas o feche.
                else if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
                    drawerLayout.closeDrawer(GravityCompat.END)
                }
                // Se nenhum menu estiver aberto, aí sim o app deve fechar.
                else {
                    // Desabilitamos este callback temporariamente para não causar um loop.
                    // Usamos "this.isEnabled" para nos referirmos à propriedade do OnBackPressedCallback.
                    this.isEnabled = false

                    // Chamamos a ação padrão de "voltar", que fechará o app.
                    onBackPressedDispatcher.onBackPressed()

                    // Reabilitamos para funcionar da próxima vez que o usuário entrar no app.
                    this.isEnabled = true
                }
            }
        }
        // Adiciona nosso callback personalizado ao sistema.
        onBackPressedDispatcher.addCallback(this, callback)
    }

    private fun getBackendPythonCode(): String {
        return """
        from flask import Flask, request, jsonify
        import requests

        app = Flask(__name__)
        AUTH_URL = "https://gateway.apilib.prefeitura.sp.gov.br/token"

        @app.route('/api/connect', methods=['POST'])
        def connect_api():
            data = request.get_json()
            if not data:
                return jsonify({"ok": False, "error": "Requisição inválida"}), 400

            consumer_key = data.get('consumer_key')
            consumer_secret = data.get('consumer_secret')

            if not consumer_key or not consumer_secret:
                return jsonify({"ok": False, "error": "Chave ou segredo não fornecidos"}), 400

            headers = {'Content-Type': 'application/x-www-form-urlencoded'}
            payload = {
                'client_id': consumer_key,
                'client_secret': consumer_secret,
                'grant_type': 'client_credentials'
            }
            try:
                response = requests.post(AUTH_URL, headers=headers, data=payload)
                response_data = response.json()
                if response.status_code == 200 and 'access_token' in response_data:
                    return jsonify({"ok": True, "access_token": response_data.get('access_token')})
                else:
                    return jsonify({"ok": False, "error": response_data.get('detail', 'Erro na API')}), response.status_code
            except Exception as e:
                return jsonify({"ok": False, "error": f"Erro de rede: {e}"}), 500

        if __name__ == '__main__':
            app.run(host='0.0.0.0', port=5000, debug=True)
        """.trimIndent()
    }

    // --- NOVO: Lógica de exportação usando a abordagem moderna (SAF) ---

    // 1. Esta função é chamada no onCreate e inicia todo o processo.
    private fun exportBackendScriptIfNeeded() {
        // SharedPreferences é um "bloco de notas" para salvar pequenos dados.
        // Usamos para saber se esta é a primeira vez que o app roda.
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isFirstRun = prefs.getBoolean("isFirstRun", true) // Lê a variável. Se não existir, o padrão é 'true'.

        if (isFirstRun) {
            // Se for a primeira vez, chamamos o lançador.
            // Ele vai abrir a janela "Salvar Como..." sugerindo o nome "app.py".
            createDocumentLauncher.launch("app.py")

            // Marcamos que a "primeira vez" já passou, para não pedir para salvar de novo.
            prefs.edit().putBoolean("isFirstRun", false).apply()
        }
    }

    // 2. Esta função é chamada DEPOIS que o usuário escolhe onde salvar.
    private fun saveScriptToUri(uri: android.net.Uri) {
        try {
            // Pega o código Python que queremos salvar
            val pythonCode = getBackendPythonCode()

            // O 'contentResolver' é a ferramenta do Android para manipular arquivos de forma segura.
            // Ele abre um "fluxo de saída" para o arquivo que o usuário escolheu.
            contentResolver.openOutputStream(uri)?.use { outputStream ->
                // Escrevemos o nosso código Python, convertido para bytes, dentro do arquivo.
                outputStream.write(pythonCode.toByteArray())
            }

            // Informa ao usuário que tudo deu certo.
            Toast.makeText(this, "Script 'app.py' salvo com sucesso!", Toast.LENGTH_LONG).show()

        } catch (e: Exception) {
            // Se algo der errado no processo de escrita, informa o erro.
            Toast.makeText(this, "Falha ao salvar script: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }


}
