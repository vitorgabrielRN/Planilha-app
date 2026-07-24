package br.com.planilha.servicos.navigation.navcomposables

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import br.com.planilha.servicos.navigation.RouteConstants
import br.com.planilha.servicos.ui.screen.PlanilhaScreen
import br.com.planilha.servicos.viewmodel.PlanilhaViewModel
import org.koin.androidx.compose.koinViewModel

fun NavGraphBuilder.planilhaNavComposable() {
    composable(
        route = RouteConstants.PLANILHA_ROUTE
    ) {
        val viewModel: PlanilhaViewModel = koinViewModel()

        val config by viewModel.configState.collectAsState()
        val itens by viewModel.itensPlanilha.collectAsState()
        val syncState by viewModel.syncState.collectAsState()
        val mesAno by viewModel.mesAnoSelecionado.collectAsState()

        PlanilhaScreen(
            config = config,
            itens = itens,
            syncState = syncState,
            mesAno = mesAno,
            onSelecionarMes = viewModel::selecionarMes,
            onSalvarConfig = viewModel::salvarConfiguracao,
            onAdicionarItem = viewModel::adicionarNovoItem,
            onToggleStatus = viewModel::alternarStatusItem,
            onExcluirItem = viewModel::excluirItem,
            onSincronizar = viewModel::sincronizarComSheets
        )
    }
}
