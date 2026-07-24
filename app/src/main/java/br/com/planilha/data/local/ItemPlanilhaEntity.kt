package br.com.planilha.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "itens_planilha")
data class ItemPlanilhaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tipo: TipoTransacao,
    val descricao: String,
    val valor: Double,
    val data: String, // Ex: "05/06"
    val categoria: String? = null, // Ex: "Conta", "Supermercado", "Casa"
    val statusConcluido: Boolean = false, // Ex: Entrou? ou Pago?
    val formaOuParcela: String? = null, // Ex: "Forma" ou "3 de 10"
    val mesAno: String = "Julho/2026", // Ex: Nome da Aba na Planilha
    val synced: Boolean = false // Controle de sincronização local <-> remoto
)
