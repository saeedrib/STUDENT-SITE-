package com.example.ui.components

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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.StudentRecord
import com.example.data.model.VerifiedBadgeRules
import com.example.data.model.WithdrawalRequest
import com.example.data.model.WithdrawalStatus
import com.example.ui.theme.AmberExam
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CrimsonFake
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.VerifiedBlue
import com.example.ui.theme.VerifiedBlueSoft

@Composable
fun CreatorMonetizationCard(
    student: StudentRecord,
    myWithdrawals: List<WithdrawalRequest>,
    isBusy: Boolean,
    onSubmitWithdrawal: (bankName: String, accountNumber: String, accountName: String, starsAmount: Long, onDone: () -> Unit) -> Unit,
) {
    var showWithdrawDialog by remember { mutableStateOf(false) }

    val stageReached = VerifiedBadgeRules.completedStage(
        postCount = student.postCount,
        salesCount = student.salesCount,
        starCount = student.starCount,
        engagementCount = student.engagementCount,
    )
    val isUnlocked = student.verifiedBadge || student.monetized || stageReached >= 4
    val canWithdraw = isUnlocked && student.starCount >= VerifiedBadgeRules.MIN_WITHDRAWAL_STARS
    val estimatedBalanceNaira = VerifiedBadgeRules.starsToNaira(student.starCount)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) VerifiedBlueSoft else MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(
            1.dp,
            if (isUnlocked) VerifiedBlue.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BlueVerifiedBadge(sizeDp = 24)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isUnlocked) "Verified & Monetized!" else "Earn Your Blue & Monetize",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isUnlocked) Color(0xFF0C4A6E) else MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (isUnlocked) {
                            "Stage 4 complete! Submit withdrawal requests to Admin anytime you reach 1,000 Stars."
                        } else {
                            "Complete Stages 1 → 4 in order to unlock the Blue Badge and payouts."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusPill(
                    text = if (isUnlocked) "Stage 4/4" else "Stage $stageReached/4",
                    textColor = if (isUnlocked) EmeraldVerified else RoyalIndigo,
                    containerColor = if (isUnlocked) EmeraldSoft else MaterialTheme.colorScheme.primaryContainer,
                )
            }

            // Live Stats Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiniStatBox("Posts", "${student.postCount}", RoyalIndigo, Modifier.weight(1f))
                MiniStatBox("Stars", "${student.starCount}", AmberExam, Modifier.weight(1f))
                MiniStatBox("Likes/Cmt", "${student.engagementCount}", VerifiedBlue, Modifier.weight(1f))
                MiniStatBox("Sales", "${student.salesCount}", EmeraldVerified, Modifier.weight(1f))
            }

            // 4 Sequential Stages
            VerifiedBadgeRules.stages.forEach { stage ->
                val completed = stageReached >= stage.number
                val unlockedCurrent = stageReached + 1 == stage.number
                val postFrac = (student.postCount.toFloat() / stage.postsRequired).coerceIn(0f, 1f)
                val starFrac = (student.starCount.toFloat() / stage.starsRequired).coerceIn(0f, 1f)
                val engFrac = if (stage.engagementRequired > 0L) {
                    (student.engagementCount.toFloat() / stage.engagementRequired).coerceIn(0f, 1f)
                } else 1f
                val overallProgress = when {
                    completed -> 1f
                    unlockedCurrent -> ((postFrac + starFrac + engFrac) / 3f).coerceIn(0f, 0.99f)
                    else -> 0f
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        completed -> EmeraldSoft
                        unlockedCurrent -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            completed -> EmeraldVerified.copy(alpha = 0.35f)
                            unlockedCurrent -> RoyalIndigo.copy(alpha = 0.35f)
                            else -> MaterialTheme.colorScheme.outlineVariant
                        },
                    ),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .background(
                                        when {
                                            completed -> EmeraldVerified
                                            unlockedCurrent -> RoyalIndigo
                                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                        },
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = when {
                                        completed -> Icons.Rounded.CheckCircle
                                        unlockedCurrent -> Icons.Rounded.Star
                                        else -> Icons.Rounded.Lock
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stage.title,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (completed || unlockedCurrent) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = stage.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (unlockedCurrent || completed) {
                            LinearProgressIndicator(
                                progress = { overallProgress },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                                color = if (completed) EmeraldVerified else RoyalIndigo,
                                trackColor = MaterialTheme.colorScheme.surface,
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            // Creator Balance & Withdrawal Request Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "ESTIMATED STAR BALANCE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "₦$estimatedBalanceNaira (${student.starCount} Stars)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldVerified,
                    )
                }
                Button(
                    onClick = { showWithdrawDialog = true },
                    enabled = canWithdraw && !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("request_withdrawal_button"),
                ) {
                    Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Withdraw", fontWeight = FontWeight.Bold)
                }
            }

            if (!canWithdraw) {
                Text(
                    text = if (!isUnlocked) {
                        "Reach Stage 4 to enable payouts (1,000 Stars = ₦${VerifiedBadgeRules.starsToNaira(1000)})."
                    } else {
                        "Collect at least ${VerifiedBadgeRules.MIN_WITHDRAWAL_STARS} Stars to request a withdrawal."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (myWithdrawals.isNotEmpty()) {
                HorizontalDivider()
                Text(
                    text = "My Payout Requests",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
                myWithdrawals.forEach { req ->
                    val status = WithdrawalStatus.fromRaw(req.status)
                    val (pillBg, pillFg) = when (status) {
                        WithdrawalStatus.PAID -> EmeraldSoft to EmeraldVerified
                        WithdrawalStatus.APPROVED -> VerifiedBlueSoft to VerifiedBlue
                        WithdrawalStatus.REJECTED -> CrimsonSoft to CrimsonFake
                        WithdrawalStatus.PENDING -> AmberSoft to AmberExam
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "₦${req.amountNaira} (${req.starsAmount} ★)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                )
                                StatusPill(status.label, pillFg, pillBg)
                            }
                            Text(
                                "${req.bankName} • ${req.accountNumber} (${req.accountName})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (req.adminNote.isNotBlank()) {
                                Text(
                                    "Admin: ${req.adminNote}",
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

    if (showWithdrawDialog) {
        WithdrawalRequestDialog(
            availableStars = student.starCount,
            isBusy = isBusy,
            onDismiss = { showWithdrawDialog = false },
            onSubmit = { bank, acctNum, acctName, stars ->
                onSubmitWithdrawal(bank, acctNum, acctName, stars) {
                    showWithdrawDialog = false
                }
            },
        )
    }
}

@Composable
private fun MiniStatBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.08f),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = color,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun WithdrawalRequestDialog(
    availableStars: Long,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (bankName: String, accountNumber: String, accountName: String, starsAmount: Long) -> Unit,
) {
    var bankName by remember { mutableStateOf("") }
    var accountNumber by remember { mutableStateOf("") }
    var accountName by remember { mutableStateOf("") }
    var starsInput by remember { mutableStateOf(availableStars.coerceAtLeast(1000L).toString()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val parsedStars = starsInput.toLongOrNull() ?: 0L
    val payoutNaira = VerifiedBadgeRules.starsToNaira(parsedStars)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Submit Withdrawal Request") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Your bank details will be sent to Admin for payout review. Available: $availableStars Stars (₦${VerifiedBadgeRules.starsToNaira(availableStars)}).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it; errorMsg = null },
                    label = { Text("Bank Name") },
                    placeholder = { Text("e.g. OPay, GTBank, Access Bank") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_bank_input"),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = accountNumber,
                    onValueChange = { accountNumber = it.filter { ch -> ch.isDigit() }.take(15); errorMsg = null },
                    label = { Text("Account Number") },
                    placeholder = { Text("10-digit account number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_account_num_input"),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = accountName,
                    onValueChange = { accountName = it; errorMsg = null },
                    label = { Text("Account Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_account_name_input"),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = starsInput,
                    onValueChange = { starsInput = it.filter { ch -> ch.isDigit() }; errorMsg = null },
                    label = { Text("Stars to Withdraw (min. 1000)") },
                    supportingText = { Text("Estimated payout: ₦$payoutNaira", color = EmeraldVerified, fontWeight = FontWeight.Bold) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_stars_input"),
                    shape = RoundedCornerShape(12.dp),
                )
                if (errorMsg != null) {
                    Text(errorMsg.orEmpty(), style = MaterialTheme.typography.labelSmall, color = CrimsonFake)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        bankName.trim().length < 2 -> errorMsg = "Enter your bank name."
                        accountNumber.length < 8 -> errorMsg = "Enter a valid account number."
                        accountName.trim().length < 2 -> errorMsg = "Enter your account name."
                        parsedStars < 1000L -> errorMsg = "Minimum withdrawal is 1,000 Stars."
                        parsedStars > availableStars -> errorMsg = "You only have $availableStars Stars available."
                        else -> onSubmit(bankName, accountNumber, accountName, parsedStars)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                modifier = Modifier.testTag("withdraw_submit_button"),
            ) {
                Text("Submit to Admin")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
