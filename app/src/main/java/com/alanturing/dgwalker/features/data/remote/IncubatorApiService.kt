package com.alanturing.dgwalker.features.data.remote

import com.alanturing.dgwalker.features.data.remote.dto.ApiResponse
import com.alanturing.dgwalker.features.data.remote.dto.ContributeStepsRequestDto
import com.alanturing.dgwalker.features.data.remote.dto.HatchEggRequestDto
import com.alanturing.dgwalker.features.data.remote.dto.HatchResultRemoteDto
import com.alanturing.dgwalker.features.data.remote.dto.IncubatorStateRemoteDto
import com.alanturing.dgwalker.features.data.remote.dto.PlaceEggRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface IncubatorApiService {
    @GET("incubator")
    suspend fun getIncubatorState(): Response<ApiResponse<IncubatorStateRemoteDto>>

    @POST("incubator/place")
    suspend fun placeEgg(@Body body: PlaceEggRequestDto): Response<ApiResponse<IncubatorStateRemoteDto>>

    @POST("incubator/steps")
    suspend fun contributeSteps(@Body body: ContributeStepsRequestDto): Response<ApiResponse<IncubatorStateRemoteDto>>

    @POST("incubator/hatch")
    suspend fun hatchEgg(@Body body: HatchEggRequestDto): Response<ApiResponse<HatchResultRemoteDto>>
}
