package com.example.iposhare_v1.data.local.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "public_issues")
internal data class PublicIssueEntity(
    @PrimaryKey
    @ColumnInfo(name = "provider_id")
    val providerId: String,
    @ColumnInfo(name = "company_name")
    val companyName: String,
    val symbol: String,
    val status: String,
    val type: String,
    @ColumnInfo(name = "result_availability")
    val resultAvailability: String,
    @ColumnInfo(name = "opening_date")
    val openingDate: String?,
    @ColumnInfo(name = "closing_date")
    val closingDate: String?,
    @ColumnInfo(name = "final_date")
    val finalDate: String?,
    @ColumnInfo(name = "issue_manager")
    val issueManager: String?,
    @ColumnInfo(name = "price_per_unit")
    val pricePerUnit: Double?,
    val units: Long?,
    @ColumnInfo(name = "announcement_url")
    val announcementUrl: String?,
)
