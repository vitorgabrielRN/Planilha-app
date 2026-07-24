package br.com.planilha.servicos.model

data class PlanilhaConfig(
    val spreadsheetId: String = "",
    val apiKey: String = "",
    val sheetName: String = "Julho/2026",
    val webhookUrl: String = "",
    val autoSync: Boolean = false
)
