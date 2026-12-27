package com.example.data.local

import com.example.data.model.InteractionStatus
import com.example.data.model.SocialSeedData
import com.example.data.security.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class NearbyRepository(private val dao: NearbyDao) {

    val session: Flow<AppSessionEntity> = dao.observeSession()
        .map { it ?: AppSessionEntity() }

    val userProfile: Flow<UserProfileEntity> = dao.observeUserProfile()
        .map { it ?: UserProfileEntity() }

    val preferences: Flow<DiscoveryPreferencesEntity> = dao.observePreferences()
        .map { it ?: DiscoveryPreferencesEntity() }

    val chatMessages: Flow<List<ChatMessageEntity>> = dao.observeChatMessages()

    val interactions: Flow<List<MatchInteractionEntity>> = dao.observeInteractions()

    val allMatchMessages: Flow<List<MatchMessageEntity>> = dao.observeAllMatchMessages()

    val pulsePosts: Flow<List<PulsePostEntity>> = dao.observePulsePosts()
    val allPostComments: Flow<List<PostCommentEntity>> = dao.observeAllPostComments()
    val allGalleryPhotos: Flow<List<GalleryPhotoEntity>> = dao.observeAllGalleryPhotos()
    val allPhotoComments: Flow<List<PhotoCommentEntity>> = dao.observeAllPhotoComments()
    val follows: Flow<List<FollowEntity>> = dao.observeFollows()
    val notifications: Flow<List<AppNotificationEntity>> = dao.observeNotifications()
    val liveStreams: Flow<List<LiveStreamEntity>> = dao.observeLiveStreams()
    val allLiveChatMessages: Flow<List<LiveChatMessageEntity>> = dao.observeAllLiveChatMessages()

    suspend fun ensureSocialSeeded() {
        if (dao.observePulsePosts().first().isEmpty()) {
            dao.upsertPulsePosts(SocialSeedData.defaultPosts())
            dao.insertPostComments(SocialSeedData.defaultPostComments())
        }
        if (dao.observeFollows().first().isEmpty()) {
            dao.upsertFollows(SocialSeedData.defaultFollows())
        }
        if (dao.observeAllGalleryPhotos().first().isEmpty()) {
            dao.upsertGalleryPhotos(SocialSeedData.defaultGalleryPhotos())
            dao.insertPhotoComments(SocialSeedData.defaultPhotoComments())
        }
        if (dao.observeLiveStreams().first().isEmpty()) {
            dao.upsertLiveStreams(SocialSeedData.defaultLiveStreams())
            dao.insertLiveChatMessages(SocialSeedData.defaultLiveChat())
        }
        if (dao.observeNotifications().first().isEmpty()) {
            dao.insertNotifications(SocialSeedData.defaultNotifications())
        }
    }

    fun observeMatchMessages(profileId: String): Flow<List<MatchMessageEntity>> =
        dao.observeMatchMessages(profileId)

    suspend fun findAccount(identifier: String): UserAccountEntity? =
        dao.findAccountByIdentifier(identifier.trim())

    suspend fun saveSession(session: AppSessionEntity) {
        dao.upsertSession(session.copy(id = 1))
    }

    suspend fun createAccount(
        username: String,
        contactType: String,
        contactValue: String,
        plainPassword: String
    ): Result<UserAccountEntity> {
        val cleanUser = username.trim()
        val cleanContact = contactValue.trim()
        if (dao.findAccountByIdentifier(cleanUser) != null) {
            return Result.failure(IllegalArgumentException("That username is already taken."))
        }
        if (dao.findAccountByIdentifier(cleanContact) != null) {
            return Result.failure(IllegalArgumentException("An account with that $contactType already exists."))
        }
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashPassword(plainPassword, salt)
        val account = UserAccountEntity(
            username = cleanUser,
            contactType = contactType,
            contactValue = cleanContact,
            passwordSalt = salt,
            passwordHash = hash
        )
        dao.insertAccount(account)
        return Result.success(account)
    }

    suspend fun authenticate(identifier: String, plainPassword: String): Result<UserAccountEntity> {
        val account = dao.findAccountByIdentifier(identifier.trim())
            ?: return Result.failure(IllegalArgumentException("No account found for that username, email, or phone."))
        val valid = PasswordHasher.verifyPassword(
            password = plainPassword,
            saltBase64 = account.passwordSalt,
            expectedHashBase64 = account.passwordHash
        )
        return if (valid) {
            Result.success(account)
        } else {
            Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
    }

    suspend fun updatePassword(username: String, currentPassword: String, newPassword: String): Result<Unit> {
        val account = dao.findAccountByIdentifier(username)
            ?: return Result.failure(IllegalArgumentException("Active account not found."))
        val valid = PasswordHasher.verifyPassword(currentPassword, account.passwordSalt, account.passwordHash)
        if (!valid) {
            return Result.failure(IllegalArgumentException("Current password is incorrect."))
        }
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashPassword(newPassword, salt)
        dao.updateAccount(account.copy(passwordSalt = salt, passwordHash = hash))
        return Result.success(Unit)
    }

    suspend fun saveUserProfile(profile: UserProfileEntity) {
        dao.upsertUserProfile(profile.copy(id = 1))
    }

    suspend fun savePreferences(preferences: DiscoveryPreferencesEntity) {
        dao.upsertPreferences(preferences.copy(id = 1))
    }

    suspend fun addChatMessage(role: String, content: String, actionHint: String? = null): Long =
        dao.insertChatMessage(
            ChatMessageEntity(
                role = role,
                content = content,
                timestamp = System.currentTimeMillis(),
                actionHint = actionHint
            )
        )

    suspend fun clearChatHistory() = dao.clearChatMessages()

    suspend fun recordInteraction(
        profileId: String,
        status: InteractionStatus,
        reportReason: String? = null
    ) {
        dao.upsertInteraction(
            MatchInteractionEntity(
                profileId = profileId,
                status = status.name,
                reportReason = reportReason,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun unblockProfile(profileId: String) = dao.deleteInteraction(profileId)

    suspend fun sendMatchMessage(profileId: String, fromUser: Boolean, content: String, isRead: Boolean = true) {
        dao.insertMatchMessage(
            MatchMessageEntity(
                profileId = profileId,
                fromUser = fromUser,
                content = content,
                isRead = isRead,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun markThreadRead(profileId: String) = dao.markMessagesRead(profileId)

    suspend fun deleteMessagesForProfile(profileId: String) = dao.deleteMessagesForProfile(profileId)

    // ---- Pulse Feed ----
    suspend fun upsertPost(post: PulsePostEntity) = dao.upsertPulsePost(post)

    suspend fun addPostComment(postId: String, authorName: String, authorHandle: String, text: String) {
        dao.insertPostComment(
            PostCommentEntity(
                postId = postId,
                authorName = authorName,
                authorHandle = authorHandle,
                text = text.trim()
            )
        )
    }

    // ---- 15-Slot Gallery Photos ----
    suspend fun upsertGalleryPhoto(photo: GalleryPhotoEntity) = dao.upsertGalleryPhoto(photo)

    suspend fun deleteGalleryPhoto(photoId: String) = dao.deleteGalleryPhoto(photoId)

    suspend fun addPhotoComment(photoId: String, authorName: String, text: String) {
        dao.insertPhotoComment(
            PhotoCommentEntity(
                photoId = photoId,
                authorName = authorName,
                text = text.trim()
            )
        )
    }

    // ---- Social Graph & Notifications ----
    suspend fun upsertFollow(follow: FollowEntity) = dao.upsertFollow(follow)

    suspend fun addNotification(type: String, title: String, body: String, relatedId: String = "") {
        dao.insertNotification(
            AppNotificationEntity(
                type = type,
                title = title,
                body = body,
                relatedId = relatedId
            )
        )
    }

    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()

    // ---- Live Streams ----
    suspend fun upsertLiveStream(stream: LiveStreamEntity) = dao.upsertLiveStream(stream)

    suspend fun addLiveChatMessage(streamId: String, senderName: String, text: String) {
        dao.insertLiveChatMessage(
            LiveChatMessageEntity(
                streamId = streamId,
                senderName = senderName,
                text = text.trim()
            )
        )
    }

    suspend fun resetAllLocalAccountData() {
        val currentSession = session.first()
        dao.deleteAllAccounts()
        dao.upsertUserProfile(UserProfileEntity())
        dao.upsertPreferences(DiscoveryPreferencesEntity())
        dao.clearChatMessages()
        dao.upsertSession(
            currentSession.copy(
                activeUsername = null,
                onboardingComplete = false
            )
        )
    }
}
