package br.com.planilha.data.config

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "planilha_config")

data class PlanilhaConfig(
    val spreadsheetId: String,
    val apiKey: String,
    val sheetName: String,
    val webhookUrl: String,
    val autoSync: Boolean
)

@Singleton
class PlanilhaConfigDataStore @Inject constructor(
    private val context: Context
) {
    private object Keys {
        val SPREADSHEET_ID = stringPreferencesKey("spreadsheet_id")
        val API_KEY = stringPreferencesKey("api_key")
        val SHEET_NAME = stringPreferencesKey("sheet_name")
        val WEBHOOK_URL = stringPreferencesKey("webhook_url")
        val AUTO_SYNC = booleanPreferencesKey("auto_sync")
    }

    val configFlow: Flow<PlanilhaConfig> = context.dataStore.data.map { prefs ->
        PlanilhaConfig(
            spreadsheetId = prefs[Keys.SPREADSHEET_ID] ?: "",
            apiKey = prefs[Keys.API_KEY] ?: "",
            sheetName = prefs[Keys.SHEET_NAME] ?: "Julho/2026",
            webhookUrl = prefs[Keys.WEBHOOK_URL] ?: "",
            autoSync = prefs[Keys.AUTO_SYNC] ?: false
        )
    }

    suspend fun updateConfig(
        spreadsheetId: String,
        apiKey: String,
        sheetName: String,
        webhookUrl: String,
        autoSync: Boolean
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SPREADSHEET_ID] = spreadsheetId.trim()
            prefs[Keys.API_KEY] = apiKey.trim()
            prefs[Keys.SHEET_NAME] = sheetName.ifBlank { "Julho/2026" }.trim()
            prefs[Keys.WEBHOOK_URL] = webhookUrl.trim()
            prefs[Keys.AUTO_SYNC] = autoSync
        }
    }
}
