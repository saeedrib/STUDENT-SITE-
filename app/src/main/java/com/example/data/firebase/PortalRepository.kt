package com.example.data.firebase

import com.example.data.model.AccountStatus
import com.example.data.model.Announcement
import com.example.data.model.Department
import com.example.data.model.DeptChatMessage
import com.example.data.model.DeptPost
import com.example.data.model.DeptReply
import com.example.data.model.InstitutionType
import com.example.data.model.PostCategory
import com.example.data.model.RegFormatEngine
import com.example.data.model.RegNumberUtils
import com.example.data.model.RegPatternRule
import com.example.data.model.RegVerificationResult
import com.example.data.model.RegistryEntry
import com.example.data.model.RegistryStatus
import com.example.data.model.StudentRecord
import com.example.data.model.UpdateCategory
import com.example.data.model.UserAccount
import com.example.data.model.VerificationTier
import com.example.data.model.VerifiedBadgeRules
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val BOOTSTRAPPED_ADMIN_EMAIL = "yahyasaidumodibbo@gmail.com"

class PortalRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google first.")

    private fun handleStreamError(error: Throwable, uid: String, op: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    suspend fun checkIsAdmin(uid: String): Boolean {
        val user = auth.currentUser
        if (user != null &&
            user.uid == uid &&
            user.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) &&
            user.isEmailVerified
        ) {
            return true
        }
        return try {
            db.collection("admins").document(uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$uid")
            false
        }
    }

    suspend fun ensureUserAccount(): Result<UserAccount> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            docPath = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                Result.success(
                    existing.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: UserAccount(userId = uid),
                )
            } else {
                val safeEmail = (user?.email?.takeIf { it.length >= 3 } ?: "student@campus.edu").take(120)
                val safeName = (user?.displayName?.takeIf { it.isNotBlank() }
                    ?: safeEmail.substringBefore("@").ifBlank { "Student" }).take(100)
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "email" to safeEmail,
                        "displayName" to safeName,
                        "accountStatus" to AccountStatus.ACTIVE.rawValue,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
                Result.success(
                    docRef.get().await().toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: UserAccount(userId = uid, email = safeEmail, displayName = safeName),
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserDepartment(departmentCode: String, institutionType: String): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val cleanCode = RegNumberUtils.normalizeDeptCode(departmentCode)
            require(RegNumberUtils.isValidDeptCode(cleanCode)) { "Choose a valid department." }
            docPath = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "departmentCode" to cleanCode,
                    "institutionType" to InstitutionType.fromLabel(institutionType).displayName,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserAccount(uid: String): Flow<UserAccount?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid).snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.GET, path)
                    throw error
                },
        )
    }

    fun observeActiveDepartments(): Flow<List<Department>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("departments").whereEqualTo("active", true).snapshots()
                .map { snap ->
                    snap.toObjects(Department::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name }
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, "departments")
                    throw error
                },
        )
    }

    fun observeAllDepartments(): Flow<List<Department>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("departments").snapshots()
                .map { snap ->
                    snap.toObjects(Department::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name }
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, "departments")
                    throw error
                },
        )
    }

    fun observeActiveRegPatterns(): Flow<List<RegPatternRule>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("reg_patterns").whereEqualTo("active", true).snapshots()
                .map { snap ->
                    snap.toObjects(RegPatternRule::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.schoolName }
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, "reg_patterns")
                    throw error
                },
        )
    }

    fun observeAllRegPatterns(): Flow<List<RegPatternRule>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("reg_patterns").snapshots()
                .map { snap ->
                    snap.toObjects(RegPatternRule::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.schoolName }
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, "reg_patterns")
                    throw error
                },
        )
    }

    fun observePublishedAnnouncements(): Flow<List<Announcement>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("announcements").whereEqualTo("published", true).snapshots()
                .map { snap ->
                    snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<Announcement> { it.pinned }
                                .thenByDescending { it.createdAt ?: Timestamp(0, 0) },
                        )
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, "announcements")
                    throw error
                },
        )
    }

    fun observeAllAnnouncements(): Flow<List<Announcement>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("announcements").snapshots()
                .map { snap ->
                    snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<Announcement> { it.pinned }
                                .thenByDescending { it.createdAt ?: Timestamp(0, 0) },
                        )
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, "announcements")
                    throw error
                },
        )
    }

    fun observeMyStudents(uid: String): Flow<List<StudentRecord>> = flow {
        emitAll(
            db.collection("students").whereEqualTo("ownerUid", uid).snapshots()
                .map { snap ->
                    snap.toObjects(StudentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, "students")
                    throw error
                },
        )
    }

    fun observeAllStudents(): Flow<List<StudentRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("students").snapshots()
                .map { snap ->
                    snap.toObjects(StudentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.regNumber }
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, "students")
                    throw error
                },
        )
    }

    fun observeAllRegistryEntries(): Flow<List<RegistryEntry>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("reg_registry").snapshots()
                .map { snap ->
                    snap.toObjects(RegistryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.regNumber }
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, "reg_registry")
                    throw error
                },
        )
    }

    // --- DEPARTMENT LOUNGE (Strictly Scoped Posts, Replies & Live Group Chat) ---

    fun observeDeptPosts(departmentCode: String): Flow<List<DeptPost>> = flow {
        val uid = requireUserId()
        val cleanDept = RegNumberUtils.normalizeDeptCode(departmentCode)
        emitAll(
            db.collection("dept_posts")
                .whereEqualTo("published", true)
                .whereEqualTo("departmentCode", cleanDept)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DeptPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, "dept_posts")
                    throw error
                },
        )
    }

    fun observePostReplies(postId: String): Flow<List<DeptReply>> = flow {
        val uid = requireUserId()
        val path = "dept_posts/$postId/replies"
        emitAll(
            db.collection("dept_posts").document(postId)
                .collection("replies")
                .whereEqualTo("postId", postId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DeptReply::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, path)
                    throw error
                },
        )
    }

    fun observeDeptChat(departmentCode: String): Flow<List<DeptChatMessage>> = flow {
        val uid = requireUserId()
        val cleanDept = RegNumberUtils.normalizeDeptCode(departmentCode)
        emitAll(
            db.collection("dept_chat")
                .whereEqualTo("published", true)
                .whereEqualTo("departmentCode", cleanDept)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DeptChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, "dept_chat")
                    throw error
                },
        )
    }

    suspend fun createDeptPost(
        departmentCode: String,
        institutionType: String,
        category: PostCategory,
        title: String,
        body: String,
        authorName: String,
        authorRegNumber: String,
        authorLevel: String,
        authorVerified: Boolean,
    ): Result<Unit> {
        val docRef = db.collection("dept_posts").document()
        return try {
            val uid = requireUserId()
            val cleanDept = RegNumberUtils.normalizeDeptCode(departmentCode)
            require(RegNumberUtils.isValidDeptCode(cleanDept)) { "Select a valid department first." }
            require(title.trim().length in 2..120) { "Post headline must be 2–120 characters." }
            require(body.trim().length in 2..1500) { "Post message must be 2–1500 characters." }

            val payload = mutableMapOf<String, Any>(
                "departmentCode" to cleanDept,
                "institutionType" to InstitutionType.fromLabel(institutionType).displayName,
                "category" to category.rawValue,
                "title" to title.trim().take(120),
                "body" to body.trim().take(1500),
                "authorUid" to uid,
                "authorName" to authorName.trim().ifBlank { "Student" }.take(100),
                "authorVerified" to authorVerified,
                "likeCount" to 0L,
                "likedByUids" to emptyList<String>(),
                "replyCount" to 0L,
                "published" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (authorRegNumber.isNotBlank()) payload["authorRegNumber"] = authorRegNumber.take(40)
            if (authorLevel.isNotBlank()) payload["authorLevel"] = authorLevel.take(24)

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleLikeDeptPost(postId: String, currentlyLiked: Boolean): Result<Unit> {
        val docRef = db.collection("dept_posts").document(postId)
        return try {
            val uid = requireUserId()
            val delta = if (currentlyLiked) -1L else 1L
            val uidUpdate = if (currentlyLiked) FieldValue.arrayRemove(uid) else FieldValue.arrayUnion(uid)
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val currentCount = snap.getLong("likeCount") ?: 0L
                val nextCount = (currentCount + delta).coerceAtLeast(0L)
                tx.update(
                    docRef,
                    mapOf(
                        "likeCount" to nextCount,
                        "likedByUids" to uidUpdate,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteDeptPost(postId: String): Result<Unit> {
        val docPath = "dept_posts/$postId"
        return try {
            requireUserId()
            db.collection("dept_posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addPostReply(
        postId: String,
        departmentCode: String,
        body: String,
        authorName: String,
        authorRegNumber: String,
        authorVerified: Boolean,
    ): Result<Unit> {
        val postRef = db.collection("dept_posts").document(postId)
        val replyRef = postRef.collection("replies").document()
        return try {
            val uid = requireUserId()
            val cleanBody = body.trim().take(800)
            require(cleanBody.isNotEmpty()) { "Write a reply first." }
            val cleanDept = RegNumberUtils.normalizeDeptCode(departmentCode)

            val replyPayload = mutableMapOf<String, Any>(
                "postId" to postId,
                "departmentCode" to cleanDept,
                "body" to cleanBody,
                "authorUid" to uid,
                "authorName" to authorName.trim().ifBlank { "Student" }.take(100),
                "authorVerified" to authorVerified,
                "createdAt" to FieldValue.serverTimestamp(),
            )
            if (authorRegNumber.isNotBlank()) replyPayload["authorRegNumber"] = authorRegNumber.take(40)

            val batch = db.batch()
            batch.set(replyRef, replyPayload)
            batch.update(
                postRef,
                mapOf(
                    "replyCount" to FieldValue.increment(1),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, replyRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendDeptChatMessage(
        departmentCode: String,
        text: String,
        senderName: String,
        senderRegNumber: String,
        senderLevel: String,
        senderVerified: Boolean,
    ): Result<Unit> {
        val docRef = db.collection("dept_chat").document()
        return try {
            val uid = requireUserId()
            val cleanDept = RegNumberUtils.normalizeDeptCode(departmentCode)
            require(RegNumberUtils.isValidDeptCode(cleanDept)) { "Select a department to chat." }
            val cleanText = text.trim().take(600)
            require(cleanText.isNotEmpty()) { "Type a message to send." }

            val payload = mutableMapOf<String, Any>(
                "departmentCode" to cleanDept,
                "text" to cleanText,
                "senderUid" to uid,
                "senderName" to senderName.trim().ifBlank { "Student" }.take(100),
                "senderVerified" to senderVerified,
                "published" to true,
                "createdAt" to FieldValue.serverTimestamp(),
            )
            if (senderRegNumber.isNotBlank()) payload["senderRegNumber"] = senderRegNumber.take(40)
            if (senderLevel.isNotBlank()) payload["senderLevel"] = senderLevel.take(24)

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteDeptChatMessage(messageId: String): Result<Unit> {
        val path = "dept_chat/$messageId"
        return try {
            requireUserId()
            db.collection("dept_chat").document(messageId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- SMART 2-LAYER REGISTRATION NUMBER VERIFICATION ---

    suspend fun verifyRegNumber(
        rawRegNumber: String,
        customRules: List<RegPatternRule> = emptyList(),
        selectedSchoolName: String = "",
        selectedInstitutionType: InstitutionType = InstitutionType.UNIVERSITY,
    ): RegVerificationResult {
        val formatted = RegNumberUtils.formatRegNumber(rawRegNumber)
        if (!RegNumberUtils.isValidRegNumberInput(rawRegNumber)) {
            return RegVerificationResult.InvalidFormat(
                input = formatted.ifBlank { rawRegNumber },
                reason = "Enter a valid Reg Number starting with letters or year (e.g. FSS/..., FS/..., or 24U/...).",
            )
        }
        val regKey = RegNumberUtils.normalizeRegKey(rawRegNumber)
        val parsed = RegFormatEngine.matchPattern(
            rawInput = formatted,
            customRules = customRules,
            selectedSchoolName = selectedSchoolName,
            selectedInstitutionType = selectedInstitutionType,
        )
        val docPath = "reg_registry/$regKey"
        return try {
            val uid = requireUserId()
            val snap = db.collection("reg_registry").document(regKey).get().await()
            if (snap.exists()) {
                val entry = snap.toObject(RegistryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (entry != null) {
                    return when (RegistryStatus.fromRaw(entry.registryStatus)) {
                        RegistryStatus.BLOCKED -> RegVerificationResult.Blocked(entry)
                        RegistryStatus.REGISTERED -> RegVerificationResult.RealRegistered(
                            entry = entry,
                            ownedByCurrentUser = entry.claimedByUid == uid,
                            parsed = parsed,
                        )
                        RegistryStatus.AVAILABLE -> RegVerificationResult.RealAvailable(entry, parsed)
                    }
                }
            }
            // Fallback Layer 2: Recognized Nigerian University / Polytechnic / COE format!
            if (parsed != null) {
                RegVerificationResult.FormatMatched(
                    formattedInput = formatted,
                    regKey = regKey,
                    parsed = parsed,
                )
            } else {
                RegVerificationResult.FakeNotFound(formattedInput = formatted, regKey = regKey)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            RegVerificationResult.Error(e.localizedMessage ?: "Unable to verify registration number right now.")
        }
    }

    suspend fun registerStudent(
        fullName: String,
        rawRegNumber: String,
        rawJambNumber: String = "",
        email: String = "",
        departmentCode: String,
        institutionType: String,
        institutionName: String = "",
        level: String,
        password: String,
        customRules: List<RegPatternRule> = emptyList(),
    ): Result<StudentRecord> {
        val duplicateMsg = "This Registration/JAMB Number is already linked to an existing student account."
        val regKey = RegNumberUtils.normalizeRegKey(rawRegNumber)
        val docPath = "students/$regKey"
        return try {
            val uid = requireUserId()
            val cleanName = fullName.trim().take(100)
            require(cleanName.length >= 3) { "Full name must be at least 3 characters." }
            require(RegNumberUtils.isValidRegNumberInput(rawRegNumber)) {
                "Invalid registration number. Enter a valid school ID (e.g. FSS/..., FS/..., or 24U/...)."
            }
            val cleanJamb = RegNumberUtils.formatRegNumber(rawJambNumber)
            if (cleanJamb.isNotBlank()) {
                require(RegNumberUtils.isValidJambNumber(cleanJamb)) {
                    "Invalid JAMB number format. Example: 202440123456AB (10–12 digits + 2 letters)."
                }
            }
            require(password.length >= 6) { "Password must be at least 6 characters." }

            val effectiveEmail = email.trim().ifBlank { auth.currentUser?.email.orEmpty() }
            val emailHash = if (effectiveEmail.contains("@")) RegNumberUtils.hashEmail(effectiveEmail) else ""

            // Atomic uniqueness pre-checks across Reg/Matric, JAMB, and Email claims
            val regClaimRef = db.collection("reg_claims").document(regKey)
            if (regClaimRef.get().await().exists()) {
                return Result.failure(IllegalStateException(duplicateMsg))
            }
            val jambClaimRef = if (cleanJamb.isNotBlank()) db.collection("jamb_claims").document(cleanJamb) else null
            if (jambClaimRef != null && jambClaimRef.get().await().exists()) {
                return Result.failure(IllegalStateException(duplicateMsg))
            }
            val emailClaimRef = if (emailHash.isNotBlank()) db.collection("email_claims").document(emailHash) else null
            if (emailClaimRef != null && emailClaimRef.get().await().exists()) {
                return Result.failure(IllegalStateException(duplicateMsg))
            }

            val verification = verifyRegNumber(
                rawRegNumber = rawRegNumber,
                customRules = customRules,
                selectedSchoolName = institutionName,
                selectedInstitutionType = InstitutionType.fromLabel(institutionType),
            )
            val tier: VerificationTier
            val finalRegNumber: String
            val finalInstName: String
            val defaultDept: String
            val defaultInst: String
            val defaultLevel: String

            when (verification) {
                is RegVerificationResult.RealAvailable -> {
                    tier = VerificationTier.OFFICIAL_REGISTRY
                    finalRegNumber = verification.entry.regNumber
                    finalInstName = institutionName.trim().ifBlank { verification.parsed?.schoolName.orEmpty() }.take(120)
                    defaultDept = verification.entry.departmentCode
                    defaultInst = verification.entry.institutionType
                    defaultLevel = verification.entry.level
                }
                is RegVerificationResult.FormatMatched -> {
                    tier = VerificationTier.FORMAT_VERIFIED
                    finalRegNumber = verification.formattedInput
                    finalInstName = institutionName.trim().ifBlank { verification.parsed.schoolName }.take(120)
                    defaultDept = verification.parsed.departmentCode.ifBlank { "CSC" }
                    defaultInst = verification.parsed.institutionType
                    defaultLevel = level.ifBlank { "100 Level" }
                }
                is RegVerificationResult.RealRegistered -> {
                    return Result.failure(IllegalStateException(duplicateMsg))
                }
                is RegVerificationResult.Blocked -> {
                    return Result.failure(
                        IllegalStateException("This registration number has been blocked by the admin."),
                    )
                }
                is RegVerificationResult.FakeNotFound -> {
                    return Result.failure(
                        IllegalStateException("FAKE / UNRECOGNIZED: '${verification.formattedInput}' matches neither the school registry nor any known University/Polytechnic/COE format."),
                    )
                }
                is RegVerificationResult.InvalidFormat -> {
                    return Result.failure(IllegalArgumentException(verification.reason))
                }
                is RegVerificationResult.Error -> {
                    return Result.failure(IllegalStateException(verification.message))
                }
                else -> return Result.failure(IllegalStateException("Could not verify registration number."))
            }

            val salt = RegNumberUtils.generateSalt()
            val hash = RegNumberUtils.hashPassword(salt, password)
            val deptCode = RegNumberUtils.normalizeDeptCode(departmentCode.ifBlank { defaultDept })
            val finalInstitution = InstitutionType.fromLabel(institutionType.ifBlank { defaultInst }).displayName
            val finalLevel = level.trim().ifBlank { defaultLevel }.take(24)

            val batch = db.batch()
            val studentPayload = mutableMapOf<String, Any>(
                "regNumber" to finalRegNumber,
                "regKey" to regKey,
                "fullName" to cleanName,
                "departmentCode" to deptCode,
                "institutionType" to finalInstitution,
                "verificationTier" to tier.rawValue,
                "verifiedBadge" to false,
                "postCount" to 0L,
                "salesCount" to 0L,
                "starCount" to 0L,
                "engagementCount" to 0L,
                "creatorStage" to 0L,
                "monetized" to false,
                "level" to finalLevel,
                "passwordSalt" to salt,
                "passwordHash" to hash,
                "accountStatus" to AccountStatus.ACTIVE.rawValue,
                "ownerUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (cleanJamb.isNotBlank()) studentPayload["jambNumber"] = cleanJamb
            if (emailHash.isNotBlank()) studentPayload["emailHash"] = emailHash
            if (finalInstName.isNotBlank()) studentPayload["institutionName"] = finalInstName
            batch.set(db.collection("students").document(regKey), studentPayload)

            // Write unique claim locks atomically
            val claimPayload = mapOf(
                "ownerUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
            )
            batch.set(regClaimRef, claimPayload)
            if (jambClaimRef != null) batch.set(jambClaimRef, claimPayload)
            if (emailClaimRef != null) batch.set(emailClaimRef, claimPayload)

            if (tier == VerificationTier.OFFICIAL_REGISTRY) {
                batch.update(
                    db.collection("reg_registry").document(regKey),
                    mapOf(
                        "registryStatus" to RegistryStatus.REGISTERED.rawValue,
                        "claimedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }

            val userRef = db.collection("users").document(uid)
            if (userRef.get().await().exists()) {
                batch.update(
                    userRef,
                    mapOf(
                        "linkedRegKey" to regKey,
                        "linkedRegNumber" to finalRegNumber,
                        "studentFullName" to cleanName,
                        "departmentCode" to deptCode,
                        "level" to finalLevel,
                        "institutionType" to finalInstitution,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }

            try {
                batch.commit().await()
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.ALREADY_EXISTS ||
                    e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
                ) {
                    return Result.failure(IllegalStateException(duplicateMsg))
                }
                throw e
            }

            Result.success(
                StudentRecord(
                    id = regKey,
                    regNumber = finalRegNumber,
                    regKey = regKey,
                    jambNumber = cleanJamb,
                    emailHash = emailHash,
                    fullName = cleanName,
                    departmentCode = deptCode,
                    institutionType = finalInstitution,
                    institutionName = finalInstName,
                    verificationTier = tier.rawValue,
                    verifiedBadge = false,
                    postCount = 0L,
                    salesCount = 0L,
                    photoBase64 = "",
                    level = finalLevel,
                    passwordSalt = salt,
                    passwordHash = hash,
                    accountStatus = AccountStatus.ACTIVE.rawValue,
                    ownerUid = uid,
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now(),
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateStudentPhoto(regKey: String, photoBase64: String): Result<Unit> {
        val docPath = "students/$regKey"
        return try {
            requireUserId()
            require(photoBase64.length <= 680_000) { "Image is too large. Please pick a smaller photo." }
            db.collection("students").document(regKey).update(
                mapOf(
                    "photoBase64" to photoBase64,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun changeStudentPassword(
        regKey: String,
        currentPassword: String,
        newPassword: String,
    ): Result<Pair<String, String>> {
        val docRef = db.collection("students").document(regKey)
        return try {
            val uid = requireUserId()
            require(currentPassword.isNotBlank()) { "Enter your current password." }
            require(newPassword.length >= 6) { "New password must be at least 6 characters." }
            require(newPassword != currentPassword) { "Choose a different password from your current one." }

            val snap = docRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalStateException("Student account not found."))
            }
            val student = snap.toObject(StudentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Could not load student record."))
            if (student.ownerUid != uid) {
                return Result.failure(IllegalStateException("You can only change the password for your own account."))
            }
            if (!RegNumberUtils.verifyPassword(student.passwordSalt, student.passwordHash, currentPassword)) {
                return Result.failure(IllegalArgumentException("Current password is incorrect."))
            }

            val newSalt = RegNumberUtils.generateSalt()
            val newHash = RegNumberUtils.hashPassword(newSalt, newPassword)
            docRef.update(
                mapOf(
                    "passwordSalt" to newSalt,
                    "passwordHash" to newHash,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(newSalt to newHash)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun syncCreatorProgressAndBadge(
        regKey: String,
        incrementPostBy: Long = 0L,
        targetSalesCount: Long? = null,
        targetStarCount: Long? = null,
        targetEngagementCount: Long? = null,
    ): Result<StudentRecord?> {
        val docRef = db.collection("students").document(regKey)
        return try {
            requireUserId()
            val updated = db.runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) return@runTransaction null
                val nextPosts = (snap.getLong("postCount") ?: 0L) + incrementPostBy
                val currentSales = snap.getLong("salesCount") ?: 0L
                val nextSales = maxOf(currentSales, targetSalesCount ?: currentSales)
                val currentStars = snap.getLong("starCount") ?: 0L
                val nextStars = maxOf(currentStars, targetStarCount ?: currentStars)
                val currentEng = snap.getLong("engagementCount") ?: 0L
                val nextEng = maxOf(currentEng, targetEngagementCount ?: currentEng)

                val stage = VerifiedBadgeRules.completedStage(nextPosts, nextSales, nextStars, nextEng)
                val wasVerified = snap.getBoolean("verifiedBadge") == true
                val wasMonetized = snap.getBoolean("monetized") == true
                val nowVerified = wasVerified || stage >= 4
                val nowMonetized = wasMonetized || stage >= 4

                val updates = mapOf(
                    "postCount" to nextPosts,
                    "salesCount" to nextSales,
                    "starCount" to nextStars,
                    "engagementCount" to nextEng,
                    "creatorStage" to stage.toLong(),
                    "verifiedBadge" to nowVerified,
                    "monetized" to nowMonetized,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                tx.update(docRef, updates)
                snap.toObject(StudentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.copy(
                    postCount = nextPosts,
                    salesCount = nextSales,
                    starCount = nextStars,
                    engagementCount = nextEng,
                    creatorStage = stage.toLong(),
                    verifiedBadge = nowVerified,
                    monetized = nowMonetized,
                )
            }.await()
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordStudentPostAndCheckBadge(regKey: String): Result<Triple<Long, Long, Boolean>> =
        syncCreatorProgressAndBadge(regKey, incrementPostBy = 1L).map { rec ->
            Triple(rec?.postCount ?: 0L, rec?.salesCount ?: 0L, rec?.verifiedBadge == true)
        }

    suspend fun updateSellerSalesAndCheckBadge(
        regKey: String,
        targetSalesCount: Long,
    ): Result<Triple<Long, Long, Boolean>> =
        syncCreatorProgressAndBadge(regKey, targetSalesCount = targetSalesCount).map { rec ->
            Triple(rec?.postCount ?: 0L, rec?.salesCount ?: 0L, rec?.verifiedBadge == true)
        }

    suspend fun loginStudent(rawRegNumber: String, password: String): Result<StudentRecord> {
        val regKey = RegNumberUtils.normalizeRegKey(rawRegNumber)
        val docPath = "students/$regKey"
        return try {
            val uid = requireUserId()
            if (!RegNumberUtils.isValidRegNumberInput(rawRegNumber)) {
                return Result.failure(IllegalArgumentException("Enter a valid Registration Number."))
            }
            if (password.isBlank()) {
                return Result.failure(IllegalArgumentException("Enter your portal password."))
            }

            val snap = try {
                db.collection("students").document(regKey).get().await()
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    return Result.failure(
                        IllegalStateException("This Registration Number belongs to another Google account or isn't registered yet."),
                    )
                }
                throw e
            }
            if (!snap.exists()) {
                return Result.failure(IllegalStateException("Account not registered yet. Switch to the Register tab to create it."))
            }
            val student = snap.toObject(StudentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Unable to read student record."))

            if (AccountStatus.fromRaw(student.accountStatus) == AccountStatus.BLOCKED) {
                return Result.failure(IllegalStateException("Your account is blocked by Admin."))
            }
            if (!RegNumberUtils.verifyPassword(student.passwordSalt, student.passwordHash, password)) {
                return Result.failure(IllegalArgumentException("Incorrect password for ${student.regNumber}."))
            }
            if (student.ownerUid == uid) {
                val userRef = db.collection("users").document(uid)
                if (userRef.get().await().exists()) {
                    userRef.update(
                        mapOf(
                            "linkedRegKey" to student.regKey,
                            "linkedRegNumber" to student.regNumber,
                            "studentFullName" to student.fullName,
                            "departmentCode" to student.departmentCode,
                            "level" to student.level,
                            "institutionType" to student.institutionType,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    ).await()
                }
            }
            Result.success(student)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    // --- ADMIN OPERATIONS ---

    suspend fun saveRegPatternRule(
        schoolName: String,
        institutionType: String,
        sampleFormat: String,
        regexPattern: String,
        notes: String,
    ): Result<Unit> {
        val docRef = db.collection("reg_patterns").document()
        return try {
            val uid = requireUserId()
            require(schoolName.trim().length in 2..100) { "School name must be 2–100 characters." }
            require(sampleFormat.trim().length in 3..48) { "Sample format must be 3–48 characters." }
            require(regexPattern.trim().length in 3..160) { "Regex pattern must be 3–160 characters." }
            // Validate regex compiles before writing
            Regex(regexPattern.trim())

            val payload = mutableMapOf<String, Any>(
                "schoolName" to schoolName.trim().take(100),
                "institutionType" to InstitutionType.fromLabel(institutionType).displayName,
                "sampleFormat" to sampleFormat.trim().uppercase().take(48),
                "regexPattern" to regexPattern.trim().take(160),
                "active" to true,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (notes.isNotBlank()) payload["notes"] = notes.trim().take(200)
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteRegPatternRule(patternId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("reg_patterns").document(patternId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "reg_patterns/$patternId")
            Result.failure(e)
        }
    }

    suspend fun upsertDepartment(
        existingId: String?,
        code: String,
        name: String,
        faculty: String,
        institutionType: String,
        regPrefix: String,
        active: Boolean,
    ): Result<Unit> {
        val cleanCode = RegNumberUtils.normalizeDeptCode(code)
        val docId = existingId?.takeIf { it.isNotBlank() } ?: cleanCode
        return try {
            val uid = requireUserId()
            require(RegNumberUtils.isValidDeptCode(cleanCode)) { "Department code must be 2–12 letters/numbers." }
            require(name.trim().length in 2..80) { "Department name must be 2–80 characters." }
            require(faculty.trim().length in 2..80) { "Faculty/School must be 2–80 characters." }
            require(regPrefix.trim().length in 2..24) { "Reg prefix must be 2–24 characters." }

            val cleanInst = InstitutionType.fromLabel(institutionType).displayName
            val docRef = db.collection("departments").document(docId)
            if (docRef.get().await().exists()) {
                docRef.update(
                    mapOf(
                        "code" to cleanCode,
                        "name" to name.trim().take(80),
                        "faculty" to faculty.trim().take(80),
                        "institutionType" to cleanInst,
                        "regPrefix" to regPrefix.trim().uppercase().take(24),
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "code" to cleanCode,
                        "name" to name.trim().take(80),
                        "faculty" to faculty.trim().take(80),
                        "institutionType" to cleanInst,
                        "regPrefix" to regPrefix.trim().uppercase().take(24),
                        "active" to active,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "departments/$docId")
            Result.failure(e)
        }
    }

    suspend fun toggleDepartmentActive(deptId: String, active: Boolean): Result<Unit> = try {
        requireUserId()
        db.collection("departments").document(deptId).update(
            mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp()),
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "departments/$deptId")
        Result.failure(e)
    }

    suspend fun deleteDepartment(deptId: String): Result<Unit> = try {
        requireUserId()
        db.collection("departments").document(deptId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "departments/$deptId")
        Result.failure(e)
    }

    suspend fun addRegistryEntry(
        rawRegNumber: String,
        institutionType: String,
        departmentCode: String,
        level: String,
        expectedName: String,
    ): Result<Unit> {
        val formatted = RegNumberUtils.formatRegNumber(rawRegNumber)
        val regKey = RegNumberUtils.normalizeRegKey(rawRegNumber)
        return try {
            val uid = requireUserId()
            require(RegNumberUtils.isValidRegNumberInput(rawRegNumber)) {
                "Use valid Reg Number format (5–32 chars), e.g. FSS/..., FS/..., or 24U/...."
            }
            val cleanDept = RegNumberUtils.normalizeDeptCode(departmentCode)
            val payload = mutableMapOf<String, Any>(
                "regNumber" to formatted,
                "regKey" to regKey,
                "institutionType" to InstitutionType.fromLabel(institutionType).displayName,
                "departmentCode" to cleanDept,
                "level" to level.trim().take(24),
                "registryStatus" to RegistryStatus.AVAILABLE.rawValue,
                "addedByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (expectedName.isNotBlank()) payload["expectedName"] = expectedName.trim().take(100)
            db.collection("reg_registry").document(regKey).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "reg_registry/$regKey")
            Result.failure(e)
        }
    }

    suspend fun addRegistryBatch(
        prefix: String,
        startNumber: Int,
        endNumber: Int,
        padDigits: Int,
        institutionType: String,
        departmentCode: String,
        level: String,
    ): Result<Int> = try {
        val uid = requireUserId()
        require(prefix.trim().length in 2..24) { "Enter a prefix like FSS/, FS/, or 24U/." }
        require(startNumber >= 1 && endNumber >= startNumber) { "Invalid number range." }
        val count = endNumber - startNumber + 1
        require(count <= 50) { "Add up to 50 registration numbers at a time." }
        val cleanPrefix = RegNumberUtils.formatRegNumber(prefix)
        val cleanDept = RegNumberUtils.normalizeDeptCode(departmentCode)
        val cleanInst = InstitutionType.fromLabel(institutionType).displayName
        val cleanLevel = level.trim().take(24)
        val batch = db.batch()
        for (n in startNumber..endNumber) {
            val formatted = "$cleanPrefix${n.toString().padStart(padDigits.coerceIn(2, 4), '0')}"
            val regKey = RegNumberUtils.normalizeRegKey(formatted)
            if (!RegNumberUtils.isValidRegKey(regKey)) continue
            batch.set(
                db.collection("reg_registry").document(regKey),
                mapOf(
                    "regNumber" to formatted,
                    "regKey" to regKey,
                    "institutionType" to cleanInst,
                    "departmentCode" to cleanDept,
                    "level" to cleanLevel,
                    "registryStatus" to RegistryStatus.AVAILABLE.rawValue,
                    "addedByUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }
        batch.commit().await()
        Result.success(count)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "reg_registry")
        Result.failure(e)
    }

    suspend fun setRegistryStatus(regKey: String, status: RegistryStatus): Result<Unit> = try {
        requireUserId()
        db.collection("reg_registry").document(regKey).update(
            mapOf("registryStatus" to status.rawValue, "updatedAt" to FieldValue.serverTimestamp()),
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "reg_registry/$regKey")
        Result.failure(e)
    }

    suspend fun setStudentAccountStatus(regKey: String, status: AccountStatus): Result<Unit> = try {
        requireUserId()
        val batch = db.batch()
        batch.update(
            db.collection("students").document(regKey),
            mapOf("accountStatus" to status.rawValue, "updatedAt" to FieldValue.serverTimestamp()),
        )
        val regRef = db.collection("reg_registry").document(regKey)
        if (regRef.get().await().exists()) {
            batch.update(
                regRef,
                mapOf(
                    "registryStatus" to if (status == AccountStatus.BLOCKED) RegistryStatus.BLOCKED.rawValue else RegistryStatus.REGISTERED.rawValue,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "students/$regKey")
        Result.failure(e)
    }

    suspend fun upsertAnnouncement(
        existingId: String?,
        title: String,
        body: String,
        category: UpdateCategory,
        departmentCode: String,
        institutionType: String,
        level: String,
        pinned: Boolean,
        published: Boolean,
        authorName: String,
        eventDateLabel: String,
        venue: String,
    ): Result<Unit> {
        val colRef = db.collection("announcements")
        val docRef = if (!existingId.isNullOrBlank()) colRef.document(existingId) else colRef.document()
        return try {
            val uid = requireUserId()
            require(title.trim().length in 3..120) { "Title must be 3–120 characters." }
            require(body.trim().length in 5..1500) { "Content must be 5–1500 characters." }
            val payload = mutableMapOf<String, Any>(
                "title" to title.trim().take(120),
                "body" to body.trim().take(1500),
                "category" to category.rawValue,
                "departmentCode" to departmentCode.trim().uppercase().ifBlank { "ALL" }.take(12),
                "institutionType" to institutionType.ifBlank { "All Institutions" },
                "level" to level.trim().ifBlank { "All Levels" }.take(24),
                "pinned" to pinned,
                "published" to published,
                "authorName" to authorName.trim().ifBlank { "Portal Admin" }.take(80),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (eventDateLabel.isNotBlank()) payload["eventDateLabel"] = eventDateLabel.trim().take(48)
            if (venue.isNotBlank()) payload["venue"] = venue.trim().take(80)

            if (!existingId.isNullOrBlank()) {
                docRef.update(payload).await()
            } else {
                payload["authorUid"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(announcementId: String): Result<Unit> = try {
        requireUserId()
        db.collection("announcements").document(announcementId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "announcements/$announcementId")
        Result.failure(e)
    }

    suspend fun loadStarterSchoolData(adminName: String): Result<Unit> = try {
        val uid = requireUserId()
        val batch = db.batch()

        val starterDepts = listOf(
            Triple("ENG", "English", Triple("Faculty of Arts", "University", "FS/")),
            Triple("SOC", "Sociology", Triple("Faculty of Social Sciences", "University", "FSS/")),
            Triple("CSC", "Computer Science", Triple("Faculty of Computing", "University", "UNI/")),
            Triple("ACC", "Accountancy", Triple("School of Business", "Polytechnic", "POLY/")),
            Triple("EDU", "Mathematics Education", Triple("School of Sciences", "College of Education", "FCE/")),
        )
        starterDepts.forEach { (code, name, meta) ->
            batch.set(
                db.collection("departments").document(code),
                mapOf(
                    "code" to code,
                    "name" to name,
                    "faculty" to meta.first,
                    "institutionType" to meta.second,
                    "regPrefix" to meta.third,
                    "active" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }

        // Starter school format rules including ADSU Mubi modern + legacy
        val rules = listOf(
            Triple("adsu_mubi_modern", "Adamawa State University, Mubi", Triple("FSS/...", "^[A-Z]{2,4}/[A-Z]{2,4}/\\d{2}[UD]/\\d{3,5}$", "Modern faculty/dept prefix (FSS / FS)")),
            Triple("adsu_mubi_legacy", "Adamawa State University, Mubi (Legacy)", Triple("24U/...", "^\\d{2}[UD]/\\d{4,8}$", "Year/mode prefix (24U / 23U)")),
        )
        rules.forEach { (id, school, meta) ->
            batch.set(
                db.collection("reg_patterns").document(id),
                mapOf(
                    "schoolName" to school,
                    "institutionType" to "University",
                    "sampleFormat" to meta.first,
                    "regexPattern" to meta.second,
                    "notes" to meta.third,
                    "active" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }

        // Sample official registry entries across Mubi, University, Polytechnic & COE
        val exactEntries = listOf(
            Triple("CSC/2024/001", "CSC", "300 Level"),
            Triple("CSC/2024/002", "CSC", "300 Level"),
            Triple("ACC/2024/001", "ACC", "ND 1"),
            Triple("EDU/2024/001", "EDU", "NCE 1"),
        )
        exactEntries.forEach { (reg, dept, lvl) ->
            val key = RegNumberUtils.normalizeRegKey(reg)
            val inst = when (dept) {
                "ACC" -> "Polytechnic"
                "EDU" -> "College of Education"
                else -> "University"
            }
            batch.set(
                db.collection("reg_registry").document(key),
                mapOf(
                    "regNumber" to reg,
                    "regKey" to key,
                    "institutionType" to inst,
                    "departmentCode" to dept,
                    "level" to lvl,
                    "registryStatus" to RegistryStatus.AVAILABLE.rawValue,
                    "addedByUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }

        val safeAdmin = adminName.ifBlank { "Portal Admin" }.take(80)
        val updates = listOf(
            mapOf(
                "title" to "Welcome to the Student Community Portal",
                "body" to "Verify your school Reg Number (ADSU Mubi, University, Polytechnic & COE supported), join your own department room, share study posts, and chat with coursemates!",
                "category" to UpdateCategory.ANNOUNCEMENT.rawValue,
                "departmentCode" to "ALL",
                "institutionType" to "All Institutions",
                "level" to "All Levels",
                "pinned" to true,
                "published" to true,
                "eventDateLabel" to "Open Now",
                "venue" to "Online Campus",
            ),
            mapOf(
                "title" to "English Dept Seminar & Essay Submission",
                "body" to "All English department students are reminded that the introductory literature essay is due next Friday at the Department Notice Board.",
                "category" to UpdateCategory.EXAM.rawValue,
                "departmentCode" to "ENG",
                "institutionType" to "University",
                "level" to "All Levels",
                "pinned" to false,
                "published" to true,
                "eventDateLabel" to "Fri, 26 Dec • 2:00 PM",
                "venue" to "Arts Lecture Hall",
            ),
            mapOf(
                "title" to "Sociology Revised Lecture Timetable",
                "body" to "SOC 101: Mon 9:00 AM (Hall A). SOC 103: Wed 11:00 AM (LT-2). GST 101: Thu 8:00 AM (Main Hall).",
                "category" to UpdateCategory.TIMETABLE.rawValue,
                "departmentCode" to "SOC",
                "institutionType" to "University",
                "level" to "100 Level",
                "pinned" to false,
                "published" to true,
                "eventDateLabel" to "Effective Immediately",
                "venue" to "Faculty of Social Sciences",
            ),
        )
        updates.forEachIndexed { idx, base ->
            val full = base.toMutableMap<String, Any>().apply {
                put("authorUid", uid)
                put("authorName", safeAdmin)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            batch.set(db.collection("announcements").document("starter_update_${idx + 1}"), full)
        }

        // Starter Department Community Posts so English & Sociology lounges feel alive
        batch.set(
            db.collection("dept_posts").document("starter_post_eng_1"),
            mapOf(
                "departmentCode" to "ENG",
                "institutionType" to "University",
                "category" to PostCategory.DISCUSSION.rawValue,
                "title" to "Welcome to the English Department Lounge!",
                "body" to "Only English department mates see posts and chat in this room. Share notes, ask course questions, and prepare together.",
                "authorUid" to uid,
                "authorName" to safeAdmin,
                "authorVerified" to true,
                "likeCount" to 0L,
                "replyCount" to 0L,
                "published" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        )
        batch.set(
            db.collection("dept_posts").document("starter_post_soc_1"),
            mapOf(
                "departmentCode" to "SOC",
                "institutionType" to "University",
                "category" to PostCategory.NOTE.rawValue,
                "title" to "Sociology (Mubi) Coursemates Space",
                "body" to "Drop past questions, assignment reminders, and lecture room changes exclusively for Sociology students here.",
                "authorUid" to uid,
                "authorName" to safeAdmin,
                "authorVerified" to true,
                "likeCount" to 0L,
                "replyCount" to 0L,
                "published" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        )

        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "starter_data")
        Result.failure(e)
    }
}
