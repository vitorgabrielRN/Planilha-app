package br.com.planilha.servicos.database

import androidx.room.TypeConverter
import br.com.planilha.servicos.model.TipoTransacao

class TipoTransacaoConverter {
    @TypeConverter
    fun fromTipo(tipo: TipoTransacao): String = tipo.name

    @TypeConverter
    fun toTipo(name: String): TipoTransacao = TipoTransacao.valueOf(name)
}
