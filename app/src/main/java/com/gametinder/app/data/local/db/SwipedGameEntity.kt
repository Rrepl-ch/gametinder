package com.gametinder.app.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "swiped_games")
data class SwipedGameEntity(
    @PrimaryKey val id: String,
    val title: String,
    val normalizedTitle: String,
    val year: Int?,
    val releaseDate: String?,
    val aiReason: String,
    val coverUrl: String?,
    val screenshotsJson: String,
    val videoUrl: String?,
    val shortDescription: String,
    val fullDescription: String,
    val genresJson: String,
    val tagsJson: String,
    val metacriticScore: Int?,
    val rawgRating: Double?,
    val playtimeHours: Int?,
    val steamAppId: Int?,
    val steamUrl: String?,
    val metacriticUrl: String?,
    val minimumRequirements: String?,
    val recommendedRequirements: String?,
    val developersJson: String,
    val publishersJson: String,
    val status: String,
    val swipedAt: Long
)
