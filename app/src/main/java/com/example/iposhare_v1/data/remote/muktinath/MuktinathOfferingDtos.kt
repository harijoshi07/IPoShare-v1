package com.example.iposhare_v1.data.remote.muktinath

import kotlinx.serialization.Serializable

@Serializable
internal data class MuktinathOfferingDto(
    val id: Long,
    val name: String,
)

internal data class MuktinathOffering(
    val id: Long,
    val name: String,
)
