package com.example.iposhare_v1.data.remote.sharesansar

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ShareSansarIssueResponse(
    val draw: Int,
    val recordsTotal: Int,
    val recordsFiltered: Int,
    val data: List<ShareSansarIssueDto>,
)

@Serializable
internal data class ShareSansarIssueDto(
    @SerialName("companyid")
    val companyId: Long,
    val company: ShareSansarCompanyDto,
    val status: Int,
    @SerialName("displayable_share_type")
    val displayableShareType: String,
    @SerialName("opening_date")
    val openingDate: String?,
    @SerialName("closing_date")
    val closingDate: String?,
    @SerialName("final_date")
    val finalDate: String?,
    @SerialName("issue_manager")
    val issueManager: String,
    @SerialName("issue_price")
    val issuePrice: String,
    @SerialName("total_units")
    val totalUnits: String,
    @SerialName("announcement_link")
    val announcementLink: String?,
)

@Serializable
internal data class ShareSansarCompanyDto(
    val id: Long,
    val symbol: String,
    @SerialName("companyname")
    val companyName: String,
)
