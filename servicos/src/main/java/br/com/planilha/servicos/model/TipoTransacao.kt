package br.com.planilha.servicos.model

enum class TipoTransacao(val titulo: String) {
    ENTRADA("Entrada"),
    GASTO_FIXO("Fixo"),
    GASTO_VARIAVEL("Variável"),
    CARTAO_CREDITO("Cartão")
}
