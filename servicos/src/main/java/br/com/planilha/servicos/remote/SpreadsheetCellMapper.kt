package br.com.planilha.servicos.remote

import br.com.planilha.servicos.database.ItemPlanilhaEntity
import br.com.planilha.servicos.model.TipoTransacao

object SpreadsheetCellMapper {

    fun parseEntradas(rows: List<List<Any>>?, mesAno: String): List<ItemPlanilhaEntity> {
        if (rows == null) return emptyList()
        val result = mutableListOf<ItemPlanilhaEntity>()

        for (row in rows) {
            val descricao = row.getOrNull(0)?.toString()?.trim() ?: ""
            if (descricao.isBlank() || descricao.startsWith("Total", ignoreCase = true)) continue

            val valor = parseValor(row.getOrNull(1)?.toString())
            val data = row.getOrNull(2)?.toString()?.trim() ?: ""
            val entrou = parseBoolean(row.getOrNull(3)?.toString())

            result.add(
                ItemPlanilhaEntity(
                    tipo = TipoTransacao.ENTRADA,
                    descricao = descricao,
                    valor = valor,
                    data = data,
                    statusConcluido = entrou,
                    mesAno = mesAno,
                    synced = true
                )
            )
        }
        return result
    }

    fun parseGastosFixos(rows: List<List<Any>>?, mesAno: String): List<ItemPlanilhaEntity> {
        if (rows == null) return emptyList()
        val result = mutableListOf<ItemPlanilhaEntity>()

        for (row in rows) {
            val descricao = row.getOrNull(0)?.toString()?.trim() ?: ""
            if (descricao.isBlank() || descricao.startsWith("Total", ignoreCase = true)) continue

            val valor = parseValor(row.getOrNull(1)?.toString())
            val data = row.getOrNull(2)?.toString()?.trim() ?: ""
            val categoria = row.getOrNull(3)?.toString()?.trim()
            val pago = parseBoolean(row.getOrNull(5)?.toString() ?: row.getOrNull(4)?.toString())

            result.add(
                ItemPlanilhaEntity(
                    tipo = TipoTransacao.GASTO_FIXO,
                    descricao = descricao,
                    valor = valor,
                    data = data,
                    categoria = categoria,
                    statusConcluido = pago,
                    mesAno = mesAno,
                    synced = true
                )
            )
        }
        return result
    }

    fun parseGastosVariaveis(rows: List<List<Any>>?, mesAno: String): List<ItemPlanilhaEntity> {
        if (rows == null) return emptyList()
        val result = mutableListOf<ItemPlanilhaEntity>()

        for (row in rows) {
            val descricao = row.getOrNull(0)?.toString()?.trim() ?: ""
            if (descricao.isBlank() || descricao.startsWith("Total", ignoreCase = true)) continue

            val valor = parseValor(row.getOrNull(1)?.toString())
            val data = row.getOrNull(2)?.toString()?.trim() ?: ""
            val categoria = row.getOrNull(3)?.toString()?.trim()
            val forma = row.getOrNull(4)?.toString()?.trim()

            result.add(
                ItemPlanilhaEntity(
                    tipo = TipoTransacao.GASTO_VARIAVEL,
                    descricao = descricao,
                    valor = valor,
                    data = data,
                    categoria = categoria,
                    formaOuParcela = forma,
                    statusConcluido = true,
                    mesAno = mesAno,
                    synced = true
                )
            )
        }
        return result
    }

    private fun parseValor(valueStr: String?): Double {
        if (valueStr.isNullOrBlank()) return 0.0
        val clean = valueStr.replace("R$", "").replace(".", "").replace(",", ".").trim()
        return clean.toDoubleOrNull() ?: 0.0
    }

    private fun parseBoolean(valueStr: String?): Boolean {
        if (valueStr.isNullOrBlank()) return false
        return valueStr.equals("TRUE", ignoreCase = true) || valueStr.equals("VERDADEIRO", ignoreCase = true) || valueStr == "1"
    }
}
