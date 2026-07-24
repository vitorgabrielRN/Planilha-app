package br.com.planilha.servicos.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.planilha.servicos.model.ItemPlanilha
import br.com.planilha.servicos.model.PlanilhaConfig
import br.com.planilha.servicos.model.TipoTransacao
import br.com.planilha.servicos.viewmodel.SyncState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanilhaScreen(
    config: PlanilhaConfig,
    itens: List<ItemPlanilha>,
    syncState: SyncState,
    mesAno: String,
    onSelecionarMes: (String) -> Unit,
    onSalvarConfig: (String, String, String, String) -> Unit,
    onAdicionarItem: (TipoTransacao, String, Double, String, String?) -> Unit,
    onToggleStatus: (ItemPlanilha) -> Unit,
    onExcluirItem: (ItemPlanilha) -> Unit,
    onSincronizar: () -> Unit
) {
    var showConfig by remember { mutableStateOf(false) }

    val totalEntradas = itens.filter { it.tipo == TipoTransacao.ENTRADA }.sumOf { it.valor }
    val totalGastosFixos = itens.filter { it.tipo == TipoTransacao.GASTO_FIXO }.sumOf { it.valor }
    val totalVariaveis = itens.filter { it.tipo == TipoTransacao.GASTO_VARIAVEL }.sumOf { it.valor }
    val saldoRestante = totalEntradas - (totalGastosFixos + totalVariaveis)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Planilha • $mesAno",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { showConfig = !showConfig }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Configurações",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    IconButton(onClick = onSincronizar) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sincronizar",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Painel de configuração (expansível)
            item {
                AnimatedVisibility(visible = showConfig) {
                    CardConfiguracaoEndpoint(
                        spreadsheetId = config.spreadsheetId,
                        apiKey = config.apiKey,
                        sheetName = config.sheetName,
                        webhookUrl = config.webhookUrl,
                        onSalvar = { id, key, name, url ->
                            onSalvarConfig(id, key, name, url)
                            onSelecionarMes(name)
                            showConfig = false
                        }
                    )
                }
            }

            // Status de sincronização
            item {
                when (val state = syncState) {
                    is SyncState.Loading -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Sincronizando com Google Sheets...",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    is SyncState.Success -> Text(
                        text = "✅ Sincronizado! (${state.count} itens)",
                        color = Color(0xFF2E7D32)
                    )
                    is SyncState.Error -> Text(
                        text = "⚠️ ${state.message}",
                        color = MaterialTheme.colorScheme.error
                    )
                    else -> Unit
                }
            }

            // Resumo financeiro
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CardResumo("Entradas", totalEntradas, Color(0xFF2E7D32), Modifier.weight(1f))
                    CardResumo("Fixos", totalGastosFixos, Color(0xFFC62828), Modifier.weight(1f))
                    CardResumo("Variáveis", totalVariaveis, Color(0xFFEF6C00), Modifier.weight(1f))
                }
            }

            item { CardResumoDestaque("Saldo Restante", saldoRestante) }

            // Formulário de novo lançamento
            item {
                FormularioNovoLancamento(
                    onAdicionar = onAdicionarItem
                )
            }

            // Cabeçalho da lista
            item {
                Text(
                    text = "Lançamentos (${itens.size})",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Lista de itens
            items(itens, key = { it.id }) { item ->
                ItemPlanilhaRow(
                    item = item,
                    onToggleStatus = onToggleStatus,
                    onDelete = onExcluirItem
                )
            }
        }
    }
}

// ─── Componentes da UI ─────────────────────────────────────────────────────────

@Composable
fun CardResumo(titulo: String, valor: Double, cor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = cor.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(titulo, fontSize = 12.sp, color = cor, fontWeight = FontWeight.Bold)
            Text(
                text = "R$ %.2f".format(valor),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = cor
            )
        }
    }
}

@Composable
fun CardResumoDestaque(titulo: String, valor: Double) {
    val cor = if (valor >= 0) Color(0xFF1B5E20) else Color(0xFFB71C1C)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cor.copy(alpha = 0.15f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = cor)
            Text(
                text = "R$ %.2f".format(valor),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = cor
            )
        }
    }
}

