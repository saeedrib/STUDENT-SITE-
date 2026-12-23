package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale

enum class InstitutionType(val displayName: String, val defaultLevels: List<String>) {
    UNIVERSITY(
        displayName = "University",
        defaultLevels = listOf("100 Level", "200 Level", "300 Level", "400 Level", "500 Level"),
    ),
    POLYTECHNIC(
        displayName = "Polytechnic",
        defaultLevels = listOf("ND 1", "ND 2", "HND 1", "HND 2"),
    ),
    COLLEGE_OF_EDUCATION(
        displayName = "College of Education",
        defaultLevels = listOf("NCE 1", "NCE 2", "NCE 3"),
    ),
    MONOTECHNIC(
        displayName = "Monotechnic",
        defaultLevels = listOf("ND 1", "ND 2", "HND 1", "HND 2"),
    );

    companion object {
        fun fromLabel(raw: String?): InstitutionType =
            entries.firstOrNull { it.displayName.equals(raw, ignoreCase = true) || it.name == raw }
                ?: UNIVERSITY
    }
}

enum class UpdateCategory(val rawValue: String, val label: String) {
    ANNOUNCEMENT("ANNOUNCEMENT", "Announcement"),
    NEWS("NEWS", "Latest News"),
    EXAM("EXAM", "Exam Update"),
    TIMETABLE("TIMETABLE", "Timetable"),
    NOTICE("NOTICE", "Important Notice");

    companion object {
        fun fromRaw(raw: String?): UpdateCategory =
            entries.firstOrNull { it.rawValue.equals(raw, ignoreCase = true) } ?: ANNOUNCEMENT
    }
}

enum class PostCategory(val rawValue: String, val label: String) {
    DISCUSSION("DISCUSSION", "Discussion"),
    QUESTION("QUESTION", "Question"),
    NOTE("NOTE", "Study Note"),
    EVENT("EVENT", "Event");

    companion object {
        fun fromRaw(raw: String?): PostCategory =
            entries.firstOrNull { it.rawValue.equals(raw, ignoreCase = true) } ?: DISCUSSION
    }
}

enum class AccountStatus(val rawValue: String, val label: String) {
    ACTIVE("ACTIVE", "Active"),
    BLOCKED("BLOCKED", "Blocked");

    companion object {
        fun fromRaw(raw: String?): AccountStatus =
            entries.firstOrNull { it.rawValue.equals(raw, ignoreCase = true) } ?: ACTIVE
    }
}

enum class RegistryStatus(val rawValue: String, val label: String) {
    AVAILABLE("AVAILABLE", "Real • Available"),
    REGISTERED("REGISTERED", "Real • Registered"),
    BLOCKED("BLOCKED", "Blocked");

    companion object {
        fun fromRaw(raw: String?): RegistryStatus =
            entries.firstOrNull { it.rawValue.equals(raw, ignoreCase = true) } ?: AVAILABLE
    }
}

enum class VerificationTier(val rawValue: String, val label: String) {
    OFFICIAL_REGISTRY("OFFICIAL_REGISTRY", "Official Registry"),
    FORMAT_VERIFIED("FORMAT_VERIFIED", "Format Verified");

