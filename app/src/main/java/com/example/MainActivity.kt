package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.auth.createStudentFirebaseAuth
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.auth.signInStudentFirebaseAuth
import com.example.data.auth.signOutGoogle
import com.example.data.firebase.CampusCommunityRepository
import com.example.data.firebase.PortalRepository
import com.example.data.model.InstitutionType
import com.example.data.model.RegFormatEngine
import com.example.data.model.RegNumberUtils
import com.example.data.model.RegVerificationResult
import com.example.data.model.UiState
import com.example.ui.components.AppUpdateAvailableDialog
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.DepartmentLoungeScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.PortalAuthScreen
import com.example.ui.screens.StudentProfileScreen
import com.example.ui.screens.StudentToolsScreen
import com.example.ui.screens.WorldFeedAndHomeScreen
import com.example.ui.theme.CrimsonFake
import com.example.ui.theme.StudentPortalTheme
import com.example.ui.viewmodel.AppDestination
import com.example.ui.viewmodel.PortalViewModel
import kotlinx.coroutines.launch
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        StartupCrashGuard.install(applicationContext)
        val firebaseInitError = try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
            if (FirebaseApp.getApps(this).isEmpty()) {
                "FirebaseApp is not initialized. Verify app/google-services.json was included in this APK build."
            } else {
                null
            }
        } catch (t: Throwable) {
            "${t.javaClass.simpleName}: ${t.message.orEmpty()}"
        }
        enableEdgeToEdge()
        setContent {
            StudentPortalTheme {
                AppRoot(startupFirebaseError = firebaseInitError)
            }
        }
    }
}

private data class PendingRegistration(
    val fullName: String,
    val regNumber: String,
    val jambNumber: String,
    val email: String,
    val deptCode: String,
    val institutionType: String,
    val institutionName: String,
    val level: String,
    val password: String,
)

