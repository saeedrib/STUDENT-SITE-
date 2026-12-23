package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DmConversation
import com.example.data.model.DmMessage
import com.example.data.model.StudyGroup
import com.example.data.model.StudyGroupMessage
import com.example.data.model.UiState
import com.example.ui.components.BlueVerifiedBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatPortalTimestamp
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.RoyalIndigoSoft

@Composable
fun FriendsDmTabView(
    currentUserId: String,
    conversationsState: UiState<List<DmConversation>>,
    activeConvId: String?,
    messagesState: UiState<List<DmMessage>>,
    onSelectConversation: (String?) -> Unit,
    onSendMessage: (String, String, () -> Unit) -> Unit,
) {
    if (!activeConvId.isNullOrBlank()) {
        val conv = (conversationsState as? UiState.Success)?.data?.firstOrNull { it.id == activeConvId }
        val peerName = conv?.participantNames?.entries?.firstOrNull { it.key != currentUserId }?.value ?: "Classmate"
        val messages = (messagesState as? UiState.Success)?.data.orEmpty()
        var draft by remember(activeConvId) { mutableStateOf("") }
        val listState = rememberLazyListState()

        LaunchedEffect(messages.size) {
            if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
        }

        Column(modifier = Modifier.fillMaxSize()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(onClick = { onSelectConversation(null) }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to messages")
                    }
                    Box(
                        modifier = Modifier.size(36.dp).background(RoyalIndigoSoft, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(peerName.take(1).uppercase(), color = RoyalIndigo, fontWeight = FontWeight.Bold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(peerName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Private direct message", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            if (messagesState is UiState.Loading) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else if (messages.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    EmptyStateCard(icon = Icons.Rounded.MailOutline, title = "Say hi to $peerName", message = "Your direct messages stay private between you two.")
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(messages, key = { it.id }) { msg ->
                        val isMine = msg.senderUid == currentUserId
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isMine) 16.dp else 4.dp,
                                    bottomEnd = if (isMine) 4.dp else 16.dp,
                                ),
                                color = if (isMine) RoyalIndigo else MaterialTheme.colorScheme.surface,
                                border = if (isMine) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.widthIn(max = 300.dp),
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = formatPortalTimestamp(msg.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isMine) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Message $peerName…") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("dm_message_input"),
                        shape = RoundedCornerShape(24.dp),
                    )
                    FloatingActionButton(
                        onClick = {
                            val txt = draft.trim()
                            if (txt.isNotEmpty()) {
                                onSendMessage(activeConvId, txt) { draft = "" }
                            }
                        },
                        containerColor = RoyalIndigo,
                        contentColor = Color.White,
                        modifier = Modifier.size(48.dp).testTag("dm_send_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send direct message")
                    }
                }
            }
        }
        return
    }

    when (conversationsState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        is UiState.Error -> Box(Modifier.padding(16.dp)) {
            EmptyStateCard(title = "DMs unavailable", message = conversationsState.message)
        }
        is UiState.Success -> {
            val convs = conversationsState.data
            if (convs.isEmpty()) {
                Box(Modifier.padding(16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Rounded.MailOutline,
                        title = "No private chats yet",
                        message = "Tap the message icon on any classmate's post in World Feed or My Dept to start a real-time private DM.",
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(convs, key = { it.id }) { conv ->
                        val peerName = conv.participantNames.entries.firstOrNull { it.key != currentUserId }?.value ?: "Classmate"
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSelectConversation(conv.id) },
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier.size(44.dp).background(RoyalIndigoSoft, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(peerName.take(1).uppercase(), color = RoyalIndigo, style = MaterialTheme.typography.titleMedium)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(peerName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(conv.lastMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(formatPortalTimestamp(conv.updatedAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudyGroupsTabView(
    currentUserId: String,
    defaultDeptCode: String,
    defaultSchoolName: String,
    groupsState: UiState<List<StudyGroup>>,
    activeGroupId: String?,
    messagesState: UiState<List<StudyGroupMessage>>,
    isBusy: Boolean,
    onSelectGroup: (String?) -> Unit,
    onCreateGroup: (name: String, desc: String, dept: String, school: String, onDone: () -> Unit) -> Unit,
    onSendGroupMessage: (String, String, () -> Unit) -> Unit,
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    if (!activeGroupId.isNullOrBlank()) {
        val group = (groupsState as? UiState.Success)?.data?.firstOrNull { it.id == activeGroupId }
        val messages = (messagesState as? UiState.Success)?.data.orEmpty()
        var draft by remember(activeGroupId) { mutableStateOf("") }
        val listState = rememberLazyListState()

        LaunchedEffect(messages.size) {
            if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
        }

        Column(modifier = Modifier.fillMaxSize()) {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(onClick = { onSelectGroup(null) }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to study groups")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(group?.name ?: "Study Group", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = buildString {
                                if (!group?.departmentCode.isNullOrBlank()) append("${group?.departmentCode} • ")
                                append(group?.schoolName?.ifBlank { "All Schools" } ?: "All Schools")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (messagesState is UiState.Loading) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else if (messages.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    EmptyStateCard(icon = Icons.Rounded.Groups, title = "Start the group discussion", message = "Share revision topics, deadlines, and notes with classmates.")
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(messages, key = { it.id }) { msg ->
                        val isMine = msg.senderUid == currentUserId
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
                        ) {
                            if (!isMine) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(start = 6.dp, bottom = 2.dp),
                                ) {
                                    Text(msg.senderName, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    if (msg.senderVerified) BlueVerifiedBadge(sizeDp = 13)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isMine) 16.dp else 4.dp,
                                    bottomEnd = if (isMine) 4.dp else 16.dp,
                                ),
                                color = if (isMine) RoyalIndigo else MaterialTheme.colorScheme.surface,
                                border = if (isMine) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.widthIn(max = 300.dp),
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        formatPortalTimestamp(msg.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isMine) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Message study group…") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("group_message_input"),
                        shape = RoundedCornerShape(24.dp),
                    )
                    FloatingActionButton(
                        onClick = {
                            val txt = draft.trim()
                            if (txt.isNotEmpty()) {
                                onSendGroupMessage(activeGroupId, txt) { draft = "" }
                            }
                        },
                        containerColor = RoyalIndigo,
                        contentColor = Color.White,
                        modifier = Modifier.size(48.dp).testTag("group_send_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send group message")
                    }
                }
            }
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (groupsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is UiState.Error -> Box(Modifier.padding(16.dp)) { EmptyStateCard(title = "Study groups unavailable", message = groupsState.message) }
            is UiState.Success -> {
                val groups = groupsState.data
                if (groups.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Groups,
                            title = "No study groups yet",
                            message = "Create a group for your course, project team, or exam prep.",
                            action = {
                                Button(onClick = { showCreateDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo)) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.size(6.dp))
                                    Text("Create Study Group")
                                }
                            },
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(groups, key = { it.id }) { grp ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onSelectGroup(grp.id) },
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier.size(46.dp).background(RoyalIndigoSoft, RoundedCornerShape(14.dp)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = RoyalIndigo)
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(grp.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        if (grp.description.isNotBlank()) {
                                            Text(grp.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                        Text(
                                            text = "${grp.departmentCode.ifBlank { "ALL" }} • ${grp.schoolName.ifBlank { "Nigeria" }}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    StatusPill("Open", RoyalIndigo, RoyalIndigoSoft)
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = RoyalIndigo,
            contentColor = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp).testTag("create_study_group_fab"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Create study group")
        }
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Study Group") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Group Name (e.g. CSC 201 Exam Prep)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("group_name_input"),
                        shape = RoundedCornerShape(12.dp),
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Short Description") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateGroup(name, desc, defaultDeptCode, defaultSchoolName) { showCreateDialog = false }
                    },
                    enabled = !isBusy && name.trim().length >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                    modifier = Modifier.testTag("group_submit_button"),
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            },
        )
    }
}
