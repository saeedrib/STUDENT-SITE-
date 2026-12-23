package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.PastQuestionItem
import com.example.data.model.RegVerificationResult
import com.example.data.model.StudentRecord
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.openSafeExternalUrl
import com.example.ui.theme.CrimsonFake
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.RoyalIndigoDark
import com.example.ui.theme.RoyalIndigoSoft
import java.util.Locale

private data class CgpaCourseRow(
    val id: Int,
    val code: String = "",
    val units: Int = 3,
    val grade: String = "A",
)

@Composable
fun StudentToolsScreen(
    currentUserId: String,
    activeStudent: StudentRecord?,
    isAdmin: Boolean,
    isBusy: Boolean,
    pastQuestionsState: UiState<List<PastQuestionItem>>,
    verificationResult: RegVerificationResult,
    onAddPastQuestion: (
        courseCode: String,
        title: String,
        schoolName: String,
        deptCode: String,
        level: String,
        examYear: String,
        pdfUrl: String,
        onDone: () -> Unit,
    ) -> Unit,
    onDeletePastQuestion: (String) -> Unit,
    onVerifyReg: (String) -> Unit,
    onClearVerification: () -> Unit,
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = CGPA, 1 = Past Qs, 2 = Verify ID

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 780.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Student Utilities", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 3),
                        icon = { Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("tools_tab_cgpa"),
                    ) { Text("CGPA") }
                    SegmentedButton(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 3),
                        icon = { Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("tools_tab_pastq"),
                    ) { Text("Past Qs") }
                    SegmentedButton(
                        selected = activeTab == 2,
                        onClick = { activeTab = 2 },
                        shape = SegmentedButtonDefaults.itemShape(2, 3),
                        icon = { Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("tools_tab_verify"),
                    ) { Text("Verify ID") }
                }
            }

            when (activeTab) {
                0 -> CgpaCalculatorView()
                1 -> PastQuestionsLibraryView(
                    currentUserId = currentUserId,
                    defaultDept = activeStudent?.departmentCode.orEmpty(),
                    defaultSchool = activeStudent?.institutionName.orEmpty(),
                    defaultLevel = activeStudent?.level ?: "100 Level",
                    isAdmin = isAdmin,
                    isBusy = isBusy,
                    pastQuestionsState = pastQuestionsState,
                    onAddPastQuestion = onAddPastQuestion,
                    onDeletePastQuestion = onDeletePastQuestion,
                )
                2 -> Box(modifier = Modifier.weight(1f)) {
                    VerifyIdScreen(
                        verificationResult = verificationResult,
                        onVerifyReg = onVerifyReg,
                        onClearResult = onClearVerification,
                    )
                }
            }
        }
    }
}

