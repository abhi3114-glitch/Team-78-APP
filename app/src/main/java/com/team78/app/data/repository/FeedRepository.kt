package com.team78.app.data.repository

import com.team78.app.data.model.Task
import com.team78.app.di.SupabaseModule
import com.team78.app.utils.Resource
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface FeedRepository {
    fun getGlobalFeed(): Flow<Resource<List<TaskWithUser>>>
}

data class TaskWithUser(
    val task: Task,
    val userName: String?,
    val userAvatar: String?,
    val categoryName: String?
)

class FeedRepositoryImpl : FeedRepository {
    private val postgrest = SupabaseModule.client.pluginManager.getPlugin(Postgrest)

    override fun getGlobalFeed(): Flow<Resource<List<TaskWithUser>>> = flow {
        emit(Resource.Loading)
        try {
            // Complex join query.
            // Supabase-kt supports joining tables if relations exist.
            // Columns: id, description, image_url, created_at, points_at_that_time
            // Relations: user:users(name, avatar_url), category:categories(name)
            
            // Note: The decoding structure needs to match the JSON response which will be nested.
            // For simplicity in this artifact, we will fetch tasks and manually map or use a flattened DTO if possible.
            // But let's try standard Supabase select with projection.
            
            // "*, user:users(name, avatar_url), category:categories(name)"
            
            // Since we don't have a complex DTO set up for the nested response in this environment,
            // we will create a tailored DTO class inside this file or use a dynamic map to debug.
            // Let's assume we can map it to a helper class.
            
            val response = postgrest.from("tasks").select(
                columns = io.github.jan.supabase.postgrest.query.Columns.raw("*, users(name, avatar_url), categories(name)")
            ) {
                order("created_at", order = Order.DESCENDING)
                limit(20)
            }
            
            // We need a specific Serializable class to decode this.
            // Let's stick to a simpler approach: Fetch tasks, then we might miss user info if we don't define the DTO correctly.
            // Let's define the DTO here.
            
            val feedItems = response.decodeList<FeedItemDto>()
            val domainItems = feedItems.map { dto ->
                TaskWithUser(
                    task = Task(id = dto.id, userId = dto.userId, categoryId = dto.categoryId, description = dto.description, imageUrl = dto.imageUrl, pointsAtThatTime = dto.pointsAtThatTime, createdAt = dto.createdAt),
                    userName = dto.users?.name,
                    userAvatar = dto.users?.avatarUrl,
                    categoryName = dto.categories?.name
                )
            }
            
            emit(Resource.Success(domainItems))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to load feed"))
        }
    }
}

@kotlinx.serialization.Serializable
data class FeedItemDto(
    val id: String,
    @kotlinx.serialization.SerialName("user_id") val userId: String,
    @kotlinx.serialization.SerialName("category_id") val categoryId: String,
    val description: String?,
    @kotlinx.serialization.SerialName("image_url") val imageUrl: String?,
    @kotlinx.serialization.SerialName("points_at_that_time") val pointsAtThatTime: Int,
    @kotlinx.serialization.SerialName("created_at") val createdAt: String,
    val users: UserDto? = null,
    val categories: CategoryDto? = null
)

@kotlinx.serialization.Serializable
data class UserDto(val name: String?, @kotlinx.serialization.SerialName("avatar_url") val avatarUrl: String?)

@kotlinx.serialization.Serializable
data class CategoryDto(val name: String)
