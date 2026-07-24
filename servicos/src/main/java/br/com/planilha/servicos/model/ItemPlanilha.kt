package br.com.planilha.servicos.model

data class ItemPlanilha(
    val id: Long = 0,
    val tipo: TipoTransacao,
    val descricao: String,
    val valor: Double,
    val data: String,
    val categoria: String? = null,
    val statusConcluido: Boolean = false,
    val formaOuParcela: String? = null,
    val mesAno: String,
    val synced: Boolean = false
)
