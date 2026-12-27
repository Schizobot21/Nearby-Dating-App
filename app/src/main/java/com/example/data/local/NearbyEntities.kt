package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.CyberBackgroundPreset
import com.example.data.model.GenderFilterOption
import com.example.data.model.RelationshipGoal
import com.example.data.style.ProfileCssParser

@Entity(tableName = "app_session")
data class AppSessionEntity(
    @PrimaryKey val id: Int = 1,
    val ageVerified: Boolean = false,
    val verifiedBirthdayIso: String = "",
    val activeUsername: String? = null,
    val onboardingComplete: Boolean = false,
    val glowIntensity: Float = 0.85f,
    val darkMode: Boolean = true,
    val termsAccepted: Boolean = false,
    val termsVersion: String = "1.0",
    val termsAcceptedAt: Long = 0L,
    val analyticsOptIn: Boolean = false,
    val crashDiagnosticsOptIn: Boolean = true,
    val membershipTier: String = "NONE", // "NONE", "MONTHLY", "ANNUAL"
    val onlyVisibleToPaidMembers: Boolean = false
) {
    val isPaidMember: Boolean get() = membershipTier != "NONE"
}

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val username: String,
    val contactType: String, // "email" or "phone"
    val contactValue: String,
    val passwordSalt: String,
    val passwordHash: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "",
    val birthdayIso: String = "",
    val age: Int = 25,
    val pronouns: String = "",
    val genderIdentity: String = "Woman",
    val sexualOrientation: String = "Everyone",
    val relationshipGoal: String = RelationshipGoal.SERIOUS.name,
    val height: String = "5'6\"",
    val bodyType: String = "Average",
    val eyeColor: String = "Brown",
    val race: String = "Prefer not to say",
    val zipCode: String = "",
    val headline: String = "",
    val bio: String = "",
    val photoUri1: String? = null,
    val photoUri2: String? = null,
    val backgroundPresetId: String = CyberBackgroundPreset.CUBE.id,
    val customBackgroundUri: String? = null,
    val customCss: String = ProfileCssParser.DEFAULT_CSS,
    val interestsCsv: String = "Synthwave,Coffee walks",
    val customInterestsCsv: String = ""
) {
    fun predefinedInterestList(): List<String> =
        interestsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun customInterestList(): List<String> =
        customInterestsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun interestList(): List<String> =
        (predefinedInterestList() + customInterestList()).distinctBy { it.lowercase() }

    fun goalEnum(): RelationshipGoal =
        runCatching { RelationshipGoal.valueOf(relationshipGoal) }.getOrDefault(RelationshipGoal.SERIOUS)

    fun backgroundPreset(): CyberBackgroundPreset =
        CyberBackgroundPreset.fromId(backgroundPresetId)
}

@Entity(tableName = "discovery_preferences")
data class DiscoveryPreferencesEntity(
    @PrimaryKey val id: Int = 1,
    val maxDistanceKm: Int = 35,
    val minAge: Int = 18,
    val maxAge: Int = 45,
    val genderPreference: String = GenderFilterOption.EVERYONE.name,
    val relationshipGoalFilter: String = RelationshipGoal.ANY.name,
    val preferredBodyType: String = "Any",
    val preferredInterestsCsv: String = "",
    val locationEnabled: Boolean = false,
    val approxAreaLabel: String = "Demo Grid Zone"
) {
    fun preferredInterests(): List<String> =
        preferredInterestsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun genderFilterEnum(): GenderFilterOption =
        runCatching { GenderFilterOption.valueOf(genderPreference) }.getOrDefault(GenderFilterOption.EVERYONE)

    fun goalFilterEnum(): RelationshipGoal =
        runCatching { RelationshipGoal.valueOf(relationshipGoalFilter) }.getOrDefault(RelationshipGoal.ANY)
}

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val actionHint: String? = null
)

@Entity(tableName = "match_interactions")
data class MatchInteractionEntity(
    @PrimaryKey val profileId: String,
    val status: String,
    val reportReason: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "match_messages")
data class MatchMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String,
    val fromUser: Boolean,
    val content: String,
    val imageUri: String? = null,
    val isRead: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

// ---- v3.0 Social Feed ("Pulse"), 15-Slot Gallery, Follow Graph, Notifications & Live ----

@Entity(tableName = "pulse_posts")
data class PulsePostEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorName: String,
    val authorHandle: String,
    val authorAge: Int = 25,
    val authorPhotoRes: Int? = null,
    val mediaType: String = "TEXT", // "TEXT", "PHOTOS", "VIDEO", "VOD"
    val caption: String,
    val mediaUrisCsv: String = "",
    val mediaResCsv: String = "",
    val likedByUser: Boolean = false,
    val likeCount: Int = 0,
    val savedByUser: Boolean = false,
    val shareCount: Int = 0,
    val giftCoinTotal: Int = 0,
    val isVod: Boolean = false,
    val vodDurationSec: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun mediaUris(): List<String> =
        mediaUrisCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }

    fun mediaResList(): List<Int> =
        mediaResCsv.split(",").mapNotNull { it.trim().toIntOrNull() }
}

@Entity(tableName = "post_comments")
data class PostCommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val postId: String,
    val authorName: String,
    val authorHandle: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "gallery_photos")
data class GalleryPhotoEntity(
    @PrimaryKey val id: String,
    val ownerId: String, // "me" or demo profile id
    val slotIndex: Int,
    val uri: String? = null,
    val photoRes: Int? = null,
    val caption: String = "",
    val likedByUser: Boolean = false,
    val likeCount: Int = 0,
    val giftCoinTotal: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "photo_comments")
data class PhotoCommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val photoId: String,
    val authorName: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "follows")
data class FollowEntity(
    @PrimaryKey val targetProfileId: String,
    val targetName: String,
    val targetHandle: String,
    val isFollowing: Boolean = true,
    val followsYou: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_notifications")
data class AppNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "FOLLOW", "LIKE", "COMMENT", "LIVE"
    val title: String,
    val body: String,
    val relatedId: String = "",
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "live_streams")
data class LiveStreamEntity(
    @PrimaryKey val id: String,
    val hostId: String,
    val hostName: String,
    val hostHandle: String,
    val hostPhotoRes: Int? = null,
    val title: String,
    val category: String,
    val isLive: Boolean = true,
    val isPrivate: Boolean = false,
    val allowedViewerIdsCsv: String = "",
    val viewerCount: Int = 1,
    val peakViewers: Int = 1,
    val giftCoinTotal: Int = 0,
    val startedAt: Long = System.currentTimeMillis(),
    val endedAt: Long? = null,
    val savedAsVodPostId: String? = null
) {
    fun allowedViewerIds(): List<String> =
        allowedViewerIdsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "live_chat_messages")
data class LiveChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val streamId: String,
    val senderName: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)
