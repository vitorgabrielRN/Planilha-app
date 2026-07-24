package br.com.planilha.di

import android.content.Context
import androidx.room.Room
import br.com.planilha.data.config.PlanilhaConfigDataStore
import br.com.planilha.data.local.AppDatabase
import br.com.planilha.data.local.ItemPlanilhaDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "planilha_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    @Singleton
    fun provideItemPlanilhaDao(database: AppDatabase): ItemPlanilhaDao {
        return database.itemPlanilhaDao()
    }

    @Provides
    @Singleton
    fun providePlanilhaConfigDataStore(@ApplicationContext context: Context): PlanilhaConfigDataStore {
        return PlanilhaConfigDataStore(context)
    }
}
