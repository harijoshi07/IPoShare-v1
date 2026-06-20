package com.example.iposhare_v1.di

import androidx.room.Room
import com.example.iposhare_v1.data.local.database.IPO_SHARE_DATABASE_NAME
import com.example.iposhare_v1.data.local.database.IpoShareDatabase
import com.example.iposhare_v1.data.mapper.ShareSansarIssueMapper
import com.example.iposhare_v1.data.network.createHttpClient
import com.example.iposhare_v1.data.remote.sharesansar.ShareSansarIssueRemoteSource
import com.example.iposhare_v1.data.repository.DefaultPublicIssueRepository
import com.example.iposhare_v1.data.security.AndroidKeystoreBoidCipher
import com.example.iposhare_v1.data.security.BoidCipher
import com.example.iposhare_v1.domain.repository.PublicIssueRepository
import com.example.iposhare_v1.ui.results.ResultsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single { createHttpClient() }
    single {
        Room.databaseBuilder(
            androidContext(),
            IpoShareDatabase::class.java,
            IPO_SHARE_DATABASE_NAME,
        ).build()
    }
    single { get<IpoShareDatabase>().publicIssueDao() }
    single { ShareSansarIssueRemoteSource(get()) }
    single { ShareSansarIssueMapper() }
    single<PublicIssueRepository> {
        DefaultPublicIssueRepository(
            dao = get(),
            remoteSource = get(),
            mapper = get(),
        )
    }
    single<BoidCipher> { AndroidKeystoreBoidCipher() }
    viewModelOf(::ResultsViewModel)
}
