package com.gametinder.app.di

import androidx.room.Room
import com.gametinder.app.BuildConfig
import com.gametinder.app.core.updater.AppUpdateManager
import com.gametinder.app.core.updater.GitHubReleaseApi
import com.gametinder.app.data.local.datastore.UserPreferencesStore
import com.gametinder.app.data.local.db.GameTinderDatabase
import com.gametinder.app.data.mapper.GameMappers
import com.gametinder.app.data.remote.openrouter.OpenRouterApi
import com.gametinder.app.data.remote.rawg.RawgApi
import com.gametinder.app.data.remote.steam.SteamStoreApi
import com.gametinder.app.data.remote.steam.SteamWebApi
import com.gametinder.app.data.repository.DiscoveryRepositoryImpl
import com.gametinder.app.data.repository.LibraryRepositoryImpl
import com.gametinder.app.data.repository.SettingsRepositoryImpl
import com.gametinder.app.data.repository.SteamRepositoryImpl
import com.gametinder.app.domain.repository.DiscoveryRepository
import com.gametinder.app.domain.repository.LibraryRepository
import com.gametinder.app.domain.repository.SettingsRepository
import com.gametinder.app.domain.repository.SteamRepository
import com.gametinder.app.domain.usecase.FetchRecommendationsUseCase
import com.gametinder.app.domain.usecase.RecordSwipeUseCase
import com.gametinder.app.domain.usecase.SyncSteamLibraryUseCase
import com.gametinder.app.domain.usecase.UndoLastSwipeUseCase
import com.gametinder.app.presentation.discover.DiscoverViewModel
import com.gametinder.app.presentation.library.LibraryViewModel
import com.gametinder.app.presentation.settings.SettingsViewModel
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

val appModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
            isLenient = true
            encodeDefaults = true
        }
    }

    single {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", "GameTinder-Android/${BuildConfig.VERSION_NAME}")
                    .build()
                chain.proceed(req)
            }
            .addInterceptor(logging)
            .build()
    }

    single {
        val contentType = "application/json".toMediaType()
        val json: Json = get()
        Retrofit.Builder()
            .baseUrl("https://openrouter.ai/")
            .client(get())
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(OpenRouterApi::class.java)
    }

    single {
        val contentType = "application/json".toMediaType()
        val json: Json = get()
        Retrofit.Builder()
            .baseUrl("https://api.rawg.io/api/")
            .client(get())
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(RawgApi::class.java)
    }

    single {
        val contentType = "application/json".toMediaType()
        val json: Json = get()
        Retrofit.Builder()
            .baseUrl("https://api.steampowered.com/")
            .client(get())
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(SteamWebApi::class.java)
    }

    single {
        val contentType = "application/json".toMediaType()
        val json: Json = get()
        Retrofit.Builder()
            .baseUrl("https://store.steampowered.com/")
            .client(get())
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(SteamStoreApi::class.java)
    }

    single {
        val contentType = "application/json".toMediaType()
        val json: Json = get()
        Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(get())
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(GitHubReleaseApi::class.java)
    }

    single {
        Room.databaseBuilder(
            androidContext(),
            GameTinderDatabase::class.java,
            GameTinderDatabase.DB_NAME
        ).fallbackToDestructiveMigration(true).build()
    }

    single { get<GameTinderDatabase>().swipedGameDao() }
    single { get<GameTinderDatabase>().steamOwnedGameDao() }

    single { UserPreferencesStore(androidContext(), get()) }
    single { GameMappers(get()) }

    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    single<LibraryRepository> { LibraryRepositoryImpl(get(), get()) }
    single<SteamRepository> { SteamRepositoryImpl(get(), get(), get(), get()) }
    single<DiscoveryRepository> { DiscoveryRepositoryImpl(get(), get(), get(), get(), get(), get(), get()) }

    single { AppUpdateManager(androidContext(), get(), get()) }

    factory { FetchRecommendationsUseCase(get()) }
    factory { SyncSteamLibraryUseCase(get()) }
    factory { RecordSwipeUseCase(get()) }
    factory { UndoLastSwipeUseCase(get()) }

    viewModel { DiscoverViewModel(get(), get(), get(), get(), get()) }
    viewModel { LibraryViewModel(get(), get(), get(), get()) }
    viewModel { SettingsViewModel(androidContext(), get(), get(), get(), get(), get()) }
}