@Composable
private fun AppRoot(startupFirebaseError: String? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var lastCrashTrace by remember { mutableStateOf(StartupCrashGuard.readLastCrash(context)) }

    if (startupFirebaseError != null) {
        StartupErrorRecoveryScreen(
            title = "App Configuration Missing",
            details = startupFirebaseError,
            onRetry = {
                StartupCrashGuard.clearLastCrash(context)
                (context as? ComponentActivity)?.recreate()
            },
        )
        return
    }

    if (lastCrashTrace != null) {
        StartupErrorRecoveryScreen(
            title = "Last Crash Details",
            details = lastCrashTrace.orEmpty(),
            onRetry = {
                StartupCrashGuard.clearLastCrash(context)
                lastCrashTrace = null
            },
        )
        return
    }

    val credentialManager = remember(context) { CredentialManager.create(context) }

    val authInstance = remember {
        runCatching { Firebase.auth }.getOrNull()
    }
    if (authInstance == null) {
        StartupErrorRecoveryScreen(
            title = "Firebase Auth Unavailable",
            details = "Unable to initialize Firebase Auth. Ensure app/google-services.json matches com.aistudio.studentportal.kqzmtv.",
            onRetry = { (context as? ComponentActivity)?.recreate() },
        )
        return
    }

    var currentUser by remember { mutableStateOf(authInstance.currentUser) }
    var guestVerificationResult by remember { mutableStateOf<RegVerificationResult>(RegVerificationResult.Idle) }
    var guestBusy by remember { mutableStateOf(false) }
    var guestErrorMessage by remember { mutableStateOf<String?>(null) }
    var pendingRegistration by remember { mutableStateOf<PendingRegistration?>(null) }

    DisposableEffect(authInstance) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        authInstance.addAuthStateListener(listener)
        onDispose { authInstance.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        PortalAuthScreen(
            departments = emptyList(),
            verificationResult = guestVerificationResult,
            isAdmin = false,
            isBusy = guestBusy,
            isFirebaseSignedIn = false,
            userEmail = "",
            localErrorMessage = guestErrorMessage,
            onVerifyReg = { rawReg, schoolName, instType ->
                guestErrorMessage = null
                val formatted = RegNumberUtils.formatRegNumber(rawReg)
                if (!RegNumberUtils.isValidRegNumberInput(rawReg)) {
                    guestVerificationResult = RegVerificationResult.InvalidFormat(
                        input = formatted.ifBlank { rawReg },
                        reason = "Enter a valid Reg Number starting with letters or year (e.g. FSS/..., FS/..., or 24U/...).",
                    )
                } else {
                    val regKey = RegNumberUtils.normalizeRegKey(rawReg)
                    val parsed = RegFormatEngine.matchPattern(
                        rawInput = formatted,
                        customRules = emptyList(),
                        selectedSchoolName = schoolName,
                        selectedInstitutionType = instType,
                    )
                    guestVerificationResult = if (parsed != null) {
                        RegVerificationResult.FormatMatched(
                            formattedInput = formatted,
                            regKey = regKey,
                            parsed = parsed,
                        )
                    } else {
                        RegVerificationResult.FakeNotFound(
                            formattedInput = formatted,
                            regKey = regKey,
                        )
                    }
                }
            },
            onLogin = { regOrEmail, pass ->
                guestErrorMessage = null
                guestBusy = true
                scope.launch {
                    val result = signInStudentFirebaseAuth(regOrEmail, pass)
                    guestBusy = false
                    result.onSuccess {
                        currentUser = Firebase.auth.currentUser
                    }.onFailure { err ->
                        val msg = err.localizedMessage.orEmpty()
                        guestErrorMessage = when {
                            msg.contains("invalid", ignoreCase = true) ||
                                msg.contains("wrong-password", ignoreCase = true) ||
                                msg.contains("user-not-found", ignoreCase = true) ||
                                msg.contains("credential", ignoreCase = true) ->
                                "Incorrect Reg Number/Email or Password. Register first if you are new."
                            else -> msg.ifBlank { "Unable to sign in. Check your details and internet." }
                        }
                    }
                }
            },
            onRegister = { fullName, reg, jamb, email, dept, instType, instName, level, pass ->
                guestErrorMessage = null
                guestBusy = true
                pendingRegistration = PendingRegistration(
                    fullName = fullName,
                    regNumber = reg,
                    jambNumber = jamb,
                    email = email,
                    deptCode = dept,
                    institutionType = instType,
                    institutionName = instName,
                    level = level,
                    password = pass,
                )
                scope.launch {
                    val result = createStudentFirebaseAuth(reg, email, pass)
                    guestBusy = false
                    result.onSuccess {
                        currentUser = Firebase.auth.currentUser
                    }.onFailure { err ->
                        pendingRegistration = null
                        val msg = err.localizedMessage.orEmpty()
                        guestErrorMessage = if (msg.contains("already in use", ignoreCase = true)) {
                            "This Reg Number or Email is already registered. Please switch to the Login tab."
                        } else {
                            msg.ifBlank { "Could not create account. Please try again." }
                        }
                    }
                }
            },
            onGoogleSignIn = {
                guestErrorMessage = null
                guestBusy = true
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = credentialManager,
                    scope = scope,
                    onAuthSuccess = {
                        guestBusy = false
                        currentUser = Firebase.auth.currentUser
                    },
                    onAuthError = { msg ->
                        guestBusy = false
                        guestErrorMessage = msg
                    },
                    onAuthCancelled = {
                        guestBusy = false
                    },
                )
            },
        )
    } else {
        key(user.uid) {
            AuthenticatedPortalApp(
                currentUserId = user.uid,
                userEmail = user.email.orEmpty(),
                userDisplayName = user.displayName.orEmpty().ifBlank { user.email?.substringBefore("@").orEmpty() },
                pendingRegistration = pendingRegistration,
                onClearPendingRegistration = { pendingRegistration = null },
            )
        }
    }
}

