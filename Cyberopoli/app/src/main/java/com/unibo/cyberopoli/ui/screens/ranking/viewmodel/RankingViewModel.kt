package com.unibo.cyberopoli.ui.screens.ranking.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.data.repositories.ranking.IRankingRepository
import com.unibo.cyberopoli.util.logErrors
import kotlinx.coroutines.launch

class RankingViewModel(
    private val rankingRepository: IRankingRepository,
) : ViewModel() {
    private val errors = logErrors("RankingViewModel")

    private val _rankingUsers = mutableStateListOf<User>()
    val rankingUsers: SnapshotStateList<User> = _rankingUsers

    // Tells a ranking still on its way from an empty one.
    private val _isLoading = mutableStateOf(true)
    val isLoading: State<Boolean> = _isLoading

    init {
        viewModelScope.launch(errors) {
            try {
                rankingRepository.loadRanking()?.let { _rankingUsers.addAll(it) }
            } finally {
                _isLoading.value = false
            }
        }
    }
}
