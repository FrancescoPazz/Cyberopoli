package com.unibo.cyberopoli.data.repositories.settings

import com.unibo.cyberopoli.data.models.theme.Theme
import kotlinx.coroutines.flow.Flow

interface ISettingsRepository {
    val theme: Flow<Theme>
    val language: Flow<String>

    suspend fun setTheme(theme: Theme)

    suspend fun setLanguage(langCode: String)
}
