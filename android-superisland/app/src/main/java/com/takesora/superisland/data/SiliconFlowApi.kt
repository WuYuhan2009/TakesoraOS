package com.takesora.superisland.data

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

data class SiliconFlowRequest(
    val model: String,
    val prompt: String,
    val imageBase64: String? = null
)

data class SiliconFlowResponse(
    val text: String
)

interface SiliconFlowApi {
    @POST("/v1/vision/recognize")
    suspend fun recognize(
        @Header("Authorization") auth: String,
        @Body request: SiliconFlowRequest
    ): SiliconFlowResponse
}
