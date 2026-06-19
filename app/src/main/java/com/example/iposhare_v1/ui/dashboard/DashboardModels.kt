package com.example.iposhare_v1.ui.dashboard

internal val DashboardFeatures = listOf(
    DashboardFeature(
        title = "Issues",
        description = "Apply to open IPOs and review upcoming issues.",
        status = "2 open",
        iconTone = IconTone.Info,
        tone = PillTone.Warning,
    ),
    DashboardFeature(
        title = "Results",
        description = "Check published results by BOID.",
        status = "1 new",
        iconTone = IconTone.Success,
        tone = PillTone.Success,
    ),
    DashboardFeature(
        title = "Add MeroShare",
        description = "Save credentials for faster apply and checks.",
        status = "Setup",
        iconTone = IconTone.Warning,
        tone = PillTone.Info,
    ),
)

internal data class DashboardFeature(
    val title: String,
    val description: String,
    val status: String,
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
