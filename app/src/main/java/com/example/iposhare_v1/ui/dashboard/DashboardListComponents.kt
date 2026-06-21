package com.example.iposhare_v1.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.example.iposhare_v1.ui.theme.IpoSuccess
import com.example.iposhare_v1.ui.theme.IpoWarning

private val Info = Color(0xFF2454A6)
private val InfoSoft = Color(0xFFE2EBFF)
private val SuccessSoft = Color(0xFFDFF4E5)
private val WarningSoft = Color(0xFFFFF0C8)

@Composable
internal fun SummaryStrip(
    openCount: Int,
    recentResultCount: Int,
    applicantCount: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 74.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.82f)),
    ) {
        Row {
            SummaryMetric("Open", openCount.toString(), "issues", Modifier.weight(1f))
            VerticalRule()
            SummaryMetric("Results", recentResultCount.toString(), "last 7 days", Modifier.weight(1f))
            VerticalRule()
            SummaryMetric(
                "Applicants",
                applicantCount.toString(),
                if (applicantCount == 0) "not set" else "saved",
                Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SummaryMetric(
    label: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 10.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
    ) {
        Text(label.uppercase(), style = DashEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            style = DashPillStyle.copy(fontSize = 16.sp, lineHeight = 20.sp),
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = caption,
            style = DashPillStyle.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun FeatureList(
    features: List<DashboardFeature>,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.82f)),
    ) {
        Column {
            features.forEachIndexed { index, feature ->
                if (index > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)),
                    )
                }
                FeatureRow(feature = feature)
            }
        }
    }
}

@Composable
private fun FeatureRow(feature: DashboardFeature) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 78.dp)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FeatureInitial(feature = feature)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(feature.title, style = DashFeatureTitleStyle, color = MaterialTheme.colorScheme.onBackground)
            Text(
                text = feature.description,
                style = DashBodyStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        StatusPill(text = feature.status, tone = feature.tone)
    }
}

@Composable
private fun FeatureInitial(feature: DashboardFeature) {
    val colors = when (feature.iconTone) {
        IconTone.Info -> InfoSoft to Info
        IconTone.Success -> SuccessSoft to IpoSuccess
        IconTone.Warning -> WarningSoft to IpoWarning
    }
    Surface(
        modifier = Modifier.size(38.dp),
        shape = CircleShape,
        color = colors.first,
        contentColor = colors.second,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(feature.iconRes),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun StatusPill(text: String, tone: PillTone) {
    val color = when (tone) {
        PillTone.Warning -> IpoWarning
        PillTone.Success -> IpoSuccess
        PillTone.Info -> Info
    }
    Surface(
        modifier = Modifier.defaultMinSize(minHeight = 24.dp),
        shape = CircleShape,
        color = Color.Transparent,
        contentColor = color,
        border = BorderStroke(1.dp, color),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            style = DashPillStyle,
        )
    }
}

@Composable
private fun VerticalRule() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(74.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)),
    )
}
