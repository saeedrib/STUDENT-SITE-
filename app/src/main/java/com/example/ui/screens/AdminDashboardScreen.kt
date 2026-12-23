package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Domain
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AccountStatus
import com.example.data.model.Announcement
import com.example.data.model.AppUpdateInfo
import com.example.data.model.Department
import com.example.data.model.RegPatternRule
import com.example.data.model.RegistryEntry
import com.example.data.model.RegistryStatus
import com.example.data.model.StudentRecord
import com.example.data.model.UiState
import com.example.data.model.UpdateCategory
import com.example.data.model.WithdrawalRequest
import com.example.data.model.WithdrawalStatus
import com.example.ui.components.AdminAppUpdateCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.RegCodeChip
import com.example.ui.components.RegistrationStatsChart
import com.example.ui.components.StatBarEntry
import com.example.ui.components.StatusPill
import com.example.ui.components.categoryVisual
import com.example.ui.theme.AmberExam
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CrimsonFake
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.RoyalIndigoSoft
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.VerifiedBlue
import com.example.ui.theme.VerifiedBlueSoft

@Composable
fun AdminDashboardScreen(
    departmentsState: UiState<List<Department>>,
    registryState: UiState<List<RegistryEntry>>,
    studentsState: UiState<List<StudentRecord>>,
    announcementsState: UiState<List<Announcement>>,
    patternsState: UiState<List<RegPatternRule>>,
    isBusy: Boolean,
    adminName: String,
    onLoadStarterData: () -> Unit,
    onAddSingleReg: (String, String, String, String, String) -> Unit,
    onAddBatchReg: (String, Int, Int, Int, String, String, String) -> Unit,
    onSetRegistryStatus: (String, RegistryStatus) -> Unit,
    onSetStudentStatus: (String, AccountStatus) -> Unit,
    onSaveAnnouncement: (String?, String, String, UpdateCategory, String, String, String, Boolean, Boolean, String, String) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onSaveDepartment: (String?, String, String, String, String, String, Boolean) -> Unit,
    onToggleDepartmentActive: (String, Boolean) -> Unit,
    onDeleteDepartment: (String) -> Unit,
    onSavePattern: (String, String, String, String, String) -> Unit,
    onDeletePattern: (String) -> Unit,
    withdrawalsState: UiState<List<WithdrawalRequest>> = UiState.Loading,
    onUpdateWithdrawalStatus: (reqId: String, status: WithdrawalStatus, adminNote: String) -> Unit = { _, _, _ -> },
    appUpdateInfo: AppUpdateInfo? = null,
    onPublishAppUpdate: (versionCode: Long, versionName: String, downloadUrl: String, releaseNotes: String, forceUpdate: Boolean) -> Unit = { _, _, _, _, _ -> },
) {
    val departments = (departmentsState as? UiState.Success)?.data.orEmpty()
    val registry = (registryState as? UiState.Success)?.data.orEmpty()
    val students = (studentsState as? UiState.Success)?.data.orEmpty()
    val announcements = (announcementsState as? UiState.Success)?.data.orEmpty()
    val patterns = (patternsState as? UiState.Success)?.data.orEmpty()
    val withdrawals = (withdrawalsState as? UiState.Success)?.data.orEmpty()
    val pendingPayoutCount = withdrawals.count { WithdrawalStatus.fromRaw(it.status) == WithdrawalStatus.PENDING }

    var sectionTab by remember { mutableIntStateOf(0) } // 0=Overview, 1=Registry, 2=Formats, 3=Updates, 4=Depts, 5=Payouts
    var registryQuery by remember { mutableStateOf("") }

    var showAddRegDialog by remember { mutableStateOf(false) }
    var showAnnouncementDialog by remember { mutableStateOf(false) }
    var editingAnnouncement by remember { mutableStateOf<Announcement?>(null) }
    var showDeptDialog by remember { mutableStateOf(false) }
    var editingDept by remember { mutableStateOf<Department?>(null) }
    var showPatternDialog by remember { mutableStateOf(false) }

    val blockedCount = registry.count { RegistryStatus.fromRaw(it.registryStatus) == RegistryStatus.BLOCKED }
    val chartBars = remember(departments, registry) {
        if (departments.isEmpty()) {
            listOf(
                StatBarEntry("CSC", 0),
                StatBarEntry("ENG", 0),
                StatBarEntry("ACC", 0),
                StatBarEntry("EDU", 0),
            )
        } else {
            departments.take(5).mapIndexed { idx, d ->
                StatBarEntry(
                    label = d.code,
                    count = registry.count { it.departmentCode.equals(d.code, ignoreCase = true) },
                    highlight = idx == 0,
                )
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Admin Executive Header Card inspired by NEDSIS screenshot
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceSubtle,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_admin_hero_1797645728078),
                            contentDescription = "Admin analytics dashboard illustration",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(156.dp),
                            contentScale = ContentScale.Crop,
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.64f)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            StatusPill(
                                text = "Admin Console",
                                textColor = RoyalIndigo,
                                containerColor = Color.White,
                            )
                            Text(
                                text = "Hi, ${adminName.substringBefore(" ").ifBlank { "Admin" }}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color(0xFF0F172A),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${registry.size} official IDs • ${students.size} registered • $blockedCount blocked",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF334155),
                            )
                        }
                    }
                }
            }

            // Section Switcher
            item {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    val tabs = listOf("Overview", "Registry", "Formats", "Updates", "Depts", "Payouts")
                    tabs.forEachIndexed { idx, label ->
                        val displayLabel = if (label == "Payouts" && pendingPayoutCount > 0) {
                            "Payouts ($pendingPayoutCount)"
                        } else label
                        SegmentedButton(
                            selected = sectionTab == idx,
                            onClick = { sectionTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                            modifier = Modifier.testTag("admin_tab_${label.lowercase()}"),
                        ) {
                            Text(displayLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            when (sectionTab) {
                0 -> {
                    // KPI Summary Strip
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            KpiCard("Official IDs", registry.size.toString(), RoyalIndigo, Modifier.weight(1f))
                            KpiCard("Students", students.size.toString(), EmeraldVerified, Modifier.weight(1f))
                            KpiCard("Blocked", blockedCount.toString(), CrimsonFake, Modifier.weight(1f))
                            KpiCard("Updates", announcements.size.toString(), AmberExam, Modifier.weight(1f))
                        }
                    }

                    // 2x2 Pastel Quick Access Tiles (NEDSIS-inspired)
                    item {
                        Text(
                            text = "Quick Actions",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            QuickActionTile(
                                title = "Add Reg IDs",
                                subtitle = "Single or batch",
                                icon = Icons.Rounded.PersonAdd,
                                iconTint = RoyalIndigo,
                                bg = RoyalIndigoSoft,
                                modifier = Modifier.weight(1f).testTag("admin_quick_add_reg"),
                                onClick = { showAddRegDialog = true },
                            )
                            QuickActionTile(
                                title = "Post Update",
                                subtitle = "Exam, news, notice",
                                icon = Icons.Rounded.Campaign,
                                iconTint = EmeraldVerified,
                                bg = EmeraldSoft,
                                modifier = Modifier.weight(1f).testTag("admin_quick_post_update"),
                                onClick = {
                                    editingAnnouncement = null
                                    showAnnouncementDialog = true
                                },
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            QuickActionTile(
                                title = "Departments",
                                subtitle = "${departments.size} configured",
                                icon = Icons.Rounded.Domain,
                                iconTint = AmberExam,
                                bg = AmberSoft,
                                modifier = Modifier.weight(1f).testTag("admin_quick_departments"),
                                onClick = {
                                    editingDept = null
                                    showDeptDialog = true
                                },
                            )
                            QuickActionTile(
                                title = "Block / Audit",
                                subtitle = "$blockedCount suspended",
                                icon = Icons.Rounded.Block,
                                iconTint = CrimsonFake,
                                bg = CrimsonSoft,
                                modifier = Modifier.weight(1f).testTag("admin_quick_block"),
                                onClick = { sectionTab = 1 },
                            )
                        }
                    }

                    // Starter Data Bootstrapper (real Firestore writes on explicit admin tap)
                    if (registry.isEmpty() || departments.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, RoyalIndigo.copy(alpha = 0.35f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = RoyalIndigo)
                                        Text("Initialize School Registry", style = MaterialTheme.typography.titleSmall)
                                    }
                                    Text(
                                        "Load starter University, Polytechnic & College of Education departments, 25 official Reg Numbers (including CSC/2024/001–010), and 5 sample updates into Firestore so you can test Real vs Fake verification immediately.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Button(
                                        onClick = onLoadStarterData,
                                        enabled = !isBusy,
                                        modifier = Modifier.fillMaxWidth().testTag("admin_load_starter_data"),
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Text("Load Starter School Data")
                                    }
                                }
                            }
                        }
                    }

                    // Registration Statistics Bar Chart
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Registry Statistics", style = MaterialTheme.typography.titleMedium)
                                    Text("By Dept", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                RegistrationStatsChart(bars = chartBars)
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedTextField(
                                value = registryQuery,
                                onValueChange = { registryQuery = it },
                                placeholder = { Text("Search reg number or dept…") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                            )
                            Button(
                                onClick = { showAddRegDialog = true },
                                modifier = Modifier.height(52.dp).testTag("admin_add_reg_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add registration numbers")
                            }
                        }
                    }

                    val filteredReg = registry.filter { entry ->
                        registryQuery.isBlank() ||
                            entry.regNumber.contains(registryQuery, ignoreCase = true) ||
                            entry.departmentCode.contains(registryQuery, ignoreCase = true) ||
                            entry.expectedName.contains(registryQuery, ignoreCase = true)
                    }

                    if (filteredReg.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Badge,
                                title = "No registry entries found",
                                message = "Add official registration numbers (single or batch range) so students can be verified as Real.",
                                action = {
                                    OutlinedButton(onClick = onLoadStarterData) {
                                        Text("Load Sample List")
                                    }
                                },
                            )
                        }
                    } else {
                        items(filteredReg, key = { it.regKey }) { entry ->
                            val linkedStudent = students.firstOrNull { it.regKey == entry.regKey }
                            val isBlocked = RegistryStatus.fromRaw(entry.registryStatus) == RegistryStatus.BLOCKED
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            RegCodeChip(entry.regNumber)
                                            StatusPill(
                                                text = RegistryStatus.fromRaw(entry.registryStatus).label,
                                                textColor = when (RegistryStatus.fromRaw(entry.registryStatus)) {
                                                    RegistryStatus.AVAILABLE -> EmeraldVerified
                                                    RegistryStatus.REGISTERED -> RoyalIndigo
                                                    RegistryStatus.BLOCKED -> CrimsonFake
                                                },
                                                containerColor = when (RegistryStatus.fromRaw(entry.registryStatus)) {
                                                    RegistryStatus.AVAILABLE -> EmeraldSoft
                                                    RegistryStatus.REGISTERED -> RoyalIndigoSoft
                                                    RegistryStatus.BLOCKED -> CrimsonSoft
                                                },
                                            )
                                        }
                                        Text(
                                            text = linkedStudent?.fullName?.ifBlank { entry.expectedName }
                                                ?: entry.expectedName.ifBlank { "Unclaimed slot" },
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${entry.institutionType} • ${entry.departmentCode} • ${entry.level}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (linkedStudent != null) {
                                                onSetStudentStatus(
                                                    entry.regKey,
                                                    if (isBlocked) AccountStatus.ACTIVE else AccountStatus.BLOCKED,
                                                )
                                            } else {
                                                onSetRegistryStatus(
                                                    entry.regKey,
                                                    if (isBlocked) RegistryStatus.AVAILABLE else RegistryStatus.BLOCKED,
                                                )
                                            }
                                        },
                                        modifier = Modifier.testTag("toggle_block_${entry.regKey}"),
                                    ) {
                                        Icon(
                                            imageVector = if (isBlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                                            contentDescription = if (isBlocked) "Unblock account" else "Block account",
                                            tint = if (isBlocked) EmeraldVerified else CrimsonFake,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        Button(
                            onClick = { showPatternDialog = true },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_new_pattern_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Add Custom School Format")
                        }
                    }
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = RoyalIndigoSoft),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Rounded.Rule, contentDescription = null, tint = RoyalIndigo)
                                    Text("Built-in Nigerian School Formats", style = MaterialTheme.typography.titleSmall, color = Color(0xFF0F172A))
                                }
                                Text(
                                    "Always active automatically across Nigerian schools + JAMB:\n" +
                                        "• Prefixes: FSS, FS, 24U, 23U, ND, HND, NCE & custom school IDs\n" +
                                        "• Adamawa: ADSU Mubi, MAU, FPM, FCEY\n" +
                                        "• Kano: BUK, FCEK, KUST\n" +
                                        "• Lagos: LASU, UNILAG, YABATECH\n" +
                                        "• Kaduna: KASU, ABU, KADPOLY, FCEZ\n" +
                                        "• Oyo, Plateau, Katsina, Gombe & more\n" +
                                        "• National: JAMB UTME / Direct Entry",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF334155),
                                )
                            }
                        }
                    }
                    item {
                        Text(
                            text = "Custom Admin Format Rules (${patterns.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    if (patterns.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Rule,
                                title = "No custom rules added",
                                message = "Add any school's unique registration number pattern here so students from that school can verify automatically.",
                            )
                        }
                    } else {
                        items(patterns, key = { it.id }) { rule ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            RegCodeChip(rule.sampleFormat)
                                            StatusPill(rule.institutionType, RoyalIndigo, RoyalIndigoSoft)
                                        }
                                        Text(rule.schoolName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            text = rule.regexPattern,
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (rule.notes.isNotBlank()) {
                                            Text(rule.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { onDeletePattern(rule.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete format rule", tint = CrimsonFake)
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item {
                        AdminAppUpdateCard(
                            currentPublished = appUpdateInfo,
                            isBusy = isBusy,
                            onPublishUpdate = onPublishAppUpdate,
                        )
                    }
                    item {
                        Button(
                            onClick = {
                                editingAnnouncement = null
                                showAnnouncementDialog = true
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_new_update_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Post Department Update")
                        }
                    }
                    if (announcements.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Campaign,
                                title = "No updates posted",
                                message = "Create announcements, exam updates, timetables, or important notices for students.",
                            )
                        }
                    } else {
                        items(announcements, key = { it.id }) { ann ->
                            val visual = categoryVisual(UpdateCategory.fromRaw(ann.category))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            StatusPill(visual.label, visual.tint, visual.container)
                                            if (!ann.published) StatusPill("Draft", AmberExam, AmberSoft)
                                        }
                                        Text(ann.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "${ann.departmentCode} • ${ann.institutionType} • ${ann.level}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            editingAnnouncement = ann
                                            showAnnouncementDialog = true
                                        }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit update", tint = RoyalIndigo)
                                        }
                                        IconButton(onClick = { onDeleteAnnouncement(ann.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete update", tint = CrimsonFake)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                4 -> {
                    item {
                        Button(
                            onClick = {
                                editingDept = null
                                showDeptDialog = true
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_new_dept_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Add Department")
                        }
                    }
                    if (departments.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Groups,
                                title = "No departments yet",
                                message = "Add University, Polytechnic, or College of Education departments.",
                            )
                        }
                    } else {
                        items(departments, key = { it.id }) { dept ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            RegCodeChip(dept.code)
                                            Text(dept.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Text(
                                            "${dept.institutionType} • ${dept.faculty}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            "Prefix: ${dept.regPrefix}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Switch(
                                            checked = dept.active,
                                            onCheckedChange = { onToggleDepartmentActive(dept.id, it) },
                                        )
                                        IconButton(onClick = {
                                            editingDept = dept
                                            showDeptDialog = true
                                        }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit department", tint = RoyalIndigo)
                                        }
                                        IconButton(onClick = { onDeleteDepartment(dept.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete department", tint = CrimsonFake)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                5 -> {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = RoyalIndigoSoft),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = RoyalIndigo)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Creator Payout Requests",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFF0F172A),
                                    )
                                    Text(
                                        text = "$pendingPayoutCount pending review • ${withdrawals.size} total requests",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF334155),
                                    )
                                }
                            }
                        }
                    }

                    if (withdrawals.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.AccountBalanceWallet,
                                title = "No payout requests yet",
                                message = "When verified Stage 4 creators reach 1,000 Stars and submit their bank details, requests will appear here.",
                            )
                        }
                    } else {
                        items(withdrawals, key = { it.id }) { req ->
                            val status = WithdrawalStatus.fromRaw(req.status)
                            val (pillBg, pillFg) = when (status) {
                                WithdrawalStatus.PAID -> EmeraldSoft to EmeraldVerified
                                WithdrawalStatus.APPROVED -> VerifiedBlueSoft to VerifiedBlue
                                WithdrawalStatus.REJECTED -> CrimsonSoft to CrimsonFake
                                WithdrawalStatus.PENDING -> AmberSoft to AmberExam
                            }
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = req.studentName,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${req.regNumber} • ${req.schoolName.ifBlank { "Student Site" }}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        StatusPill(status.label, pillFg, pillBg)
                                    }

                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = SurfaceSubtle,
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(
                                                text = "₦${req.amountNaira}  (${req.starsAmount} Stars)",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = JetBrainsMono,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                                color = EmeraldVerified,
                                            )
                                            Text(
                                                text = "Bank: ${req.bankName}",
                                                style = MaterialTheme.typography.bodySmall,
                                            )
                                            Text(
                                                text = "Account: ${req.accountNumber} (${req.accountName})",
                                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                    }

                                    if (status != WithdrawalStatus.PAID && status != WithdrawalStatus.REJECTED) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            if (status == WithdrawalStatus.PENDING) {
                                                OutlinedButton(
                                                    onClick = {
                                                        onUpdateWithdrawalStatus(
                                                            req.id,
                                                            WithdrawalStatus.APPROVED,
                                                            "Approved by admin — processing transfer.",
                                                        )
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .testTag("payout_approve_${req.id}"),
                                                    shape = RoundedCornerShape(12.dp),
                                                ) {
                                                    Text("Approve", maxLines = 1)
                                                }
                                            }
                                            Button(
                                                onClick = {
                                                    onUpdateWithdrawalStatus(
                                                        req.id,
                                                        WithdrawalStatus.PAID,
                                                        "Payment sent to your bank account.",
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("payout_paid_${req.id}"),
                                                shape = RoundedCornerShape(12.dp),
                                            ) {
                                                Text("Mark Paid", maxLines = 1)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    onUpdateWithdrawalStatus(
                                                        req.id,
                                                        WithdrawalStatus.REJECTED,
                                                        "Please verify your bank details and try again.",
                                                    )
                                                },
                                                border = BorderStroke(1.dp, CrimsonFake.copy(alpha = 0.5f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("payout_reject_${req.id}"),
                                                shape = RoundedCornerShape(12.dp),
                                            ) {
                                                Text("Reject", color = CrimsonFake, maxLines = 1)
                                            }
                                        }
                                    } else if (req.adminNote.isNotBlank()) {
                                        Text(
                                            text = "Note: ${req.adminNote}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalIndigo,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showAddRegDialog) {
        AddRegistryDialog(
            departments = departments,
            onDismiss = { showAddRegDialog = false },
            onAddSingle = { reg, inst, dept, lvl, name ->
                onAddSingleReg(reg, inst, dept, lvl, name)
                showAddRegDialog = false
            },
            onAddBatch = { prefix, start, end, pad, inst, dept, lvl ->
                onAddBatchReg(prefix, start, end, pad, inst, dept, lvl)
                showAddRegDialog = false
            },
        )
    }

    if (showAnnouncementDialog) {
        AnnouncementEditorDialog(
            existing = editingAnnouncement,
            departments = departments,
            onDismiss = { showAnnouncementDialog = false },
            onSave = { id, title, body, cat, dept, inst, lvl, pinned, pub, dateLabel, venue ->
                onSaveAnnouncement(id, title, body, cat, dept, inst, lvl, pinned, pub, dateLabel, venue)
                showAnnouncementDialog = false
            },
        )
    }

    if (showDeptDialog) {
        DepartmentEditorDialog(
            existing = editingDept,
            onDismiss = { showDeptDialog = false },
            onSave = { id, code, name, faculty, inst, prefix, active ->
                onSaveDepartment(id, code, name, faculty, inst, prefix, active)
                showDeptDialog = false
            },
        )
    }

    if (showPatternDialog) {
        AddRegPatternDialog(
            onDismiss = { showPatternDialog = false },
            onSave = { school, inst, sample, regex, notes ->
                onSavePattern(school, inst, sample, regex, notes)
                showPatternDialog = false
            },
        )
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                ),
                color = accent,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = bg,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color.White, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = Color(0xFF0F172A))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFF475569))
            }
        }
    }
}
