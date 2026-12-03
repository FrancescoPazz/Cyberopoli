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
import kotlinx.coroutines.launch

private const val TOP_APPS_COUNT = 5

class ProfileViewModel(
    private val userRepository: IUserRepository,
    private val gameRepository: IGameRepository,
    private val usageStatsHelper: IUsageStatsHelper,
) : ViewModel() {
    val user = mutableStateOf<User?>(null)

    private val _topAppsUsage = mutableStateListOf<Pair<String, Double>>()
    val topAppsUsage: SnapshotStateList<Pair<String, Double>> = _topAppsUsage

    private val _gameHistories = mutableStateListOf<GameHistory>()
    val gameHistories: SnapshotStateList<GameHistory> = _gameHistories

    init {
        viewModelScope.launch {
            getTopUsedApps()
            getGameHistory()
        }
    }

    fun getUser() {
        viewModelScope.launch {
            try {
                user.value = userRepository.getUser()
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error fetching user data: ${e.message}")
            }
        }
    }

    fun changeAvatar() {
        viewModelScope.launch {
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
        viewModelScope.launch {
            getTopUsedApps()
        }
    }

    fun updateUserInfo(
        newName: String?,
        newSurname: String?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        viewModelScope.launch {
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
    ) = viewModelScope.launch {
        try {
            userRepository.changePassword(oldPassword, newPassword)
            onSuccess()
        } catch (e: Exception) {
            onError(e.message ?: "Error changing password")
        }
    }

    private fun getGameHistory() {
        viewModelScope.launch {
            _gameHistories.addAll(gameRepository.getGamesHistory())
        }
    }

    fun refreshUserData() {
        viewModelScope.launch {
            userRepository.getUser()
        }
    }

    fun hasUsageStatsPermission(): Boolean = usageStatsHelper.hasUsageStatsPermission()
}
