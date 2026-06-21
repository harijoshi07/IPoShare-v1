package com.example.iposhare_v1.ui.accounts

internal data class SavedApplicantUiModel(
    val id: String,
    val initials: String,
    val name: String,
    val dpName: String,
    val maskedMeroShareId: String,
    val badge: String,
    val needsUpdate: Boolean,
    val mpinValue: String,
)

internal val PreviewApplicants = listOf(
    SavedApplicantUiModel(
        id = "sarita",
        initials = "SA",
        name = "Sarita Adhikari",
        dpName = "NIMB Ace Capital Limited",
        maskedMeroShareId = "sa****45",
        badge = "Ready",
        needsUpdate = false,
        mpinValue = "MPIN protected",
    ),
    SavedApplicantUiModel(
        id = "rabin",
        initials = "RK",
        name = "Rabin Karki",
        dpName = "NIC Asia Capital",
        maskedMeroShareId = "rk****21",
        badge = "Update",
        needsUpdate = true,
        mpinValue = "Update MPIN",
    ),
    SavedApplicantUiModel(
        id = "prisha",
        initials = "PM",
        name = "Prisha Maharjan",
        dpName = "Nabil Invest",
        maskedMeroShareId = "pm****08",
        badge = "Ready",
        needsUpdate = false,
        mpinValue = "MPIN protected",
    ),
)
