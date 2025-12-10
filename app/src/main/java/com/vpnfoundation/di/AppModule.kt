package com.vpnfoundation.di

import android.content.Context
import com.vpnfoundation.data.local.db.AppDatabase
import com.vpnfoundation.data.repository.AuthRepository
import com.vpnfoundation.data.repository.VPNRepository
import com.vpnfoundation.ui.viewmodel.VPNViewModel
import com.vpnfoundation.vpn.abstraction.IVPNProvider
import com.vpnfoundation.vpn.provider.MockVPNProvider
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    // Database
    single { AppDatabase.getDatabase(androidContext()) }
    single { get<AppDatabase>().vpnServerDao() }

    // VPN Provider
    single<IVPNProvider> { MockVPNProvider() }

    // Repositories
    single { AuthRepository() }
    single { VPNRepository(get(), get(), androidContext()) }

    // ViewModels
    viewModel { VPNViewModel(get(), get()) }
}
