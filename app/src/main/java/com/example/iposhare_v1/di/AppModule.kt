package com.example.iposhare_v1.di

import com.example.iposhare_v1.data.network.createHttpClient
import org.koin.dsl.module

val appModule = module {
    single { createHttpClient() }
}
