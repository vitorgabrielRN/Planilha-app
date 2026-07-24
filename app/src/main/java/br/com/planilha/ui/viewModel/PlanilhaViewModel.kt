package br.com.planilha.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.planilha.data.config.PlanilhaConfig
import br.com.planilha.data.local.ItemPlanilhaEntity
import br.com.planilha.data.local.TipoTransacao
import br.com.planilha.data.repository.PlanilhaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SyncState {
    object Idle : SyncState
    object Loading : SyncState
    data class Success(val count: Int) : SyncState
    data class Error(val message: String) : SyncState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PlanilhaViewModel @Inject constructor(
    private val repository: PlanilhaRepository
) : ViewModel() {

    val configState: StateFlow<PlanilhaConfig> = repository.configFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PlanilhaConfig("", "", "Julho/2026", "", false)
    )

    private val _mesAnoSelecionado = MutableStateFlow("Julho/2026")
    val mesAnoSelecionado: StateFlow<String> = _mesAnoSelecionado.asStateFlow()

    val itensPlanilha: StateFlow<List<ItemPlanilhaEntity>> = _mesAnoSelecionado
        .flatMapLatest { mes -> repository.observeItensPorMes(mes) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    fun selecionarMes(mesAno: String) {
        _mesAnoSelecionado.value = mesAno
    }

    fun salvarConfiguracao(
        spreadsheetId: String,
        apiKey: String,
        sheetName: String,
        webhookUrl: String,
        autoSync: Boolean
    ) {
        viewModelScope.launch {
            repository.salvarConfiguracao(spreadsheetId, apiKey, sheetName, webhookUrl, autoSync)
        }
    }

    fun adicionarItem(
        tipo: TipoTransacao,
        descricao: String,
        valor: Double,
        data: String,
        categoria: String? = null,
        formaOuParcela: String? = null
    ) {
        viewModelScope.launch {
            val novoItem = ItemPlanilhaEntity(
                tipo = tipo,
                descricao = descricao,
                valor = valor,
                data = data,
                categoria = categoria,
                formaOuParcela = formaOuParcela,
                statusConcluido = true,
                mesAno = _mesAnoSelecionado.value,
                synced = false
            )
            repository.salvarItemLocal(novoItem)
        }
    }

    fun alternarStatusItem(item: ItemPlanilhaEntity) {
        viewModelScope.launch {
            repository.atualizarItem(item.copy(statusConcluido = !item.statusConcluido, synced = false))
        }
    }

    fun deletarItem(item: ItemPlanilhaEntity) {
        viewModelScope.launch {
            repository.deletarItem(item)
        }
    }

    fun sincronizarComGoogleSheets() {
        viewModelScope.launch {
            _syncState.value = SyncState.Loading
            val result = repository.sincronizarPlanilha(_mesAnoSelecionado.value)
            result.fold(
                onSuccess = { count ->
                    _syncState.value = SyncState.Success(count)
                },
                onFailure = { error ->
                    _syncState.value = SyncState.Error(error.localizedMessage ?: "Erro de sincronização")
                }
            )
        }
    }
}
