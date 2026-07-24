package br.com.planilha.data.remote

import br.com.planilha.data.local.ItemPlanilhaEntity
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleSheetsService @Inject constructor(
    private val httpClient: HttpClient
) {

    /**
     * Busca os dados da aba especificada da planilha usando a API pública do Google Sheets v4 ou Endpoint HTTP.
     */
    suspend fun fetchSheetItems(
        spreadsheetId: String,
        apiKey: String,
        sheetName: String
    ): List<ItemPlanilhaEntity> = withContext(Dispatchers.IO) {
        if (spreadsheetId.isBlank()) return@withContext emptyList()

        val items = mutableListOf<ItemPlanilhaEntity>()

        try {
            // Range de Entradas: B10:E28
            val entradasRange = "'$sheetName'!B10:E28"
            val entradasRows = fetchRange(spreadsheetId, apiKey, entradasRange)
            items.addAll(SpreadsheetCellMapper.parseEntradas(entradasRows, sheetName))

            // Range de Gastos Fixos: G10:L28
            val gastosFixosRange = "'$sheetName'!G10:L28"
            val gastosFixosRows = fetchRange(spreadsheetId, apiKey, gastosFixosRange)
            items.addAll(SpreadsheetCellMapper.parseGastosFixos(gastosFixosRows, sheetName))

            // Range de Gastos Variáveis: B34:F77
            val gastosVariaveisRange = "'$sheetName'!B34:F77"
            val gastosVariaveisRows = fetchRange(spreadsheetId, apiKey, gastosVariaveisRange)
            items.addAll(SpreadsheetCellMapper.parseGastosVariaveis(gastosVariaveisRows, sheetName))

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return@withContext items
    }

    /**
     * Envia itens novos/alterados para o Webhook do Google Apps Script ou Endpoint de Integração.
     */
    suspend fun syncItemToSheet(
        webhookUrl: String,
        item: ItemPlanilhaEntity
    ): Boolean = withContext(Dispatchers.IO) {
        if (webhookUrl.isBlank()) return@withContext false

        return@withContext try {
            val payload = mapOf(
                "tipo" to item.tipo.name,
                "descricao" to item.descricao,
                "valor" to item.valor,
                "data" to item.data,
                "categoria" to (item.categoria ?: ""),
                "statusConcluido" to item.statusConcluido,
                "formaOuParcela" to (item.formaOuParcela ?: ""),
                "mesAno" to item.mesAno
            )

            val jsonPayload = Json.encodeToString(payload)
            val response = httpClient.post(webhookUrl) {
                contentType(ContentType.Application.Json)
                setBody(jsonPayload)
            }
            response.status.value in 200..299
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private suspend fun fetchRange(
        spreadsheetId: String,
        apiKey: String,
        range: String
    ): List<List<Any>> {
        val keyQuery = if (apiKey.isNotBlank()) "&key=$apiKey" else ""
        val url = "https://sheets.googleapis.com/v4/spreadsheets/$spreadsheetId/values/$range?valueRenderOption=FORMATTED_VALUE$keyQuery"

        val responseText = httpClient.get(url).bodyAsText()
        val jsonElement = Json.parseToJsonElement(responseText)

        val valuesArray = jsonElement.jsonObject["values"]?.jsonArray ?: return emptyList()

        return valuesArray.map { rowElement ->
            rowElement.jsonArray.map { cell -> cell.jsonPrimitive.content }
        }
    }
}
