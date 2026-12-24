package com.unibo.cyberopoli.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.unibo.cyberopoli.data.models.theme.Theme
import com.unibo.cyberopoli.data.repositories.settings.SettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.Locale

class SettingsRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private fun TestScope.dataStore() =
        PreferenceDataStoreFactory.create(scope = backgroundScope) { File(folder.root, "settings.preferences_pb") }

    @Test
    fun defaultsToSystemThemeAndDeviceLanguage() =
        runTest {
            val repository = SettingsRepository(dataStore())
            assertEquals(Theme.System, repository.theme.first())
            assertEquals(Locale.getDefault().language, repository.language.first())
        }

    // One write per test: on Windows the JVM DataStore cannot replace an existing file twice in a row.
    @Test
    fun remembersTheTheme() =
        runTest {
            val repository = SettingsRepository(dataStore())
            repository.setTheme(Theme.Dark)
            assertEquals(Theme.Dark, repository.theme.first())
        }

    @Test
    fun remembersTheLanguage() =
        runTest {
            val repository = SettingsRepository(dataStore())
            repository.setLanguage("it")
            assertEquals("it", repository.language.first())
        }

    @Test
    fun anUnknownStoredThemeFallsBackToSystem() =
        runTest {
            val store = dataStore()
            store.edit { it[stringPreferencesKey("theme")] = "Neon" }
            assertEquals(Theme.System, SettingsRepository(store).theme.first())
        }
}
