package com.example.iposhare_v1.ui.results

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iposhare_v1.R
import com.example.iposhare_v1.ui.theme.IpoPrimaryContainer

@Composable
internal fun SavedAccountsContent(
    result: ResultIssue,
    accounts: List<SavedBoidAccount>,
    selectedAccountIds: Set<String>,
    onAccountToggle: (String) -> Unit,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        SavedAccountsHeader(
            title = if (accounts.size == 1) "Check result" else "Check saved accounts",
            subtitle = result.company,
            onCloseClick = onCloseClick,
        )
        Column(
            modifier = Modifier.padding(top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            accounts.forEach { account ->
                SavedAccountRow(
                    account = account,
                    selected = account.id in selectedAccountIds,
                    singleAccount = accounts.size == 1,
                    onClick = { onAccountToggle(account.id) },
                )
            }
        }
        ResultSourceRow(
            title = "Issue manager • No captcha",
            body = if (accounts.size == 1) {
                "Default source for saved-account checking."
            } else {
                "${selectedAccountIds.size} accounts selected for this issue."
            },
        )
        SheetActions(
            primaryText = if (selectedAccountIds.size == 1) {
                "Check result"
            } else {
                "Check ${selectedAccountIds.size} accounts"
            },
            secondaryText = "Enter another BOID",
            onPrimaryClick = onPrimaryClick,
            onSecondaryClick = onSecondaryClick,
            primaryEnabled = selectedAccountIds.isNotEmpty(),
        )
    }
}

@Composable
private fun SavedAccountsHeader(
    title: String,
    subtitle: String,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = ResultsCompanyStyle.copy(fontSize = 20.sp, lineHeight = 26.sp),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = subtitle,
                modifier = Modifier.padding(top = 3.dp),
                style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        ResultSheetCloseButton(onClick = onCloseClick)
    }
}

@Composable
private fun SavedAccountRow(
    account: SavedBoidAccount,
    selected: Boolean,
    singleAccount: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) IpoPrimaryContainer.copy(alpha = 0.34f) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = IpoPrimaryContainer,
                contentColor = Color(0xFF003731),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = account.avatar,
                        style = ResultsPillStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "BOID ending ${account.ending}",
                    style = ResultsBodyStyle.copy(fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = if (singleAccount) "Saved on this device" else "Selected for this issue",
                    modifier = Modifier.padding(top = 2.dp),
                    style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                modifier = Modifier.size(28.dp),
                shape = CircleShape,
                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                if (selected) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = "Selected",
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ResultSourceRow(
    title: String,
    body: String,
    warning: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape = CircleShape,
            color = if (warning) MaterialTheme.colorScheme.errorContainer else IpoPrimaryContainer,
            contentColor = if (warning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(if (warning) R.drawable.ic_warning else R.drawable.ic_result_check),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = ResultsBodyStyle.copy(fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = body,
                modifier = Modifier.padding(top = 2.dp),
                style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
