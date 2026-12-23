package com.example.data.firebase

import com.example.data.model.AppUpdateInfo
import com.example.data.model.DmConversation
import com.example.data.model.DmMessage
import com.example.data.model.ItemCondition
import com.example.data.model.MarketplaceCategory
import com.example.data.model.MarketplaceItem
import com.example.data.model.PastQuestionItem
import com.example.data.model.RegNumberUtils
import com.example.data.model.StudyGroup
import com.example.data.model.StudyGroupMessage
import com.example.data.model.WithdrawalRequest
import com.example.data.model.WithdrawalStatus
import com.example.data.model.WorldComment
import com.example.data.model.WorldPost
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

class CampusCommunityRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in with Google first.")

    private fun handleStreamErr(error: Throwable, uid: String, op: OperationType, path: String) {
        val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        val ex = fsErr ?: (error as? Exception)
        if (ex != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(ex, op, path)
        }
    }

    // --- MARKETPLACE ---

    fun observeMarketplaceItems(): Flow<List<MarketplaceItem>> = flow {
        val uid = requireUid()
        emitAll(
            db.collection("marketplace_items")
                .whereEqualTo("available", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MarketplaceItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { e ->
                    handleStreamErr(e, uid, OperationType.LIST, "marketplace_items")
                    throw e
                },
        )
    }

    suspend fun createMarketplaceItem(
        title: String,
        description: String,
        priceNaira: Long,
        category: MarketplaceCategory,
        condition: ItemCondition,
        schoolName: String,
        sellerName: String,
        sellerPhone: String,
        sellerVerified: Boolean,
        imageBase64: String,
    ): Result<Unit> {
        val docRef = db.collection("marketplace_items").document()
        return try {
            val uid = requireUid()
            require(title.trim().length in 2..100) { "Item title must be 2–100 characters." }
            require(description.trim().length in 2..800) { "Add a short item description." }
            require(priceNaira >= 0) { "Enter a valid price in Naira." }
            require(schoolName.trim().length >= 2) { "Select your school location." }
            require(sellerPhone.filter { it.isDigit() }.length in 7..16) { "Enter a valid phone/WhatsApp number." }

            val payload = mutableMapOf<String, Any>(
                "title" to title.trim().take(100),
                "description" to description.trim().take(800),
                "priceNaira" to priceNaira,
                "category" to category.rawValue,
                "condition" to condition.rawValue,
                "schoolName" to schoolName.trim().take(120),
                "sellerUid" to uid,
                "sellerName" to sellerName.trim().ifBlank { "Student" }.take(100),
                "sellerPhone" to sellerPhone.trim().take(20),
                "sellerVerified" to sellerVerified,
                "orderCount" to 0L,
                "available" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (imageBase64.isNotBlank()) payload["imageBase64"] = imageBase64
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun incrementMarketplaceOrder(itemId: String): Result<Unit> = try {
        requireUid()
        db.collection("marketplace_items").document(itemId).update(
            mapOf(
                "orderCount" to FieldValue.increment(1),
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "marketplace_items/$itemId")
        Result.failure(e)
    }

    suspend fun deleteMarketplaceItem(itemId: String): Result<Unit> = try {
        requireUid()
        db.collection("marketplace_items").document(itemId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "marketplace_items/$itemId")
        Result.failure(e)
    }

    // --- WORLD STUDENT FEED ---

    fun observeWorldPosts(): Flow<List<WorldPost>> = flow {
        val uid = requireUid()
        emitAll(
            db.collection("world_posts")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WorldPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { e ->
                    handleStreamErr(e, uid, OperationType.LIST, "world_posts")
                    throw e
                },
        )
    }

    fun observeWorldComments(postId: String): Flow<List<WorldComment>> = flow {
        val uid = requireUid()
        val path = "world_posts/$postId/comments"
        emitAll(
            db.collection("world_posts").document(postId)
                .collection("comments")
                .whereEqualTo("postId", postId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WorldComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { e ->
                    handleStreamErr(e, uid, OperationType.LIST, path)
                    throw e
                },
        )
    }

    suspend fun createWorldPost(
        body: String,
        schoolName: String,
        departmentCode: String,
        authorName: String,
        authorRegNumber: String,
        authorVerified: Boolean,
        imageBase64: String,
        videoBase64: String = "",
        videoUrl: String = "",
    ): Result<Unit> {
        val docRef = db.collection("world_posts").document()
        return try {
            val uid = requireUid()
            require(body.trim().length in 2..1500) { "Write at least 2 characters for your post." }
            val cleanVideoUrl = videoUrl.trim()
            if (cleanVideoUrl.isNotBlank()) {
                require(
                    cleanVideoUrl.startsWith("https://", ignoreCase = true) ||
                        cleanVideoUrl.startsWith("http://", ignoreCase = true),
                ) { "Video link must start with https:// or http://" }
            }
            require(imageBase64.length <= 680_000) { "Image is too large. Please pick a clearer smaller photo." }
            require(videoBase64.length <= 630_000) { "Short video is too large. Keep it under 450 KB or paste a link." }

            val payload = mutableMapOf<String, Any>(
                "body" to body.trim().take(1500),
                "authorUid" to uid,
                "authorName" to authorName.trim().ifBlank { "Student" }.take(100),
                "authorVerified" to authorVerified,
                "likeCount" to 0L,
                "likedByUids" to emptyList<String>(),
                "starCount" to 0L,
                "starredByUids" to emptyList<String>(),
                "commentCount" to 0L,
                "published" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (schoolName.isNotBlank()) payload["schoolName"] = schoolName.take(120)
            if (departmentCode.isNotBlank()) payload["departmentCode"] = departmentCode.take(16)
            if (authorRegNumber.isNotBlank()) payload["authorRegNumber"] = authorRegNumber.take(40)
            // Keep document strictly below Firestore's 1 MiB limit: prioritize short video over photo if both supplied.
            if (videoBase64.isNotBlank()) {
                payload["videoBase64"] = videoBase64
            } else if (imageBase64.isNotBlank()) {
                payload["imageBase64"] = imageBase64
            }
            if (cleanVideoUrl.isNotBlank()) payload["videoUrl"] = cleanVideoUrl.take(500)
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleLikeWorldPost(postId: String, currentlyLiked: Boolean): Result<Unit> {
        val docRef = db.collection("world_posts").document(postId)
        return try {
            val uid = requireUid()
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

    suspend fun toggleStarWorldPost(postId: String, currentlyStarred: Boolean): Result<Unit> {
        val docRef = db.collection("world_posts").document(postId)
        return try {
            val uid = requireUid()
            val delta = if (currentlyStarred) -1L else 1L
            val uidUpdate = if (currentlyStarred) FieldValue.arrayRemove(uid) else FieldValue.arrayUnion(uid)
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val currentCount = snap.getLong("starCount") ?: 0L
                val nextCount = (currentCount + delta).coerceAtLeast(0L)
                tx.update(
                    docRef,
                    mapOf(
                        "starCount" to nextCount,
                        "starredByUids" to uidUpdate,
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

    suspend fun deleteWorldPost(postId: String): Result<Unit> = try {
        requireUid()
        db.collection("world_posts").document(postId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "world_posts/$postId")
        Result.failure(e)
    }

    suspend fun addWorldComment(
        postId: String,
        body: String,
        authorName: String,
        authorVerified: Boolean,
    ): Result<Unit> {
        val postRef = db.collection("world_posts").document(postId)
        val commentRef = postRef.collection("comments").document()
        return try {
            val uid = requireUid()
            val clean = body.trim().take(600)
            require(clean.isNotEmpty()) { "Write a comment first." }
            val batch = db.batch()
            batch.set(
                commentRef,
                mapOf(
                    "postId" to postId,
                    "body" to clean,
                    "authorUid" to uid,
                    "authorName" to authorName.trim().ifBlank { "Student" }.take(100),
                    "authorVerified" to authorVerified,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.update(
                postRef,
                mapOf("commentCount" to FieldValue.increment(1), "updatedAt" to FieldValue.serverTimestamp()),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, commentRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteWorldComment(postId: String, commentId: String): Result<Unit> {
        val postRef = db.collection("world_posts").document(postId)
        val commentRef = postRef.collection("comments").document(commentId)
        return try {
            requireUid()
            db.runTransaction { tx ->
                val postSnap = tx.get(postRef)
                val nextCount = ((postSnap.getLong("commentCount") ?: 0L) - 1L).coerceAtLeast(0L)
                tx.delete(commentRef)
                tx.update(
                    postRef,
                    mapOf("commentCount" to nextCount, "updatedAt" to FieldValue.serverTimestamp()),
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, commentRef.path)
            Result.failure(e)
        }
    }

    // --- FRIENDS DM ---

    fun observeDmConversations(uid: String): Flow<List<DmConversation>> = flow {
        emitAll(
            db.collection("dm_conversations")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DmConversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .catch { e ->
                    handleStreamErr(e, uid, OperationType.LIST, "dm_conversations")
                    throw e
                },
        )
    }

    fun observeDmMessages(convId: String): Flow<List<DmMessage>> = flow {
        val uid = requireUid()
        val path = "dm_conversations/$convId/messages"
        emitAll(
            db.collection("dm_conversations").document(convId)
                .collection("messages")
                .whereEqualTo("conversationId", convId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DmMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { e ->
                    handleStreamErr(e, uid, OperationType.LIST, path)
                    throw e
                },
        )
    }

    suspend fun startOrOpenDm(
        peerUid: String,
        peerName: String,
        myName: String,
    ): Result<String> {
        val uid = requireUid()
        if (peerUid == uid) return Result.failure(IllegalArgumentException("Choose another student to message."))
        val pair = listOf(uid, peerUid).sorted()
        val convId = "${pair[0].take(18)}_${pair[1].take(18)}"
        val convRef = db.collection("dm_conversations").document(convId)
        return try {
            val existing = convRef.get().await()
            if (!existing.exists()) {
                convRef.set(
                    mapOf(
                        "participantUids" to pair,
                        "participantNames" to mapOf(
                            uid to myName.ifBlank { "Student" }.take(100),
                            peerUid to peerName.ifBlank { "Classmate" }.take(100),
                        ),
                        "lastMessage" to "Started a conversation",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(convId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, convRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendDmMessage(
        convId: String,
        text: String,
        senderName: String,
        senderVerified: Boolean,
    ): Result<Unit> {
        val convRef = db.collection("dm_conversations").document(convId)
        val msgRef = convRef.collection("messages").document()
        return try {
            val uid = requireUid()
            val clean = text.trim().take(800)
            require(clean.isNotEmpty()) { "Type a message first." }
            val batch = db.batch()
            batch.set(
                msgRef,
                mapOf(
                    "conversationId" to convId,
                    "text" to clean,
                    "senderUid" to uid,
                    "senderName" to senderName.ifBlank { "Student" }.take(100),
                    "senderVerified" to senderVerified,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.update(
                convRef,
                mapOf("lastMessage" to clean.take(120), "updatedAt" to FieldValue.serverTimestamp()),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, msgRef.path)
            Result.failure(e)
        }
    }

    // --- STUDY GROUPS ---

    fun observeStudyGroups(): Flow<List<StudyGroup>> = flow {
        val uid = requireUid()
        emitAll(
            db.collection("study_groups")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudyGroup::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { e ->
                    handleStreamErr(e, uid, OperationType.LIST, "study_groups")
                    throw e
                },
        )
    }

    fun observeStudyGroupMessages(groupId: String): Flow<List<StudyGroupMessage>> = flow {
        val uid = requireUid()
        val path = "study_groups/$groupId/messages"
        emitAll(
            db.collection("study_groups").document(groupId)
                .collection("messages")
                .whereEqualTo("groupId", groupId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudyGroupMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { e ->
                    handleStreamErr(e, uid, OperationType.LIST, path)
                    throw e
                },
        )
    }

    suspend fun createStudyGroup(
        name: String,
        description: String,
        departmentCode: String,
        schoolName: String,
        creatorName: String,
    ): Result<Unit> {
        val docRef = db.collection("study_groups").document()
        return try {
            val uid = requireUid()
            require(name.trim().length in 2..80) { "Group name must be 2–80 characters." }
            val payload = mutableMapOf<String, Any>(
                "name" to name.trim().take(80),
                "creatorUid" to uid,
                "creatorName" to creatorName.ifBlank { "Student" }.take(100),
                "memberCount" to 1L,
                "published" to true,
                "createdAt" to FieldValue.serverTimestamp(),
            )
            if (description.isNotBlank()) payload["description"] = description.trim().take(300)
            if (departmentCode.isNotBlank()) payload["departmentCode"] = RegNumberUtils.normalizeDeptCode(departmentCode)
            if (schoolName.isNotBlank()) payload["schoolName"] = schoolName.trim().take(120)
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendStudyGroupMessage(
        groupId: String,
        text: String,
        senderName: String,
        senderVerified: Boolean,
    ): Result<Unit> {
        val msgRef = db.collection("study_groups").document(groupId).collection("messages").document()
        return try {
            val uid = requireUid()
            val clean = text.trim().take(800)
            require(clean.isNotEmpty()) { "Type a message first." }
            msgRef.set(
                mapOf(
                    "groupId" to groupId,
                    "text" to clean,
                    "senderUid" to uid,
                    "senderName" to senderName.ifBlank { "Student" }.take(100),
                    "senderVerified" to senderVerified,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    // --- PAST QUESTIONS PDF LIBRARY ---

    fun observePastQuestions(): Flow<List<PastQuestionItem>> = flow {
        val uid = requireUid()
        emitAll(
            db.collection("past_questions")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PastQuestionItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { e ->
                    handleStreamErr(e, uid, OperationType.LIST, "past_questions")
                    throw e
                },
        )
    }

    suspend fun addPastQuestion(
        courseCode: String,
        title: String,
        schoolName: String,
        departmentCode: String,
        level: String,
        examYear: String,
        pdfUrl: String,
        uploaderName: String,
    ): Result<Unit> {
        val docRef = db.collection("past_questions").document()
        return try {
            val uid = requireUid()
            require(courseCode.trim().length in 2..20) { "Enter a valid course code (e.g. CSC 101)." }
            require(title.trim().length in 2..120) { "Enter a title for the past question." }
            val cleanUrl = pdfUrl.trim()
            require(cleanUrl.startsWith("https://", ignoreCase = true) || cleanUrl.startsWith("http://", ignoreCase = true)) {
                "Enter a valid PDF link starting with https://"
            }
            val payload = mutableMapOf<String, Any>(
                "courseCode" to courseCode.trim().uppercase().take(20),
                "title" to title.trim().take(120),
                "pdfUrl" to cleanUrl.take(500),
                "uploaderUid" to uid,
                "uploaderName" to uploaderName.ifBlank { "Student" }.take(100),
                "published" to true,
                "createdAt" to FieldValue.serverTimestamp(),
            )
            if (schoolName.isNotBlank()) payload["schoolName"] = schoolName.trim().take(120)
            if (departmentCode.isNotBlank()) payload["departmentCode"] = RegNumberUtils.normalizeDeptCode(departmentCode)
            if (level.isNotBlank()) payload["level"] = level.trim().take(24)
            if (examYear.isNotBlank()) payload["examYear"] = examYear.trim().take(12)
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deletePastQuestion(pqId: String): Result<Unit> = try {
        requireUid()
        db.collection("past_questions").document(pqId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "past_questions/$pqId")
        Result.failure(e)
    }

    // --- CREATOR MONETIZATION WITHDRAWAL REQUESTS ---

    fun observeMyWithdrawalRequests(uid: String): Flow<List<WithdrawalRequest>> = flow {
        emitAll(
            db.collection("withdrawal_requests")
                .whereEqualTo("applicantUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { e ->
                    handleStreamErr(e, uid, OperationType.LIST, "withdrawal_requests")
                    throw e
                },
        )
    }

    fun observeAllWithdrawalRequests(): Flow<List<WithdrawalRequest>> = flow {
        val uid = requireUid()
        emitAll(
            db.collection("withdrawal_requests")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { e ->
                    handleStreamErr(e, uid, OperationType.LIST, "withdrawal_requests")
                    throw e
                },
        )
    }

    suspend fun submitWithdrawalRequest(
        studentRegKey: String,
        studentName: String,
        regNumber: String,
        schoolName: String,
        bankName: String,
        accountNumber: String,
        accountName: String,
        starsAmount: Long,
        amountNaira: Long,
    ): Result<Unit> {
        val docRef = db.collection("withdrawal_requests").document()
        return try {
            val uid = requireUid()
            require(bankName.trim().length >= 2) { "Enter your bank name." }
            require(accountNumber.filter { it.isDigit() }.length in 8..20) { "Enter a valid account number." }
            require(accountName.trim().length >= 2) { "Enter the account holder's full name." }
            require(starsAmount >= 1_000L) { "Minimum withdrawal is 1,000 Stars." }
            require(amountNaira >= 1_000L) { "Minimum payout amount is ₦1,000." }

            val payload = mutableMapOf<String, Any>(
                "applicantUid" to uid,
                "studentRegKey" to studentRegKey.take(40),
                "studentName" to studentName.trim().take(100),
                "regNumber" to regNumber.trim().take(40),
                "bankName" to bankName.trim().take(80),
                "accountNumber" to accountNumber.trim().take(20),
                "accountName" to accountName.trim().take(100),
                "starsAmount" to starsAmount,
                "amountNaira" to amountNaira,
                "status" to WithdrawalStatus.PENDING.rawValue,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (schoolName.isNotBlank()) payload["schoolName"] = schoolName.trim().take(120)
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateWithdrawalStatus(
        reqId: String,
        status: WithdrawalStatus,
        adminNote: String = "",
    ): Result<Unit> = try {
        requireUid()
        db.collection("withdrawal_requests").document(reqId).update(
            mapOf(
                "status" to status.rawValue,
                "adminNote" to adminNote.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "withdrawal_requests/$reqId")
        Result.failure(e)
    }

    // --- IN-APP UPDATE NOTIFICATION CONFIG (app_config/latest) ---

    fun observeAppUpdateInfo(): Flow<AppUpdateInfo?> = flow {
        val uid = requireUid()
        emitAll(
            db.collection("app_config")
                .document("latest")
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(AppUpdateInfo::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { e ->
                    handleStreamErr(e, uid, OperationType.GET, "app_config/latest")
                    throw e
                },
        )
    }

    suspend fun publishAppUpdate(
        latestVersionCode: Long,
        latestVersionName: String,
        downloadUrl: String,
        releaseNotes: String,
        forceUpdate: Boolean,
    ): Result<Unit> = try {
        requireUid()
        val cleanUrl = downloadUrl.trim()
        require(latestVersionCode >= 1L) { "Version code must be 1 or higher." }
        require(latestVersionName.trim().length in 1..32) { "Enter a valid version name (e.g. 8.0 or 9.0)." }
        require(cleanUrl.startsWith("https://", ignoreCase = true) && cleanUrl.length in 8..500) {
            "Enter a valid HTTPS link (e.g. GitHub Releases URL)."
        }
        val payload = mapOf(
            "latestVersionCode" to latestVersionCode,
            "latestVersionName" to latestVersionName.trim().take(32),
            "downloadUrl" to cleanUrl.take(500),
            "releaseNotes" to releaseNotes.trim().take(600),
            "forceUpdate" to forceUpdate,
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        db.collection("app_config").document("latest").set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "app_config/latest")
        Result.failure(e)
    }
}

