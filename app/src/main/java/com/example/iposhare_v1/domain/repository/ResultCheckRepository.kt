package com.example.iposhare_v1.domain.repository

import com.example.iposhare_v1.domain.model.ResultCheckOutcome
import com.example.iposhare_v1.domain.model.ResultCheckRequest

interface ResultCheckRepository {
    suspend fun check(request: ResultCheckRequest): ResultCheckOutcome
}
