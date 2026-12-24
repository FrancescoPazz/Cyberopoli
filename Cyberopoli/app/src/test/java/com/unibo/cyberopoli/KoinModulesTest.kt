package com.unibo.cyberopoli

import android.content.Context
import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.CoroutineScope
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify

class KoinModulesTest {
    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun everyDefinitionCanBeResolved() {
        module { includes(appModule, supabaseModule) }.verify(
            extraTypes = listOf(Context::class, String::class, HttpClientEngine::class, CoroutineScope::class),
        )
    }
}
