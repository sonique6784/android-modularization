package fr.sonique.export.impl

import fr.sonique.core.KoinModuleProvider
import fr.sonique.export.api.ExportRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

val exportModule = module {
    single<ExportRepository> { ExportRepositoryImpl(androidContext()) }
}

class ExportKoinModuleProvider : KoinModuleProvider {
    override val module: Module = exportModule
}