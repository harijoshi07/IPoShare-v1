package com.example.iposhare_v1.data.remote.globalime

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
internal data class GlobalImeCompanyResponse(
    val status: String? = null,
    val data: List<GlobalImeCompanyDto>? = null,
)

@Serializable
internal data class GlobalImeCompanyDto(
    val id: Long? = null,
    val slug: String? = null,
    val name: String? = null,
    val type: String? = null,
)

@Serializable
internal data class GlobalImeResultRequest(
    @SerialName("company_id")
    val companyId: Long,
    val boid: String,
)

@Serializable
internal data class GlobalImeResultResponse(
    val status: String? = null,
    val message: String? = null,
    val data: List<GlobalImeAllotmentDto>? = null,
)

@Serializable
internal data class GlobalImeAllotmentDto(
    val boid: JsonElement? = null,
    @SerialName("app_no")
    val applicationNumber: JsonElement? = null,
    @SerialName("allotted_kitta")
    val allottedKitta: JsonElement? = null,
)
