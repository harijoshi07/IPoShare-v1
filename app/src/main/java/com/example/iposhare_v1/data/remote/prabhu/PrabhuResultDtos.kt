package com.example.iposhare_v1.data.remote.prabhu

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
internal data class PrabhuCompanyResponse(
    val status: Int? = null,
    val data: PrabhuCompanyData? = null,
)

@Serializable
internal data class PrabhuCompanyData(
    val companyList: List<PrabhuCompanyDto>? = null,
)

@Serializable
internal data class PrabhuCompanyDto(
    val companyCode: String? = null,
)

@Serializable
internal data class PrabhuResultResponse(
    val status: Int? = null,
    val data: PrabhuResultData? = null,
)

@Serializable
internal data class PrabhuResultData(
    val allotmentList: List<PrabhuAllotmentDto>? = null,
)

@Serializable
internal data class PrabhuAllotmentDto(
    val boid: String? = null,
    val companyCode: String? = null,
    val qty: JsonElement? = null,
)
