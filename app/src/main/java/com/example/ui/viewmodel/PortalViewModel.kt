package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.CampusCommunityRepository
import com.example.data.firebase.PortalRepository
import com.example.data.model.AccountStatus
import com.example.data.model.Announcement
import com.example.data.model.AppUpdateInfo
import com.example.data.model.Department
import com.example.data.model.DeptChatMessage
import com.example.data.model.DeptPost
import com.example.data.model.DeptReply
import com.example.data.model.DmConversation
import com.example.data.model.DmMessage
import com.example.data.model.ItemCondition
import com.example.data.model.MarketplaceCategory
import com.example.data.model.MarketplaceItem
import com.example.data.model.PastQuestionItem
import com.example.data.model.PostCategory
import com.example.data.model.RegPatternRule
import com.example.data.model.RegVerificationResult
import com.example.data.model.RegistryEntry
import com.example.data.model.RegistryStatus
import com.example.data.model.StudentRecord
import com.example.data.model.StudyGroup
import com.example.data.model.StudyGroupMessage
import com.example.data.model.UiState
import com.example.data.model.UpdateCategory
import com.example.data.model.UserAccount
import com.example.data.model.WithdrawalRequest
import com.example.data.model.WithdrawalStatus
import com.example.data.model.WorldComment
import com.example.data.model.WorldPost
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppDestination(val label: String) {
    HOME("Home"),
    LOUNGE("My Dept"),
    MARKET("Market"),
    TOOLS("Tools"),
    PROFILE("ID Card"),
}

