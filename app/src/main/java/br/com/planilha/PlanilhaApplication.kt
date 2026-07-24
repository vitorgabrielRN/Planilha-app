package br.com.planilha

import android.app.Application
import br.com.planilha.servicos.di.servicosModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class PlanilhaApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@PlanilhaApplication)
            modules(servicosModule)
        }
    }
}
