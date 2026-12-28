package com.heider.tv.data.local

import androidx.room.Entity

@Entity(
    tableName = "channels",
    primaryKeys = ["streamUrl", "category"]
)
data class ChannelEntity(
    val streamUrl: String,
    val category: String,
    val name: String,
    val logoUrl: String = "",
    val isFavorite: Boolean = false,
    val lastWatched: Long = 0L
)
