package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwitchAccount
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AccountStatus
import com.example.data.model.AppUpdateInfo
import com.example.data.model.StudentRecord
import com.example.data.model.WithdrawalRequest
import com.example.ui.components.BlueVerifiedBadge
import com.example.ui.components.CreatorMonetizationCard
import com.example.ui.components.IdCardExporter
import com.example.ui.components.PortalImageUtils
import com.example.ui.components.ProfileAppVersionCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrimsonFake
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.RoyalIndigoDark
import com.example.ui.theme.VerifiedBlue
import com.example.ui.theme.VerifiedBlueSoft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun StudentProfileScreen(
    activeStudent: StudentRecord?,
    userEmail: String,
    userDisplayName: String,
    isAdmin: Boolean,
    isBusy: Boolean,
    onUpdatePhoto: (String) -> Unit,
    onChangePassword: (currentPassword: String, newPassword: String, onDone: () -> Unit) -> Unit,
    onShowMessage: (String, Boolean) -> Unit,
    onOpenStudentLogin: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onLogoutStudentSession: () -> Unit,
    onSignOutGoogle: () -> Unit,
    myWithdrawals: List<WithdrawalRequest> = emptyList(),
    onSubmitWithdrawal: (bankName: String, accountNumber: String, accountName: String, starsAmount: Long, onDone: () -> Unit) -> Unit = { _, _, _, _, _ -> },
    appUpdateInfo: AppUpdateInfo? = null,
    onOpenUpdatePrompt: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showChangePasswordDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val base64 = withContext(Dispatchers.IO) {
                    PortalImageUtils.uriToCompactBase64(context, uri, maxDimension = 720, jpegQuality = 82)
                }
                if (base64 != null) {
                    onUpdatePhoto(base64)
                } else {
                    onShowMessage("Could not process image. Try a smaller photo.", true)
                }
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (activeStudent != null) {
                val blocked = AccountStatus.fromRaw(activeStudent.accountStatus) == AccountStatus.BLOCKED
                val decodedPhoto = remember(activeStudent.photoBase64) {
                    PortalImageUtils.decodeBase64ToImageBitmap(activeStudent.photoBase64)
                }

                // Digital Campus Student ID Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 6.dp,
                    color = Color.Transparent,
                ) {
                    Box(
                        modifier = Modifier
                            .background(Brush.linearGradient(colors = listOf(RoyalIndigo, RoyalIndigoDark)))
                            .padding(20.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(Color.White),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_portal_crest_1797645727998),
                                            contentDescription = "University emblem",
                                            modifier = Modifier.size(36.dp),
                                            contentScale = ContentScale.Fit,
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = activeStudent.institutionType.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                letterSpacing = 1.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = Color.White.copy(alpha = 0.8f),
                                        )
                                        Text(
                                            text = activeStudent.institutionName.ifBlank { "Verified Student ID" },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                StatusPill(
                                    text = when {
                                        blocked -> "Blocked"
                                        activeStudent.verifiedBadge -> "Verified"
                                        else -> "Member"
                                    },
                                    textColor = Color.White,
                                    containerColor = when {
                                        blocked -> CrimsonFake
                                        activeStudent.verifiedBadge -> VerifiedBlue
                                        else -> Color.White.copy(alpha = 0.22f)
                                    },
                                    icon = Icons.Rounded.VerifiedUser,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                // Student Portrait Photo (tap to upload/change via zero-permission PickVisualMedia)
                                Box(
                                    modifier = Modifier
                                        .size(86.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color.White.copy(alpha = 0.18f))
                                        .clickable {
                                            photoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                            )
                                        }
                                        .testTag("id_card_photo_picker"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (decodedPhoto != null) {
                                        Image(
                                            bitmap = decodedPhoto,
                                            contentDescription = "Student ID portrait photo",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop,
                                        )
                                    } else {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = activeStudent.fullName.take(1).uppercase(),
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = Color.White,
                                            )
                                            Icon(Icons.Rounded.CameraAlt, contentDescription = "Add ID photo", tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }

                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = activeStudent.fullName,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                        if (activeStudent.verifiedBadge) BlueVerifiedBadge(sizeDp = 20)
                                    }
                                    Text(
                                        text = activeStudent.regNumber,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = Color(0xFFCCFBF1),
                                    )
                                    if (activeStudent.jambNumber.isNotBlank()) {
                                        Text(
                                            text = "JAMB: ${activeStudent.jambNumber}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                            color = Color.White.copy(alpha = 0.85f),
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text("DEPARTMENT", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                                    Text(activeStudent.departmentCode, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("LEVEL", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                                    Text(activeStudent.level, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                }
                            }
                        }
                    }
                }

                // Download PNG + Share Digital ID buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                val res = withContext(Dispatchers.IO) {
                                    IdCardExporter.saveToGallery(context, activeStudent)
                                }
                                res.onSuccess { onShowMessage(it, false) }
                                    .onFailure { onShowMessage(it.message ?: "Export failed.", true) }
                            }
                        },
                        modifier = Modifier.weight(1f).height(50.dp).testTag("id_card_download_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Download PNG", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                IdCardExporter.shareIdCard(context, activeStudent)
                            }
                        },
                        modifier = Modifier.weight(1f).height(50.dp).testTag("id_card_share_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Share ID")
                    }
                }

                // 4-Stage Facebook-Style Creator Monetization & Blue Verified Badge Card
                CreatorMonetizationCard(
                    student = activeStudent,
                    myWithdrawals = myWithdrawals,
                    isBusy = isBusy,
                    onSubmitWithdrawal = onSubmitWithdrawal,
                )
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Badge, contentDescription = null, tint = RoyalIndigo, modifier = Modifier.size(30.dp))
                        }
                        Text("No Student ID Linked Yet", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Register or sign in with your official Matric/Reg & JAMB Number to unlock your downloadable Digital Student ID Card.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = onOpenStudentLogin,
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_link_student_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                        ) {
                            Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Student Login / Register")
                        }
                    }
                }
            }

            // Account details
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Account Details", style = MaterialTheme.typography.titleMedium)
                    val displayEmail = when {
                        userEmail.isBlank() -> "Not set"
                        userEmail.endsWith("@students.studentportal.app", ignoreCase = true) -> "Reg Number Login (No Gmail)"
                        else -> userEmail
                    }
                    ProfileDetailRow(Icons.Rounded.Email, "Account Email", displayEmail)
                    ProfileDetailRow(Icons.Rounded.VerifiedUser, "Display Name", userDisplayName.ifBlank { "Portal User" })
                    if (activeStudent != null) {
                        ProfileDetailRow(
                            Icons.Rounded.AccountBalance,
                            "Institution",
                            activeStudent.institutionName.ifBlank { activeStudent.institutionType },
                        )
                        ProfileDetailRow(Icons.Rounded.School, "Department & Level", "${activeStudent.departmentCode} • ${activeStudent.level}")
                        if (activeStudent.jambNumber.isNotBlank()) {
                            ProfileDetailRow(Icons.Rounded.Badge, "JAMB Number", activeStudent.jambNumber)
                        }
                    }
                }
            }

            if (isAdmin) {
                Button(
                    onClick = onOpenAdminDashboard,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("profile_open_admin_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Open Admin Dashboard", fontWeight = FontWeight.Bold)
                }
            }

            if (activeStudent != null) {
                OutlinedButton(
                    onClick = { showChangePasswordDialog = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_change_password_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Rounded.LockReset, contentDescription = null, tint = RoyalIndigo)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Change Portal Password", color = RoyalIndigo, fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = onLogoutStudentSession,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_switch_student_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Rounded.SwitchAccount, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Switch / Sign Out Student Reg")
                }
            }

            ProfileAppVersionCard(
                updateInfo = appUpdateInfo,
                onOpenUpdateDialog = onOpenUpdatePrompt,
            )

            OutlinedButton(
                onClick = onSignOutGoogle,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_sign_out_google_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CrimsonFake.copy(alpha = 0.5f)),
            ) {
                Icon(Icons.Rounded.Logout, contentDescription = null, tint = CrimsonFake)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Sign Out", color = CrimsonFake)
            }
        }
    }

    if (showChangePasswordDialog && activeStudent != null) {
        ChangePasswordDialog(
            regNumber = activeStudent.regNumber,
            isBusy = isBusy,
            onDismiss = { showChangePasswordDialog = false },
            onSubmit = { currentPwd, newPwd ->
                onChangePassword(currentPwd, newPwd) {
                    showChangePasswordDialog = false
                }
            },
        )
    }
}

