package com.unibo.cyberopoli

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import org.koin.dsl.module

// The keys are public by design: access is restricted by Row Level Security on Supabase.
// Release builds use production (the version described in the paper runs there too), debug builds the dev project.
@Suppress("ktlint:standard:max-line-length", "MaxLineLength")
private const val PROD_KEY =
    "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InlwdGFndXpwdmRwcm1oeHJsZW5pIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDQ4MzM5NTQsImV4cCI6MjA2MDQwOTk1NH0.eE9pjnKYxPA-NT3PGFiw2N1k1JNSytyqC7h5VI25dI8"

private const val DEV_KEY = "sb_publishable_bWqm1wzxwKsAv4oRG3obCQ_ctXejXYw"

val supabaseModule =
    module {
        single {
            createSupabaseClient(
                supabaseUrl =
                    if (BuildConfig.DEBUG) "https://oqhgpebedcedvvgvmlbb.supabase.co" else "https://yptaguzpvdprmhxrleni.supabase.co",
                supabaseKey = if (BuildConfig.DEBUG) DEV_KEY else PROD_KEY,
            ) {
                install(Auth)
                install(Postgrest)
                install(Realtime)
            }
        }
    }
