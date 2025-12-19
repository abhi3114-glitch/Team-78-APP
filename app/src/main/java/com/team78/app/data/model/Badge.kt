package com.team78.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Badge(
    val id: String,
    val name: String,
    val condition: String?,
    @SerialName("icon_url") val iconUrl: String?
)

@Serializable
data class UserBadge(
    val id: String,
    @SerialName("badge_id") val badgeId: String,
    val badge: Badge
)