@Composable
private fun ChangePasswordDialog(
    regNumber: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (currentPassword: String, newPassword: String) -> Unit,
) {
    var currentPwd by remember { mutableStateOf("") }
    var newPwd by remember { mutableStateOf("") }
    var confirmPwd by remember { mutableStateOf("") }
    var showPasswords by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val transformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Updating password for $regNumber",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = currentPwd,
                    onValueChange = { currentPwd = it; localError = null },
                    label = { Text("Current Password") },
                    singleLine = true,
                    visualTransformation = transformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { showPasswords = !showPasswords }) {
                            Icon(
                                imageVector = if (showPasswords) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showPasswords) "Hide passwords" else "Show passwords",
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("change_pwd_current_input"),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = newPwd,
                    onValueChange = { newPwd = it; localError = null },
                    label = { Text("New Password (min. 6 chars)") },
                    singleLine = true,
                    visualTransformation = transformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth().testTag("change_pwd_new_input"),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = confirmPwd,
                    onValueChange = { confirmPwd = it; localError = null },
                    label = { Text("Confirm New Password") },
                    singleLine = true,
                    visualTransformation = transformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth().testTag("change_pwd_confirm_input"),
                    shape = RoundedCornerShape(12.dp),
                )
                if (localError != null) {
                    Text(
                        localError.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonFake,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        currentPwd.isBlank() -> localError = "Enter your current password."
                        newPwd.length < 6 -> localError = "New password must be at least 6 characters."
                        newPwd != confirmPwd -> localError = "New passwords do not match."
                        else -> onSubmit(currentPwd, newPwd)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                modifier = Modifier.testTag("change_pwd_submit_button"),
            ) {
                Text("Update Password")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun ProfileDetailRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
