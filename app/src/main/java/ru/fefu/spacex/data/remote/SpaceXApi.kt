package ru.fefu.spacex.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.POST
import ru.fefu.spacex.data.remote.dto.LaunchDto
import ru.fefu.spacex.data.remote.dto.LaunchQuery
import ru.fefu.spacex.data.remote.dto.LaunchQueryResponse

interface SpaceXApi {

    @POST("launches/query")
    suspend fun queryLaunches(@Body query: LaunchQuery): LaunchQueryResponse

    @GET("launches/{id}")
    suspend fun getLaunchById(@Path("id") id: String): LaunchDto
}