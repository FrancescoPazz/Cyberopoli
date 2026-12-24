package com.unibo.cyberopoli.ui.screens.profile.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.data.models.game.GameHistory
import com.unibo.cyberopoli.data.repositories.game.IGameRepository
import com.unibo.cyberopoli.data.repositories.user.IUserRepository
import com.unibo.cyberopoli.util.IUsageStatsHelper
import com.unibo.cyberopoli.util.logErrors
import kotlinx.coroutines.launch

private const val TOP_APPS_COUNT = 5

class ProfileViewModel(
    private val userRepository: IUserRepository,
    private val gameRepository: IGameRepository,
    private val usageStatsHelper: IUsageStatsHelper,
) : ViewModel() {
    private val errors = logErrors("ProfileViewModel")

    val user = mutableStateOf<User?>(null)

    private val _topAppsUsage = mutableStateListOf<Pair<String, Double>>()
    val topAppsUsage: SnapshotStateList<Pair<String, Double>> = _topAppsUsage

    private val _gameHistories = mutableStateListOf<GameHistory>()
    val gameHistories: SnapshotStateList<GameHistory> = _gameHistories

    init {
        viewModelScope.launch(errors) {
            getTopUsedApps()
        }
    }

    fun getUser() {
        viewModelScope.launch(errors) {
            try {
                user.value = userRepository.getUser()
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error fetching user data: ${e.message}")
            }
        }
    }

    fun changeAvatar() {
        viewModelScope.launch(errors) {
            userRepository.changeAvatar()
        }
    }

    private suspend fun getTopUsedApps() {
        try {
            val appsUsage = usageStatsHelper.getTopUsedApps(TOP_APPS_COUNT)
            _topAppsUsage.clear()
            _topAppsUsage.addAll(appsUsage)
        } catch (e: Exception) {
            Log.e("ProfileViewModel", "Failed to load top used apps", e)
            _topAppsUsage.clear()
        }
    }

    fun refreshTopApps() {
        viewModelScope.launch(errors) {
            getTopUsedApps()
        }
    }

    fun updateUserInfo(
        newName: String?,
        newSurname: String?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        viewModelScope.launch(errors) {
            try {
                userRepository.updateUserInfo(newName, newSurname)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Error updating user info")
            }
        }
    }

    fun updatePasswordWithOldPassword(
        oldPassword: String,
        newPassword: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) = viewModelScope.launch(errors) {
        try {
            userRepository.changePassword(oldPassword, newPassword)
            onSuccess()
        } catch (e: Exception) {
            onError(e.message ?: "Error changing password")
        }
    }

    /** Not in `init`: the view model starts with the app, before the saved session is loaded. */
    fun refreshGameHistory() {
        viewModelScope.launch(errors) {
            val matches = gameRepository.getGamesHistory()
            _gameHistories.clear()
            _gameHistories.addAll(matches)
        }
    }

    fun refreshUserData() {
        viewModelScope.launch(errors) {
            userRepository.getUser()
        }
    }

    fun hasUsageStatsPermission(): Boolean = usageStatsHelper.hasUsageStatsPermission()
}
