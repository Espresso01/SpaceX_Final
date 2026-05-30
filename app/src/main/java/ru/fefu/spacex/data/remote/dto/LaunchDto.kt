package ru.fefu.spacex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LaunchDto(
    val id: String,
    val name: String,

    @SerializedName("date_utc")
    val dateUtc: String,

    val success: Boolean?
)