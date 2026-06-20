package com.example.iposhare_v1.domain.model

data class SavedBoid(
    val id: String,
    val value: String,
    val label: String?,
    val createdAtEpochMillis: Long,
)
