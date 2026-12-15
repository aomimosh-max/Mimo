package com.zajel.app.data.remote

import com.zajel.app.data.model.UserProfileDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Verified against supabase-kt 3.1.4 source (PostgrestQueryBuilder.kt).
 * Key fact: select/update take a lambda for filters, NOT chainable .filter() after.
 */
class ProfileDataSource(private val client: SupabaseClient = SupabaseClientProvider.client) {

    private val profilesTable = "profiles"

    suspend fun getMyProfile(userId: String): Result<UserProfileDto> = runCatching {
        client.postgrest.from(profilesTable).select {
            filter { eq("id", userId) }
        }.decodeSingle<UserProfileDto>()
    }

    suspend fun updateProfile(userId: String, updates: Map<String, Any?>): Result<Unit> = runCatching {
        val jsonUpdates = buildJsonObject {
            updates.forEach { (key, value) ->
                when (value) {
                    is String -> put(key, value)
                    is Number -> put(key, value)
                    is Boolean -> put(key, value)
                    null -> put(key, kotlinx.serialization.json.JsonNull)
                    else -> put(key, value.toString())
                }
            }
        }
        client.postgrest.from(profilesTable).update(jsonUpdates) {
            filter { eq("id", userId) }
        }
    }

    suspend fun searchUserByUsername(username: String): Result<JsonObject> = runCatching {
        client.postgrest.rpc(
            function = "search_user_by_username",
            parameters = buildJsonObject { put("p_username", username.lowercase()) }
        ).decodeAs<JsonObject>()
    }
}
