package br.com.planilha.servicos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.planilha.servicos.model.ItemPlanilha
import br.com.planilha.servicos.model.PlanilhaConfig
import br.com.planilha.servicos.model.TipoTransacao
import br.com.planilha.servicos.repository.PlanilhaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SyncState {
    object Idle : SyncState
    object Loading : SyncState
    data class Success(val count: Int) : SyncState
    data class Error(val message: String) : SyncState
}

@OptIn(ExperimentalCoroutinesApi::class)
class PlanilhaViewModel(
    private val repository: PlanilhaRepository
) : ViewModel() {

    val configState: StateFlow<PlanilhaConfig> = repository.configFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PlanilhaConfig()
        )

    private val _mesAnoSelecionado = MutableStateFlow("Julho/2026")
    val mesAnoSelecionado: StateFlow<String> = _mesAnoSelecionado.asStateFlow()

    val itensPlanilha: StateFlow<List<ItemPlanilha>> = _mesAnoSelecionado
        .flatMapLatest { mes -> repository.observarItensPorMes(mes) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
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
        autoSync: Boolean = false
    ) {
        viewModelScope.launch {
            repository.salvarConfiguracao(spreadsheetId, apiKey, sheetName, webhookUrl, autoSync)
        }
    }

    fun adicionarNovoItem(
        tipo: TipoTransacao,
        descricao: String,
        valor: Double,
        data: String,
        categoria: String? = null,
        formaOuParcela: String? = null
    ) {
        viewModelScope.launch {
            repository.salvarItem(
                ItemPlanilha(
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
            )
        }
    }

    fun alternarStatusItem(item: ItemPlanilha) {
        viewModelScope.launch {
            repository.atualizarItem(item.copy(statusConcluido = !item.statusConcluido, synced = false))
        }
    }

    fun excluirItem(item: ItemPlanilha) {
        viewModelScope.launch {
            repository.deletarItem(item)
        }
    }

    fun sincronizarComSheets() {
        viewModelScope.launch {
            _syncState.value = SyncState.Loading
            repository.sincronizarPlanilha(_mesAnoSelecionado.value).fold(
                onSuccess = { count -> _syncState.value = SyncState.Success(count) },
                onFailure = { error ->
                    _syncState.value = SyncState.Error(error.localizedMessage ?: "Erro de sincronização")
                }
            )
        }
    }
}
