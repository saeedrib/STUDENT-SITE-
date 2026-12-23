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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Announcement
import com.example.data.model.Department
import com.example.data.model.StudentRecord
import com.example.data.model.UiState
import com.example.data.model.UpdateCategory
import com.example.data.model.WorldComment
import com.example.data.model.WorldPost
import com.example.ui.components.BlueVerifiedBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PortalImageUtils
import com.example.ui.components.formatPortalTimestamp
import com.example.ui.components.sharePostWithOptionalImage
import com.example.ui.theme.AmberExam
import com.example.ui.theme.CrimsonFake
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.RoyalIndigoSoft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldFeedAndHomeScreen(
    currentUserId: String,
    activeStudent: StudentRecord?,
    isAdmin: Boolean,
    isBusy: Boolean,
    announcementsState: UiState<List<Announcement>>,
    departments: List<Department>,
    selectedCategory: UpdateCategory?,
    selectedDeptCode: String,
    worldPostsState: UiState<List<WorldPost>>,
    commentsState: UiState<List<WorldComment>>,
    onSelectCategory: (UpdateCategory?) -> Unit,
    onSelectDept: (String) -> Unit,
    onNavigateToVerify: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onCreateWorldPost: (
        body: String,
        imageBase64: String,
        onDone: () -> Unit,
    ) -> Unit,
    onToggleLikeWorldPost: (WorldPost) -> Unit,
    onToggleStarWorldPost: (WorldPost) -> Unit,
    onDeleteWorldPost: (String) -> Unit,
    onOpenWorldComments: (String?) -> Unit,
    onAddWorldComment: (String, String, () -> Unit) -> Unit,
    onDeleteWorldComment: (postId: String, commentId: String) -> Unit,
    onMessagePeer: (peerUid: String, peerName: String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeTab by remember { mutableIntStateOf(0) } // 0 = World Feed, 1 = Dept Updates
    var showPostTypeSheet by remember { mutableStateOf(false) }
    var composerIncludesPhoto by remember { mutableStateOf(false) }
    var showNewPostDialog by remember { mutableStateOf(false) }
    var activePostForComments by remember { mutableStateOf<WorldPost?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 780.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Student Site",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (activeStudent?.verifiedBadge == true) {
                            BlueVerifiedBadge(sizeDp = 18)
                        }
                    }
                    Text(
                        text = activeStudent?.institutionName?.takeIf { it.isNotBlank() }
                            ?: "Connecting Nigerian students nationwide",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (isAdmin) {
                    IconButton(
                        onClick = onNavigateToAdmin,
                        modifier = Modifier.testTag("home_admin_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = "Open Admin Dashboard",
                            tint = RoyalIndigo,
                        )
                    }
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
                    icon = { Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("home_tab_world"),
                ) {
                    Text("World Feed")
                }
                SegmentedButton(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    icon = { Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("home_tab_updates"),
                ) {
                    Text("Dept Updates")
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (activeTab == 1) {
                Box(modifier = Modifier.weight(1f)) {
                    StudentFeedScreen(
                        announcementsState = announcementsState,
                        departments = departments,
                        activeStudent = activeStudent,
                        selectedCategory = selectedCategory,
                        selectedDeptCode = selectedDeptCode,
                        isAdmin = isAdmin,
                        onSelectCategory = onSelectCategory,
                        onSelectDept = onSelectDept,
                        onNavigateToVerify = onNavigateToVerify,
                        onNavigateToAdmin = onNavigateToAdmin,
                    )
                }
            } else {
                when (worldPostsState) {
                    is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    is UiState.Error -> Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Public,
                            title = "Could not load World Feed",
                            message = worldPostsState.message,
                        )
                    }
                    is UiState.Success -> {
                        val posts = worldPostsState.data
                        if (posts.isEmpty()) {
                            Box(Modifier.padding(16.dp)) {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Public,
                                    title = "Be the first to share!",
                                    message = "Post campus updates and clear photos with students across Nigeria.",
                                    action = {
                                        Button(
                                            onClick = { showPostTypeSheet = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.size(6.dp))
                                            Text("Create Post")
                                        }
                                    },
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 92.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(posts, key = { it.id }) { post ->
                                    val isLiked = currentUserId in post.likedByUids
                                    val isStarred = currentUserId in post.starredByUids
                                    WorldPostCard(
                                        post = post,
                                        isLiked = isLiked,
                                        isStarred = isStarred,
                                        isMine = post.authorUid == currentUserId,
                                        canDelete = post.authorUid == currentUserId || isAdmin,
                                        onLike = { onToggleLikeWorldPost(post) },
                                        onStar = { onToggleStarWorldPost(post) },
                                        onComment = {
                                            activePostForComments = post
                                            onOpenWorldComments(post.id)
                                        },
                                        onShare = {
                                            val text = "${post.authorName} (${post.schoolName.ifBlank { "Student Site" }}): ${post.body}"
                                            scope.launch(Dispatchers.IO) {
                                                sharePostWithOptionalImage(context, text, post.imageBase64)
                                            }
                                        },
                                        onMessageAuthor = {
                                            onMessagePeer(post.authorUid, post.authorName)
                                        },
                                        onDelete = { onDeleteWorldPost(post.id) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (activeTab == 0) {
            FloatingActionButton(
                onClick = { showPostTypeSheet = true },
                containerColor = RoyalIndigo,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp)
                    .testTag("world_new_post_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create post")
            }
        }
    }

    // Clean Post Type Selector Sheet: Photos & Text Only (NO video!)
    if (showPostTypeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPostTypeSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Create a Post",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Choose what you want to share with Nigerian students.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            showPostTypeSheet = false
                            composerIncludesPhoto = true
                            showNewPostDialog = true
                        }
                        .testTag("post_type_photo_option"),
                    shape = RoundedCornerShape(16.dp),
                    color = RoyalIndigoSoft,
                    border = BorderStroke(1.dp, RoyalIndigo.copy(alpha = 0.25f)),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(RoyalIndigo.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = RoyalIndigo)
                        }
                        Column {
                            Text("Photo Post", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Share a clear photo with a caption",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            showPostTypeSheet = false
                            composerIncludesPhoto = false
                            showNewPostDialog = true
                        }
                        .testTag("post_type_text_option"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Article, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                        }
                        Column {
                            Text("Text Only", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Post an update, question, or campus gist",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNewPostDialog) {
        NewWorldPostDialog(
            includePhotoSection = composerIncludesPhoto,
            isBusy = isBusy,
            onDismiss = { showNewPostDialog = false },
            onSubmit = { body, imageBase64 ->
                onCreateWorldPost(body, imageBase64) {
                    showNewPostDialog = false
                }
            },
        )
    }

    val commentingPost = activePostForComments
    if (commentingPost != null) {
        var commentDraft by remember(commentingPost.id) { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = {
                activePostForComments = null
                onOpenWorldComments(null)
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 540.dp)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Comments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = {
                        activePostForComments = null
                        onOpenWorldComments(null)
                    }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close comments")
                    }
                }
                Text(
                    commentingPost.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                HorizontalDivider()

                val comments = (commentsState as? UiState.Success)?.data.orEmpty()
                if (comments.isEmpty()) {
                    Text(
                        "No comments yet. Say something!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(comments, key = { it.id }) { c ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text(
                                                c.authorName,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (c.authorVerified) BlueVerifiedBadge(sizeDp = 14)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                formatPortalTimestamp(c.createdAt),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            if (c.authorUid == currentUserId || isAdmin) {
                                                IconButton(
                                                    onClick = { onDeleteWorldComment(commentingPost.id, c.id) },
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.DeleteOutline,
                                                        contentDescription = "Delete comment",
                                                        tint = CrimsonFake,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Text(c.body, style = MaterialTheme.typography.bodyMedium)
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
                        value = commentDraft,
                        onValueChange = { commentDraft = it },
                        placeholder = { Text("Write a comment…") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("world_comment_input"),
                        shape = RoundedCornerShape(20.dp),
                    )
                    Button(
                        onClick = {
                            val txt = commentDraft.trim()
                            if (txt.isNotEmpty()) {
                                onAddWorldComment(commentingPost.id, txt) { commentDraft = "" }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp).testTag("world_comment_send_button"),
                    ) { Text("Send") }
                }
            }
        }
    }
}

@Composable
private fun WorldPostCard(
    post: WorldPost,
    isLiked: Boolean,
    isStarred: Boolean,
    isMine: Boolean,
    canDelete: Boolean,
    onLike: () -> Unit,
    onStar: () -> Unit,
    onComment: () -> Unit,
    onShare: () -> Unit,
    onMessageAuthor: () -> Unit,
    onDelete: () -> Unit,
) {
    val decodedImg = remember(post.imageBase64) {
        PortalImageUtils.decodeBase64ToImageBitmap(post.imageBase64)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        modifier = Modifier.size(40.dp).background(RoyalIndigoSoft, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            post.authorName.take(1).uppercase(),
                            style = MaterialTheme.typography.titleSmall,
                            color = RoyalIndigo,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                post.authorName,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (post.authorVerified) BlueVerifiedBadge(sizeDp = 15)
                        }
                        Text(
                            text = buildString {
                                if (post.schoolName.isNotBlank()) append("${post.schoolName.take(26)} • ")
                                if (post.departmentCode.isNotBlank()) append("${post.departmentCode} • ")
                                append(formatPortalTimestamp(post.createdAt))
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (!isMine) {
                    IconButton(onClick = onMessageAuthor) {
                        Icon(
                            Icons.Rounded.MailOutline,
                            contentDescription = "Send direct message",
                            tint = RoyalIndigo,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete post",
                            tint = CrimsonFake,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Text(post.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)

            if (decodedImg != null) {
                Image(
                    bitmap = decodedImg,
                    contentDescription = "Post photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 160.dp, max = 360.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Crop,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Live Action Bar: Like, Comment, Star (1 tap = 1 Star), Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onLike,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = if (isLiked) RoyalIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("world_like_${post.id}"),
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = if (isLiked) "Unlike post" else "Like post",
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.size(4.dp))
                    Text("${post.likeCount}", fontWeight = if (isLiked) FontWeight.Bold else FontWeight.Normal)
                }

                TextButton(
                    onClick = onComment,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("world_comment_${post.id}"),
                ) {
                    Icon(
                        Icons.Rounded.ChatBubbleOutline,
                        contentDescription = "Comment on post",
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.size(4.dp))
                    Text("${post.commentCount}")
                }

                TextButton(
                    onClick = onStar,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = if (isStarred) AmberExam else MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("world_star_${post.id}"),
                ) {
                    Icon(
                        imageVector = if (isStarred) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                        contentDescription = if (isStarred) "Remove star" else "Give 1 star",
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.size(4.dp))
                    Text("${post.starCount}", fontWeight = if (isStarred) FontWeight.Bold else FontWeight.Normal)
                }

                TextButton(
                    onClick = onShare,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("world_share_${post.id}"),
                ) {
                    Icon(
                        Icons.Rounded.Share,
                        contentDescription = "Share post",
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.size(4.dp))
                    Text("Share")
                }
            }
        }
    }
}

@Composable
private fun NewWorldPostDialog(
    includePhotoSection: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (body: String, imageBase64: String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var body by remember { mutableStateOf("") }
    var imageBase64 by remember { mutableStateOf("") }
    var mediaMessage by remember { mutableStateOf<String?>(null) }
    var mediaError by remember { mutableStateOf<String?>(null) }

    val previewBitmap = remember(imageBase64) {
        PortalImageUtils.decodeBase64ToImageBitmap(imageBase64)
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            mediaError = null
            scope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    PortalImageUtils.uriToCompactBase64(context, uri)
                }
                if (encoded != null) {
                    imageBase64 = encoded
                    mediaMessage = "Clear photo attached (${encoded.length / 1024} KB)"
                } else {
                    mediaError = "Could not process photo. Try another image."
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (includePhotoSection) "New Photo Post" else "New Text Post") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("What's happening on your campus?") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth().testTag("world_post_body_input"),
                    shape = RoundedCornerShape(12.dp),
                )

                if (includePhotoSection) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("world_pick_photo_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(8.dp))
                        Text(if (imageBase64.isBlank()) "Choose Clear Photo" else "Change Photo")
                    }
                }

                if (previewBitmap != null) {
                    Image(
                        bitmap = previewBitmap,
                        contentDescription = "Selected photo preview",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop,
                    )
                }

                if (mediaMessage != null) {
                    Text(
                        mediaMessage.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalIndigo,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                if (mediaError != null) {
                    Text(
                        mediaError.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonFake,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(body, imageBase64) },
                enabled = !isBusy && body.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo),
                modifier = Modifier.testTag("world_post_submit_button"),
            ) { Text("Post") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