@Composable
private fun AuthenticatedPortalApp(
    currentUserId: String,
    userEmail: String,
    userDisplayName: String,
    pendingRegistration: PendingRegistration? = null,
    onClearPendingRegistration: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: PortalViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                PortalViewModel(
                    repository = PortalRepository(db),
                    communityRepository = CampusCommunityRepository(db),
                    currentUserId = currentUserId,
                    currentUserDisplayName = userDisplayName.ifBlank { "Portal Admin" },
                )
            }
        },
    )

    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val activeStudent by viewModel.activeStudentSession.collectAsStateWithLifecycle()
    val portalGateDismissed by viewModel.portalGateDismissed.collectAsStateWithLifecycle()
    val verificationResult by viewModel.verificationResult.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()

    val departmentsState by viewModel.activeDepartmentsState.collectAsStateWithLifecycle()
    val announcementsState by viewModel.publishedAnnouncementsState.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedDept by viewModel.selectedDepartmentFilter.collectAsStateWithLifecycle()

    val selectedLoungeDept by viewModel.selectedLoungeDept.collectAsStateWithLifecycle()
    val loungePostsState by viewModel.loungePostsState.collectAsStateWithLifecycle()
    val loungeChatState by viewModel.loungeChatState.collectAsStateWithLifecycle()
    val activePostRepliesState by viewModel.activePostRepliesState.collectAsStateWithLifecycle()

    val marketplaceItemsState by viewModel.marketplaceItemsState.collectAsStateWithLifecycle()
    val worldPostsState by viewModel.worldPostsState.collectAsStateWithLifecycle()
    val worldCommentsState by viewModel.activeWorldCommentsState.collectAsStateWithLifecycle()
    val dmConversationsState by viewModel.dmConversationsState.collectAsStateWithLifecycle()
    val activeDmConvId by viewModel.activeDmConvId.collectAsStateWithLifecycle()
    val dmMessagesState by viewModel.activeDmMessagesState.collectAsStateWithLifecycle()
    val studyGroupsState by viewModel.studyGroupsState.collectAsStateWithLifecycle()
    val activeGroupId by viewModel.activeGroupId.collectAsStateWithLifecycle()
    val groupMessagesState by viewModel.activeGroupMessagesState.collectAsStateWithLifecycle()
    val pastQuestionsState by viewModel.pastQuestionsState.collectAsStateWithLifecycle()

    val adminDeptsState by viewModel.adminDepartmentsState.collectAsStateWithLifecycle()
    val adminRegistryState by viewModel.adminRegistryState.collectAsStateWithLifecycle()
    val adminStudentsState by viewModel.adminStudentsState.collectAsStateWithLifecycle()
    val adminAnnouncementsState by viewModel.adminAnnouncementsState.collectAsStateWithLifecycle()
    val adminPatternsState by viewModel.adminPatternsState.collectAsStateWithLifecycle()
    val myWithdrawalsState by viewModel.myWithdrawalRequestsState.collectAsStateWithLifecycle()
    val adminWithdrawalsState by viewModel.adminWithdrawalRequestsState.collectAsStateWithLifecycle()
    val appUpdateInfoState by viewModel.appUpdateInfoState.collectAsStateWithLifecycle()

    val activeDepartments = (departmentsState as? UiState.Success)?.data.orEmpty()
    val myWithdrawals = (myWithdrawalsState as? UiState.Success)?.data.orEmpty()
    val appUpdateInfo = (appUpdateInfoState as? UiState.Success)?.data

    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    var loungeInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var showPortalAuthOverlay by rememberSaveable { mutableStateOf(false) }
    var showAdminOverlay by rememberSaveable { mutableStateOf(false) }
    var dismissedUpdateVersion by rememberSaveable { mutableStateOf(0L) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(pendingRegistration) {
        val pending = pendingRegistration ?: return@LaunchedEffect
        onClearPendingRegistration()
        viewModel.registerStudent(
            fullName = pending.fullName,
            rawRegNumber = pending.regNumber,
            rawJambNumber = pending.jambNumber,
            email = pending.email,
            departmentCode = pending.deptCode,
            institutionType = pending.institutionType,
            institutionName = pending.institutionName,
            level = pending.level,
            password = pending.password,
        ) {
            showPortalAuthOverlay = false
            currentDestination = AppDestination.HOME
        }
    }

    LaunchedEffect(feedback) {
        val current = feedback ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(current.message)
        viewModel.clearFeedback()
    }

    val destinations = remember { AppDestination.entries }

    val handleGoogleSignOut = {
        signOutGoogle(credentialManager, scope)
    }

    val isSyntheticStudentEmail = userEmail.endsWith("@students.studentportal.app", ignoreCase = true)
    val showChrome = !showPortalAuthOverlay && !showAdminOverlay && (activeStudent != null || (isAdmin && portalGateDismissed))

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = if (feedback?.isError == true) CrimsonFake else MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface,
                )
            }
        },
        bottomBar = {
            if (showChrome) {
                BoxWithConstraints {
                    if (maxWidth < 600.dp) {
                        NavigationBar {
                            destinations.forEach { dest ->
                                val selected = currentDestination == dest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (dest == AppDestination.LOUNGE) loungeInitialTab = 0
                                        currentDestination = dest
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = destinationIcon(dest, selected),
                                            contentDescription = dest.label,
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_${dest.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        if (showPortalAuthOverlay || (activeStudent == null && !(isAdmin && portalGateDismissed))) {
            BackHandler(enabled = showPortalAuthOverlay) {
                showPortalAuthOverlay = false
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                PortalAuthScreen(
                    departments = activeDepartments,
                    verificationResult = verificationResult,
                    isAdmin = isAdmin,
                    isBusy = isBusy,
                    isFirebaseSignedIn = true,
                    userEmail = if (isSyntheticStudentEmail) "" else userEmail,
                    onVerifyReg = { raw, school, instType ->
                        viewModel.verifyRegNumber(raw, school, instType)
                    },
                    onLogin = { reg, pass ->
                        viewModel.loginStudent(reg, pass) {
                            showPortalAuthOverlay = false
                            currentDestination = AppDestination.HOME
                        }
                    },
                    onRegister = { fullName, reg, jamb, email, dept, instType, instName, level, pass ->
                        viewModel.registerStudent(
                            fullName = fullName,
                            rawRegNumber = reg,
                            rawJambNumber = jamb,
                            email = email,
                            departmentCode = dept,
                            institutionType = instType,
                            institutionName = instName,
                            level = level,
                            password = pass,
                        ) {
                            showPortalAuthOverlay = false
                            currentDestination = AppDestination.HOME
                        }
                    },
                    onOpenAdminDashboard = {
                        viewModel.continueAsAdminOrGuest()
                        showPortalAuthOverlay = false
                        showAdminOverlay = true
                    },
                    onSignOutGoogle = handleGoogleSignOut,
                )
            }
        } else if (showAdminOverlay && isAdmin) {
            BackHandler { showAdminOverlay = false }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                AdminDashboardScreen(
                    departmentsState = adminDeptsState,
                    registryState = adminRegistryState,
                    studentsState = adminStudentsState,
                    announcementsState = adminAnnouncementsState,
                    patternsState = adminPatternsState,
                    isBusy = isBusy,
                    adminName = userDisplayName.ifBlank { "Admin" },
                    onLoadStarterData = { viewModel.loadStarterSchoolData() },
                    onAddSingleReg = { reg, inst, dept, lvl, name ->
                        viewModel.addSingleRegistryEntry(reg, inst, dept, lvl, name)
                    },
                    onAddBatchReg = { prefix, start, end, pad, inst, dept, lvl ->
                        viewModel.addBatchRegistryEntries(prefix, start, end, pad, inst, dept, lvl)
                    },
                    onSetRegistryStatus = { key, status -> viewModel.setRegistryStatus(key, status) },
                    onSetStudentStatus = { key, status -> viewModel.setStudentAccountStatus(key, status) },
                    onSaveAnnouncement = { id, title, body, cat, dept, inst, lvl, pinned, pub, dateLabel, venue ->
                        viewModel.saveAnnouncement(id, title, body, cat, dept, inst, lvl, pinned, pub, dateLabel, venue)
                    },
                    onDeleteAnnouncement = { viewModel.deleteAnnouncement(it) },
                    onSaveDepartment = { id, code, name, faculty, inst, prefix, active ->
                        viewModel.saveDepartment(id, code, name, faculty, inst, prefix, active)
                    },
                    onToggleDepartmentActive = { id, active -> viewModel.toggleDepartmentActive(id, active) },
                    onDeleteDepartment = { viewModel.deleteDepartment(it) },
                    onSavePattern = { school, inst, sample, regex, notes ->
                        viewModel.saveRegPatternRule(school, inst, sample, regex, notes)
                    },
                    onDeletePattern = { viewModel.deleteRegPatternRule(it) },
                    withdrawalsState = adminWithdrawalsState,
                    onUpdateWithdrawalStatus = { reqId, status, note ->
                        viewModel.updateWithdrawalStatus(reqId, status, note)
                    },
                    appUpdateInfo = appUpdateInfo,
                    onPublishAppUpdate = { code, name, url, notes, force ->
                        viewModel.publishAppUpdate(code, name, url, notes, force)
                    },
                )
            }
        } else {
            if (currentDestination != AppDestination.HOME) {
                BackHandler { currentDestination = AppDestination.HOME }
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                val useRail = maxWidth >= 600.dp
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(
                            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentDestination == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        if (dest == AppDestination.LOUNGE) loungeInitialTab = 0
                                        currentDestination = dest
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = destinationIcon(dest, selected),
                                            contentDescription = dest.label,
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    modifier = Modifier.testTag("rail_${dest.name.lowercase()}"),
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (currentDestination) {
                            AppDestination.HOME -> WorldFeedAndHomeScreen(
                                currentUserId = currentUserId,
                                activeStudent = activeStudent,
                                isAdmin = isAdmin,
                                isBusy = isBusy,
                                announcementsState = announcementsState,
                                departments = activeDepartments,
                                selectedCategory = selectedCategory,
                                selectedDeptCode = selectedDept,
                                worldPostsState = worldPostsState,
                                commentsState = worldCommentsState,
                                onSelectCategory = { viewModel.selectCategory(it) },
                                onSelectDept = { viewModel.selectDepartmentFilter(it) },
                                onNavigateToVerify = { currentDestination = AppDestination.TOOLS },
                                onNavigateToAdmin = {
                                    if (isAdmin) showAdminOverlay = true
                                },
                                onCreateWorldPost = { body, imageBase64, onDone ->
                                    viewModel.createWorldPost(body, imageBase64, onDone)
                                },
                                onToggleLikeWorldPost = { viewModel.toggleLikeWorldPost(it) },
                                onToggleStarWorldPost = { viewModel.toggleStarWorldPost(it) },
                                onDeleteWorldPost = { viewModel.deleteWorldPost(it) },
                                onOpenWorldComments = { viewModel.openWorldComments(it) },
                                onAddWorldComment = { postId, body, onDone ->
                                    viewModel.addWorldComment(postId, body, onDone)
                                },
                                onDeleteWorldComment = { postId, commentId ->
                                    viewModel.deleteWorldComment(postId, commentId)
                                },
                                onMessagePeer = { peerUid, peerName ->
                                    viewModel.openDmWithPeer(peerUid, peerName) {
                                        loungeInitialTab = 2
                                        currentDestination = AppDestination.LOUNGE
                                    }
                                },
                            )
                            AppDestination.LOUNGE -> DepartmentLoungeScreen(
                                currentUserId = currentUserId,
                                activeStudent = activeStudent,
                                selectedDeptCode = selectedLoungeDept,
                                departments = activeDepartments,
                                postsState = loungePostsState,
                                chatState = loungeChatState,
                                repliesState = activePostRepliesState,
                                dmConversationsState = dmConversationsState,
                                activeDmConvId = activeDmConvId,
                                dmMessagesState = dmMessagesState,
                                studyGroupsState = studyGroupsState,
                                activeGroupId = activeGroupId,
                                groupMessagesState = groupMessagesState,
                                initialTab = loungeInitialTab,
                                isAdmin = isAdmin,
                                isBusy = isBusy,
                                onChooseDepartment = { code, inst -> viewModel.chooseLoungeDepartment(code, inst) },
                                onCreatePost = { cat, title, body, onDone ->
                                    viewModel.createDeptPost(cat, title, body, onDone)
                                },
                                onToggleLikePost = { viewModel.toggleLikeDeptPost(it) },
                                onDeletePost = { viewModel.deleteDeptPost(it) },
                                onOpenReplies = { viewModel.openPostReplies(it) },
                                onSendReply = { postId, body, onDone ->
                                    viewModel.sendPostReply(postId, body, onDone)
                                },
                                onSendChatMessage = { text, onDone ->
                                    viewModel.sendDeptChatMessage(text, onDone)
                                },
                                onDeleteChatMessage = { viewModel.deleteDeptChatMessage(it) },
                                onOpenDmWithPeer = { peerUid, peerName ->
                                    viewModel.openDmWithPeer(peerUid, peerName)
                                },
                                onSelectDmConversation = { viewModel.selectDmConversation(it) },
                                onSendDmMessage = { convId, txt, onDone ->
                                    viewModel.sendDmMessage(convId, txt, onDone)
                                },
                                onSelectStudyGroup = { viewModel.selectStudyGroup(it) },
                                onCreateStudyGroup = { name, desc, dept, school, onDone ->
                                    viewModel.createStudyGroup(name, desc, dept, school, onDone)
                                },
                                onSendStudyGroupMessage = { groupId, txt, onDone ->
                                    viewModel.sendStudyGroupMessage(groupId, txt, onDone)
                                },
                            )
                            AppDestination.MARKET -> MarketplaceScreen(
                                itemsState = marketplaceItemsState,
                                currentUserId = currentUserId,
                                activeStudent = activeStudent,
                                isAdmin = isAdmin,
                                isBusy = isBusy,
                                onCreateItem = { title, desc, price, cat, cond, school, phone, base64, onDone ->
                                    viewModel.createMarketplaceItem(title, desc, price, cat, cond, school, phone, base64, onDone)
                                },
                                onRecordOrder = { viewModel.recordMarketplaceOrder(it) },
                                onDeleteItem = { viewModel.deleteMarketplaceItem(it) },
                            )
                            AppDestination.TOOLS -> StudentToolsScreen(
                                currentUserId = currentUserId,
                                activeStudent = activeStudent,
                                isAdmin = isAdmin,
                                isBusy = isBusy,
                                pastQuestionsState = pastQuestionsState,
                                verificationResult = verificationResult,
                                onAddPastQuestion = { code, title, school, dept, lvl, yr, url, onDone ->
                                    viewModel.addPastQuestion(code, title, school, dept, lvl, yr, url, onDone)
                                },
                                onDeletePastQuestion = { viewModel.deletePastQuestion(it) },
                                onVerifyReg = { viewModel.verifyRegNumber(it) },
                                onClearVerification = { viewModel.resetVerification() },
                            )
                            AppDestination.PROFILE -> StudentProfileScreen(
                                activeStudent = activeStudent,
                                userEmail = userEmail,
                                userDisplayName = userDisplayName,
                                isAdmin = isAdmin,
                                isBusy = isBusy,
                                onUpdatePhoto = { viewModel.updateStudentPhoto(it) },
                                onChangePassword = { currentPwd, newPwd, onDone ->
                                    viewModel.changeStudentPassword(currentPwd, newPwd, onDone)
                                },
                                onShowMessage = { msg, err -> viewModel.showMessage(msg, err) },
                                onOpenStudentLogin = { showPortalAuthOverlay = true },
                                onOpenAdminDashboard = {
                                    if (isAdmin) showAdminOverlay = true
                                },
                                onLogoutStudentSession = {
                                    if (isSyntheticStudentEmail) {
                                        handleGoogleSignOut()
                                    } else {
                                        viewModel.logoutStudentPortal()
                                        showPortalAuthOverlay = true
                                    }
                                },
                                onSignOutGoogle = handleGoogleSignOut,
                                myWithdrawals = myWithdrawals,
                                onSubmitWithdrawal = { bank, acctNum, acctName, stars, onDone ->
                                    viewModel.submitWithdrawalRequest(bank, acctNum, acctName, stars, onDone)
                                },
                                appUpdateInfo = appUpdateInfo,
                                onOpenUpdatePrompt = { dismissedUpdateVersion = 0L },
                            )
                        }
                    }
                }
            }
        }
    }

    val pendingUpdate = appUpdateInfo
    val shouldShowUpdateDialog = pendingUpdate != null &&
        !showAdminOverlay &&
        pendingUpdate.latestVersionCode > BuildConfig.VERSION_CODE.toLong() &&
        pendingUpdate.downloadUrl.startsWith("https://", ignoreCase = true) &&
        (pendingUpdate.forceUpdate || dismissedUpdateVersion < pendingUpdate.latestVersionCode)

    if (shouldShowUpdateDialog && pendingUpdate != null) {
        AppUpdateAvailableDialog(
            updateInfo = pendingUpdate,
            onDismiss = { dismissedUpdateVersion = pendingUpdate.latestVersionCode },
        )
    }
}

private fun destinationIcon(dest: AppDestination, selected: Boolean) = when (dest) {
    AppDestination.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    AppDestination.LOUNGE -> if (selected) Icons.Rounded.Forum else Icons.Outlined.Forum
    AppDestination.MARKET -> if (selected) Icons.Rounded.Storefront else Icons.Outlined.Storefront
    AppDestination.TOOLS -> if (selected) Icons.Rounded.Build else Icons.Outlined.Build
    AppDestination.PROFILE -> if (selected) Icons.Rounded.Badge else Icons.Outlined.Badge
}
