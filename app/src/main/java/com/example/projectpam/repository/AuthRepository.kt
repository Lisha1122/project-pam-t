package com.example.projectpam.repository

import com.example.projectpam.data.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow

class AuthRepository {
    private val supabase = SupabaseClientProvider.client

    // Untuk memantau apakah user sedang login atau tidak secara real-time
    val sessionStatus: Flow<SessionStatus> = supabase.auth.sessionStatus

    suspend fun register(email: String, password: String) {
        supabase.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun login(email: String, password: String) {
        supabase.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun logout() {
        supabase.auth.signOut()
    }

    suspend fun isLoggedIn(): Boolean {
        try {
            supabase.auth.awaitInitialization()
        } catch (e: Exception) {
            // Jika gagal inisialisasi, anggap belum login
        }
        return supabase.auth.currentSessionOrNull() != null
    }
}