package com.alanturing.dgwalker.core.data.remote

import com.alanturing.dgwalker.core.data.remote.dto.ApiResponse
import com.alanturing.dgwalker.core.data.remote.dto.DigimonRemoteDto
import retrofit2.Response
import retrofit2.http.GET

interface DigimonApiService {
    @GET("digimons/mine")
    suspend fun getDigimons(): Response<ApiResponse<List<DigimonRemoteDto>>>
}
