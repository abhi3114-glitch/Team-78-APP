package com.team78.app.data.repository

import com.team78.app.data.model.UserProfile
import com.team78.app.di.SupabaseModule
import com.team78.app.utils.Resource
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.Storage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

interface UserRepository {
    fun getCurrentUserProfile(): Flow<Resource<UserProfile>>
    fun getUserProfile(userId: String): Flow<Resource<UserProfile>>
    suspend fun uploadAvatar(byteArray: ByteArray): Resource<String>
    suspend fun getUserActivity(userId: String): Resource<Map<String, Int>>
}

class UserRepositoryImpl : UserRepository {
    private val postgrest = SupabaseModule.client.pluginManager.getPlugin(Postgrest)
    private val auth = SupabaseModule.client.pluginManager.getPlugin(Auth)
    private val storage = SupabaseModule.client.pluginManager.getPlugin(Storage)

    override fun getCurrentUserProfile(): Flow<Resource<UserProfile>> = flow {
        emit(Resource.Loading)
        try {
            val userId = auth.currentUserOrNull()?.id ?: throw Exception("Not logged in")
            val profile = postgrest.from("users").select {
                filter { eq("id", userId) }
            }.decodeSingle<UserProfile>()
            emit(Resource.Success(profile))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch profile"))
        }
    }

    override fun getUserProfile(userId: String): Flow<Resource<UserProfile>> = flow {
        emit(Resource.Loading)
        try {
            val profile = postgrest.from("users").select {
                filter { eq("id", userId) }
            }.decodeSingle<UserProfile>()
            emit(Resource.Success(profile))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch user"))
        }
    }

    override suspend fun uploadAvatar(byteArray: ByteArray): Resource<String> {
        return try {
            val userId = auth.currentUserOrNull()?.id ?: throw Exception("Not logged in")
            val fileName = "$userId-avatar.jpg"
            val bucket = storage.from("avatars") // Assuming 'avatars' bucket
            bucket.upload(fileName, byteArray) {
                upsert = true
            }
            val publicUrl = bucket.publicUrl(fileName)
            
            // Update User Table
            postgrest.from("users").update(
                buildJsonObject {
                    put("avatar_url", publicUrl)
                }
            ) {
                filter { eq("id", userId) }
            }
            
            Resource.Success(publicUrl)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Avatar upload failed")
        }
    }

    override suspend fun getUserActivity(userId: String): Resource<Map<String, Int>> {
        return try {
            val params = buildJsonObject {
                put("target_user_id", userId)
            }
            val response = postgrest.rpc("get_user_activity", params)
            // Removed invalid logging of body
            android.util.Log.d("UserRepo", "Activity Response: ${response.data}")
            
            val list = response.decodeList<ActivityDto>()
            android.util.Log.d("UserRepo", "Parsed Activity List: $list")
            
            // Normalize keys to YYYY-MM-DD to avoid format/whitespace issues
            val map = list.associate { 
                try {
                    val date = java.time.LocalDate.parse(it.activityDate)
                    val key = date.format(java.time.format.DateTimeFormatter.ISO_DATE)
                    key to it.taskCount
                } catch (e: Exception) {
                    // Fallback to raw string if parsing fails
                    it.activityDate to it.taskCount
                }
            }
            Resource.Success(map)
        } catch (e: Exception) {
            android.util.Log.e("UserRepo", "Failed to load activity", e)
            Resource.Error(e.message ?: "Failed to load activity")
        }
    }
}

@kotlinx.serialization.Serializable
data class ActivityDto(
    @kotlinx.serialization.SerialName("activity_date") val activityDate: String,
    @kotlinx.serialization.SerialName("task_count") val taskCount: Int
)