data class PortalFeedback(
    val message: String,
    val isError: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class PortalViewModel(
    private val repository: PortalRepository,
    private val communityRepository: CampusCommunityRepository,
    val currentUserId: String,
    val currentUserDisplayName: String,
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _activeStudentSession = MutableStateFlow<StudentRecord?>(null)
    val activeStudentSession: StateFlow<StudentRecord?> = _activeStudentSession.asStateFlow()

    private val _portalGateDismissed = MutableStateFlow(false)
    val portalGateDismissed: StateFlow<Boolean> = _portalGateDismissed.asStateFlow()

    private val _verificationResult = MutableStateFlow<RegVerificationResult>(RegVerificationResult.Idle)
    val verificationResult: StateFlow<RegVerificationResult> = _verificationResult.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedback = MutableStateFlow<PortalFeedback?>(null)
    val feedback: StateFlow<PortalFeedback?> = _feedback.asStateFlow()

    private val _selectedCategory = MutableStateFlow<UpdateCategory?>(null)
    val selectedCategory: StateFlow<UpdateCategory?> = _selectedCategory.asStateFlow()

    private val _selectedDepartmentFilter = MutableStateFlow("ALL")
    val selectedDepartmentFilter: StateFlow<String> = _selectedDepartmentFilter.asStateFlow()

    private val _selectedLoungeDept = MutableStateFlow("")
    val selectedLoungeDept: StateFlow<String> = _selectedLoungeDept.asStateFlow()

    private val _activePostIdForReplies = MutableStateFlow<String?>(null)
    private val _activeWorldPostId = MutableStateFlow<String?>(null)

    private val _activeDmConvId = MutableStateFlow<String?>(null)
    val activeDmConvId: StateFlow<String?> = _activeDmConvId.asStateFlow()

    private val _activeGroupId = MutableStateFlow<String?>(null)
    val activeGroupId: StateFlow<String?> = _activeGroupId.asStateFlow()

    // Core streams
    val userAccountState: StateFlow<UiState<UserAccount?>> =
        repository.observeUserAccount(currentUserId).asUiState("account")

    val activeDepartmentsState: StateFlow<UiState<List<Department>>> =
        repository.observeActiveDepartments().asUiState("departments")

    val activeRegPatternsState: StateFlow<UiState<List<RegPatternRule>>> =
        repository.observeActiveRegPatterns().asUiState("reg_patterns")

    val publishedAnnouncementsState: StateFlow<UiState<List<Announcement>>> =
        repository.observePublishedAnnouncements().asUiState("announcements")

    val myStudentsState: StateFlow<UiState<List<StudentRecord>>> =
        repository.observeMyStudents(currentUserId).asUiState("my_students")

    // Dept lounge streams
    val loungePostsState: StateFlow<UiState<List<DeptPost>>> =
        _selectedLoungeDept.flatMapLatest { deptCode ->
            if (deptCode.isBlank()) flowOf(UiState.Success(emptyList()))
            else repository.observeDeptPosts(deptCode).asUiStateFlow("dept_posts")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val loungeChatState: StateFlow<UiState<List<DeptChatMessage>>> =
        _selectedLoungeDept.flatMapLatest { deptCode ->
            if (deptCode.isBlank()) flowOf(UiState.Success(emptyList()))
            else repository.observeDeptChat(deptCode).asUiStateFlow("dept_chat")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val activePostRepliesState: StateFlow<UiState<List<DeptReply>>> =
        _activePostIdForReplies.flatMapLatest { postId ->
            if (postId.isNullOrBlank()) flowOf(UiState.Success(emptyList()))
            else repository.observePostReplies(postId).asUiStateFlow("post_replies")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))

    // Campus Community streams (Marketplace, World Feed, DMs, Study Groups, Past Questions)
    val marketplaceItemsState: StateFlow<UiState<List<MarketplaceItem>>> =
        communityRepository.observeMarketplaceItems().asUiState("marketplace_items")

    val worldPostsState: StateFlow<UiState<List<WorldPost>>> =
        communityRepository.observeWorldPosts().asUiState("world_posts")

    val activeWorldCommentsState: StateFlow<UiState<List<WorldComment>>> =
        _activeWorldPostId.flatMapLatest { postId ->
            if (postId.isNullOrBlank()) flowOf(UiState.Success(emptyList()))
            else communityRepository.observeWorldComments(postId).asUiStateFlow("world_comments")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))

    val dmConversationsState: StateFlow<UiState<List<DmConversation>>> =
        communityRepository.observeDmConversations(currentUserId).asUiState("dm_conversations")

    val activeDmMessagesState: StateFlow<UiState<List<DmMessage>>> =
        _activeDmConvId.flatMapLatest { convId ->
            if (convId.isNullOrBlank()) flowOf(UiState.Success(emptyList()))
            else communityRepository.observeDmMessages(convId).asUiStateFlow("dm_messages")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))

    val studyGroupsState: StateFlow<UiState<List<StudyGroup>>> =
        communityRepository.observeStudyGroups().asUiState("study_groups")

    val activeGroupMessagesState: StateFlow<UiState<List<StudyGroupMessage>>> =
        _activeGroupId.flatMapLatest { groupId ->
            if (groupId.isNullOrBlank()) flowOf(UiState.Success(emptyList()))
            else communityRepository.observeStudyGroupMessages(groupId).asUiStateFlow("group_messages")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))

    val pastQuestionsState: StateFlow<UiState<List<PastQuestionItem>>> =
        communityRepository.observePastQuestions().asUiState("past_questions")

    val myWithdrawalRequestsState: StateFlow<UiState<List<WithdrawalRequest>>> =
        communityRepository.observeMyWithdrawalRequests(currentUserId).asUiState("my_withdrawals")

    val appUpdateInfoState: StateFlow<UiState<AppUpdateInfo?>> =
        communityRepository.observeAppUpdateInfo().asUiState("app_update_info")

    // Admin streams
    val adminDepartmentsState: StateFlow<UiState<List<Department>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllDepartments().asUiStateFlow("admin_departments")
            else flowOf(UiState.Success(emptyList()))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val adminPatternsState: StateFlow<UiState<List<RegPatternRule>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllRegPatterns().asUiStateFlow("admin_patterns")
            else flowOf(UiState.Success(emptyList()))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val adminAnnouncementsState: StateFlow<UiState<List<Announcement>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllAnnouncements().asUiStateFlow("admin_announcements")
            else flowOf(UiState.Success(emptyList()))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val adminStudentsState: StateFlow<UiState<List<StudentRecord>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllStudents().asUiStateFlow("admin_students")
            else flowOf(UiState.Success(emptyList()))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val adminRegistryState: StateFlow<UiState<List<RegistryEntry>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllRegistryEntries().asUiStateFlow("admin_registry")
            else flowOf(UiState.Success(emptyList()))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val adminWithdrawalRequestsState: StateFlow<UiState<List<WithdrawalRequest>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) communityRepository.observeAllWithdrawalRequests().asUiStateFlow("admin_withdrawals")
            else flowOf(UiState.Success(emptyList()))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    init {
        viewModelScope.launch {
            repository.ensureUserAccount()
            _isAdmin.value = repository.checkIsAdmin(currentUserId)
        }
        viewModelScope.launch {
            myStudentsState.collect { state ->
                if (state is UiState.Success) {
                    val current = _activeStudentSession.value
                    val matched = if (current != null) {
                        state.data.firstOrNull { it.regKey == current.regKey }
                    } else {
                        state.data.firstOrNull { AccountStatus.fromRaw(it.accountStatus) == AccountStatus.ACTIVE }
                    }
                    if (matched != null) {
                        _activeStudentSession.value = matched
                        if (_selectedLoungeDept.value.isBlank()) {
                            _selectedLoungeDept.value = matched.departmentCode
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            userAccountState.collect { state ->
                if (state is UiState.Success && _selectedLoungeDept.value.isBlank()) {
                    val savedDept = state.data?.departmentCode.orEmpty()
                    if (savedDept.isNotBlank()) {
                        _selectedLoungeDept.value = savedDept
                    }
                }
            }
        }
        viewModelScope.launch {
            marketplaceItemsState.collect { state ->
                if (state is UiState.Success) {
                    val student = _activeStudentSession.value ?: return@collect
                    val totalOrders = state.data
                        .filter { it.sellerUid == currentUserId }
                        .sumOf { it.orderCount }
                    if (totalOrders > student.salesCount) {
                        repository.syncCreatorProgressAndBadge(
                            regKey = student.regKey,
                            targetSalesCount = totalOrders,
                        ).onSuccess { updated ->
                            if (updated != null) {
                                val justUnlocked = !student.verifiedBadge && updated.verifiedBadge
                                _activeStudentSession.value = updated
                                if (justUnlocked) {
                                    _feedback.value = PortalFeedback("Congratulations! Stage 4 complete — Verified Badge & Monetization unlocked!")
                                }
                            }
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            worldPostsState.collect { state ->
                if (state is UiState.Success) {
                    val student = _activeStudentSession.value ?: return@collect
                    val myPosts = state.data.filter { it.authorUid == currentUserId }
                    val totalStars = myPosts.sumOf { it.starCount }
                    val totalEngagement = myPosts.sumOf { it.likeCount + it.commentCount }
                    if (totalStars > student.starCount || totalEngagement > student.engagementCount) {
                        repository.syncCreatorProgressAndBadge(
                            regKey = student.regKey,
                            targetStarCount = totalStars,
                            targetEngagementCount = totalEngagement,
                        ).onSuccess { updated ->
                            if (updated != null) {
                                val justUnlocked = !student.verifiedBadge && updated.verifiedBadge
                                _activeStudentSession.value = updated
                                if (justUnlocked) {
                                    _feedback.value = PortalFeedback("Congratulations! Stage 4 complete — Verified Badge & Monetization unlocked!")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun <T> Flow<T>.asUiState(label: String): StateFlow<UiState<T>> =
        asUiStateFlow(label).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    private fun <T> Flow<T>.asUiStateFlow(label: String): Flow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $label."))
            }

    private fun currentCustomRules(): List<RegPatternRule> =
        (activeRegPatternsState.value as? UiState.Success)?.data.orEmpty()

    private fun displayAuthorName(): String =
        _activeStudentSession.value?.fullName?.ifBlank { currentUserDisplayName }
            ?: currentUserDisplayName.ifBlank { "Student" }

    private fun displaySchoolName(): String =
        _activeStudentSession.value?.institutionName?.takeIf { it.isNotBlank() }
            ?: _activeStudentSession.value?.institutionType.orEmpty()

    fun showMessage(message: String, isError: Boolean = false) {
        _feedback.value = PortalFeedback(message, isError)
    }

    fun selectCategory(category: UpdateCategory?) {
        _selectedCategory.value = category
    }

    fun selectDepartmentFilter(deptCode: String) {
        _selectedDepartmentFilter.value = deptCode
    }

    fun chooseLoungeDepartment(departmentCode: String, institutionType: String) {
        val clean = departmentCode.trim().uppercase()
        if (clean.isBlank()) return
        _selectedLoungeDept.value = clean
        viewModelScope.launch {
            repository.updateUserDepartment(clean, institutionType)
        }
    }

    fun openPostReplies(postId: String?) {
        _activePostIdForReplies.value = postId
    }

    fun openWorldComments(postId: String?) {
        _activeWorldPostId.value = postId
    }

    fun selectDmConversation(convId: String?) {
        _activeDmConvId.value = convId
    }

    fun selectStudyGroup(groupId: String?) {
        _activeGroupId.value = groupId
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    fun resetVerification() {
        _verificationResult.value = RegVerificationResult.Idle
    }

    fun continueAsAdminOrGuest() {
        _portalGateDismissed.value = true
    }

    fun logoutStudentPortal() {
        _activeStudentSession.value = null
        _portalGateDismissed.value = false
        _verificationResult.value = RegVerificationResult.Idle
    }

    fun verifyRegNumber(
        rawRegNumber: String,
        selectedSchoolName: String = "",
        selectedInstitutionType: com.example.data.model.InstitutionType = com.example.data.model.InstitutionType.UNIVERSITY,
    ) {
        viewModelScope.launch {
            _verificationResult.value = RegVerificationResult.Checking
            _verificationResult.value = repository.verifyRegNumber(
                rawRegNumber = rawRegNumber,
                customRules = currentCustomRules(),
                selectedSchoolName = selectedSchoolName,
                selectedInstitutionType = selectedInstitutionType,
            )
        }
    }

    fun registerStudent(
        fullName: String,
        rawRegNumber: String,
        rawJambNumber: String,
        email: String,
        departmentCode: String,
        institutionType: String,
        institutionName: String,
        level: String,
        password: String,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.registerStudent(
                fullName = fullName,
                rawRegNumber = rawRegNumber,
                rawJambNumber = rawJambNumber,
                email = email,
                departmentCode = departmentCode,
                institutionType = institutionType,
                institutionName = institutionName,
                level = level,
                password = password,
                customRules = currentCustomRules(),
            )
            _isBusy.value = false
            result.onSuccess { student ->
                _activeStudentSession.value = student
                _selectedLoungeDept.value = student.departmentCode
                _portalGateDismissed.value = true
                _feedback.value = PortalFeedback("Welcome ${student.fullName}! Post updates or make sales to earn your blue verified badge.")
                onSuccess()
            }.onFailure { err ->
                _feedback.value = PortalFeedback(err.message ?: "Registration failed.", isError = true)
            }
        }
    }

    fun loginStudent(
        rawRegNumber: String,
        password: String,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.loginStudent(rawRegNumber, password)
            _isBusy.value = false
            result.onSuccess { student ->
                _activeStudentSession.value = student
                _selectedLoungeDept.value = student.departmentCode
                _portalGateDismissed.value = true
                _feedback.value = PortalFeedback("Signed in as ${student.fullName} (${student.departmentCode}).")
                onSuccess()
            }.onFailure { err ->
                _feedback.value = PortalFeedback(err.message ?: "Sign in failed.", isError = true)
            }
        }
    }

    fun updateStudentPhoto(photoBase64: String) {
        val student = _activeStudentSession.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateStudentPhoto(student.regKey, photoBase64)
                .onSuccess {
                    _activeStudentSession.value = student.copy(photoBase64 = photoBase64)
                    _feedback.value = PortalFeedback("Digital ID photo updated!")
                }
                .onFailure { err ->
                    _feedback.value = PortalFeedback(err.message ?: "Could not update photo.", isError = true)
                }
            _isBusy.value = false
        }
    }

    fun changeStudentPassword(
        currentPassword: String,
        newPassword: String,
        onDone: () -> Unit = {},
    ) {
        val student = _activeStudentSession.value
        if (student == null) {
            _feedback.value = PortalFeedback("Sign in with your Student Reg Number first.", isError = true)
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.changeStudentPassword(student.regKey, currentPassword, newPassword)
                .onSuccess { (newSalt, newHash) ->
                    _activeStudentSession.value = student.copy(passwordSalt = newSalt, passwordHash = newHash)
                    _feedback.value = PortalFeedback("Password changed successfully!")
                    onDone()
                }
                .onFailure { err ->
                    _feedback.value = PortalFeedback(err.message ?: "Could not change password.", isError = true)
                }
            _isBusy.value = false
        }
    }

    // --- Department Posts & Live Chat ---

    fun createDeptPost(
        category: PostCategory,
        title: String,
        body: String,
        onDone: () -> Unit = {},
    ) {
        val dept = _activeStudentSession.value?.departmentCode?.ifBlank { _selectedLoungeDept.value }
            ?: _selectedLoungeDept.value
        val inst = _activeStudentSession.value?.institutionType ?: "University"
        val student = _activeStudentSession.value
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createDeptPost(
                departmentCode = dept,
                institutionType = inst,
                category = category,
                title = title,
                body = body,
                authorName = displayAuthorName(),
                authorRegNumber = student?.regNumber.orEmpty(),
                authorLevel = student?.level.orEmpty(),
                authorVerified = student?.verifiedBadge == true,
            )
            _isBusy.value = false
            result.onSuccess {
                if (student != null) {
                    repository.recordStudentPostAndCheckBadge(student.regKey)
                        .onSuccess { (posts, sales, justUnlocked) ->
                            _activeStudentSession.value = student.copy(
                                postCount = posts,
                                salesCount = sales,
                                verifiedBadge = student.verifiedBadge || justUnlocked,
                            )
                            _feedback.value = if (justUnlocked) {
                                PortalFeedback("Post shared! You just unlocked the Blue Verified Badge!")
                            } else {
                                PortalFeedback("Post shared with $dept coursemates!")
                            }
                        }
                        .onFailure {
                            _feedback.value = PortalFeedback("Post shared with $dept coursemates!")
                        }
                } else {
                    _feedback.value = PortalFeedback("Post shared with $dept coursemates!")
                }
                onDone()
            }.onFailure { err ->
                _feedback.value = PortalFeedback(err.message ?: "Could not publish post.", isError = true)
            }
        }
    }

    fun toggleLikeDeptPost(post: DeptPost) {
        val liked = currentUserId in post.likedByUids
        viewModelScope.launch {
            repository.toggleLikeDeptPost(post.id, liked)
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Could not update like.", isError = true) }
        }
    }

    fun deleteDeptPost(postId: String) {
        viewModelScope.launch {
            repository.deleteDeptPost(postId)
                .onSuccess { _feedback.value = PortalFeedback("Post deleted.") }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Delete failed.", isError = true) }
        }
    }

    fun sendPostReply(postId: String, body: String, onDone: () -> Unit = {}) {
        val dept = _activeStudentSession.value?.departmentCode?.ifBlank { _selectedLoungeDept.value }
            ?: _selectedLoungeDept.value
        val student = _activeStudentSession.value
        viewModelScope.launch {
            val result = repository.addPostReply(
                postId = postId,
                departmentCode = dept,
                body = body,
                authorName = displayAuthorName(),
                authorRegNumber = student?.regNumber.orEmpty(),
                authorVerified = student?.verifiedBadge == true,
            )
            result.onSuccess { onDone() }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Could not send reply.", isError = true) }
        }
    }

    fun sendDeptChatMessage(text: String, onDone: () -> Unit = {}) {
        val dept = _activeStudentSession.value?.departmentCode?.ifBlank { _selectedLoungeDept.value }
            ?: _selectedLoungeDept.value
        val student = _activeStudentSession.value
        viewModelScope.launch {
            val result = repository.sendDeptChatMessage(
                departmentCode = dept,
                text = text,
                senderName = displayAuthorName(),
                senderRegNumber = student?.regNumber.orEmpty(),
                senderLevel = student?.level.orEmpty(),
                senderVerified = student?.verifiedBadge == true,
            )
            result.onSuccess { onDone() }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Message failed.", isError = true) }
        }
    }

    fun deleteDeptChatMessage(messageId: String) {
        viewModelScope.launch {
            repository.deleteDeptChatMessage(messageId)
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Could not delete message.", isError = true) }
        }
    }

    // --- Campus Marketplace ---

    fun createMarketplaceItem(
        title: String,
        description: String,
        priceNaira: Long,
        category: MarketplaceCategory,
        condition: ItemCondition,
        schoolName: String,
        sellerPhone: String,
        imageBase64: String,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            communityRepository.createMarketplaceItem(
                title = title,
                description = description,
                priceNaira = priceNaira,
                category = category,
                condition = condition,
                schoolName = schoolName,
                sellerName = displayAuthorName(),
                sellerPhone = sellerPhone,
                sellerVerified = _activeStudentSession.value?.verifiedBadge == true,
                imageBase64 = imageBase64,
            ).onSuccess {
                _feedback.value = PortalFeedback("Item listed on Campus Marketplace!")
                onDone()
            }.onFailure { err ->
                _feedback.value = PortalFeedback(err.message ?: "Could not list item.", isError = true)
            }
            _isBusy.value = false
        }
    }

    fun recordMarketplaceOrder(itemId: String) {
        viewModelScope.launch {
            communityRepository.incrementMarketplaceOrder(itemId)
                .onSuccess {
                    val student = _activeStudentSession.value
                    val item = (marketplaceItemsState.value as? UiState.Success)?.data?.firstOrNull { it.id == itemId }
                    if (student != null && item != null && item.sellerUid == currentUserId) {
                        val nextSales = student.salesCount + 1L
                        repository.updateSellerSalesAndCheckBadge(student.regKey, nextSales)
                            .onSuccess { (posts, sales, justUnlocked) ->
                                _activeStudentSession.value = student.copy(
                                    postCount = posts,
                                    salesCount = sales,
                                    verifiedBadge = student.verifiedBadge || justUnlocked,
                                )
                                if (justUnlocked) {
                                    _feedback.value = PortalFeedback("Sale confirmed! Blue Verified Badge unlocked!")
                                } else {
                                    _feedback.value = PortalFeedback("Sale recorded ($sales verified sales)!")
                                }
                            }
                    }
                }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Could not record order.", isError = true) }
        }
    }

    fun deleteMarketplaceItem(itemId: String) {
        viewModelScope.launch {
            communityRepository.deleteMarketplaceItem(itemId)
                .onSuccess { _feedback.value = PortalFeedback("Listing removed.") }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Delete failed.", isError = true) }
        }
    }

    // --- World Student Feed ---

    fun createWorldPost(
        body: String,
        imageBase64: String,
        onDone: () -> Unit = {},
    ) {
        val student = _activeStudentSession.value
        viewModelScope.launch {
            _isBusy.value = true
            communityRepository.createWorldPost(
                body = body,
                schoolName = displaySchoolName(),
                departmentCode = student?.departmentCode.ifBlankOrNull() ?: _selectedLoungeDept.value,
                authorName = displayAuthorName(),
                authorRegNumber = student?.regNumber.orEmpty(),
                authorVerified = student?.verifiedBadge == true,
                imageBase64 = imageBase64,
                videoBase64 = "",
                videoUrl = "",
            ).onSuccess {
                if (student != null) {
                    repository.syncCreatorProgressAndBadge(student.regKey, incrementPostBy = 1L)
                        .onSuccess { updated ->
                            if (updated != null) {
                                val justUnlocked = !student.verifiedBadge && updated.verifiedBadge
                                _activeStudentSession.value = updated
                                _feedback.value = if (justUnlocked) {
                                    PortalFeedback("Stage 4 unlocked! Blue Verified Badge & Monetization enabled!")
                                } else {
                                    PortalFeedback("Posted to World Student Feed!")
                                }
                            } else {
                                _feedback.value = PortalFeedback("Posted to World Student Feed!")
                            }
                        }
                        .onFailure {
                            _feedback.value = PortalFeedback("Posted to World Student Feed!")
                        }
                } else {
                    _feedback.value = PortalFeedback("Posted to World Student Feed!")
                }
                onDone()
            }.onFailure { err ->
                _feedback.value = PortalFeedback(err.message ?: "Post failed.", isError = true)
            }
            _isBusy.value = false
        }
    }

    private fun String?.ifBlankOrNull(): String? = this?.takeIf { it.isNotBlank() }

    fun toggleLikeWorldPost(post: WorldPost) {
        val liked = currentUserId in post.likedByUids
        viewModelScope.launch {
            communityRepository.toggleLikeWorldPost(post.id, liked)
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Could not update like.", isError = true) }
        }
    }

    fun toggleStarWorldPost(post: WorldPost) {
        val starred = currentUserId in post.starredByUids
        viewModelScope.launch {
            communityRepository.toggleStarWorldPost(post.id, starred)
                .onSuccess {
                    if (!starred) {
                        _feedback.value = PortalFeedback("You gave 1 Star to ${post.authorName}!")
                    }
                }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Could not send Star.", isError = true) }
        }
    }

    fun deleteWorldPost(postId: String) {
        viewModelScope.launch {
            communityRepository.deleteWorldPost(postId)
                .onSuccess { _feedback.value = PortalFeedback("Post deleted.") }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Delete failed.", isError = true) }
        }
    }

    fun addWorldComment(postId: String, body: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            communityRepository.addWorldComment(
                postId = postId,
                body = body,
                authorName = displayAuthorName(),
                authorVerified = _activeStudentSession.value?.verifiedBadge == true,
            ).onSuccess { onDone() }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Comment failed.", isError = true) }
        }
    }

    fun deleteWorldComment(postId: String, commentId: String) {
        viewModelScope.launch {
            communityRepository.deleteWorldComment(postId, commentId)
                .onSuccess { _feedback.value = PortalFeedback("Comment deleted.") }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Could not delete comment.", isError = true) }
        }
    }

    // --- Friends DM ---

    fun openDmWithPeer(peerUid: String, peerName: String, onOpened: (String) -> Unit = {}) {
        viewModelScope.launch {
            communityRepository.startOrOpenDm(peerUid, peerName, displayAuthorName())
                .onSuccess { convId ->
                    _activeDmConvId.value = convId
                    onOpened(convId)
                }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Could not open chat.", isError = true) }
        }
    }

    fun sendDmMessage(convId: String, text: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            communityRepository.sendDmMessage(
                convId = convId,
                text = text,
                senderName = displayAuthorName(),
                senderVerified = _activeStudentSession.value?.verifiedBadge == true,
            ).onSuccess { onDone() }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Message failed.", isError = true) }
        }
    }

    // --- Study Groups ---

    fun createStudyGroup(
        name: String,
        description: String,
        departmentCode: String,
        schoolName: String,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            communityRepository.createStudyGroup(
                name = name,
                description = description,
                departmentCode = departmentCode.ifBlank { _selectedLoungeDept.value },
                schoolName = schoolName.ifBlank { displaySchoolName() },
                creatorName = displayAuthorName(),
            ).onSuccess {
                _feedback.value = PortalFeedback("Study group created!")
                onDone()
            }.onFailure { _feedback.value = PortalFeedback(it.message ?: "Could not create group.", isError = true) }
            _isBusy.value = false
        }
    }

    fun sendStudyGroupMessage(groupId: String, text: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            communityRepository.sendStudyGroupMessage(
                groupId = groupId,
                text = text,
                senderName = displayAuthorName(),
                senderVerified = _activeStudentSession.value?.verifiedBadge == true,
            ).onSuccess { onDone() }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Message failed.", isError = true) }
        }
    }

    // --- Past Questions PDF Library ---

    fun addPastQuestion(
        courseCode: String,
        title: String,
        schoolName: String,
        departmentCode: String,
        level: String,
        examYear: String,
        pdfUrl: String,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            communityRepository.addPastQuestion(
                courseCode = courseCode,
                title = title,
                schoolName = schoolName.ifBlank { displaySchoolName() },
                departmentCode = departmentCode.ifBlank { _selectedLoungeDept.value },
                level = level,
                examYear = examYear,
                pdfUrl = pdfUrl,
                uploaderName = displayAuthorName(),
            ).onSuccess {
                _feedback.value = PortalFeedback("Past question added to library!")
                onDone()
            }.onFailure { _feedback.value = PortalFeedback(it.message ?: "Could not add past question.", isError = true) }
            _isBusy.value = false
        }
    }

    fun deletePastQuestion(pqId: String) {
        viewModelScope.launch {
            communityRepository.deletePastQuestion(pqId)
                .onSuccess { _feedback.value = PortalFeedback("Past question removed.") }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Delete failed.", isError = true) }
        }
    }

    // --- Admin Actions ---

    fun saveRegPatternRule(
        schoolName: String,
        institutionType: String,
        sampleFormat: String,
        regexPattern: String,
        notes: String,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveRegPatternRule(schoolName, institutionType, sampleFormat, regexPattern, notes)
                .onSuccess {
                    _feedback.value = PortalFeedback("School format rule saved!")
                    onDone()
                }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Invalid pattern rule.", isError = true) }
            _isBusy.value = false
        }
    }

    fun deleteRegPatternRule(patternId: String) {
        viewModelScope.launch {
            repository.deleteRegPatternRule(patternId)
                .onSuccess { _feedback.value = PortalFeedback("Format rule removed.") }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Delete failed.", isError = true) }
        }
    }

    fun saveDepartment(
        existingId: String?,
        code: String,
        name: String,
        faculty: String,
        institutionType: String,
        regPrefix: String,
        active: Boolean,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.upsertDepartment(existingId, code, name, faculty, institutionType, regPrefix, active)
                .onSuccess {
                    _feedback.value = PortalFeedback("Department saved.")
                    onDone()
                }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Could not save department.", isError = true) }
            _isBusy.value = false
        }
    }

    fun toggleDepartmentActive(deptId: String, active: Boolean) {
        viewModelScope.launch {
            repository.toggleDepartmentActive(deptId, active)
                .onSuccess { _feedback.value = PortalFeedback(if (active) "Department activated." else "Department hidden.") }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Update failed.", isError = true) }
        }
    }

    fun deleteDepartment(deptId: String) {
        viewModelScope.launch {
            repository.deleteDepartment(deptId)
                .onSuccess { _feedback.value = PortalFeedback("Department removed.") }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Delete failed.", isError = true) }
        }
    }

    fun addSingleRegistryEntry(
        rawRegNumber: String,
        institutionType: String,
        departmentCode: String,
        level: String,
        expectedName: String,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.addRegistryEntry(rawRegNumber, institutionType, departmentCode, level, expectedName)
                .onSuccess {
                    _feedback.value = PortalFeedback("Official Reg Number added.")
                    onDone()
                }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Failed to add Reg Number.", isError = true) }
            _isBusy.value = false
        }
    }

    fun addBatchRegistryEntries(
        prefix: String,
        startNum: Int,
        endNum: Int,
        padDigits: Int,
        institutionType: String,
        departmentCode: String,
        level: String,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.addRegistryBatch(prefix, startNum, endNum, padDigits, institutionType, departmentCode, level)
                .onSuccess { count ->
                    _feedback.value = PortalFeedback("Added $count official Reg Numbers.")
                    onDone()
                }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Batch failed.", isError = true) }
            _isBusy.value = false
        }
    }

    fun setRegistryStatus(regKey: String, status: RegistryStatus) {
        viewModelScope.launch {
            repository.setRegistryStatus(regKey, status)
                .onSuccess { _feedback.value = PortalFeedback("Registry status updated.") }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Update failed.", isError = true) }
        }
    }

    fun setStudentAccountStatus(regKey: String, status: AccountStatus) {
        viewModelScope.launch {
            repository.setStudentAccountStatus(regKey, status)
                .onSuccess {
                    _feedback.value = PortalFeedback(
                        if (status == AccountStatus.BLOCKED) "Student account blocked."
                        else "Student account restored.",
                    )
                }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Update failed.", isError = true) }
        }
    }

    fun saveAnnouncement(
        existingId: String?,
        title: String,
        body: String,
        category: UpdateCategory,
        departmentCode: String,
        institutionType: String,
        level: String,
        pinned: Boolean,
        published: Boolean,
        eventDateLabel: String,
        venue: String,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.upsertAnnouncement(
                existingId, title, body, category, departmentCode, institutionType, level,
                pinned, published, currentUserDisplayName.ifBlank { "Portal Admin" }, eventDateLabel, venue,
            ).onSuccess {
                _feedback.value = PortalFeedback("Department update published.")
                onDone()
            }.onFailure { _feedback.value = PortalFeedback(it.message ?: "Publish failed.", isError = true) }
            _isBusy.value = false
        }
    }

    fun deleteAnnouncement(id: String) {
        viewModelScope.launch {
            repository.deleteAnnouncement(id)
                .onSuccess { _feedback.value = PortalFeedback("Update deleted.") }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Delete failed.", isError = true) }
        }
    }

    fun loadStarterSchoolData() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.loadStarterSchoolData(currentUserDisplayName.ifBlank { "Portal Admin" })
                .onSuccess {
                    _feedback.value = PortalFeedback("Loaded English, Sociology (ADSU Mubi), CSC, ACC, EDU + format rules!")
                }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Failed to load starter data.", isError = true) }
            _isBusy.value = false
        }
    }

    // --- Creator Monetization Withdrawal Requests ---

    fun submitWithdrawalRequest(
        bankName: String,
        accountNumber: String,
        accountName: String,
        starsAmount: Long,
        onDone: () -> Unit = {},
    ) {
        val student = _activeStudentSession.value ?: run {
            _feedback.value = PortalFeedback("Link a student account first.", isError = true)
            return
        }
        val amountNaira = com.example.data.model.VerifiedBadgeRules.starsToNaira(starsAmount)
        viewModelScope.launch {
            _isBusy.value = true
            communityRepository.submitWithdrawalRequest(
                studentRegKey = student.regKey,
                studentName = student.fullName,
                regNumber = student.regNumber,
                schoolName = student.institutionName,
                bankName = bankName,
                accountNumber = accountNumber,
                accountName = accountName,
                starsAmount = starsAmount,
                amountNaira = amountNaira,
            ).onSuccess {
                _feedback.value = PortalFeedback("Withdrawal request submitted to Admin for review!")
                onDone()
            }.onFailure { err ->
                _feedback.value = PortalFeedback(err.message ?: "Could not submit withdrawal.", isError = true)
            }
            _isBusy.value = false
        }
    }

    fun updateWithdrawalStatus(
        reqId: String,
        status: WithdrawalStatus,
        adminNote: String = "",
    ) {
        viewModelScope.launch {
            communityRepository.updateWithdrawalStatus(reqId, status, adminNote)
                .onSuccess { _feedback.value = PortalFeedback("Payout marked as ${status.label}.") }
                .onFailure { _feedback.value = PortalFeedback(it.message ?: "Update failed.", isError = true) }
        }
    }

    // --- In-App Update Notification Publisher ---

    fun publishAppUpdate(
        latestVersionCode: Long,
        latestVersionName: String,
        downloadUrl: String,
        releaseNotes: String,
        forceUpdate: Boolean,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            communityRepository.publishAppUpdate(
                latestVersionCode = latestVersionCode,
                latestVersionName = latestVersionName,
                downloadUrl = downloadUrl,
                releaseNotes = releaseNotes,
                forceUpdate = forceUpdate,
            ).onSuccess {
                _feedback.value = PortalFeedback("Update v$latestVersionName notice sent to all students!")
                onDone()
            }.onFailure { err ->
                _feedback.value = PortalFeedback(err.message ?: "Could not publish update notice.", isError = true)
            }
            _isBusy.value = false
        }
    }

    private companion object {
        const val TAG = "PortalVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

