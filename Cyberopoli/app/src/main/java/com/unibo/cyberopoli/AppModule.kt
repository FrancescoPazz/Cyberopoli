package com.unibo.cyberopoli

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.unibo.cyberopoli.data.repositories.auth.AuthRepository
import com.unibo.cyberopoli.data.repositories.auth.IAuthRepository
import com.unibo.cyberopoli.data.repositories.game.GameRepository
import com.unibo.cyberopoli.data.repositories.game.IGameRepository
import com.unibo.cyberopoli.data.repositories.lobby.ILobbyRepository
import com.unibo.cyberopoli.data.repositories.lobby.LobbyRepository
import com.unibo.cyberopoli.data.repositories.ranking.IRankingRepository
import com.unibo.cyberopoli.data.repositories.ranking.RankingRepository
import com.unibo.cyberopoli.data.repositories.settings.ISettingsRepository
import com.unibo.cyberopoli.data.repositories.settings.SettingsRepository
import com.unibo.cyberopoli.data.repositories.user.IUserRepository
import com.unibo.cyberopoli.data.repositories.user.UserRepository
import com.unibo.cyberopoli.data.services.LLMService
import com.unibo.cyberopoli.ui.screens.auth.viewmodel.AuthViewModel
import com.unibo.cyberopoli.ui.screens.game.viewmodel.GameViewModel
import com.unibo.cyberopoli.ui.screens.lobby.viewmodel.LobbyViewModel
import com.unibo.cyberopoli.ui.screens.profile.viewmodel.ProfileViewModel
import com.unibo.cyberopoli.ui.screens.ranking.viewmodel.RankingViewModel
import com.unibo.cyberopoli.ui.screens.scan.viewmodel.ScanViewModel
import com.unibo.cyberopoli.ui.screens.settings.viewmodel.SettingsViewModel
import com.unibo.cyberopoli.util.IUsageStatsHelper
import com.unibo.cyberopoli.util.UsageStatsHelper
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val Context.dataStore by preferencesDataStore("settings")

val appModule =
    module {
        viewModel { AuthViewModel(get()) }
        viewModel { ScanViewModel() }
        viewModel { SettingsViewModel(get()) }
        viewModel { ProfileViewModel(get(), get(), get()) }
        viewModel { RankingViewModel(get()) }
        viewModel { LobbyViewModel(get()) }
        viewModel { GameViewModel(get(), get()) }

        single<IUsageStatsHelper> { UsageStatsHelper(get()) }
        single { LLMService(BuildConfig.LLM_URL) }

        single<IAuthRepository> { AuthRepository(get()) }
        single<ISettingsRepository> { SettingsRepository(get()) }
        single<IUserRepository> { UserRepository(get()) }
        single<IRankingRepository> { RankingRepository(get()) }
        single<ILobbyRepository> { LobbyRepository(get()) }
        single<IGameRepository> { GameRepository(get(), get(), get()) }
        single { get<Context>().dataStore }
    }
