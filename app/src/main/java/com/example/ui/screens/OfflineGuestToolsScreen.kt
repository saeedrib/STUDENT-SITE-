package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.RegFormatEngine
import com.example.data.model.RegNumberUtils
import com.example.data.model.RegVerificationResult
import com.example.ui.components.VerificationResultBanner
import com.example.ui.theme.CrimsonFake
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.RoyalIndigoDark
import com.example.ui.theme.RoyalIndigoSoft
import java.util.Locale

private data class GuestCgpaCourse(
    val id: Int,
    val code: String = "",
    val units: Int = 3,
    val grade: String = "A",
)

@Composable
fun OfflineGuestToolsScreen(
    onBackToSignIn: () -> Unit,
) {
    BackHandler(onBack = onBackToSignIn)

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Check Reg, 1 = CGPA

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(
                    onClick = onBackToSignIn,
                    modifier = Modifier.testTag("guest_tools_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to sign in")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Student Tools",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Use without Gmail • Works offline",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                SegmentedButton(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    icon = { Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("guest_tab_checker"),
                ) {
                    Text("Check Reg Number")
                }
                SegmentedButton(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    icon = { Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("guest_tab_cgpa"),
                ) {
                    Text("CGPA Calculator")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (activeTab == 0) {
                GuestRegCheckerContent(
                    modifier = Modifier.weight(1f),
                    onBackToSignIn = onBackToSignIn,
                )
            } else {
                GuestCgpaContent(
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun GuestRegCheckerContent(
    modifier: Modifier = Modifier,
    onBackToSignIn: () -> Unit,
) {
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<RegVerificationResult>(RegVerificationResult.Idle) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = RoyalIndigoSoft,
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Check Any School Reg Number",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = RoyalIndigoDark,
                )
                Text(
                    text = "Instantly verify formats for Nigerian Universities, Polytechnics, and Colleges of Education without signing in.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        OutlinedTextField(
            value = input,
            onValueChange = { input = it.uppercase() },
            label = { Text("Registration / Matric Number") },
            placeholder = { Text("e.g. FSS/..., FS/..., or 24U/...") },
            leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMono),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            modifier = Modifier.fillMaxWidth().testTag("guest_reg_input"),
            shape = RoundedCornerShape(14.dp),
        )

        Button(
            onClick = {
                val formatted = RegNumberUtils.formatRegNumber(input)
                result = if (!RegNumberUtils.isValidRegNumberInput(input)) {
                    RegVerificationResult.InvalidFormat(
                        input = formatted.ifBlank { input },
                        reason = "Enter a valid Reg Number starting with letters or year (e.g. FSS/..., FS/..., or 24U/...).",
                    )
                } else {
                    val parsed = RegFormatEngine.matchPattern(formatted, emptyList())
                    if (parsed != null) {
                        RegVerificationResult.FormatMatched(
                            formattedInput = formatted,
                            regKey = RegNumberUtils.normalizeRegKey(input),
                            parsed = parsed,
                        )
                    } else {
                        RegVerificationResult.FakeNotFound(
                            formattedInput = formatted,
                            regKey = RegNumberUtils.normalizeRegKey(input),
                        )
                    }
                }
            },
            enabled = input.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("guest_reg_check_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
        ) {
            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text("Verify Number Format", fontWeight = FontWeight.Bold)
        }

        VerificationResultBanner(result = result)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Want Full Campus Access?",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Sign in with a Google account to join your department lounge, post updates, share past questions, and trade on Marketplace.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = onBackToSignIn,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("guest_go_signin_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Sign In with Google")
                }
            }
        }
    }
}

@Composable
private fun GuestCgpaContent(modifier: Modifier = Modifier) {
    var scale by remember { mutableDoubleStateOf(5.0) }
    var nextId by remember { mutableIntStateOf(4) }
    val courses = remember {
        mutableStateListOf(
            GuestCgpaCourse(1, "GST 101", 2, "A"),
            GuestCgpaCourse(2, "CSC 101", 3, "B"),
            GuestCgpaCourse(3, "MTH 101", 3, "A"),
        )
    }

    val grades = if (scale == 5.0) listOf("A", "B", "C", "D", "E", "F") else listOf("A", "AB", "B", "BC", "C", "CD", "D", "F")
    fun points(g: String): Double = if (scale == 5.0) {
        when (g) {
            "A" -> 5.0; "B" -> 4.0; "C" -> 3.0; "D" -> 2.0; "E" -> 1.0; else -> 0.0
        }
    } else {
        when (g) {
            "A" -> 4.0; "AB" -> 3.5; "B" -> 3.25; "BC" -> 3.0; "C" -> 2.75; "CD" -> 2.5; "D" -> 2.0; else -> 0.0
        }
    }

    val totalUnits = courses.sumOf { it.units }
    val totalPoints = courses.sumOf { it.units * points(it.grade) }
    val gpa = if (totalUnits > 0) totalPoints / totalUnits else 0.0
    val standing = if (scale == 5.0) {
        when {
            gpa >= 4.50 -> "First Class Honours"
            gpa >= 3.50 -> "Second Class Upper (2:1)"
            gpa >= 2.40 -> "Second Class Lower (2:2)"
            gpa >= 1.50 -> "Third Class"
            gpa >= 1.00 -> "Pass"
            else -> "Probation"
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
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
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
                        Text("ESTIMATED GPA", style = MaterialTheme.typography.labelSmall, color = Color(0xFF99F6E4), fontWeight = FontWeight.Bold)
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
            FilterChip(selected = scale == 5.0, onClick = { scale = 5.0 }, label = { Text("5.0 Scale") })
            FilterChip(selected = scale == 4.0, onClick = { scale = 4.0 }, label = { Text("4.0 Scale") })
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
            onClick = { courses.add(GuestCgpaCourse(id = nextId++)) },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("Add Course")
        }
        Spacer(Modifier.height(12.dp))
    }
}
