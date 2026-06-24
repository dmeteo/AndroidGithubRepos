package com.example.androidproj.di

import com.example.androidproj.data.remote.api.GithubApi
import com.example.androidproj.data.repository.GithubRepository
import com.example.androidproj.data.repository.GithubRepositoryImpl
import com.example.androidproj.data.repository.FilterRepository
import com.example.androidproj.presentation.cache.FilterBadgeCache
import com.example.androidproj.data.local.AppDatabase
import com.example.androidproj.data.repository.FavoritesRepository
import androidx.room.Room
import org.koin.android.ext.koin.androidContext
import com.example.androidproj.domain.GetReadmeUseCase
import com.example.androidproj.domain.GetRepositoryUseCase
import com.example.androidproj.domain.SearchRepositoriesUseCase
import com.example.androidproj.presentation.RepoViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val appModule = module {
    single {
        Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single {
        get<Retrofit>().create(GithubApi::class.java)
    }

    single<GithubRepository> {
        GithubRepositoryImpl(get())
    }

    factory { SearchRepositoriesUseCase(get(), get()) }
    factory { GetRepositoryUseCase(get()) }
    factory { GetReadmeUseCase(get()) }

    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "androidproj_db"
        ).build()
    }

    single { get<AppDatabase>().favoriteDao() }
    
    single { FavoritesRepository(get()) }
    
    single { FilterRepository(androidContext()) }
    
    single { FilterBadgeCache() }

    viewModel { RepoViewModel(get(), get(), get(), get()) }
    viewModel { com.example.androidproj.presentation.FilterViewModel(get(), get()) }
    viewModel { com.example.androidproj.presentation.FavoritesViewModel(get()) }
}
