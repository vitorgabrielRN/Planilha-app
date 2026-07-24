package br.com.planilha.servicos.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import br.com.planilha.servicos.model.TipoTransacao
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemPlanilhaDao {

    @Query("SELECT * FROM itens_planilha WHERE mesAno = :mesAno ORDER BY id DESC")
    fun observeItensPorMes(mesAno: String): Flow<List<ItemPlanilhaEntity>>

    @Query("SELECT * FROM itens_planilha WHERE mesAno = :mesAno AND tipo = :tipo ORDER BY id ASC")
    fun observeItensPorTipo(mesAno: String, tipo: TipoTransacao): Flow<List<ItemPlanilhaEntity>>

    @Query("SELECT * FROM itens_planilha WHERE synced = 0")
    suspend fun getItensNaoSincronizados(): List<ItemPlanilhaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ItemPlanilhaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(itens: List<ItemPlanilhaEntity>)

    @Update
    suspend fun update(item: ItemPlanilhaEntity)

    @Delete
    suspend fun delete(item: ItemPlanilhaEntity)

    @Query("DELETE FROM itens_planilha WHERE mesAno = :mesAno")
    suspend fun clearMes(mesAno: String)

    @Query("UPDATE itens_planilha SET synced = 1 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<Long>)
}
