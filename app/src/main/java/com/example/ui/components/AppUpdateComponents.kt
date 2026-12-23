package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.model.AppUpdateDefaults
import com.example.data.model.AppUpdateInfo
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.RoyalIndigoSoft

private fun openHttpsUrl(context: android.content.Context, rawUrl: String) {
    val safeUrl = rawUrl.trim().takeIf {
        it.startsWith("https://", ignoreCase = true)
    } ?: AppUpdateDefaults.DEFAULT_DIRECT_APK_URL
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

@Composable
fun AppUpdateAvailableDialog(
    updateInfo: AppUpdateInfo,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = {
            if (!updateInfo.forceUpdate) onDismiss()
        },
        icon = {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(RoyalIndigoSoft, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = "New app update available",
                    tint = RoyalIndigo,
                    modifier = Modifier.size(28.dp),
                )
            }
        },
        title = {
            Text(
                text = "New Update Available",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldSoft,
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME} → v${updateInfo.latestVersionName.ifBlank { updateInfo.latestVersionCode.toString() }}",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono),
                        color = EmeraldVerified,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
                Text(
                    text = updateInfo.releaseNotes.ifBlank {
                        "A newer version of Student Site is ready."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "After the download finishes in your browser, tap the downloaded file to update over your current app. Your account and data stay safe.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (updateInfo.forceUpdate) {
                    Text(
                        text = "This update is required to keep using Student Site smoothly.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                TextButton(
                    onClick = { openHttpsUrl(context, AppUpdateDefaults.DEFAULT_RELEASE_URL) },
                    modifier = Modifier.testTag("app_update_release_page_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("View Release Page Instead")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { openHttpsUrl(context, updateInfo.downloadUrl) },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                modifier = Modifier.testTag("app_update_now_button"),
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Update Now")
            }
        },
        dismissButton = {
            if (!updateInfo.forceUpdate) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("app_update_later_button"),
                ) {
                    Text("Later")
                }
            }
        },
    )
}

@Composable
fun ProfileAppVersionCard(
    updateInfo: AppUpdateInfo?,
    onOpenUpdateDialog: () -> Unit,
) {
    val hasUpdate = updateInfo != null &&
        updateInfo.latestVersionCode > BuildConfig.VERSION_CODE.toLong() &&
        updateInfo.downloadUrl.startsWith("https://", ignoreCase = true)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (hasUpdate) RoyalIndigo.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = if (hasUpdate) RoyalIndigoSoft else EmeraldSoft,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (hasUpdate) Icons.Rounded.SystemUpdate else Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = if (hasUpdate) RoyalIndigo else EmeraldVerified,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Student Site v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = if (hasUpdate) {
                        "Update v${updateInfo?.latestVersionName?.ifBlank { updateInfo.latestVersionCode.toString() }} is available"
                    } else {
                        "You are using the latest version"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (hasUpdate) RoyalIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (hasUpdate) {
                Button(
                    onClick = onOpenUpdateDialog,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                    modifier = Modifier.testTag("profile_update_now_button"),
                ) {
                    Text("Update")
                }
            }
        }
    }
}

@Composable
fun AdminAppUpdateCard(
    currentPublished: AppUpdateInfo?,
    isBusy: Boolean,
    onPublishUpdate: (
        versionCode: Long,
        versionName: String,
        downloadUrl: String,
        releaseNotes: String,
        forceUpdate: Boolean,
    ) -> Unit,
) {
    var versionCodeText by remember {
        mutableStateOf((currentPublished?.latestVersionCode?.takeIf { it > 0 } ?: (BuildConfig.VERSION_CODE + 1).toLong()).toString())
    }
    var versionNameText by remember {
        mutableStateOf(
            currentPublished?.latestVersionName?.ifBlank { null }
                ?: "${BuildConfig.VERSION_CODE + 1}.0",
        )
    }
    var downloadUrlText by remember {
        mutableStateOf(
            currentPublished?.downloadUrl?.ifBlank { null }
                ?: AppUpdateDefaults.DEFAULT_DIRECT_APK_URL,
        )
    }
    var releaseNotesText by remember {
        mutableStateOf(currentPublished?.releaseNotes.orEmpty())
    }
    var forceUpdate by remember {
        mutableStateOf(currentPublished?.forceUpdate ?: false)
    }

    LaunchedEffect(currentPublished?.latestVersionCode, currentPublished?.downloadUrl) {
        if (currentPublished != null && currentPublished.latestVersionCode > 0L) {
            versionCodeText = currentPublished.latestVersionCode.toString()
            versionNameText = currentPublished.latestVersionName
            downloadUrlText = currentPublished.downloadUrl
            releaseNotesText = currentPublished.releaseNotes
            forceUpdate = currentPublished.forceUpdate
        }
    }

    val parsedCode = versionCodeText.trim().toLongOrNull() ?: 0L
    val canSubmit = !isBusy &&
        parsedCode >= 1L &&
        versionNameText.isNotBlank() &&
        downloadUrlText.trim().startsWith("https://", ignoreCase = true)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, RoyalIndigo.copy(alpha = 0.25f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(RoyalIndigoSoft, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NewReleases,
                        contentDescription = null,
                        tint = RoyalIndigo,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "App Update Alert",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (currentPublished != null && currentPublished.latestVersionCode > 0L) {
                            "Live alert: v${currentPublished.latestVersionName} (code ${currentPublished.latestVersionCode}) • This app: v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                        } else {
                            "This app is v${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE}). Uses direct 1-tap APK download."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = versionCodeText,
                    onValueChange = { input -> versionCodeText = input.filter { it.isDigit() } },
                    label = { Text("Version Code") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_update_version_code"),
                )
                OutlinedTextField(
                    value = versionNameText,
                    onValueChange = { versionNameText = it },
                    label = { Text("Version Name") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_update_version_name"),
                )
            }

            OutlinedTextField(
                value = downloadUrlText,
                onValueChange = { downloadUrlText = it },
                label = { Text("Direct APK Link (https://...)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_update_download_url"),
            )

            OutlinedTextField(
                value = releaseNotesText,
                onValueChange = { releaseNotesText = it.take(600) },
                label = { Text("What's new (shown to students)") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_update_release_notes"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Required update",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = "If on, students cannot tap Later",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = forceUpdate,
                    onCheckedChange = { forceUpdate = it },
                    modifier = Modifier.testTag("admin_update_force_switch"),
                )
            }

            Button(
                onClick = {
                    onPublishUpdate(
                        parsedCode,
                        versionNameText.trim(),
                        downloadUrlText.trim(),
                        releaseNotesText.trim(),
                        forceUpdate,
                    )
                },
                enabled = canSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_publish_update_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo, contentColor = Color.White),
            ) {
                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text("Notify Students of Update")
            }
        }
    }
}
