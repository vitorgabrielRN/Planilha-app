package br.com.planilha.servicos.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import br.com.planilha.servicos.model.ItemPlanilha
import br.com.planilha.servicos.model.TipoTransacao

@Entity(tableName = "itens_planilha")
data class ItemPlanilhaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tipo: TipoTransacao,
    val descricao: String,
    val valor: Double,
    val data: String,
    val categoria: String? = null,
    val statusConcluido: Boolean = false,
    val formaOuParcela: String? = null,
    val mesAno: String = "Julho/2026",
    val synced: Boolean = false
) {
    fun toDomain(): ItemPlanilha = ItemPlanilha(
        id = id,
        tipo = tipo,
        descricao = descricao,
        valor = valor,
        data = data,
        categoria = categoria,
        statusConcluido = statusConcluido,
        formaOuParcela = formaOuParcela,
        mesAno = mesAno,
        synced = synced
    )

    companion object {
        fun fromDomain(item: ItemPlanilha): ItemPlanilhaEntity = ItemPlanilhaEntity(
            id = item.id,
            tipo = item.tipo,
            descricao = item.descricao,
            valor = item.valor,
            data = item.data,
            categoria = item.categoria,
            statusConcluido = item.statusConcluido,
            formaOuParcela = item.formaOuParcela,
            mesAno = item.mesAno,
            synced = item.synced
        )
    }
}
