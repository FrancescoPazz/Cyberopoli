package com.unibo.cyberopoli.ui.screens.ranking.viewmodel

import androidx.compose.runtime.mutableStateListOf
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

    init {
        viewModelScope.launch(errors) {
            rankingRepository.loadRanking()?.let { _rankingUsers.addAll(it) }
        }
    }
}
