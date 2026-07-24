package br.com.planilha.di.config

import com.google.api.services.sheets.v4.Sheets
import com.google.api.services.sheets.v4.model.UpdateValuesResponse
import com.google.api.services.sheets.v4.model.ValueRange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun planilha (sheetService: Sheets, speedsheetID: String){
    withContext(Dispatchers.IO){
        val linha = "PAgina1? "
        val valores = listOf(listOf("Dados do app", "Enviado com  kotlin "))
        val body = ValueRange().setValues(valores)

        enviarPlanilha(sheetService, speedsheetID, linha, body)
        
    }

    
}

private fun enviarPlanilha(
    sheetService: Sheets,
    speedsheetID: String,
    linha: String,
    body: ValueRange?
): UpdateValuesResponse? = sheetService.spreadsheets().values()
    .update(speedsheetID, linha, body)
    .setValueInputOption("RAW")
    .execute()

