package br.com.planilha.data.local

enum class TipoTransacao(val titulo: String) {
    ENTRADA("Entradas"),
    GASTO_FIXO("Gastos Fixos"),
    GASTO_VARIAVEL("Gastos Variáveis"),
    CARTAO_CREDITO("Cartão de Crédito")
}
