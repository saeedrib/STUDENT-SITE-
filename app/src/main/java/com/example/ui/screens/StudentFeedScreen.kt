package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Announcement
import com.example.data.model.Department
import com.example.data.model.StudentRecord
import com.example.data.model.UiState
import com.example.data.model.UpdateCategory
import com.example.ui.components.AnnouncementCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.categoryVisual
import com.example.ui.components.formatPortalTimestamp
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.RoyalIndigo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentFeedScreen(
    announcementsState: UiState<List<Announcement>>,
    departments: List<Department>,
    activeStudent: StudentRecord?,
    selectedCategory: UpdateCategory?,
    selectedDeptCode: String,
    isAdmin: Boolean,
    onSelectCategory: (UpdateCategory?) -> Unit,
    onSelectDept: (String) -> Unit,
    onNavigateToVerify: () -> Unit,
    onNavigateToAdmin: () -> Unit,
) {
    var detailItem by remember { mutableStateOf<Announcement?>(null) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Hero campus banner inspired by clean university portals
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(24.dp)),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_campus_banner_1797645728235),
                        contentDescription = "University campus hero banner",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x550F172A),
                                        Color(0xDD14205B),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusPill(
                                text = if (activeStudent != null) "Verified • ${activeStudent.regNumber}" else "Department Updates",
                                textColor = Color.White,
                                containerColor = EmeraldVerified.copy(alpha = 0.9f),
                                icon = Icons.Rounded.VerifiedUser,
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onNavigateToVerify)
                                    .testTag("feed_quick_verify_button"),
                            ) {
                                Text(
                                    text = "Check ID",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (activeStudent != null) {
                                    "Hello, ${activeStudent.fullName.substringBefore(" ")}"
                                } else {
                                    "Campus News & Notices"
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (activeStudent != null) {
                                    "${activeStudent.departmentCode} • ${activeStudent.level} • ${activeStudent.institutionType}"
                                } else {
                                    "Announcements, latest news, exam updates & timetables"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                            )
                        }
                    }
                }
            }

            // Category Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("All Updates") },
                        modifier = Modifier.testTag("filter_cat_all"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalIndigo,
                            selectedLabelColor = Color.White,
                        ),
                    )
                    UpdateCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { onSelectCategory(if (selectedCategory == cat) null else cat) },
                            label = { Text(cat.label) },
                            modifier = Modifier.testTag("filter_cat_${cat.rawValue.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalIndigo,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }
            }

            // Department Chips
            if (departments.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = selectedDeptCode == "ALL",
                            onClick = { onSelectDept("ALL") },
                            label = { Text("All Depts") },
                        )
                        departments.forEach { dept ->
                            FilterChip(
                                selected = selectedDeptCode == dept.code,
                                onClick = { onSelectDept(dept.code) },
                                label = { Text("${dept.code} • ${dept.name}") },
                            )
                        }
                    }
                }
            }

            when (announcementsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Campaign,
                            title = "Could not load updates",
                            message = announcementsState.message,
                        )
                    }
                }
                is UiState.Success -> {
                    val filtered = announcementsState.data.filter { item ->
                        val catMatch = selectedCategory == null || UpdateCategory.fromRaw(item.category) == selectedCategory
                        val deptMatch = selectedDeptCode == "ALL" ||
                            item.departmentCode == "ALL" ||
                            item.departmentCode.equals(selectedDeptCode, ignoreCase = true)
                        catMatch && deptMatch
                    }

                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Campaign,
                                title = "No department updates yet",
                                message = if (isAdmin) {
                                    "Open the Admin Dashboard to load starter school data or post your first announcement."
                                } else {
                                    "Announcements, exams, timetables, and notices will appear here once posted by your department admin."
                                },
                                action = if (isAdmin) {
                                    {
                                        Button(
                                            onClick = onNavigateToAdmin,
                                            modifier = Modifier.testTag("empty_feed_admin_button"),
                                        ) {
                                            Text("Open Admin Dashboard")
                                        }
                                    }
                                } else {
                                    null
                                },
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { announcement ->
                            AnnouncementCard(
                                item = announcement,
                                onClick = { detailItem = announcement },
                                modifier = Modifier.testTag("announcement_card_${announcement.id}"),
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    val currentDetail = detailItem
    if (currentDetail != null) {
        val visual = categoryVisual(UpdateCategory.fromRaw(currentDetail.category))
        ModalBottomSheet(
            onDismissRequest = { detailItem = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusPill(
                        text = visual.label,
                        textColor = visual.tint,
                        containerColor = visual.container,
                        icon = visual.icon,
                    )
                    IconButton(onClick = { detailItem = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close update details")
                    }
                }

                Text(
                    text = currentDetail.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text = "${currentDetail.institutionType} • ${if (currentDetail.departmentCode == "ALL") "All Departments" else currentDetail.departmentCode} • ${currentDetail.level}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )

                if (currentDetail.eventDateLabel.isNotBlank() || currentDetail.venue.isNotBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldSoft,
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (currentDetail.eventDateLabel.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(18.dp))
                                    Text(currentDetail.eventDateLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            if (currentDetail.venue.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(18.dp))
                                    Text(currentDetail.venue, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                Text(
                    text = currentDetail.body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        Text(currentDetail.authorName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(formatPortalTimestamp(currentDetail.createdAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
