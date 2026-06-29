package com.example.iposhare_v1.data.remote.meroshare

import kotlinx.serialization.Serializable

@Serializable
internal class MeroShareAuthRequest(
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
internal class MeroShareOwnDetailDto(
    val id: Long? = null,
    val name: String? = null,
    val clientCode: String? = null,
    val boid: String? = null,
    val demat: String? = null,
)
