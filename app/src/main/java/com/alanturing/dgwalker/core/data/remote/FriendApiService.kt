package com.alanturing.dgwalker.core.data.remote

import com.alanturing.dgwalker.core.data.remote.dto.ApiResponse
import com.alanturing.dgwalker.core.data.remote.dto.FriendProfileRemoteDto
import com.alanturing.dgwalker.core.data.remote.dto.FriendRequestsListRemoteDto
import com.alanturing.dgwalker.core.data.remote.dto.FriendshipActionRemoteDto
import com.alanturing.dgwalker.core.data.remote.dto.SendFriendRequestBodyDto
import com.alanturing.dgwalker.core.data.remote.dto.TrainerSearchRemoteDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface FriendApiService {
    @GET("friends")
    suspend fun getMyFriends(): Response<ApiResponse<List<FriendProfileRemoteDto>>>

    @GET("friends/requests")
    suspend fun getPendingRequests(): Response<ApiResponse<FriendRequestsListRemoteDto>>

    @GET("friends/search")
    suspend fun searchTrainers(@Query("q") query: String): Response<ApiResponse<List<TrainerSearchRemoteDto>>>

    @POST("friends/request")
    suspend fun sendFriendRequest(@Body body: SendFriendRequestBodyDto): Response<ApiResponse<FriendshipActionRemoteDto>>

    @POST("friends/requests/{id}/accept")
    suspend fun acceptRequest(@Path("id") requestId: String): Response<ApiResponse<FriendshipActionRemoteDto>>

    @POST("friends/requests/{id}/reject")
    suspend fun rejectRequest(@Path("id") requestId: String): Response<ApiResponse<FriendshipActionRemoteDto>>

    @DELETE("friends/{friendId}")
    suspend fun removeFriend(@Path("friendId") friendId: String): Response<ApiResponse<Unit>>
}
