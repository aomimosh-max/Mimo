package com.zajel.app.data.remote

import io.github.jan.supabase.auth.SignOutScope
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.auth.user.UserSession
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Auth layer built against the verified supabase-kt 3.1.4 source (tag 3.1.4).
 * Key fact: `client.auth` is an extension property and MUST be imported explicitly.
 */
class AuthDataSource {

    private val auth get() = SupabaseClientProvider.client.auth

    /** Official session state stream (replaces the non-existent AuthChangeEvent). */
    val sessionStatus: StateFlow<SessionStatus> get() = auth.sessionStatus

    /**
     * Sign up with username/password. Pseudo-email satisfies Supabase Email provider.
     * Metadata feeds the handle_new_user() SQL trigger (username + display_name).
     * Returns UserInfo? — null means auto-confirm is ON and a session was created.
     */
    suspend fun signUp(username: String, displayName: String, password: String): Result<UserInfo?> {
        val normalized = username.trim().lowercase()
        val email = "$normalized@zajel.internal"
        val metadata = buildJsonObject {
            put("username", normalized)
            put("display_name", displayName.trim())
        }
        return runCatching {
            auth.signUpWith(Email) {
                this.email = email
                this.password = password
                this.data = metadata
            }
        }
    }

    /** Sign in an existing user. Session is stored internally by the SDK. */
    suspend fun signIn(username: String, password: String): Result<Unit> {
        val email = "${username.trim().lowercase()}@zajel.internal"
        return runCatching {
            auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
        }
    }

    /** Wait until the SDK finished restoring any saved session from storage. */
    suspend fun awaitReady() {
        auth.awaitInitialization()
    }

    /** Non-suspend in 3.1.4: reads the current session state directly. */
    fun currentSession(): UserSession? = auth.currentSessionOrNull()

    fun currentUserId(): String? = auth.currentUserOrNull()?.id

    suspend fun logout(): Result<Unit> = runCatching {
        auth.signOut(SignOutScope.LOCAL)
    }
}
