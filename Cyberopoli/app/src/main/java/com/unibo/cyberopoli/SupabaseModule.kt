package com.unibo.cyberopoli

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import org.koin.dsl.module

// The anon key is public by design: access is restricted by Row Level Security on Supabase.
@Suppress("ktlint:standard:max-line-length", "MaxLineLength")
private const val SUPABASE_ANON_KEY =
    "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InlwdGFndXpwdmRwcm1oeHJsZW5pIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDQ4MzM5NTQsImV4cCI6MjA2MDQwOTk1NH0.eE9pjnKYxPA-NT3PGFiw2N1k1JNSytyqC7h5VI25dI8"

val supabaseModule =
    module {
        single {
            createSupabaseClient(
                supabaseUrl = "https://yptaguzpvdprmhxrleni.supabase.co",
                supabaseKey = SUPABASE_ANON_KEY,
            ) {
                install(Auth)
                install(Postgrest)
                install(Realtime)
            }
        }
    }
