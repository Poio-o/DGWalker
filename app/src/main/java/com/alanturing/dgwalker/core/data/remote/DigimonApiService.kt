package com.alanturing.dgwalker.core.data.remote

import com.alanturing.dgwalker.core.data.remote.dto.ApiResponse
import com.alanturing.dgwalker.core.data.remote.dto.DigimonRemoteDto
import com.alanturing.dgwalker.core.data.remote.dto.FeedRequestDto
import com.alanturing.dgwalker.core.data.remote.dto.FeedResponseDto
import com.alanturing.dgwalker.core.data.remote.dto.UpdateDigimonRequestDto
import com.alanturing.dgwalker.core.data.remote.dto.UpdateDigimonResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface DigimonApiService {
    @GET("digimons/mine")
    suspend fun getDigimons(): Response<ApiResponse<List<DigimonRemoteDto>>>

    @PATCH("digimons/{id}")
    suspend fun updateDigimon(
        @Path("id") id: String,
        @Body body: UpdateDigimonRequestDto
    ): Response<ApiResponse<UpdateDigimonResponseDto>>

    @POST("digimons/{id}/feed")
    suspend fun feedDigimon(
        @Path("id") digimonId: String,
        @Body request: FeedRequestDto
    ): Response<ApiResponse<FeedResponseDto>>
}
