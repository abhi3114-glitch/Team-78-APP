package com.team78.app.data.repository

import com.team78.app.data.model.UserBadge
import com.team78.app.di.SupabaseModule
import com.team78.app.utils.Resource
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface BadgeRepository {
    fun getUserBadges(userId: String): Flow<Resource<List<UserBadge>>>
    fun getAllBadges(): Flow<Resource<List<com.team78.app.data.model.Badge>>>
}

class BadgeRepositoryImpl : BadgeRepository {
    private val postgrest = SupabaseModule.client.pluginManager.getPlugin(Postgrest)

    override fun getUserBadges(userId: String): Flow<Resource<List<UserBadge>>> = flow {
        emit(Resource.Loading)
        try {
            val userBadges = postgrest.from("user_badges").select(
                columns = io.github.jan.supabase.postgrest.query.Columns.raw("id, badge_id, badge:badges(id, name, condition, icon_url)")
            ) {
                filter {
                    eq("user_id", userId)
                }
            }.decodeList<UserBadge>()
            emit(Resource.Success(userBadges))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to load badges"))
        }
    }

    override fun getAllBadges(): Flow<Resource<List<com.team78.app.data.model.Badge>>> = flow {
        emit(Resource.Loading)
        try {
            val badges = postgrest.from("badges").select().decodeList<com.team78.app.data.model.Badge>()
            emit(Resource.Success(badges))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to load all badges"))
        }
    }
}
