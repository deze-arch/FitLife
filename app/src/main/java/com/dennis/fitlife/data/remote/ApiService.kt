package com.dennis.fitlife.data.remote

import retrofit2.http.GET

data class FitnessTipDto(
    val title: String,
    val description: String
)

interface ApiService {
    @GET("tips")
    suspend fun getFitnessTips(): List<FitnessTipDto>
}
