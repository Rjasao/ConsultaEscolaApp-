package com.example.consulta_escola

import android.content.Context
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.example.consulta_escola.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var drawerLayout: DrawerLayout

    // Constantes para salvar as chaves
    companion object {
        const val PREFS_NAME = "ApiPrefs"
        const val KEY_CONSUMER_CHAVE = "consumer_chave"
        const val KEY_CONSUMER_SEGREDO = "consumer_segredo"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        drawerLayout = binding.drawerLayout

        // 1. Configura a Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Consulta Escola"

        // 2. Configura o Menu Lateral Esquerdo
        val toggle = ActionBarDrawerToggle(
            this,
            drawerLayout,
            binding.toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // 3. Configura os listeners dos menus e botões
        setupNavigationListeners()
        setupFormApiListeners() // Configura os botões do formulário

        // 4. Carrega os dados salvos no formulário
        loadApiKeys() // Carrega as chaves ao iniciar a tela

        // 5. Lida com o botão "Voltar" do celular
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START)
                } else if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
                    drawerLayout.closeDrawer(GravityCompat.END)
                } else {
                    if (isEnabled) {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        })
    }

    // Função para configurar os botões do formulário
    private fun setupFormApiListeners() {
        // CORREÇÃO: Acessamos os elementos DENTRO do navViewRight
        val headerView = binding.navViewRight

        val btnSalvarChaves = headerView.findViewById<Button>(R.id.btn_salvar_chaves)
        val btnApagarChave = headerView.findViewById<Button>(R.id.btn_apagar_chave)
        val btnApagarSegredo = headerView.findViewById<Button>(R.id.btn_apagar_segredo)
        val btnApagarToken = headerView.findViewById<Button>(R.id.btn_apagar_token)

        val editChave = headerView.findViewById<EditText>(R.id.edit_chave_consumidor)
        val editSegredo = headerView.findViewById<EditText>(R.id.edit_segredo_consumidor)
        val editToken = headerView.findViewById<EditText>(R.id.edit_token_acesso)

        btnSalvarChaves.setOnClickListener {
            val chave = editChave.text.toString()
            val segredo = editSegredo.text.toString()
            saveApiKeys(chave, segredo)
        }

        btnApagarChave.setOnClickListener {
            editChave.setText("")
        }

        btnApagarSegredo.setOnClickListener {
            editSegredo.setText("")
        }

        btnApagarToken.setOnClickListener {
            editToken.setText("")
        }
    }

    // Função para salvar as chaves usando SharedPreferences
    private fun saveApiKeys(chave: String, segredo: String) {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        editor.putString(KEY_CONSUMER_CHAVE, chave)
        editor.putString(KEY_CONSUMER_SEGREDO, segredo)
        editor.apply() // Salva os dados

        // Mostra o pop-up de confirmação
        Toast.makeText(this, "Chaves salvas com sucesso!", Toast.LENGTH_SHORT).show()
    }

    // Função para carregar as chaves salvas
    private fun loadApiKeys() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val chave = prefs.getString(KEY_CONSUMER_CHAVE, "") // O segundo parâmetro é o valor padrão se nada for encontrado
        val segredo = prefs.getString(KEY_CONSUMER_SEGREDO, "")

        // CORREÇÃO: Acessamos os EditTexts dentro do navViewRight para preenchê-los
        binding.navViewRight.findViewById<EditText>(R.id.edit_chave_consumidor).setText(chave)
        binding.navViewRight.findViewById<EditText>(R.id.edit_segredo_consumidor).setText(segredo)
    }

    // Cria o menu de opções na toolbar (para o ícone do menu direito)
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_toolbar_menu, menu)
        return true
    }

    // Lida com o clique nos ícones da toolbar (hambúrguer esquerdo e direito)
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_open_right_drawer) {
            drawerLayout.openDrawer(GravityCompat.END)
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    // Define a ação de clique para o menu da esquerda
    private fun setupNavigationListeners() {
        binding.navViewLeft.setNavigationItemSelectedListener { menuItem ->
            Toast.makeText(this, "Menu Esquerdo: ${menuItem.title}", Toast.LENGTH_SHORT).show()
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }
}
