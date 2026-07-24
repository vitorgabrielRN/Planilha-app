package br.com.planilha.servicos.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [ItemPlanilhaEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(TipoTransacaoConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun itemPlanilhaDao(): ItemPlanilhaDao
}
