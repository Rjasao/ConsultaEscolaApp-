package minimal.consulta_escola.model
import com.google.gson.annotations.SerializedName
/**
 * Classe que representa a estrutura EXATA do arquivo cadue.json.
 * Sua única responsabilidade é permitir que o GSON leia os dados.
 * Os campos são nullable para segurança na leitura.
 */
data class EscolaJson(
    @SerializedName("CODESC")
    val codesc: String?,

    @SerializedName("TIPOESC")
    val tipoesc: String?,

    @SerializedName("REDE")
    val rede: String?,

    @SerializedName("NOMESC")
    val nomesc: String?,

    @SerializedName("ENDERECO")
    val endereco: String?,

    @SerializedName("NUMERO")
    val numero: String?,

    @SerializedName("BAIRRO")
    val bairro: String?,

    @SerializedName("DREs") // Mantive o 's' aqui, pois está assim no seu código original. Se o JSON não tiver 's', remova-o.
    val dres: String?
)
