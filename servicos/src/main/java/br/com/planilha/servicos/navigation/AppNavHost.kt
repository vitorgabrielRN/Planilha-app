package br.com.planilha.servicos.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import br.com.planilha.servicos.navigation.navcomposables.planilhaNavComposable

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = RouteConstants.PLANILHA_ROUTE,
        modifier = modifier
    ) {
        planilhaNavComposable()
    }
}
