package com.example.iposhare_v1.di

import android.content.Context
import android.net.ConnectivityManager
import androidx.room.Room
import com.example.iposhare_v1.data.connectivity.AndroidConnectivityMonitor
import com.example.iposhare_v1.data.local.database.IPO_SHARE_DATABASE_NAME
import com.example.iposhare_v1.data.local.database.IpoShareDatabase
import com.example.iposhare_v1.data.local.database.MIGRATION_1_2
import com.example.iposhare_v1.data.local.database.MIGRATION_2_3
import com.example.iposhare_v1.data.local.database.MIGRATION_3_4
import com.example.iposhare_v1.data.local.database.MIGRATION_4_5
import com.example.iposhare_v1.data.local.database.MIGRATION_5_6
import com.example.iposhare_v1.data.mapper.ShareSansarIssueMapper
import com.example.iposhare_v1.data.network.createHttpClient
import com.example.iposhare_v1.data.remote.globalime.GLOBAL_IME_RESULT_PROVIDER_REGISTRATION
import com.example.iposhare_v1.data.remote.globalime.GlobalImeCompanyRemoteSource
import com.example.iposhare_v1.data.remote.globalime.GlobalImeCompanyResolver
import com.example.iposhare_v1.data.remote.globalime.GlobalImeResultAdapter
import com.example.iposhare_v1.data.remote.globalime.GlobalImeResultRemoteSource
import com.example.iposhare_v1.data.remote.muktinath.MUKTINATH_RESULT_PROVIDER_REGISTRATION
import com.example.iposhare_v1.data.remote.muktinath.MuktinathOfferingRemoteSource
import com.example.iposhare_v1.data.remote.muktinath.MuktinathOfferingResolver
import com.example.iposhare_v1.data.remote.muktinath.MuktinathResultAdapter
import com.example.iposhare_v1.data.remote.muktinath.MuktinathResultRemoteSource
import com.example.iposhare_v1.data.remote.prabhu.PRABHU_RESULT_PROVIDER_REGISTRATION
import com.example.iposhare_v1.data.remote.prabhu.PrabhuCompanyRemoteSource
import com.example.iposhare_v1.data.remote.prabhu.PrabhuCompanyResolver
import com.example.iposhare_v1.data.remote.prabhu.PrabhuResultAdapter
import com.example.iposhare_v1.data.remote.prabhu.PrabhuResultRemoteSource
import com.example.iposhare_v1.data.remote.sharesansar.ShareSansarIssueRemoteSource
import com.example.iposhare_v1.data.repository.DefaultPublicIssueRepository
import com.example.iposhare_v1.data.repository.DefaultPortfolioRepository
import com.example.iposhare_v1.data.repository.DefaultResultCheckRepository
import com.example.iposhare_v1.data.repository.DefaultSavedBoidRepository
import com.example.iposhare_v1.data.repository.DefaultApplicantRepository
import com.example.iposhare_v1.data.repository.DefaultDepositoryParticipantRepository
import com.example.iposhare_v1.data.remote.meroshare.MeroShareCapitalRemoteSource
import com.example.iposhare_v1.data.remote.meroshare.MeroShareCurrentApplicationRemoteSource
import com.example.iposhare_v1.data.remote.meroshare.MeroShareMigratedApplicationRemoteSource
import com.example.iposhare_v1.data.remote.meroshare.MeroSharePortfolioRemoteSource
import com.example.iposhare_v1.data.remote.meroshare.MeroShareSessionProvider
import com.example.iposhare_v1.data.remote.meroshare.MeroShareShareRemoteSource
import com.example.iposhare_v1.data.remote.meroshare.MeroShareTransactionRemoteSource
import com.example.iposhare_v1.data.remote.meroshare.MeroShareVerificationRemoteSource
import com.example.iposhare_v1.data.security.AndroidKeystoreApplicantCipher
import com.example.iposhare_v1.data.security.ApplicantCipher
import com.example.iposhare_v1.data.security.AndroidKeystoreBoidCipher
import com.example.iposhare_v1.data.security.BoidCipher
import com.example.iposhare_v1.domain.connectivity.ConnectivityMonitor
import com.example.iposhare_v1.domain.repository.PublicIssueRepository
import com.example.iposhare_v1.domain.repository.PortfolioRepository
import com.example.iposhare_v1.domain.repository.ResultCheckRepository
import com.example.iposhare_v1.domain.repository.SavedBoidRepository
import com.example.iposhare_v1.domain.repository.ApplicantRepository
import com.example.iposhare_v1.domain.repository.DepositoryParticipantRepository
import com.example.iposhare_v1.domain.result.ResultCheckProviderRegistry
import com.example.iposhare_v1.ui.dashboard.DashboardViewModel
import com.example.iposhare_v1.ui.issues.IssuesViewModel
import com.example.iposhare_v1.ui.portfolio.PortfolioViewModel
import com.example.iposhare_v1.ui.results.ResultsViewModel
import com.example.iposhare_v1.ui.accounts.AccountsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { createHttpClient() }
    single<ConnectivityMonitor> {
        AndroidConnectivityMonitor(
            connectivityManager = androidContext()
                .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager,
        )
    }
    single {
        Room.databaseBuilder(
            androidContext(),
            IpoShareDatabase::class.java,
            IPO_SHARE_DATABASE_NAME,
        )
            .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
            )
            .build()
    }
    single { get<IpoShareDatabase>().publicIssueDao() }
    single { get<IpoShareDatabase>().savedBoidDao() }
    single { get<IpoShareDatabase>().applicantDao() }
    single { get<IpoShareDatabase>().depositoryParticipantDao() }
    single { get<IpoShareDatabase>().portfolioHoldingDao() }
    single { get<IpoShareDatabase>().portfolioTransactionDao() }
    single { get<IpoShareDatabase>().portfolioApplicationDao() }
    single { get<IpoShareDatabase>().portfolioSyncDao() }
    single { MeroShareCapitalRemoteSource(get()) }
    single { MeroShareSessionProvider(get()) }
    single { MeroShareVerificationRemoteSource(get()) }
    single { MeroSharePortfolioRemoteSource(get()) }
    single { MeroShareShareRemoteSource(get()) }
    single { MeroShareTransactionRemoteSource(get()) }
    single { MeroShareCurrentApplicationRemoteSource(get()) }
    single { MeroShareMigratedApplicationRemoteSource(get()) }
    single { ShareSansarIssueRemoteSource(get()) }
    single { ShareSansarIssueMapper() }
    single { MuktinathOfferingRemoteSource(get()) }
    single { MuktinathOfferingResolver() }
    single { MuktinathResultRemoteSource(get()) }
    single {
        MuktinathResultAdapter(
            offeringSource = get(),
            offeringResolver = get(),
            resultSource = get(),
        )
    }
    single { PrabhuCompanyRemoteSource(get()) }
    single { PrabhuCompanyResolver() }
    single { PrabhuResultRemoteSource(get()) }
    single {
        PrabhuResultAdapter(
            companySource = get(),
            companyResolver = get(),
            resultSource = get(),
        )
    }
    single { GlobalImeCompanyRemoteSource(get()) }
    single { GlobalImeCompanyResolver() }
    single { GlobalImeResultRemoteSource(get()) }
    single {
        GlobalImeResultAdapter(
            companySource = get(),
            companyResolver = get(),
            resultSource = get(),
        )
    }
    single {
        ResultCheckProviderRegistry(
            registrations = listOf(
                MUKTINATH_RESULT_PROVIDER_REGISTRATION,
                PRABHU_RESULT_PROVIDER_REGISTRATION,
                GLOBAL_IME_RESULT_PROVIDER_REGISTRATION,
            ),
        )
    }
    single<PublicIssueRepository> {
        DefaultPublicIssueRepository(
            dao = get(),
            remoteSource = get(),
            mapper = get(),
        )
    }
    single<ResultCheckRepository> {
        DefaultResultCheckRepository(
            providerRegistry = get(),
            adapters = listOf(
                get<MuktinathResultAdapter>(),
                get<PrabhuResultAdapter>(),
                get<GlobalImeResultAdapter>(),
            ),
        )
    }
    single<BoidCipher> { AndroidKeystoreBoidCipher() }
    single<ApplicantCipher> { AndroidKeystoreApplicantCipher() }
    single<SavedBoidRepository> {
        DefaultSavedBoidRepository(
            dao = get(),
            cipher = get(),
        )
    }
    single<DepositoryParticipantRepository> {
        DefaultDepositoryParticipantRepository(
            dao = get(),
            remoteSource = get(),
        )
    }
    single<ApplicantRepository> {
        DefaultApplicantRepository(
            dao = get(),
            cipher = get(),
            verificationSource = get(),
        )
    }
    single<PortfolioRepository> {
        DefaultPortfolioRepository(
            applicantDao = get(),
            holdingDao = get(),
            transactionDao = get(),
            applicationDao = get(),
            syncDao = get(),
            cipher = get(),
            sessionProvider = get(),
            portfolioSource = get(),
            shareSource = get(),
            transactionSource = get(),
            currentApplicationSource = get(),
            migratedApplicationSource = get(),
        )
    }
    viewModel {
        DashboardViewModel(
            repository = get(),
            applicantRepository = get(),
            connectivityMonitor = get(),
        )
    }
    viewModel {
        IssuesViewModel(
            repository = get(),
            connectivityMonitor = get(),
        )
    }
    viewModel {
        AccountsViewModel(
            applicantRepository = get(),
            participantRepository = get(),
            connectivityMonitor = get(),
        )
    }
    viewModel {
        PortfolioViewModel(
            applicantRepository = get(),
            portfolioRepository = get(),
            connectivityMonitor = get(),
        )
    }
    viewModel {
        ResultsViewModel(
            repository = get(),
            savedBoidRepository = get(),
            resultCheckRepository = get(),
            connectivityMonitor = get(),
        )
    }
}
