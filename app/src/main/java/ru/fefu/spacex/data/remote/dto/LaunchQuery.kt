package ru.fefu.spacex.data.remote.dto

data class LaunchQuery(
    val query: Map<String, Any> = emptyMap(),
    val options: QueryOptions
)

data class QueryOptions(
    val limit: Int = 20
)
