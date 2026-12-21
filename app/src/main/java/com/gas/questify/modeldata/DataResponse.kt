package com.gas.questify.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BaseResponse(
    @SerialName("status") val status: String = "",
    @SerialName("message") val message: String = ""
)

@Serializable
data class ApiResponse<T>(
    @SerialName("status") val status: String = "",
    @SerialName("message") val message: String = "",
    @SerialName("data") val data: T? = null
)

@Serializable
data class ApiListResponse<T>(
    @SerialName("status") val status: String = "",
    @SerialName("message") val message: String = "",
    @SerialName("total") val total: Int = 0,
    @SerialName("data") val data: List<T> = emptyList()
)

@Serializable
data class ErrorResponse(
    @SerialName("status") val status: String = "error",
    @SerialName("message") val message: String = ""
)