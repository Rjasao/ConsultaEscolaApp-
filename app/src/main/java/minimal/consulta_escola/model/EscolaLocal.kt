package minimal.consulta_escola.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Classe que representa uma Escola DENTRO do aplicativo.
 * É a classe "limpa" que usamos nos formulários, adapters e para passar dados.
 */
@Parcelize
data class EscolaLocal(
    val codesc: String,
    val tipoesc: String,
    val rede: String,
    val nomesc: String,
    val endereco: String?,
    val numero: String?,
    val bairro: String?,
    val dres: String
) : Parcelable

/**
 * Função de extensão que CONVERTE um objeto EscolaJson (do arquivo)
 * para o nosso objeto de domínio, EscolaLocal (usado no app).
 * Ignora escolas com dados essenciais faltando (validação).
 */
fun EscolaJson.toEscolaLocal(): EscolaLocal? { // <-- O tipo de retorno é EscolaLocal? (Correto)
    // Garante que os campos essenciais lidos do JSON não são nulos ou vazios
    if (nomesc.isNullOrBlank() || codesc.isNullOrBlank() || tipoesc.isNullOrBlank() || rede.isNullOrBlank() || dres.isNullOrBlank()) {
        return null // Se for inválido, retorna nulo para ser descartado
    }

    // ✅ CORREÇÃO: Cria e retorna um objeto do tipo EscolaLocal
    return EscolaLocal(
        codesc = this.codesc,
        tipoesc = this.tipoesc,
        rede = this.rede,
        nomesc = this.nomesc,
        endereco = this.endereco,
        numero = this.numero,
        bairro = this.bairro,
        dres = this.dres
    )
}
