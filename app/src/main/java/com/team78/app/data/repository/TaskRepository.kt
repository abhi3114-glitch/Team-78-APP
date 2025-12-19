package com.team78.app.data.repository

import com.team78.app.data.model.Category
import com.team78.app.data.model.CreateTaskRequest
import com.team78.app.di.SupabaseModule
import com.team78.app.utils.Resource
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface TaskRepository {
    fun getCategories(): Flow<Resource<List<Category>>>
    suspend fun uploadImage(byteArray: ByteArray, fileName: String): Resource<String>
    suspend fun submitTask(categoryId: String, description: String, imageUrl: String?): Resource<Unit>
}

class TaskRepositoryImpl : TaskRepository {
    private val postgrest = SupabaseModule.client.pluginManager.getPlugin(Postgrest)
    private val storage = SupabaseModule.client.pluginManager.getPlugin(Storage)
    private val auth = SupabaseModule.client.pluginManager.getPlugin(Auth)

    override fun getCategories(): Flow<Resource<List<Category>>> = flow {
        emit(Resource.Loading)
        try {
            val categories = postgrest.from("categories").select {
                filter {
                    eq("active", true)
                }
            }.decodeList<Category>()
            emit(Resource.Success(categories))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to load categories"))
        }
    }

    override suspend fun uploadImage(byteArray: ByteArray, fileName: String): Resource<String> {
        return try {
            val bucket = storage.from("proofs") // Assuming 'proofs' bucket exists
            bucket.upload(fileName, byteArray)
            val publicUrl = bucket.publicUrl(fileName)
            Resource.Success(publicUrl)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Image upload failed: ${e.message}")
        }
    }

    override suspend fun submitTask(categoryId: String, description: String, imageUrl: String?): Resource<Unit> {
        return try {
            val userId = auth.currentUserOrNull()?.id ?: throw Exception("Not logged in")
            val task = CreateTaskRequest(
                userId = userId,
                categoryId = categoryId,
                description = description,
                imageUrl = imageUrl
            )
            postgrest.from("tasks").insert(task)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Task submission failed")
        }
    }
}
