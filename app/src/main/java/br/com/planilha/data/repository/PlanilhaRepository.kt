package br.com.planilha.data.repository

import br.com.planilha.data.config.PlanilhaConfig
import br.com.planilha.data.config.PlanilhaConfigDataStore
import br.com.planilha.data.local.ItemPlanilhaDao
import br.com.planilha.data.local.ItemPlanilhaEntity
import br.com.planilha.data.local.TipoTransacao
import br.com.planilha.data.remote.GoogleSheetsService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlanilhaRepository @Inject constructor(
    private val dao: ItemPlanilhaDao,
    private val configDataStore: PlanilhaConfigDataStore,
    private val googleSheetsService: GoogleSheetsService
) {

    val configFlow: Flow<PlanilhaConfig> = configDataStore.configFlow

    fun observeItensPorMes(mesAno: String): Flow<List<ItemPlanilhaEntity>> {
        return dao.observeItensPorMes(mesAno)
    }

    fun observeItensPorTipo(mesAno: String, tipo: TipoTransacao): Flow<List<ItemPlanilhaEntity>> {
        return dao.observeItensPorTipo(mesAno, tipo)
    }

    suspend fun salvarItemLocal(item: ItemPlanilhaEntity): Long {
        return dao.insert(item)
    }

    suspend fun atualizarItem(item: ItemPlanilhaEntity) {
        dao.update(item)
    }

    suspend fun deletarItem(item: ItemPlanilhaEntity) {
        dao.delete(item)
    }

    suspend fun salvarConfiguracao(
        spreadsheetId: String,
        apiKey: String,
        sheetName: String,
        webhookUrl: String,
        autoSync: Boolean
    ) {
        configDataStore.updateConfig(spreadsheetId, apiKey, sheetName, webhookUrl, autoSync)
    }

    /**
     * Sincronização Bidirecional:
     * 1. Busca os dados remotos do Google Sheets e salva no Room.
     * 2. Envia os itens criados localmente ainda não sincronizados para o endpoint da planilha.
     */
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

            // Sincroniza pendentes locais se Webhook URL estiver configurado
            if (config.webhookUrl.isNotBlank()) {
                val pendentes = dao.getItensNaoSincronizados()
                val syncedIds = mutableListOf<Long>()
                for (item in pendentes) {
                    val sucess = googleSheetsService.syncItemToSheet(config.webhookUrl, item)
                    if (sucess) {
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
