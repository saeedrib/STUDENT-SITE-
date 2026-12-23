package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Announcement
import com.example.data.model.RegVerificationResult
import com.example.data.model.UpdateCategory
import com.example.ui.theme.AmberExam
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonFake
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.RoyalIndigoSoft
import com.example.ui.theme.SkyInfo
import com.example.ui.theme.SkySoft
import com.example.ui.theme.VioletNotice
import com.example.ui.theme.VioletSoft
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

data class CategoryVisual(
    val icon: ImageVector,
    val tint: Color,
    val container: Color,
    val label: String,
)

fun categoryVisual(category: UpdateCategory): CategoryVisual = when (category) {
    UpdateCategory.ANNOUNCEMENT -> CategoryVisual(
        icon = Icons.Rounded.Campaign,
        tint = RoyalIndigo,
        container = RoyalIndigoSoft,
        label = "Announcement",
    )
    UpdateCategory.NEWS -> CategoryVisual(
        icon = Icons.Rounded.Newspaper,
        tint = SkyInfo,
        container = SkySoft,
        label = "Latest News",
    )
    UpdateCategory.EXAM -> CategoryVisual(
        icon = Icons.Rounded.Quiz,
        tint = AmberExam,
        container = AmberSoft,
        label = "Exam Update",
    )
    UpdateCategory.TIMETABLE -> CategoryVisual(
        icon = Icons.Rounded.CalendarMonth,
        tint = EmeraldVerified,
        container = EmeraldSoft,
        label = "Timetable",
    )
    UpdateCategory.NOTICE -> CategoryVisual(
        icon = Icons.Rounded.NotificationsActive,
        tint = VioletNotice,
        container = VioletSoft,
        label = "Important Notice",
    )
}

fun formatPortalTimestamp(timestamp: Timestamp?): String {
    if (timestamp == null) return "Just now"
    return try {
        val sdf = SimpleDateFormat("dd MMM • h:mm a", Locale.getDefault())
        sdf.format(timestamp.toDate())
    } catch (_: Exception) {
        "Recently"
    }
}

