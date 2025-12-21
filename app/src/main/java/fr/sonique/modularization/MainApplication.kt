package fr.sonique.modularization

import android.app.Application
import fr.sonique.core.KoinModuleProvider
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import java.util.ServiceLoader

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        val featureModules = ServiceLoader.load(KoinModuleProvider::class.java)
            .map { it.module }
        if(featureModules.isNotEmpty()) {
            startKoin {
                androidContext(this@MainApplication)
                // Dynamically discover and load all modules
                modules(featureModules)
            }
        } else {
            // Error couldn't load modules
            // Trigger an error here
            throw Error("Couldn't load modules")
        }
    }
}
