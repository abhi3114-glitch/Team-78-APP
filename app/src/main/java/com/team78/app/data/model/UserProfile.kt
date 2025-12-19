package com.team78.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val id: String,
    val email: String?,
    val name: String?,
    val role: String,
    @SerialName("avatar_url") val avatarUrl: String?,
    @SerialName("total_points") val totalPoints: Int,
    @SerialName("weekly_points") val weeklyPoints: Int,
    @SerialName("current_streak") val currentStreak: Int = 0
)
