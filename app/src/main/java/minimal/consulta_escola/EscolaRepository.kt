package minimal.consulta_escola

import android.content.Context
import android.widget.Toast
import minimal.consulta_escola.model.EscolaJson
import minimal.consulta_escola.model.EscolaLocal
import minimal.consulta_escola.model.toEscolaLocal
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.IOException

/**
 * Repositório responsável por centralizar o acesso aos dados das escolas.
 * Ele lê o arquivo 'cadue.json' do armazenamento interno, que é o arquivo
 * gerenciado e atualizado pelo AdmFragment.
 */
class EscolaRepository(private val context: Context) {

    // O nome do arquivo que serve como nossa "fonte da verdade" para as escolas.
    private val nomeArquivo = "cadue.json"

    /**
     * Carrega a lista de escolas do arquivo JSON no armazenamento interno.
     * Faz a conversão de EscolaJson (formato do arquivo) para EscolaLocal (modelo da UI).
     * @return Uma lista mutável de EscolaLocal. Retorna uma lista vazia em caso de erro.
     */
    fun carregarEscolas(): MutableList<EscolaLocal> {
        val arquivo = File(context.filesDir, nomeArquivo)

        // Se o arquivo não existir (pode acontecer na primeira execução antes do AdmFragment criar),
        // retorna uma lista vazia para evitar crashes.
        if (!arquivo.exists()) {
            return mutableListOf()
        }

        return try {
            val jsonString = arquivo.readText()
            val listType = object : TypeToken<List<EscolaJson>>() {}.type
            val escolasFromJson: List<EscolaJson> = Gson().fromJson(jsonString, listType) ?: emptyList()
            // Converte a lista de EscolaJson para EscolaLocal, ignorando itens nulos na conversão.
            escolasFromJson.mapNotNull { it.toEscolaLocal() }.toMutableList()
        } catch (e: IOException) {
            e.printStackTrace()
            // Em caso de erro de leitura, exibe uma mensagem e retorna uma lista vazia.
            Toast.makeText(context, "Falha ao ler a lista de escolas.", Toast.LENGTH_SHORT).show()
            mutableListOf()
        }
    }
}
