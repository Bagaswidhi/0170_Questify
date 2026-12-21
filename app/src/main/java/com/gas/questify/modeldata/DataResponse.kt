package com.gas.questify.modeldata

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive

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

/**
 * Menangani angka desimal dari PostgreSQL (String "100.00") maupun Number JS (100.0).
 */
object FlexibleDoubleSerializer : KSerializer<Double> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleDouble", PrimitiveKind.DOUBLE)

    override fun deserialize(decoder: Decoder): Double {
        return if (decoder is JsonDecoder) {
            val element = decoder.decodeJsonElement()
            if (element is JsonPrimitive) element.content.toDoubleOrNull() ?: 0.0 else 0.0
        } else {
            decoder.decodeDouble()
        }
    }

    override fun serialize(encoder: Encoder, value: Double) {
        encoder.encodeDouble(value)
    }
}

/**
 * Menangani BIGINT PostgreSQL seperti ukuran_file (String "245760") maupun Number.
 */
object FlexibleLongSerializer : KSerializer<Long> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleLong", PrimitiveKind.LONG)

    override fun deserialize(decoder: Decoder): Long {
        return if (decoder is JsonDecoder) {
            val element = decoder.decodeJsonElement()
            if (element is JsonPrimitive) element.content.toLongOrNull() ?: 0L else 0L
        } else {
            decoder.decodeLong()
        }
    }

    override fun serialize(encoder: Encoder, value: Long) {
        encoder.encodeLong(value)
    }
}