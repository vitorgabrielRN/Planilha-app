package br.com.planilha.servicos.repository

import br.com.planilha.servicos.config.PlanilhaConfigDataStore
import br.com.planilha.servicos.database.ItemPlanilhaDao
import br.com.planilha.servicos.database.ItemPlanilhaEntity
import br.com.planilha.servicos.model.ItemPlanilha
import br.com.planilha.servicos.model.PlanilhaConfig
import br.com.planilha.servicos.remote.GoogleSheetsService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class PlanilhaRepository(
    private val dao: ItemPlanilhaDao,
    private val configDataStore: PlanilhaConfigDataStore,
    private val googleSheetsService: GoogleSheetsService
) {
    val configFlow: Flow<PlanilhaConfig> = configDataStore.configFlow

    fun observarItensPorMes(mesAno: String): Flow<List<ItemPlanilha>> =
        dao.observeItensPorMes(mesAno).map { entities -> entities.map { it.toDomain() } }

    suspend fun salvarItem(item: ItemPlanilha): Long =
        dao.insert(ItemPlanilhaEntity.fromDomain(item))

    suspend fun atualizarItem(item: ItemPlanilha) =
        dao.update(ItemPlanilhaEntity.fromDomain(item))

    suspend fun deletarItem(item: ItemPlanilha) =
        dao.delete(ItemPlanilhaEntity.fromDomain(item))

    suspend fun salvarConfiguracao(
        spreadsheetId: String,
        apiKey: String,
        sheetName: String,
        webhookUrl: String,
        autoSync: Boolean
    ) = configDataStore.updateConfig(spreadsheetId, apiKey, sheetName, webhookUrl, autoSync)

    suspend fun sincronizarPlanilha(mesAno: String): Result<Int> {
        return try {
            val config = configFlow.first()
            if (config.spreadsheetId.isBlank()) {
                return Result.failure(IllegalStateException("Spreadsheet ID não configurado"))
            }

            val remoteItems = googleSheetsService.fetchSheetItems(
                spreadsheetId = config.spreadsheetId,
                apiKey = config.apiKey,
                sheetName = mesAno
            )

            if (remoteItems.isNotEmpty()) {
                dao.clearMes(mesAno)
                dao.insertAll(remoteItems)
            }

            if (config.webhookUrl.isNotBlank()) {
                val pendentes = dao.getItensNaoSincronizados()
                val syncedIds = mutableListOf<Long>()
                for (item in pendentes) {
                    if (googleSheetsService.syncItemToSheet(config.webhookUrl, item)) {
                        syncedIds.add(item.id)
                    }
                }
                if (syncedIds.isNotEmpty()) {
                    dao.markAsSynced(syncedIds)
                }
            }

            Result.success(remoteItems.size)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}
