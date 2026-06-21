package com.example.iposhare_v1.data.remote.meroshare

import kotlinx.serialization.Serializable

@Serializable
internal data class MeroShareAuthRequest(
    val clientId: Int,
    val username: String,
    val password: String,
)

@Serializable
internal data class MeroShareCapitalDto(
    val id: Int,
    val code: String,
    val name: String,
)

@Serializable
internal data class MeroShareOwnDetailDto(
    val name: String? = null,
)
