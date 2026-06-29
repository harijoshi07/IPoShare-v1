package com.example.iposhare_v1.data.remote.meroshare

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive

@Serializable
internal class MeroShareApplicationSearchRequest(
    val filterFieldParams: List<MeroShareApplicationFieldFilter>,
    val page: Int,
    val size: Int,
    val searchRoleViewConstants: String,
    val filterDateParams: List<MeroShareApplicationDateFilter>,
)

@Serializable
internal class MeroShareApplicationFieldFilter(
    val key: String,
    val alias: String,
)

@Serializable
internal class MeroShareApplicationDateFilter(
    val key: String,
    val condition: String,
    val alias: String,
    val value: String,
)

@Serializable
internal data class MeroShareApplicationSearchResponseDto(
    val `object`: List<MeroShareApplicationSummaryDto>? = null,
    val totalCount: Int? = null,
)

@Serializable
internal data class MeroShareApplicationSummaryDto(
    val applicantFormId: Long? = null,
    val companyShareId: Long? = null,
    val companyName: String? = null,
    val scrip: String? = null,
    val shareGroupName: String? = null,
    val shareTypeName: String? = null,
    val subGroup: String? = null,
    val statusName: String? = null,
)

@Serializable
internal data class MeroShareApplicationDetailDto(
    val applicantFormId: Long? = null,
    val companyShareId: Long? = null,
    val appliedDate: String? = null,
    val maxIssueCloseDate: String? = null,
    val appliedKitta: Long? = null,
    val receivedKitta: Long? = null,
    val amount: JsonPrimitive? = null,
    val accountTypeName: String? = null,
    val registeredBranchName: String? = null,
    val action: String? = null,
    val stageName: String? = null,
    val statusName: String? = null,
    val statusDescription: String? = null,
    val suspectStatusName: String? = null,
    val meroshareRemark: String? = null,
    val reasonOrRemark: String? = null,
    val reason: String? = null,
    val remarks: String? = null,
)

internal fun applicationSearchRequest(
    page: Int,
    role: String,
): MeroShareApplicationSearchRequest = MeroShareApplicationSearchRequest(
    filterFieldParams = listOf(
        MeroShareApplicationFieldFilter(
            key = "companyShare.companyIssue.companyISIN.script",
            alias = "Scrip",
        ),
        MeroShareApplicationFieldFilter(
            key = "companyShare.companyIssue.companyISIN.company.name",
            alias = "Company Name",
        ),
    ),
    page = page,
    size = MERO_SHARE_PAGE_SIZE,
    searchRoleViewConstants = role,
    filterDateParams = listOf(
        MeroShareApplicationDateFilter(
            key = "appliedDate",
            condition = "",
            alias = "",
            value = "",
        ),
        MeroShareApplicationDateFilter(
            key = "appliedDate",
            condition = "",
            alias = "",
            value = "",
        ),
    ),
)

internal fun MeroShareRemoteResult<MeroShareApplicationDetailDto>.requireApplicationId(
    expectedId: Long,
): MeroShareRemoteResult<MeroShareApplicationDetailDto> = when (this) {
    is MeroShareRemoteResult.Success -> {
        if (value.applicantFormId == expectedId) this else MeroShareRemoteResult.InvalidResponse
    }
    MeroShareRemoteResult.AuthenticationExpired -> this
    MeroShareRemoteResult.NotFound -> this
    MeroShareRemoteResult.NetworkFailure -> this
    is MeroShareRemoteResult.HttpFailure -> this
    MeroShareRemoteResult.InvalidResponse -> this
}
