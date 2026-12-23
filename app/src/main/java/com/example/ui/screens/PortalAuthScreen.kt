package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Department
import com.example.data.model.InstitutionType
import com.example.data.model.NigerianInstitution
import com.example.data.model.RegFormatEngine
import com.example.data.model.RegNumberUtils
import com.example.data.model.RegVerificationResult
import com.example.ui.components.BlueVerifiedBadge
import com.example.ui.components.SearchableDepartmentSheet
import com.example.ui.components.SearchableInstitutionSheet
import com.example.ui.components.VerificationResultBanner
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.RoyalIndigoSoft
import com.example.ui.theme.VerifiedBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortalAuthScreen(
    departments: List<Department>,
    verificationResult: RegVerificationResult,
    isAdmin: Boolean,
    isBusy: Boolean,
    isFirebaseSignedIn: Boolean,
    userEmail: String,
    localErrorMessage: String? = null,
    onVerifyReg: (rawReg: String, schoolName: String, instType: InstitutionType) -> Unit,
    onLogin: (regOrEmail: String, password: String) -> Unit,
    onRegister: (
        fullName: String,
        regNumber: String,
        jambNumber: String,
        email: String,
        deptCode: String,
        institutionType: String,
        institutionName: String,
        level: String,
        password: String,
    ) -> Unit,
    onGoogleSignIn: () -> Unit = {},
    onOpenAdminDashboard: () -> Unit = {},
    onSignOutGoogle: () -> Unit = {},
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Login, 1 = Register
    var registerStep by remember { mutableIntStateOf(1) } // 1 = School & Reg Check, 2 = Details & Password

    var regNumber by remember { mutableStateOf("") }
    var jambNumber by remember { mutableStateOf("") }
    var optionalEmail by remember { mutableStateOf(userEmail) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf("") }
    var selectedInstitution by remember { mutableStateOf(InstitutionType.UNIVERSITY) }
    var selectedInstitutionName by remember { mutableStateOf("") }
    var selectedInstitutionShort by remember { mutableStateOf("") }
    var customOtherSchool by remember { mutableStateOf("") }
    var showInstitutionSheet by remember { mutableStateOf(false) }

    var selectedDeptCode by remember { mutableStateOf(departments.firstOrNull()?.code ?: "CSC") }
    var selectedDeptName by remember { mutableStateOf(departments.firstOrNull()?.name ?: "Computer Science") }
    var showDepartmentSheet by remember { mutableStateOf(false) }

    var selectedLevel by remember { mutableStateOf(InstitutionType.UNIVERSITY.defaultLevels.first()) }
    var levelAutoDetected by remember { mutableStateOf(false) }
    var levelExpanded by remember { mutableStateOf(false) }

    val isJambValid = remember(jambNumber) {
        jambNumber.isNotBlank() && RegNumberUtils.isValidJambNumber(jambNumber)
    }

    val resolvedSchoolName = if (selectedInstitutionName.equals("Other Accredited Institution", ignoreCase = true)) {
        customOtherSchool.trim().ifBlank { "Other Accredited Institution" }
    } else {
        selectedInstitutionName
    }

    val schoolFormatHint = remember(selectedInstitutionShort, selectedInstitution) {
        RegFormatEngine.sampleHintForSchool(selectedInstitutionShort, selectedInstitution)
    }

    // Real-time auto-level calculation as soon as student types a valid Reg Number (e.g. 23U/0000 -> 400 Level)
    LaunchedEffect(regNumber, selectedInstitution) {
        val inferred = RegFormatEngine.inferLevelFromRaw(regNumber, selectedInstitution)
        if (inferred.isNotBlank()) {
            selectedLevel = inferred
            levelAutoDetected = true
        }
    }

    LaunchedEffect(userEmail) {
        if (optionalEmail.isBlank() && userEmail.isNotBlank()) {
            optionalEmail = userEmail
        }
    }

    LaunchedEffect(verificationResult) {
        when (verificationResult) {
            is RegVerificationResult.RealAvailable -> {
                val entry = verificationResult.entry
                if (fullName.isBlank() && entry.expectedName.isNotBlank()) {
                    fullName = entry.expectedName
                }
                selectedInstitution = InstitutionType.fromLabel(entry.institutionType)
                if (entry.departmentCode.isNotBlank()) selectedDeptCode = entry.departmentCode
                if (entry.level.isNotBlank()) {
                    selectedLevel = entry.level
                    levelAutoDetected = true
                }
            }
            is RegVerificationResult.FormatMatched -> {
                val parsed = verificationResult.parsed
                selectedInstitution = InstitutionType.fromLabel(parsed.institutionType)
                if (selectedInstitutionName.isBlank() && parsed.schoolName.isNotBlank()) {
                    selectedInstitutionName = parsed.schoolName
                }
                if (parsed.departmentCode.isNotBlank()) {
                    selectedDeptCode = parsed.departmentCode
                    if (parsed.departmentHint.isNotBlank()) selectedDeptName = parsed.departmentHint
                }
                if (parsed.inferredLevel.isNotBlank()) {
                    selectedLevel = parsed.inferredLevel
                    levelAutoDetected = true
                }
            }
            else -> Unit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(RoyalIndigoSoft, MaterialTheme.colorScheme.background),
                ),
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top bar (clean & student-friendly)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Student Site",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = if (isFirebaseSignedIn && userEmail.isNotBlank() && !userEmail.endsWith("@students.studentportal.app")) {
                            userEmail
                        } else {
                            "Nigerian Campus Network"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (isFirebaseSignedIn) {
                    IconButton(
                        onClick = onSignOutGoogle,
                        modifier = Modifier.testTag("sign_out_google_icon"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Logout,
                            contentDescription = "Sign out",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Main clean card (matches Pic 1!)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_portal_crest_1797645727998),
                            contentDescription = "Student Site crest",
                            modifier = Modifier.size(66.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (activeTab == 0) "Student Login" else "Create Account",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = when {
                                activeTab == 0 -> "Connect with coursemates, trade campus items, and track your studies."
                                registerStep == 1 -> "Step 1 of 2 • Choose your school & verify your Reg Number."
                                else -> "Step 2 of 2 • Confirm department, level & password."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            modifier = Modifier.testTag("tab_student_login"),
                        ) {
                            Text("Login")
                        }
                        SegmentedButton(
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            modifier = Modifier.testTag("tab_student_register"),
                        ) {
                            Text("Register")
                        }
                    }

                    // 2-step indicator bar for Register tab
                    if (activeTab == 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(RoyalIndigo),
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (registerStep == 2) RoyalIndigo
                                        else MaterialTheme.colorScheme.surfaceVariant,
                                    ),
                            )
                        }
                    }

                    // REGISTER STEP 1: INSTITUTION FIRST!
                    if (activeTab == 1 && registerStep == 1) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showInstitutionSheet = true }
                                .testTag("register_school_selector"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (selectedInstitutionName.isBlank()) RoyalIndigo.copy(alpha = 0.55f)
                                else EmeraldVerified,
                            ),
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalance,
                                    contentDescription = null,
                                    tint = if (selectedInstitutionName.isBlank()) RoyalIndigo else EmeraldVerified,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "1. Institution (Select First)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = selectedInstitutionName.ifBlank { "Tap to choose your school…" },
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = if (selectedInstitutionName.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                                        else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                    )
                                }
                                Icon(Icons.Rounded.ExpandMore, contentDescription = "Open school directory")
                            }
                        }

                        if (selectedInstitutionName.equals("Other Accredited Institution", ignoreCase = true)) {
                            OutlinedTextField(
                                value = customOtherSchool,
                                onValueChange = { customOtherSchool = it },
                                label = { Text("Enter Your School Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                            )
                        }
                    }

                    // FULL-WIDTH REGISTRATION NUMBER (OR EMAIL ON LOGIN)
                    if (activeTab == 0 || registerStep == 1) {
                        OutlinedTextField(
                            value = regNumber,
                            onValueChange = { regNumber = it.uppercase() },
                            label = {
                                Text(
                                    if (activeTab == 0) "Reg Number or Email"
                                    else "2. Registration Number",
                                )
                            },
                                placeholder = {
                                    Text(
                                        if (activeTab == 0) "FSS/..., FS/..., 24U/... or email"
                                        else schoolFormatHint,
                                    )
                                },
                            supportingText = {
                                if (activeTab == 1) {
                                    Text(
                                        text = if (levelAutoDetected) {
                                            "Detected Level: $selectedLevel • Format: $schoolFormatHint"
                                        } else {
                                            schoolFormatHint
                                        },
                                        color = if (levelAutoDetected) EmeraldVerified else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Badge, contentDescription = null)
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMono),
                            keyboardOptions = KeyboardOptions(
                                capitalization = if (activeTab == 0 && regNumber.contains("@")) {
                                    KeyboardCapitalization.None
                                } else {
                                    KeyboardCapitalization.Characters
                                },
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("portal_reg_number_input"),
                            shape = RoundedCornerShape(14.dp),
                        )

                        if (activeTab == 1 || !regNumber.contains("@")) {
                            OutlinedButton(
                                onClick = {
                                    onVerifyReg(regNumber, resolvedSchoolName, selectedInstitution)
                                },
                                enabled = regNumber.isNotBlank() && !isBusy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("portal_check_reg_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, EmeraldVerified),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = "Verify registration number",
                                    tint = EmeraldVerified,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = "Verify Reg Number",
                                    color = EmeraldVerified,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }

                        VerificationResultBanner(result = verificationResult)
                    } else {
                        // Step 2 summary chip with quick Edit
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = EmeraldVerified.copy(alpha = 0.09f),
                            border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.35f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldVerified,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Column {
                                        Text(
                                            text = regNumber,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = JetBrainsMono,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        if (resolvedSchoolName.isNotBlank()) {
                                            Text(
                                                text = resolvedSchoolName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                                TextButton(onClick = { registerStep = 1 }) {
                                    Text("Edit")
                                }
                            }
                        }
                    }

                    // REGISTER STEP 2 FIELDS
                    if (activeTab == 1 && registerStep == 2) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name") },
                            placeholder = { Text("e.g. Amina Bello") },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_fullname_input"),
                            shape = RoundedCornerShape(14.dp),
                        )

                        // Searchable Department Selector (+ Other + Done)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showDepartmentSheet = true }
                                .testTag("register_department_selector"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(Icons.Rounded.School, contentDescription = null, tint = RoyalIndigo)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Department",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "$selectedDeptName ($selectedDeptCode)",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(Icons.Rounded.ExpandMore, contentDescription = "Choose department")
                            }
                        }

                        // Auto-calculated Level selector
                        ExposedDropdownMenuBox(
                            expanded = levelExpanded,
                            onExpandedChange = { levelExpanded = it },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedTextField(
                                value = selectedLevel,
                                onValueChange = {},
                                readOnly = true,
                                label = {
                                    Text(if (levelAutoDetected) "Level (Auto-detected)" else "Level")
                                },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = levelExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .testTag("register_level_selector"),
                                shape = RoundedCornerShape(14.dp),
                            )
                            ExposedDropdownMenu(
                                expanded = levelExpanded,
                                onDismissRequest = { levelExpanded = false },
                            ) {
                                selectedInstitution.defaultLevels.forEach { lvl ->
                                    DropdownMenuItem(
                                        text = { Text(lvl) },
                                        onClick = {
                                            selectedLevel = lvl
                                            levelExpanded = false
                                        },
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = jambNumber,
                            onValueChange = { jambNumber = it.uppercase().take(16) },
                            label = { Text("JAMB Number (optional)") },
                            placeholder = { Text("202440123456AB") },
                            leadingIcon = { Icon(Icons.Rounded.VerifiedUser, contentDescription = null) },
                            trailingIcon = {
                                if (isJambValid) BlueVerifiedBadge(sizeDp = 20)
                            },
                            supportingText = {
                                if (jambNumber.isNotBlank()) {
                                    Text(
                                        text = if (isJambValid) "Valid JAMB format" else "Use 10–12 digits + 2 letters",
                                        color = if (isJambValid) VerifiedBlue else MaterialTheme.colorScheme.error,
                                    )
                                }
                            },
                            isError = jambNumber.isNotBlank() && !isJambValid,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMono),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_jamb_input"),
                            shape = RoundedCornerShape(14.dp),
                        )

                        if (!isFirebaseSignedIn) {
                            OutlinedTextField(
                                value = optionalEmail,
                                onValueChange = { optionalEmail = it.trim() },
                                label = { Text("Email Address (optional)") },
                                placeholder = { Text("No Gmail? Leave blank") },
                                leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_optional_email_input"),
                                shape = RoundedCornerShape(14.dp),
                            )
                        }
                    }

                    // PASSWORD FIELD
                    if (activeTab == 0 || registerStep == 2) {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            placeholder = { Text(if (activeTab == 0) "Enter your password" else "Min. 6 characters") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (showPassword) "Hide password" else "Show password",
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("portal_password_input"),
                            shape = RoundedCornerShape(14.dp),
                        )
                    }

                    if (!localErrorMessage.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = CrimsonSoft,
                            border = BorderStroke(1.dp, CrimsonDark.copy(alpha = 0.25f)),
                        ) {
                            Text(
                                text = localErrorMessage,
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonDark,
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (activeTab == 0) {
                                onLogin(regNumber, password)
                            } else if (registerStep == 1) {
                                if (regNumber.isNotBlank()) {
                                    onVerifyReg(regNumber, resolvedSchoolName, selectedInstitution)
                                    val inferred = RegFormatEngine.inferLevelFromRaw(regNumber, selectedInstitution)
                                    if (inferred.isNotBlank()) {
                                        selectedLevel = inferred
                                        levelAutoDetected = true
                                    }
                                    registerStep = 2
                                }
                            } else {
                                onRegister(
                                    fullName,
                                    regNumber,
                                    jambNumber,
                                    optionalEmail,
                                    selectedDeptCode,
                                    selectedInstitution.displayName,
                                    resolvedSchoolName,
                                    selectedLevel,
                                    password,
                                )
                            }
                        },
                        enabled = !isBusy && when {
                            activeTab == 0 -> regNumber.isNotBlank() && password.isNotBlank()
                            registerStep == 1 -> selectedInstitutionName.isNotBlank() && regNumber.isNotBlank()
                            else -> fullName.trim().length >= 3 && password.length >= 6
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag(if (activeTab == 0) "portal_login_submit" else "portal_register_submit"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                            )
                        } else {
                            Text(
                                text = when {
                                    activeTab == 0 -> "Sign In to Portal"
                                    registerStep == 1 -> "Verify & Continue"
                                    else -> "Create Student Account"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }

                    // Optional Gmail button right at the bottom (no "Browse Department Updates"!)
                    if (!isFirebaseSignedIn) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f))
                            Text(
                                text = "OR",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            HorizontalDivider(modifier = Modifier.weight(1f))
                        }

                        OutlinedButton(
                            onClick = onGoogleSignIn,
                            enabled = !isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("google_sign_in_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Login,
                                contentDescription = null,
                                tint = RoyalIndigo,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "Sign up / Continue with Gmail",
                                color = RoyalIndigo,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                    }
                }
            }

            if (isAdmin) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = RoyalIndigo,
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = Color.White,
                                )
                            }
                            Column {
                                Text(
                                    text = "Admin Access Active",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                )
                                Text(
                                    text = "Manage registry, payouts, updates & departments",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.size(8.dp))
                        Button(
                            onClick = onOpenAdminDashboard,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = RoyalIndigo,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("open_admin_dashboard_button"),
                        ) {
                            Text("Open")
                        }
                    }
                }
            }
        }
    }

    if (showInstitutionSheet) {
        SearchableInstitutionSheet(
            allowAllSchools = false,
            onDismiss = { showInstitutionSheet = false },
            onSelect = { inst: NigerianInstitution ->
                selectedInstitutionName = inst.name
                selectedInstitutionShort = inst.shortCode
                selectedInstitution = inst.type
                val inferred = RegFormatEngine.inferLevelFromRaw(regNumber, inst.type)
                selectedLevel = inferred.ifBlank { inst.type.defaultLevels.first() }
                levelAutoDetected = inferred.isNotBlank()
                showInstitutionSheet = false
            },
        )
    }

    if (showDepartmentSheet) {
        SearchableDepartmentSheet(
            firestoreDepartments = departments,
            selectedCode = selectedDeptCode,
            onDismiss = { showDepartmentSheet = false },
            onSelect = { code, name ->
                selectedDeptCode = code
                selectedDeptName = name
                showDepartmentSheet = false
            },
        )
    }
}
