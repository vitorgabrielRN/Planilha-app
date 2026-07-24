package br.com.planilha.servicos.di

import androidx.room.Room
import br.com.planilha.servicos.config.PlanilhaConfigDataStore
import br.com.planilha.servicos.database.AppDatabase
import br.com.planilha.servicos.remote.GoogleSheetsService
import br.com.planilha.servicos.repository.PlanilhaRepository
import br.com.planilha.servicos.viewmodel.PlanilhaViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val servicosModule = module {
    // Room Database
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "planilha_database.db"
        ).build()
    }

    // Dao
    single { get<AppDatabase>().itemPlanilhaDao() }

    // DataStore Config
    single { PlanilhaConfigDataStore(androidContext()) }

    // HttpClient (Ktor)
    single {
        HttpClient(Android) {
            install(ContentNegotiation) {
                json(Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                })
            }
            install(Logging) {
                level = LogLevel.HEADERS
            }
        }
    }

    // Remote Service
    single { GoogleSheetsService(get()) }

    // Repository
    single { PlanilhaRepository(get(), get(), get()) }

    // ViewModel (Injetado via koinViewModel() no NavComposable)
    viewModel { PlanilhaViewModel(get()) }
}
