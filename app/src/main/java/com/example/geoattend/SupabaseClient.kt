package com.example.geoattend

//import androidx.datastore.core.Storage
import com.google.android.gms.auth.api.Auth
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.GoTrue
import io.github.jan.supabase.gotrue.gotrue
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.Storage

val supabaseClient: SupabaseClient = createSupabaseClient(
    supabaseUrl = "https://uqtwrfxslsoyevqktkoq.supabase.co",
    supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InVxdHdyZnhzbHNveWV2cWt0a29xIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTMzNDYwMDIsImV4cCI6MjA2ODkyMjAwMn0.K6fJOrSFa6P_nKlwBuk4BPLHjfxsKfrltEuHkD_l4Dk"
) {
    install(Postgrest)
    install(GoTrue)
    install(Storage)
}
