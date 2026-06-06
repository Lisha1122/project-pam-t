package com.example.projectpam.data

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClientProvider {
    const val SUPABASE_URL = "https://qsgdwrepakybeedogwmj.supabase.co"
    const val SUPABASE_KEY = "sb_publishable_sSmcOR3YavLGKQqoxO97ew_mT7Cp2Sk"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Auth)
        install(Postgrest)
    }
}