@Composable
fun CardConfiguracaoEndpoint(
    spreadsheetId: String,
    apiKey: String,
    sheetName: String,
    webhookUrl: String,
    onSalvar: (String, String, String, String) -> Unit
) {
    var idState by remember(spreadsheetId) { mutableStateOf(spreadsheetId) }
    var keyState by remember(apiKey) { mutableStateOf(apiKey) }
    var nameState by remember(sheetName) { mutableStateOf(sheetName) }
    var webhookState by remember(webhookUrl) { mutableStateOf(webhookUrl) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("⚙️ Endpoints & Google Sheets", fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = idState, onValueChange = { idState = it },
                label = { Text("Spreadsheet ID") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = nameState, onValueChange = { nameState = it },
                label = { Text("Aba (ex: Julho/2026)") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = keyState, onValueChange = { keyState = it },
                label = { Text("API Key (Google Cloud)") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = webhookState, onValueChange = { webhookState = it },
                label = { Text("Webhook URL (Apps Script)") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )

            Button(
                onClick = { onSalvar(idState, keyState, nameState, webhookState) },
                modifier = Modifier.align(Alignment.End)
            ) { Text("Salvar") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioNovoLancamento(
    onAdicionar: (TipoTransacao, String, Double, String, String?) -> Unit
) {
    var descricao by remember { mutableStateOf("") }
    var valorText by remember { mutableStateOf("") }
    var dataText by remember { mutableStateOf("") }
    var categoriaText by remember { mutableStateOf("") }
    var tipoSelecionado by remember { mutableStateOf(TipoTransacao.GASTO_VARIAVEL) }

    val tipos = TipoTransacao.entries.take(3)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("➕ Novo Lançamento", fontWeight = FontWeight.Bold)

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tipos.forEachIndexed { index, tipo ->
                    SegmentedButton(
                        selected = tipoSelecionado == tipo,
                        onClick = { tipoSelecionado = tipo },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = tipos.size)
                    ) { Text(tipo.titulo, fontSize = 11.sp) }
                }
            }

            OutlinedTextField(
                value = descricao, onValueChange = { descricao = it },
                label = { Text("Descrição") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = valorText, onValueChange = { valorText = it },
                    label = { Text("Valor (R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f), singleLine = true
                )
                OutlinedTextField(
                    value = dataText, onValueChange = { dataText = it },
                    label = { Text("Data (ex: 05/07)") },
                    modifier = Modifier.weight(1f), singleLine = true
                )
            }

            OutlinedTextField(
                value = categoriaText, onValueChange = { categoriaText = it },
                label = { Text("Categoria (opcional)") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )

            Button(
                onClick = {
                    val valor = valorText.replace(",", ".").toDoubleOrNull() ?: 0.0
                    if (descricao.isNotBlank() && valor > 0) {
                        onAdicionar(tipoSelecionado, descricao, valor, dataText, categoriaText.ifBlank { null })
                        descricao = ""; valorText = ""; dataText = ""; categoriaText = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Salvar")
            }
        }
    }
}

@Composable
fun ItemPlanilhaRow(
    item: ItemPlanilha,
    onToggleStatus: (ItemPlanilha) -> Unit,
    onDelete: (ItemPlanilha) -> Unit
) {
    val corTipo = when (item.tipo) {
        TipoTransacao.ENTRADA -> Color(0xFF2E7D32)
        TipoTransacao.GASTO_FIXO -> Color(0xFFC62828)
        TipoTransacao.GASTO_VARIAVEL -> Color(0xFFEF6C00)
        TipoTransacao.CARTAO_CREDITO -> Color(0xFF6A1B9A)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Checkbox(
                checked = item.statusConcluido,
                onCheckedChange = { onToggleStatus(item) }
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(item.descricao, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .background(corTipo.copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(item.tipo.titulo, fontSize = 10.sp, color = corTipo, fontWeight = FontWeight.Bold)
                    }
                }
                Row {
                    if (!item.data.isNullOrBlank()) Text("${item.data} • ", fontSize = 12.sp, color = Color.Gray)
                    if (!item.categoria.isNullOrBlank()) Text(item.categoria!!, fontSize = 12.sp, color = Color.Gray)
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "R$ %.2f".format(item.valor),
                    fontWeight = FontWeight.Bold,
                    color = corTipo,
                    fontSize = 15.sp
                )
                Text(
                    text = if (item.synced) "Sincronizado ☁️" else "Pendente 💾",
                    fontSize = 10.sp,
                    color = if (item.synced) Color(0xFF2E7D32) else Color.Gray
                )
            }

            IconButton(onClick = { onDelete(item) }) {
                Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = Color.Gray)
            }
        }
    }
}
