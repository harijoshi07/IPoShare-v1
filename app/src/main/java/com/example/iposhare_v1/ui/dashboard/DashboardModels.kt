package com.example.iposhare_v1.ui.dashboard

import androidx.annotation.DrawableRes
import com.example.iposhare_v1.R

internal val DashboardFeatures = listOf(
    DashboardFeature(
        title = "Issues",
        description = "Apply to open IPOs and review upcoming issues.",
        status = "2 open",
        iconRes = R.drawable.ic_issue,
        iconTone = IconTone.Info,
        tone = PillTone.Warning,
    ),
    DashboardFeature(
        title = "Results",
        description = "Check published results by BOID.",
        status = "1 new",
        iconRes = R.drawable.ic_result_check,
        iconTone = IconTone.Success,
        tone = PillTone.Success,
    ),
    DashboardFeature(
        title = "Add MeroShare",
        description = "Save credentials for faster apply and checks.",
        status = "Setup",
        iconRes = R.drawable.ic_account_card,
        iconTone = IconTone.Warning,
        tone = PillTone.Info,
    ),
)

internal data class DashboardFeature(
    val title: String,
    val description: String,
    val status: String,
    @DrawableRes val iconRes: Int,
    val iconTone: IconTone,
    val tone: PillTone,
)

internal enum class IconTone {
    Info,
    Success,
    Warning,
}

internal enum class PillTone {
    Warning,
    Success,
    Info,
}
