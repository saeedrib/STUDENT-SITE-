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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Department
import com.example.data.model.DeptChatMessage
import com.example.data.model.DeptPost
import com.example.data.model.DeptReply
import com.example.data.model.DmConversation
import com.example.data.model.DmMessage
import com.example.data.model.PostCategory
import com.example.data.model.StudentRecord
import com.example.data.model.StudyGroup
import com.example.data.model.StudyGroupMessage
import com.example.data.model.UiState
import com.example.ui.components.BlueVerifiedBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.RegCodeChip
import com.example.ui.components.StatusPill
import com.example.ui.components.formatPortalTimestamp
import com.example.ui.components.sharePostWithOptionalImage
import com.example.ui.theme.CrimsonFake
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.RoyalIndigoDark
import com.example.ui.theme.RoyalIndigoSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepartmentLoungeScreen(
    currentUserId: String,
    activeStudent: StudentRecord?,
    selectedDeptCode: String,
    departments: List<Department>,
    postsState: UiState<List<DeptPost>>,
    chatState: UiState<List<DeptChatMessage>>,
    repliesState: UiState<List<DeptReply>>,
    dmConversationsState: UiState<List<DmConversation>>,
    activeDmConvId: String?,
    dmMessagesState: UiState<List<DmMessage>>,
    studyGroupsState: UiState<List<StudyGroup>>,
    activeGroupId: String?,
    groupMessagesState: UiState<List<StudyGroupMessage>>,
    initialTab: Int = 0,
    isAdmin: Boolean,
    isBusy: Boolean,
    onChooseDepartment: (code: String, instType: String) -> Unit,
    onCreatePost: (PostCategory, String, String, () -> Unit) -> Unit,
    onToggleLikePost: (DeptPost) -> Unit,
    onDeletePost: (String) -> Unit,
    onOpenReplies: (String?) -> Unit,
    onSendReply: (String, String, () -> Unit) -> Unit,
    onSendChatMessage: (String, () -> Unit) -> Unit,
    onDeleteChatMessage: (String) -> Unit,
    onOpenDmWithPeer: (peerUid: String, peerName: String) -> Unit,
    onSelectDmConversation: (String?) -> Unit,
    onSendDmMessage: (String, String, () -> Unit) -> Unit,
    onSelectStudyGroup: (String?) -> Unit,
    onCreateStudyGroup: (name: String, desc: String, dept: String, school: String, onDone: () -> Unit) -> Unit,
    onSendStudyGroupMessage: (String, String, () -> Unit) -> Unit,
) {
    val context = LocalContext.current
    val activeDeptLocked = activeStudent?.departmentCode?.takeIf { it.isNotBlank() }
    val effectiveDeptCode = activeDeptLocked ?: selectedDeptCode

    var roomTab by remember(initialTab) { mutableIntStateOf(initialTab) } // 0 = Posts, 1 = Dept Chat, 2 = DMs, 3 = Groups

    // If user hasn't picked a department yet (and only on Dept tabs), show clean picker
    if (effectiveDeptCode.isBlank() && roomTab <= 1 && activeDmConvId.isNullOrBlank() && activeGroupId.isNullOrBlank()) {
        DepartmentPickerView(
            departments = departments,
            onPick = onChooseDepartment,
        )
        return
    }

    val deptMeta = departments.firstOrNull { it.code.equals(effectiveDeptCode, ignoreCase = true) }
    val deptDisplayName = deptMeta?.name ?: effectiveDeptCode.ifBlank { "Campus" }

    var showComposer by remember { mutableStateOf(false) }
    var activePostForSheet by remember { mutableStateOf<DeptPost?>(null) }
    var chatDraft by remember { mutableStateOf("") }
    var showSwitchDeptDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp),
        ) {
            // Department Room Header (exclusively scoped badge!)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
            ) {
                Box(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(RoyalIndigo, RoyalIndigoDark)))
                        .padding(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Department private room",
                                    tint = Color(0xFF99F6E4),
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "$effectiveDeptCode ONLY • PRIVATE ROOM",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF99F6E4),
                                )
                            }
                            Text(
                                text = "$deptDisplayName Lounge",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (activeDeptLocked != null) {
                                    "Showing posts & chat exclusively for $deptDisplayName coursemates."
                                } else {
                                    "Only $deptDisplayName members see posts and messages here."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                        }
                        if (activeDeptLocked == null || isAdmin) {
                            TextButton(
                                onClick = { showSwitchDeptDialog = true },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
                            ) {
                                Text("Change")
                            }
                        }
                    }
                }
            }

            // 4-way Switcher: Dept Posts | Dept Chat | DMs | Groups
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                SegmentedButton(
                    selected = roomTab == 0,
                    onClick = { roomTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 4),
                    modifier = Modifier.testTag("lounge_tab_posts"),
                ) { Text("Posts", maxLines = 1) }
                SegmentedButton(
                    selected = roomTab == 1,
                    onClick = { roomTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 4),
                    modifier = Modifier.testTag("lounge_tab_chat"),
                ) { Text("Chat", maxLines = 1) }
                SegmentedButton(
                    selected = roomTab == 2,
                    onClick = { roomTab = 2 },
                    shape = SegmentedButtonDefaults.itemShape(2, 4),
                    modifier = Modifier.testTag("lounge_tab_dms"),
                ) { Text("DMs", maxLines = 1) }
                SegmentedButton(
                    selected = roomTab == 3,
                    onClick = { roomTab = 3 },
                    shape = SegmentedButtonDefaults.itemShape(3, 4),
                    modifier = Modifier.testTag("lounge_tab_groups"),
                ) { Text("Groups", maxLines = 1) }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (roomTab == 0) {
                when (postsState) {
                    is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    is UiState.Error -> Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(title = "Could not load posts", message = postsState.message)
                    }
                    is UiState.Success -> {
                        val posts = postsState.data
                        if (posts.isEmpty()) {
                            Box(Modifier.padding(16.dp)) {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Forum,
                                    title = "No posts in $deptDisplayName yet",
                                    message = "Start the first discussion, share lecture notes, or ask your coursemates a question.",
                                    action = {
                                        Button(
                                            onClick = { showComposer = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.size(6.dp))
                                            Text("Create First Post")
                                        }
                                    },
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp, top = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(posts, key = { it.id }) { post ->
                                    val isLiked = currentUserId in post.likedByUids
                                    DeptPostCard(
                                        post = post,
                                        isLiked = isLiked,
                                        isMine = post.authorUid == currentUserId,
                                        canDelete = post.authorUid == currentUserId || isAdmin,
                                        onLike = { onToggleLikePost(post) },
                                        onReply = {
                                            activePostForSheet = post
                                            onOpenReplies(post.id)
                                        },
                                        onShare = {
                                            sharePostWithOptionalImage(
                                                context,
                                                "${post.authorName} [${post.departmentCode}]: ${post.title}\n${post.body}",
                                                "",
                                            )
                                        },
                                        onMessageAuthor = {
                                            onOpenDmWithPeer(post.authorUid, post.authorName)
                                            roomTab = 2
                                        },
                                        onDelete = { onDeletePost(post.id) },
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (roomTab == 2) {
                FriendsDmTabView(
                    currentUserId = currentUserId,
                    conversationsState = dmConversationsState,
                    activeConvId = activeDmConvId,
                    messagesState = dmMessagesState,
                    onSelectConversation = onSelectDmConversation,
                    onSendMessage = onSendDmMessage,
                )
            } else if (roomTab == 3) {
                StudyGroupsTabView(
                    currentUserId = currentUserId,
                    defaultDeptCode = effectiveDeptCode,
                    defaultSchoolName = activeStudent?.institutionName.orEmpty(),
                    groupsState = studyGroupsState,
                    activeGroupId = activeGroupId,
                    messagesState = groupMessagesState,
                    isBusy = isBusy,
                    onSelectGroup = onSelectStudyGroup,
                    onCreateGroup = onCreateStudyGroup,
                    onSendGroupMessage = onSendStudyGroupMessage,
                )
            } else {
                // Real-time Department Group Chat
                val listState = rememberLazyListState()
                val messages = (chatState as? UiState.Success)?.data.orEmpty()

                LaunchedEffect(messages.size) {
                    if (messages.isNotEmpty()) {
                        listState.animateScrollToItem(messages.lastIndex)
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    when (chatState) {
                        is UiState.Loading -> Box(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) { CircularProgressIndicator() }
                        is UiState.Error -> Box(Modifier.weight(1f).padding(16.dp)) {
                            EmptyStateCard(title = "Chat unavailable", message = chatState.message)
                        }
                        is UiState.Success -> {
                            if (messages.isEmpty()) {
                                Box(Modifier.weight(1f).padding(16.dp), contentAlignment = Alignment.Center) {
                                    EmptyStateCard(
                                        icon = Icons.Rounded.Groups,
                                        title = "Say hello to $deptDisplayName!",
                                        message = "Messages sent here are seen only by students in the $deptDisplayName ($effectiveDeptCode) department.",
                                    )
                                }
                            } else {
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    items(messages, key = { it.id }) { msg ->
                                        ChatBubbleItem(
                                            message = msg,
                                            isMine = msg.senderUid == currentUserId,
                                            canDelete = msg.senderUid == currentUserId || isAdmin,
                                            onDelete = { onDeleteChatMessage(msg.id) },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom chat composer bar
                    Surface(
                        tonalElevation = 3.dp,
                        shadowElevation = 4.dp,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = chatDraft,
                                onValueChange = { chatDraft = it },
                                placeholder = { Text("Message $deptDisplayName mates…") },
                                singleLine = false,
                                maxLines = 3,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dept_chat_input"),
                                shape = RoundedCornerShape(24.dp),
                            )
                            FloatingActionButton(
                                onClick = {
                                    val txt = chatDraft.trim()
                                    if (txt.isNotEmpty()) {
                                        onSendChatMessage(txt) { chatDraft = "" }
                                    }
                                },
                                containerColor = RoyalIndigo,
                                contentColor = Color.White,
                                modifier = Modifier
                                    .size(50.dp)
                                    .testTag("dept_chat_send_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send chat message")
                            }
                        }
                    }
                }
            }
        }

        // FAB for New Post (Posts tab only)
        if (roomTab == 0) {
            FloatingActionButton(
                onClick = { showComposer = true },
                containerColor = RoyalIndigo,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp)
                    .testTag("new_dept_post_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create department post")
            }
        }
    }

    if (showComposer) {
        NewDeptPostDialog(
            departmentLabel = "$deptDisplayName ($effectiveDeptCode)",
            isBusy = isBusy,
            onDismiss = { showComposer = false },
            onSubmit = { cat, title, body ->
                onCreatePost(cat, title, body) { showComposer = false }
            },
        )
    }

    if (showSwitchDeptDialog) {
        SwitchDeptDialog(
            departments = departments,
            currentCode = effectiveDeptCode,
            onDismiss = { showSwitchDeptDialog = false },
            onPick = { code, inst ->
                onChooseDepartment(code, inst)
                showSwitchDeptDialog = false
            },
        )
    }

    val openPost = activePostForSheet
    if (openPost != null) {
        var replyDraft by remember(openPost.id) { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = {
                activePostForSheet = null
                onOpenReplies(null)
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 560.dp)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(openPost.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    IconButton(onClick = {
                        activePostForSheet = null
                        onOpenReplies(null)
                    }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close replies")
                    }
                }
                Text(openPost.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider()
                Text("Coursemate Replies", style = MaterialTheme.typography.titleSmall)

                val replies = (repliesState as? UiState.Success)?.data.orEmpty()
                if (replies.isEmpty()) {
                    Text(
                        "No replies yet. Be the first to respond!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(replies, key = { it.id }) { rep ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(rep.authorName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            if (rep.authorVerified) {
                                                BlueVerifiedBadge(sizeDp = 14)
                                            }
                                        }
                                        Text(formatPortalTimestamp(rep.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(rep.body, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = replyDraft,
                        onValueChange = { replyDraft = it },
                        placeholder = { Text("Write a reply…") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp),
                    )
                    Button(
                        onClick = {
                            val txt = replyDraft.trim()
                            if (txt.isNotEmpty()) {
                                onSendReply(openPost.id, txt) { replyDraft = "" }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Send")
                    }
                }
            }
        }
    }
}

@Composable
private fun DeptPostCard(
    post: DeptPost,
    isLiked: Boolean,
    isMine: Boolean,
    canDelete: Boolean,
    onLike: () -> Unit,
    onReply: () -> Unit,
    onShare: () -> Unit,
    onMessageAuthor: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier.size(38.dp).background(RoyalIndigoSoft, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = post.authorName.take(1).uppercase(),
                            style = MaterialTheme.typography.titleSmall,
                            color = RoyalIndigo,
                        )
                    }
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(post.authorName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (post.authorVerified) {
                                BlueVerifiedBadge(sizeDp = 15)
                            }
                        }
                        Text(
                            text = buildString {
                                if (post.authorRegNumber.isNotBlank()) append("${post.authorRegNumber} • ")
                                append(formatPortalTimestamp(post.createdAt))
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                StatusPill(
                    text = PostCategory.fromRaw(post.category).label,
                    textColor = EmeraldVerified,
                    containerColor = EmeraldSoft,
                )
            }

            Text(post.title, style = MaterialTheme.typography.titleMedium)
            Text(post.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = onLike,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = if (isLiked) RoyalIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                            contentDescription = if (isLiked) "Unlike post" else "Like post",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.size(5.dp))
                        Text(
                            "${post.likeCount}",
                            fontWeight = if (isLiked) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                    TextButton(
                        onClick = onReply,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = "Reply to post", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(5.dp))
                        Text("${post.replyCount}")
                    }
                    TextButton(
                        onClick = onShare,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share post", modifier = Modifier.size(18.dp))
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isMine) {
                        IconButton(onClick = onMessageAuthor) {
                            Icon(Icons.Rounded.MailOutline, contentDescription = "Message classmate", tint = RoyalIndigo, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (canDelete) {
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete post", tint = CrimsonFake)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: DeptChatMessage,
    isMine: Boolean,
    canDelete: Boolean,
    onDelete: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
    ) {
        if (!isMine) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(start = 6.dp, bottom = 3.dp),
            ) {
                Text(message.senderName, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                if (message.senderVerified) {
                    BlueVerifiedBadge(sizeDp = 13)
                }
                if (message.senderRegNumber.isNotBlank()) {
                    RegCodeChip(message.senderRegNumber)
                }
            }
        }
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isMine) 18.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 18.dp,
            ),
            color = if (isMine) RoyalIndigo else MaterialTheme.colorScheme.surface,
            border = if (isMine) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.widthIn(max = 310.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = formatPortalTimestamp(message.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isMine) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete message",
                            tint = if (isMine) Color.White.copy(alpha = 0.75f) else CrimsonFake,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DepartmentPickerView(
    departments: List<Department>,
    onPick: (String, String) -> Unit,
) {
    val options = if (departments.isNotEmpty()) {
        departments
    } else {
        listOf(
            Department(code = "ENG", name = "English", faculty = "Faculty of Arts", institutionType = "University"),
            Department(code = "SOC", name = "Sociology", faculty = "Social Sciences (Mubi)", institutionType = "University"),
            Department(code = "CSC", name = "Computer Science", faculty = "Faculty of Computing", institutionType = "University"),
            Department(code = "ACC", name = "Accountancy", faculty = "School of Business", institutionType = "Polytechnic"),
            Department(code = "EDU", name = "Mathematics Education", faculty = "School of Sciences", institutionType = "College of Education"),
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Choose Your Department", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Once you select your department (e.g. English or Sociology), you will only see posts and live chat from your own department mates.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(options, key = { it.code }) { dept ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onPick(dept.code, dept.institutionType) }
                    .testTag("pick_dept_${dept.code.lowercase()}"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier.size(48.dp).background(RoyalIndigoSoft, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.School, contentDescription = null, tint = RoyalIndigo)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(dept.name, style = MaterialTheme.typography.titleMedium)
                        Text("${dept.code} • ${dept.faculty} • ${dept.institutionType}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusPill("Join", RoyalIndigo, RoyalIndigoSoft)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewDeptPostDialog(
    departmentLabel: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (PostCategory, String, String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(PostCategory.DISCUSSION) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Post to $departmentLabel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PostCategory.entries.take(2).forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.label) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PostCategory.entries.drop(2).forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.label) })
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Headline") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dept_post_title_input"),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Share notes, question, or update…") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth().testTag("dept_post_body_input"),
                    shape = RoundedCornerShape(12.dp),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(category, title, body) },
                enabled = !isBusy && title.isNotBlank() && body.isNotBlank(),
                modifier = Modifier.testTag("dept_post_submit_button"),
            ) { Text("Post") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwitchDeptDialog(
    departments: List<Department>,
    currentCode: String,
    onDismiss: () -> Unit,
    onPick: (String, String) -> Unit,
) {
    val options = if (departments.isNotEmpty()) departments else listOf(
        Department(code = "ENG", name = "English", institutionType = "University"),
        Department(code = "SOC", name = "Sociology", institutionType = "University"),
        Department(code = "CSC", name = "Computer Science", institutionType = "University"),
        Department(code = "ACC", name = "Accountancy", institutionType = "Polytechnic"),
        Department(code = "EDU", name = "Mathematics Education", institutionType = "College of Education"),
    )
    var selected by remember { mutableStateOf(options.firstOrNull { it.code == currentCode } ?: options.first()) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Switch Department Room") },
        text = {
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(
                    value = "${selected.code} • ${selected.name}",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Department") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(12.dp),
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    options.forEach { d ->
                        DropdownMenuItem(
                            text = { Text("${d.code} • ${d.name}") },
                            onClick = { selected = d; expanded = false },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onPick(selected.code, selected.institutionType) }) { Text("Enter Room") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
