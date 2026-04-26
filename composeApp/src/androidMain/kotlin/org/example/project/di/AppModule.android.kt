package org.example.project.di

import android.content.Context
import com.russhwolf.settings.SharedPreferencesSettings
import org.example.project.data.NoteLocalDataSource
import org.example.project.data.OfflineFirstNoteRepository
import org.example.project.data.SettingsManager
import org.example.project.db.DatabaseDriverFactory
import org.example.project.db.NotesDatabase
import org.example.project.network.HttpClientFactory
import org.example.project.network.NoteRemoteDataSource
import org.example.project.network.createSupabaseHttpClient
import org.example.project.platform.BatteryInfo
import org.example.project.platform.DeviceInfo
import org.example.project.platform.NetworkMonitor
import org.example.project.repository.NewsRepository
import org.example.project.viewmodel.NewsViewModel
import org.example.project.viewmodel.NoteViewModel
import org.example.project.viewmodel.ProfileViewModel
import org.example.project.viewmodel.SettingsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val platformModule = module {

    single {
        val driver = DatabaseDriverFactory(androidContext()).createDriver()
        NotesDatabase(driver)
    }
    single { NoteLocalDataSource(get()) }

    single {
        val prefs    = androidContext()
            .getSharedPreferences("notes_prefs", Context.MODE_PRIVATE)
        val settings = SharedPreferencesSettings(prefs)
        SettingsManager(settings)
    }

    single { createSupabaseHttpClient() }
    single { NoteRemoteDataSource(get()) }
    single { OfflineFirstNoteRepository(get(), get()) }

    single { HttpClientFactory.create() }
    single { NewsRepository(get()) }      // HttpClient → NewsRepository

    single { DeviceInfo(androidContext()) }
    single { NetworkMonitor(androidContext()) }
    single { BatteryInfo(androidContext()) }
    
    factory { NoteViewModel(get(), get()) }
    factory { SettingsViewModel(get()) }
    factory { ProfileViewModel() }
    factory { NewsViewModel(get()) }
}

val appModules = listOf(platformModule)