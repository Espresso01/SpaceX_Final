package ru.fefu.spacex.domain.model

data class Launch(
    val id: String,
    val name: String,
    val date: String,
    val success: Boolean?,
    val isFavorite: Boolean = false,
    val hasNotes: Boolean = false
)

data class MissionNote(
    val launchId: String,
    val launchName: String,
    val noteText: String,
    val updatedAt: Long
)

data class UserCollection(
    val collectionId: String,
    val title: String,
    val createdAt: Long,
    val launchesCount: Int = 0
)