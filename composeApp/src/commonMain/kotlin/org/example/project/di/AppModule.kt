package org.example.project.di

import org.example.project.data.NoteLocalDataSource
import org.example.project.data.OfflineFirstNoteRepository
import org.example.project.data.SettingsManager
import org.example.project.repository.NewsRepository
import org.example.project.network.NoteRemoteDataSource
import org.example.project.network.createSupabaseHttpClient
import org.example.project.platform.BatteryInfo
import org.example.project.platform.DeviceInfo
import org.example.project.platform.NetworkMonitor
import org.example.project.viewmodel.NoteViewModel
import org.example.project.viewmodel.NewsViewModel
import org.example.project.viewmodel.SettingsViewModel
import org.example.project.viewmodel.ProfileViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val commonModule = module {

    single { createSupabaseHttpClient() }

    single { NoteRemoteDataSource(get()) }

    single { OfflineFirstNoteRepository(get(), get()) }

    factory { NoteViewModel(get<NoteLocalDataSource>(), get<SettingsManager>()) }
    factory { SettingsViewModel(get()) }
    factory { ProfileViewModel() }
    factory { NewsViewModel(get()) }
}
