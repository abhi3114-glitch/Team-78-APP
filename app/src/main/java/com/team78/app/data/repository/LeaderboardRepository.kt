package com.team78.app.data.repository

import com.team78.app.data.model.UserProfile
import com.team78.app.di.SupabaseModule
import com.team78.app.utils.Resource
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface LeaderboardRepository {
    fun getLeaderboard(sortByWeekly: Boolean): Flow<Resource<List<UserProfile>>>
}

class LeaderboardRepositoryImpl : LeaderboardRepository {
    private val postgrest = SupabaseModule.client.pluginManager.getPlugin(Postgrest)

    override fun getLeaderboard(sortByWeekly: Boolean): Flow<Resource<List<UserProfile>>> = flow {
        emit(Resource.Loading)
        try {
            val column = if (sortByWeekly) "weekly_points" else "total_points"
            
            val users = postgrest.from("users").select {
                order(column, order = Order.DESCENDING)
                limit(50)
            }.decodeList<UserProfile>()
            
            emit(Resource.Success(users))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to load leaderboard"))
        }
    }
}