    companion object {
        fun fromRaw(raw: String?): VerificationTier =
            entries.firstOrNull { it.rawValue.equals(raw, ignoreCase = true) } ?: OFFICIAL_REGISTRY
    }
}

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val linkedRegKey: String = "",
    val linkedRegNumber: String = "",
    val studentFullName: String = "",
    val departmentCode: String = "",
    val level: String = "",
    val institutionType: String = InstitutionType.UNIVERSITY.displayName,
    val accountStatus: String = AccountStatus.ACTIVE.rawValue,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Department(
    @DocumentId val id: String = "",
    val code: String = "",
    val name: String = "",
    val faculty: String = "",
    val institutionType: String = InstitutionType.UNIVERSITY.displayName,
    val regPrefix: String = "",
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RegistryEntry(
    @DocumentId val id: String = "",
    val regNumber: String = "",
    val regKey: String = "",
    val institutionType: String = InstitutionType.UNIVERSITY.displayName,
    val departmentCode: String = "",
    val level: String = "",
    val expectedName: String = "",
    val registryStatus: String = RegistryStatus.AVAILABLE.rawValue,
    val claimedByUid: String = "",
    val addedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RegPatternRule(
    @DocumentId val id: String = "",
    val schoolName: String = "",
    val institutionType: String = InstitutionType.UNIVERSITY.displayName,
    val sampleFormat: String = "",
    val regexPattern: String = "",
    val notes: String = "",
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StudentRecord(
    @DocumentId val id: String = "",
    val regNumber: String = "",
    val regKey: String = "",
    val jambNumber: String = "",
    val emailHash: String = "",
    val fullName: String = "",
    val departmentCode: String = "",
    val institutionType: String = InstitutionType.UNIVERSITY.displayName,
    val institutionName: String = "",
    val verificationTier: String = VerificationTier.OFFICIAL_REGISTRY.rawValue,
    val verifiedBadge: Boolean = false,
    val postCount: Long = 0L,
    val salesCount: Long = 0L,
    val starCount: Long = 0L,
    val engagementCount: Long = 0L,
    val creatorStage: Long = 0L,
    val monetized: Boolean = false,
    val photoBase64: String = "",
    val level: String = "",
    val passwordSalt: String = "",
    val passwordHash: String = "",
    val accountStatus: String = AccountStatus.ACTIVE.rawValue,
    val ownerUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = UpdateCategory.ANNOUNCEMENT.rawValue,
    val departmentCode: String = "ALL",
    val institutionType: String = "All Institutions",
    val level: String = "All Levels",
    val pinned: Boolean = false,
    val published: Boolean = true,
    val authorUid: String = "",
    val authorName: String = "",
    val eventDateLabel: String = "",
    val venue: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DeptPost(
    @DocumentId val id: String = "",
    val departmentCode: String = "",
    val institutionType: String = InstitutionType.UNIVERSITY.displayName,
    val category: String = PostCategory.DISCUSSION.rawValue,
    val title: String = "",
    val body: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorRegNumber: String = "",
    val authorLevel: String = "",
    val authorVerified: Boolean = false,
    val likeCount: Long = 0L,
    val likedByUids: List<String> = emptyList(),
    val replyCount: Long = 0L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DeptReply(
    @DocumentId val id: String = "",
    val postId: String = "",
    val departmentCode: String = "",
    val body: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorRegNumber: String = "",
    val authorVerified: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DeptChatMessage(
    @DocumentId val id: String = "",
    val departmentCode: String = "",
    val text: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderRegNumber: String = "",
    val senderLevel: String = "",
    val senderVerified: Boolean = false,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

// --- CAMPUS MARKETPLACE ---

enum class MarketplaceCategory(val rawValue: String, val label: String) {
    COOKING_GAS("COOKING_GAS", "Cooking Gas & Accessories"),
    PHONES_GADGETS("PHONES_GADGETS", "Phones & Gadgets"),
    BOOKS_HANDOUTS("BOOKS_HANDOUTS", "Handouts & Textbooks"),
    HOSTEL_FURNITURE("HOSTEL_FURNITURE", "Hostel Furniture & Electronics"),
    SERVICES("SERVICES", "Services");

    companion object {
        fun fromRaw(raw: String?): MarketplaceCategory =
            entries.firstOrNull { it.rawValue.equals(raw, ignoreCase = true) } ?: BOOKS_HANDOUTS
    }
}

enum class ItemCondition(val rawValue: String, val label: String) {
    NEW("NEW", "New"),
    USED("USED", "Used");

    companion object {
        fun fromRaw(raw: String?): ItemCondition =
            entries.firstOrNull { it.rawValue.equals(raw, ignoreCase = true) } ?: USED
    }
}

@Keep
@IgnoreExtraProperties
data class MarketplaceItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val priceNaira: Long = 0L,
    val category: String = MarketplaceCategory.BOOKS_HANDOUTS.rawValue,
    val condition: String = ItemCondition.USED.rawValue,
    val schoolName: String = "",
    val sellerUid: String = "",
    val sellerName: String = "",
    val sellerPhone: String = "",
    val sellerVerified: Boolean = false,
    val imageBase64: String = "",
    val orderCount: Long = 0L,
    val available: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

// --- WORLD STUDENT FEED ---

@Keep
@IgnoreExtraProperties
data class WorldPost(
    @DocumentId val id: String = "",
    val body: String = "",
    val schoolName: String = "",
    val departmentCode: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorRegNumber: String = "",
    val authorVerified: Boolean = false,
    val imageBase64: String = "",
    val videoBase64: String = "",
    val videoUrl: String = "",
    val likeCount: Long = 0L,
    val likedByUids: List<String> = emptyList(),
    val starCount: Long = 0L,
    val starredByUids: List<String> = emptyList(),
    val commentCount: Long = 0L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WorldComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val body: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorVerified: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

// --- FRIENDS DM & STUDY GROUPS ---

@Keep
@IgnoreExtraProperties
data class DmConversation(
    @DocumentId val id: String = "",
    val participantUids: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DmMessage(
    @DocumentId val id: String = "",
    val conversationId: String = "",
    val text: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderVerified: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StudyGroup(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val departmentCode: String = "",
    val schoolName: String = "",
    val creatorUid: String = "",
    val creatorName: String = "",
    val memberCount: Long = 1L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StudyGroupMessage(
    @DocumentId val id: String = "",
    val groupId: String = "",
    val text: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderVerified: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

// --- PAST QUESTIONS PDF LIBRARY ---

@Keep
@IgnoreExtraProperties
data class PastQuestionItem(
    @DocumentId val id: String = "",
    val courseCode: String = "",
    val title: String = "",
    val schoolName: String = "",
    val departmentCode: String = "",
    val level: String = "",
    val examYear: String = "",
    val pdfUrl: String = "",
    val uploaderUid: String = "",
    val uploaderName: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface RegVerificationResult {
    data object Idle : RegVerificationResult
    data object Checking : RegVerificationResult
    data class InvalidFormat(val input: String, val reason: String) : RegVerificationResult
    data class RealAvailable(val entry: RegistryEntry, val parsed: ParsedRegInfo? = null) : RegVerificationResult
    data class RealRegistered(val entry: RegistryEntry, val ownedByCurrentUser: Boolean, val parsed: ParsedRegInfo? = null) : RegVerificationResult
    data class FormatMatched(val formattedInput: String, val regKey: String, val parsed: ParsedRegInfo) : RegVerificationResult
    data class Blocked(val entry: RegistryEntry) : RegVerificationResult
    data class FakeNotFound(val formattedInput: String, val regKey: String) : RegVerificationResult
    data class Error(val message: String) : RegVerificationResult
}

object RegNumberUtils {
    private val keyRegex = Regex("^[A-Z0-9_\\-]+$")
    private val deptCodeRegex = Regex("^[A-Z0-9_]+$")
    private val jambModernRegex = Regex("^(20\\d{2})(\\d{8})([A-Z]{2})$")
    private val jambTenDigitRegex = Regex("^(\\d{10})([A-Z]{2})$")
    private val jambLegacyRegex = Regex("^(\\d{8})([A-Z]{2})$")

    fun formatRegNumber(raw: String): String =
        raw.trim().uppercase(Locale.ROOT).replace(Regex("\\s+"), "")

    fun normalizeRegKey(raw: String): String {
        val cleaned = formatRegNumber(raw)
            .replace("/", "_")
            .replace(".", "_")
            .replace(":", "_")
        return cleaned.take(32)
    }

    fun isValidRegKey(regKey: String): Boolean =
        regKey.length in 5..32 && keyRegex.matches(regKey)

    fun isValidRegNumberInput(raw: String): Boolean {
        val formatted = formatRegNumber(raw)
        val key = normalizeRegKey(raw)
        return formatted.length in 5..32 && isValidRegKey(key) && formatted.any { it.isDigit() }
    }

    fun isValidJambNumber(raw: String): Boolean {
        val clean = formatRegNumber(raw)
        return jambModernRegex.matches(clean) || jambTenDigitRegex.matches(clean) || jambLegacyRegex.matches(clean)
    }

    fun normalizeDeptCode(raw: String): String =
        raw.trim().uppercase(Locale.ROOT).replace(Regex("[^A-Z0-9_]"), "").take(12)

    fun isValidDeptCode(code: String): Boolean =
        code.length in 2..12 && deptCodeRegex.matches(code)

    fun hashEmail(email: String): String {
        val clean = email.trim().lowercase(Locale.ROOT)
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(clean.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hashPassword(salt: String, password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun verifyPassword(salt: String, expectedHash: String, candidate: String): Boolean {
        val actualHash = hashPassword(salt, candidate)
        return MessageDigest.isEqual(
            actualHash.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8),
        )
    }
}

enum class WithdrawalStatus(val rawValue: String, val label: String) {
    PENDING("PENDING", "Pending Review"),
    APPROVED("APPROVED", "Approved"),
    PAID("PAID", "Paid"),
    REJECTED("REJECTED", "Rejected");

    companion object {
        fun fromRaw(raw: String?): WithdrawalStatus =
            entries.firstOrNull { it.rawValue.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val applicantUid: String = "",
    val studentRegKey: String = "",
    val studentName: String = "",
    val regNumber: String = "",
    val schoolName: String = "",
    val bankName: String = "",
    val accountNumber: String = "",
    val accountName: String = "",
    val starsAmount: Long = 0L,
    val amountNaira: Long = 0L,
    val status: String = WithdrawalStatus.PENDING.rawValue,
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class MonetizationStage(
    val number: Int,
    val title: String,
    val subtitle: String,
    val postsRequired: Long,
    val starsRequired: Long,
    val engagementRequired: Long = 0L,
    val salesAlternative: Long = 0L,
)

object VerifiedBadgeRules {
    const val NAIRA_PER_STAR = 5L
    const val MIN_WITHDRAWAL_STARS = 1_000L

    val stages: List<MonetizationStage> = listOf(
        MonetizationStage(
            number = 1,
            title = "Stage 1 • Starter Creator",
            subtitle = "10 Posts • 25 Likes/Comments • 10 Stars",
            postsRequired = 10L,
            starsRequired = 10L,
            engagementRequired = 25L,
            salesAlternative = 0L,
        ),
        MonetizationStage(
            number = 2,
            title = "Stage 2 • Rising Creator",
            subtitle = "25 Posts • 100 Stars (or 3 Sales)",
            postsRequired = 25L,
            starsRequired = 100L,
            salesAlternative = 3L,
        ),
        MonetizationStage(
            number = 3,
            title = "Stage 3 • Campus Influencer",
            subtitle = "50 Posts • 300 Stars (or 10 Sales)",
            postsRequired = 50L,
            starsRequired = 300L,
            salesAlternative = 10L,
        ),
        MonetizationStage(
            number = 4,
            title = "Stage 4 • Verified & Monetized",
            subtitle = "100 Posts • 1,000 Stars (or 20 Sales)",
            postsRequired = 100L,
            starsRequired = 1_000L,
            salesAlternative = 20L,
        ),
    )

    fun completedStage(
        postCount: Long,
        salesCount: Long,
        starCount: Long,
        engagementCount: Long,
    ): Int {
        var reached = 0
        for (stage in stages) {
            val met = isStageMet(stage, postCount, salesCount, starCount, engagementCount)
            if (met) {
                reached = stage.number
            } else {
                break // Strictly sequential: must finish 1st before 2nd, 3rd, 4th!
            }
        }
        return reached
    }

    fun isStageMet(
        stage: MonetizationStage,
        postCount: Long,
        salesCount: Long,
        starCount: Long,
        engagementCount: Long,
    ): Boolean {
        val postsOk = postCount >= stage.postsRequired
        val engOk = engagementCount >= stage.engagementRequired
        val starsOk = starCount >= stage.starsRequired
        val salesOk = stage.salesAlternative > 0L && salesCount >= stage.salesAlternative
        return (postsOk && engOk && starsOk) || salesOk
    }

    fun isEligibleForBlueAndMonetization(
        postCount: Long,
        salesCount: Long,
        starCount: Long,
        engagementCount: Long,
    ): Boolean = completedStage(postCount, salesCount, starCount, engagementCount) >= 4

    fun starsToNaira(stars: Long): Long = stars.coerceAtLeast(0L) * NAIRA_PER_STAR
}

@Keep
@IgnoreExtraProperties
data class AppUpdateInfo(
    @DocumentId val id: String = "",
    val latestVersionCode: Long = 0L,
    val latestVersionName: String = "",
    val downloadUrl: String = "",
    val releaseNotes: String = "",
    val forceUpdate: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

object AppUpdateDefaults {
    const val DEFAULT_DIRECT_APK_URL =
        "https://github.com/saeedrib/STUDENT-SITE-/releases/download/latest-apk/Student-Site.apk"
    const val DEFAULT_RELEASE_URL =
        "https://github.com/saeedrib/STUDENT-SITE-/releases/latest"
}


