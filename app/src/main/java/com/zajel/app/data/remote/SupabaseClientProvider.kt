package com.zajel.app.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import io.ktor.client.engine.okhttp.OkHttp
import com.zajel.app.BuildConfig

/**
 * Singleton Provider for Supabase Client.
 * Initializes the client once with all required modules and secure credentials from BuildConfig.
 */
object SupabaseClientProvider {

    private var _client: SupabaseClient? = null

    val client: SupabaseClient
        get() {
            if (_client == null) {
                _client = createSupabaseClient(
                    supabaseUrl = BuildConfig.SUPABASE_URL,
                    supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
                ) {
                    // Install necessary plugins/modules
                    install(Auth)
                    install(Postgrest)
                    install(Realtime)
                    install(Storage)
                    
                    // Configure Ktor Engine for better performance and WebSocket support
                    httpEngine = OkHttp.create()
                }
            }
            return _client!!
        }
}