@Composable
fun StatusPill(
    text: String,
    textColor: Color,
    containerColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun VerificationResultBanner(
    result: RegVerificationResult,
    modifier: Modifier = Modifier,
) {
    if (result is RegVerificationResult.Idle) return

    val meta = when (result) {
        is RegVerificationResult.Checking -> VerificationMeta(
            border = MaterialTheme.colorScheme.outlineVariant,
            bg = MaterialTheme.colorScheme.surfaceVariant,
            tint = MaterialTheme.colorScheme.primary,
            title = "Checking student number…",
            subtitle = "Matching against school registry and Nigerian formats.",
            icon = Icons.Rounded.VerifiedUser,
        )
        is RegVerificationResult.RealAvailable -> VerificationMeta(
            border = EmeraldVerified.copy(alpha = 0.45f),
            bg = EmeraldSoft,
            tint = EmeraldDark,
            title = "Official Student ID Verified",
            subtitle = "${result.entry.regNumber} is ready for registration.",
            icon = Icons.Rounded.CheckCircle,
            details = buildList {
                result.parsed?.schoolName?.takeIf { it.isNotBlank() }?.let { add("School" to it) }
                add("Department" to "${result.entry.departmentCode} • ${result.entry.level}")
                result.entry.expectedName.takeIf { it.isNotBlank() }?.let { add("Student" to it) }
                result.parsed?.admissionYear?.takeIf { it.isNotBlank() }?.let { add("Entry Year" to it) }
            },
        )
        is RegVerificationResult.RealRegistered -> VerificationMeta(
            border = RoyalIndigo.copy(alpha = 0.4f),
            bg = RoyalIndigoSoft,
            tint = RoyalIndigo,
            title = if (result.ownedByCurrentUser) "Linked to Your Account" else "Already Registered",
            subtitle = if (result.ownedByCurrentUser) {
                "${result.entry.regNumber} is already yours. Switch to Login to sign in."
            } else {
                "${result.entry.regNumber} is already linked to another student account."
            },
            icon = Icons.Rounded.VerifiedUser,
            details = listOf(
                "Institution" to result.entry.institutionType,
                "Department" to "${result.entry.departmentCode} • ${result.entry.level}",
            ),
        )
        is RegVerificationResult.FormatMatched -> VerificationMeta(
            border = SkyInfo.copy(alpha = 0.45f),
            bg = SkySoft,
            tint = Color(0xFF0369A1),
            title = "Valid Student Format",
            subtitle = "${result.formattedInput} is recognized. You can continue to register.",
            icon = Icons.Rounded.VerifiedUser,
            details = buildList {
                add("School" to result.parsed.schoolName)
                val deptLabel = listOfNotNull(
                    result.parsed.departmentCode.takeIf { it.isNotBlank() },
                    result.parsed.departmentHint.takeIf { it.isNotBlank() && it != result.parsed.departmentCode },
                ).joinToString(" • ")
                if (deptLabel.isNotBlank()) add("Department" to deptLabel)
                val entryLabel = listOfNotNull(
                    result.parsed.admissionYear.takeIf { it.isNotBlank() },
                    result.parsed.entryMode.takeIf { it.isNotBlank() },
                ).joinToString(" • ")
                if (entryLabel.isNotBlank()) add("Entry" to entryLabel)
                result.parsed.inferredLevel.takeIf { it.isNotBlank() }?.let { add("Current Level" to "$it (Auto)") }
            },
        )
        is RegVerificationResult.Blocked -> VerificationMeta(
            border = AmberExam.copy(alpha = 0.55f),
            bg = AmberSoft,
            tint = Color(0xFF92400E),
            title = "Account Suspended",
            subtitle = "${result.entry.regNumber} is currently suspended. Contact your department admin.",
            icon = Icons.Rounded.Block,
        )
        is RegVerificationResult.FakeNotFound -> VerificationMeta(
            border = CrimsonFake.copy(alpha = 0.5f),
            bg = CrimsonSoft,
            tint = CrimsonDark,
            title = "Unrecognized Reg Number",
            subtitle = "'${result.formattedInput}' doesn't match a known school format. Check for typos and try again.",
            icon = Icons.Rounded.GppBad,
        )
        is RegVerificationResult.InvalidFormat -> VerificationMeta(
            border = AmberExam.copy(alpha = 0.5f),
            bg = AmberSoft,
            tint = Color(0xFF92400E),
            title = "Check Format",
            subtitle = result.reason,
            icon = Icons.Rounded.WarningAmber,
        )
        is RegVerificationResult.Error -> VerificationMeta(
            border = CrimsonFake.copy(alpha = 0.4f),
            bg = CrimsonSoft,
            tint = CrimsonDark,
            title = "Could Not Verify",
            subtitle = result.message,
            icon = Icons.Rounded.Info,
        )
        RegVerificationResult.Idle -> return
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        color = meta.bg,
        border = BorderStroke(1.dp, meta.border),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (result is RegVerificationResult.Checking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = meta.tint,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(Color.White.copy(alpha = 0.72f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = meta.icon,
                            contentDescription = meta.title,
                            tint = meta.tint,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = meta.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = meta.tint,
                    )
                    Text(
                        text = meta.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF1E293B),
                    )
                }
            }

            if (meta.details.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.65f),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        meta.details.forEach { (label, value) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF475569),
                                    modifier = Modifier.width(82.dp),
                                )
                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color(0xFF0F172A),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class VerificationMeta(
    val border: Color,
    val bg: Color,
    val tint: Color,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val details: List<Pair<String, String>> = emptyList(),
)

@Composable
fun AnnouncementCard(
    item: Announcement,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visual = categoryVisual(UpdateCategory.fromRaw(item.category))
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (item.pinned) 1.5.dp else 1.dp,
            color = if (item.pinned) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (item.pinned) 2.dp else 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatusPill(
                        text = visual.label,
                        textColor = visual.tint,
                        containerColor = visual.container,
                        icon = visual.icon,
                    )
                    StatusPill(
                        text = if (item.departmentCode == "ALL") "All Depts" else item.departmentCode,
                        textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
                if (item.pinned) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = "Pinned update",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = item.body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            if (item.eventDateLabel.isNotBlank() || item.venue.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(10.dp),
                        )
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (item.eventDateLabel.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = item.eventDateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (item.venue.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = EmeraldVerified,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = item.venue,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${item.institutionType} • ${item.level}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = formatPortalTimestamp(item.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector = Icons.Rounded.Description,
    title: String,
    message: String,
    action: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            if (action != null) {
                Spacer(modifier = Modifier.height(4.dp))
                action()
            }
        }
    }
}

data class StatBarEntry(
    val label: String,
    val count: Int,
    val highlight: Boolean = false,
)

@Composable
fun RegistrationStatsChart(
    bars: List<StatBarEntry>,
    modifier: Modifier = Modifier,
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val secondaryColor = EmeraldVerified
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val maxVal = (bars.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp),
        ) {
            if (bars.isEmpty()) return@Canvas
            val count = bars.size
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.46f).coerceAtMost(42.dp.toPx())
            val maxBarHeight = size.height - 8.dp.toPx()

            bars.forEachIndexed { idx, entry ->
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 4.dp.toPx()),
                    size = Size(barWidth, maxBarHeight),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                )
                val ratio = entry.count.toFloat() / maxVal.toFloat()
                val h = (maxBarHeight * ratio).coerceAtLeast(if (entry.count > 0) 10.dp.toPx() else 0f)
                if (h > 0f) {
                    drawRoundRect(
                        color = if (entry.highlight) secondaryColor else activeColor,
                        topLeft = Offset(left, 4.dp.toPx() + (maxBarHeight - h)),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            bars.forEach { entry ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = entry.count.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = entry.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun RegCodeChip(
    regNumber: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Text(
            text = regNumber,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.2.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
