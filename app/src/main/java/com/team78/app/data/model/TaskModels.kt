package com.team78.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: String,
    val name: String,
    val points: Int,
    val active: Boolean
)

@Serializable
data class Task(
    val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("category_id") val categoryId: String,
    val description: String?,
    @SerialName("image_url") val imageUrl: String?,
    @SerialName("points_at_that_time") val pointsAtThatTime: Int,
    @SerialName("created_at") val createdAt: String
)

@Serializable
data class CreateTaskRequest(
    @SerialName("user_id") val userId: String,
    @SerialName("category_id") val categoryId: String,
    val description: String?,
    @SerialName("image_url") val imageUrl: String?
)