@Composable
private fun CgpaCalculatorView() {
    var scale by remember { mutableDoubleStateOf(5.0) } // 5.0 University or 4.0 Poly/COE
    var nextId by remember { mutableIntStateOf(4) }
    val courses = remember {
        mutableStateListOf(
            CgpaCourseRow(1, "GST 101", 2, "A"),
            CgpaCourseRow(2, "CSC 101", 3, "B"),
            CgpaCourseRow(3, "MTH 101", 3, "A"),
        )
    }

    val grades = if (scale == 5.0) listOf("A", "B", "C", "D", "E", "F") else listOf("A", "AB", "B", "BC", "C", "CD", "D", "F")
    fun gradePoints(grade: String): Double = if (scale == 5.0) {
        when (grade) {
            "A" -> 5.0; "B" -> 4.0; "C" -> 3.0; "D" -> 2.0; "E" -> 1.0; else -> 0.0
        }
    } else {
        when (grade) {
            "A" -> 4.0; "AB" -> 3.5; "B" -> 3.25; "BC" -> 3.0; "C" -> 2.75; "CD" -> 2.5; "D" -> 2.0; else -> 0.0
        }
    }

    val totalUnits = courses.sumOf { it.units }
    val totalPoints = courses.sumOf { it.units * gradePoints(it.grade) }
    val gpa = if (totalUnits > 0) totalPoints / totalUnits else 0.0
    val standing = if (scale == 5.0) {
        when {
            gpa >= 4.50 -> "First Class Honours"
            gpa >= 3.50 -> "Second Class Upper (2:1)"
            gpa >= 2.40 -> "Second Class Lower (2:2)"
            gpa >= 1.50 -> "Third Class"
            gpa >= 1.00 -> "Pass"
            else -> "Academic Probation"
        }
    } else {
        when {
            gpa >= 3.50 -> "Distinction"
            gpa >= 3.00 -> "Upper Credit"
            gpa >= 2.50 -> "Lower Credit"
            gpa >= 2.00 -> "Pass"
            else -> "Probation"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent,
        ) {
            Box(
                modifier = Modifier
                    .background(Brush.linearGradient(listOf(RoyalIndigo, RoyalIndigoDark)))
                    .padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("ESTIMATED GPA / CGPA", style = MaterialTheme.typography.labelSmall, color = Color(0xFF99F6E4), fontWeight = FontWeight.Bold)
                        Text(
                            text = String.format(Locale.US, "%.2f", gpa),
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )
                        Text(standing, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.88f))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("$totalUnits Units", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Scale: ${scale.toInt()}.0", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = scale == 5.0,
                onClick = { scale = 5.0 },
                label = { Text("5.0 Scale (University)") },
            )
            FilterChip(
                selected = scale == 4.0,
                onClick = { scale = 4.0 },
                label = { Text("4.0 Scale (Poly / COE)") },
            )
        }

        courses.forEachIndexed { idx, row ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = row.code,
                            onValueChange = { courses[idx] = row.copy(code = it.uppercase()) },
                            label = { Text("Course") },
                            placeholder = { Text("CSC 101") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        )
                        OutlinedTextField(
                            value = row.units.toString(),
                            onValueChange = { txt ->
                                val parsed = txt.filter { it.isDigit() }.toIntOrNull()?.coerceIn(1, 12) ?: 1
                                courses[idx] = row.copy(units = parsed)
                            },
                            label = { Text("Units") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.widthIn(max = 84.dp),
                            shape = RoundedCornerShape(12.dp),
                        )
                        if (courses.size > 1) {
                            IconButton(onClick = { courses.removeAt(idx) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove course", tint = CrimsonFake)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        grades.forEach { g ->
                            FilterChip(
                                selected = row.grade == g,
                                onClick = { courses[idx] = row.copy(grade = g) },
                                label = { Text(g) },
                            )
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = {
                courses.add(CgpaCourseRow(id = nextId++))
            },
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("cgpa_add_course_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("Add Course")
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun PastQuestionsLibraryView(
    currentUserId: String,
    defaultDept: String,
    defaultSchool: String,
    defaultLevel: String,
    isAdmin: Boolean,
    isBusy: Boolean,
    pastQuestionsState: UiState<List<PastQuestionItem>>,
    onAddPastQuestion: (String, String, String, String, String, String, String, () -> Unit) -> Unit,
    onDeletePastQuestion: (String) -> Unit,
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search course code, title or department…") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(14.dp),
            )

            when (pastQuestionsState) {
                is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                is UiState.Error -> Box(Modifier.padding(16.dp)) {
                    EmptyStateCard(icon = Icons.Rounded.PictureAsPdf, title = "Library unavailable", message = pastQuestionsState.message)
                }
                is UiState.Success -> {
                    val filtered = pastQuestionsState.data.filter { pq ->
                        search.isBlank() ||
                            pq.courseCode.contains(search, ignoreCase = true) ||
                            pq.title.contains(search, ignoreCase = true) ||
                            pq.departmentCode.contains(search, ignoreCase = true) ||
                            pq.schoolName.contains(search, ignoreCase = true)
                    }

                    if (filtered.isEmpty()) {
                        Box(Modifier.padding(16.dp)) {
                            EmptyStateCard(
                                icon = Icons.Rounded.Description,
                                title = "No past questions yet",
                                message = "Share verified PDF links (Google Drive / institutional archive) to help coursemates revise.",
                                action = {
                                    Button(onClick = { showAddDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo)) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.size(6.dp))
                                        Text("Upload Past Question Link")
                                    }
                                },
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 92.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(filtered, key = { it.id }) { pq ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            StatusPill(pq.courseCode, RoyalIndigo, RoyalIndigoSoft)
                                            if (pq.examYear.isNotBlank()) {
                                                StatusPill(pq.examYear, EmeraldVerified, EmeraldSoft)
                                            }
                                        }
                                        Text(pq.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = buildString {
                                                if (pq.departmentCode.isNotBlank()) append("${pq.departmentCode} • ")
                                                if (pq.level.isNotBlank()) append("${pq.level} • ")
                                                append(pq.schoolName.ifBlank { "All Schools" })
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Button(
                                                onClick = { openSafeExternalUrl(context, pq.pdfUrl) },
                                                colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                                                shape = RoundedCornerShape(12.dp),
                                            ) {
                                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.size(6.dp))
                                                Text("Open PDF")
                                            }
                                            if (pq.uploaderUid == currentUserId || isAdmin) {
                                                IconButton(onClick = { onDeletePastQuestion(pq.id) }) {
                                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete past question", tint = CrimsonFake)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = RoyalIndigo,
            contentColor = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp).testTag("add_past_question_fab"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add past question PDF link")
        }
    }

    if (showAddDialog) {
        var courseCode by remember { mutableStateOf("") }
        var title by remember { mutableStateOf("") }
        var examYear by remember { mutableStateOf("2024") }
        var level by remember { mutableStateOf(defaultLevel) }
        var pdfUrl by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Past Question PDF") },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = courseCode,
                        onValueChange = { courseCode = it.uppercase() },
                        label = { Text("Course Code (e.g. CSC 201)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("pq_course_input"),
                        shape = RoundedCornerShape(12.dp),
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Exam Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("pq_title_input"),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = examYear,
                            onValueChange = { examYear = it },
                            label = { Text("Year") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        )
                        OutlinedTextField(
                            value = level,
                            onValueChange = { level = it },
                            label = { Text("Level") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                        )
                    }
                    OutlinedTextField(
                        value = pdfUrl,
                        onValueChange = { pdfUrl = it },
                        label = { Text("PDF Link (https://...)") },
                        placeholder = { Text("https://drive.google.com/...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("pq_url_input"),
                        shape = RoundedCornerShape(12.dp),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddPastQuestion(courseCode, title, defaultSchool, defaultDept, level, examYear, pdfUrl) {
                            showAddDialog = false
                        }
                    },
                    enabled = !isBusy && courseCode.isNotBlank() && title.isNotBlank() && pdfUrl.startsWith("http"),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                    modifier = Modifier.testTag("pq_submit_button"),
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            },
        )
    }
}
