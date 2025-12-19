package com.team78.app.data.repository

import com.team78.app.di.SupabaseModule
import com.team78.app.utils.Resource
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.auth.user.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

interface AuthRepository {
    val currentUser: UserInfo?
    suspend fun login(email: String, password: String): Resource<Unit>
    suspend fun signUp(email: String, password: String, name: String): Resource<Unit>
    suspend fun logout()
    suspend fun restoreSession(): Boolean
    val sessionStatus: Flow<Boolean>
}

class AuthRepositoryImpl(private val context: android.content.Context) : AuthRepository {
    private val auth = SupabaseModule.client.pluginManager.getPlugin(Auth)
    private val prefs = context.getSharedPreferences("auth_prefs", android.content.Context.MODE_PRIVATE)

    override suspend fun restoreSession(): Boolean {
        val accessToken = prefs.getString("access_token", null)
        val refreshToken = prefs.getString("refresh_token", null)
        
        if (accessToken == null || refreshToken == null) return false

        return try {
            val session = UserSession(
                accessToken = accessToken,
                refreshToken = refreshToken,
                expiresIn = 3600,
                tokenType = "Bearer",
                user = null,
                type = "user"
            )
            auth.importSession(session)
            // CRITICAL: Fetch the user details immediately to populate currentUserOrNull()
            // otherwise ProfileScreen will think we are "Not logged in"
            try {
                auth.retrieveUserForCurrentSession(updateSession = true)
            } catch (e: Exception) {
                // If fetching user fails, the token might be bad, but let's try to survive
                android.util.Log.e("AuthRepo", "Failed to refresh user", e)
            }
            
            saveSession() 
            true
        } catch (e: Exception) {
            android.util.Log.e("AuthRepo", "Failed to restore session", e)
            prefs.edit().clear().apply()
            false
        }
    }

    override val currentUser: UserInfo?
        get() = auth.currentUserOrNull()

    override suspend fun login(email: String, password: String): Resource<Unit> {
        return try {
            auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            // Explicitly save session after successful login
            saveSession()
            Resource.Success(Unit)
        } catch (e: Throwable) {
            android.util.Log.e("AuthRepo", "Login crash", e)
            val message = when {
                e.message?.contains("ConnectException") == true -> "Network Error: Check internet"
                e.message?.contains("SocketTimeout") == true -> "Connection timed out"
                e.message?.contains("http") == true -> "Server Error: ${e.message?.take(20)}..." // Truncate generic HTTP errors
                else -> e.message ?: "Login failed"
            }
            Resource.Error(message, if (e is Exception) e else Exception(e))
        }
    }

    override suspend fun signUp(email: String, password: String, name: String): Resource<Unit> {
        return try {
            auth.signUpWith(Email) {
                this.email = email
                this.password = password
                this.data = kotlinx.serialization.json.JsonObject(
                    mapOf("name" to kotlinx.serialization.json.JsonPrimitive(name))
                )
            }
            // If sign up logs us in immediately (depends on confirm settings), save session
            if (auth.currentSessionOrNull() != null) {
                saveSession()
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Sign up failed", e)
        }
    }

    override suspend fun logout() {
        auth.signOut()
        prefs.edit().clear().apply()
    }

    override val sessionStatus: Flow<Boolean> = flow {
         // Emit initial state
         emit(auth.currentUserOrNull() != null)
         // Observe Supabase changes 
         auth.sessionStatus.collect { status ->
             if (status is io.github.jan.supabase.auth.status.SessionStatus.Authenticated) {
                 saveSession()
                 emit(true)
             } else {
                 emit(false)
             }
         }
    }
    
    private fun saveSession() {
        val session = auth.currentSessionOrNull() ?: return
        prefs.edit()
            .putString("access_token", session.accessToken)
            .putString("refresh_token", session.refreshToken)
            .apply()
    }
}
