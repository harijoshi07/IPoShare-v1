package com.example.iposhare_v1.data.remote.muktinath

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
internal data class MuktinathResultResponse(
    val error: Boolean? = null,
    val data: MuktinathResultData? = null,
)

@Serializable
internal data class MuktinathResultData(
    val allotted: Boolean? = null,
    @SerialName("allotment_detail")
    val allotmentDetail: MuktinathAllotmentDetail? = null,
)

@Serializable
internal data class MuktinathAllotmentDetail(
    @SerialName("alloted_kitta")
    val allottedQuantity: JsonElement? = null,
)
