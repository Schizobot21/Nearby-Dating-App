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

    // ---- Monetization Flows ----
    val wallet: Flow<UserWalletEntity> = dao.observeWallet().map { it ?: UserWalletEntity() }
    val transactions: Flow<List<WalletTransactionEntity>> = dao.observeTransactions()
    val subscriptions: Flow<List<CreatorSubscriptionEntity>> = dao.observeSubscriptions()
    val payoutRequests: Flow<List<PayoutRequestEntity>> = dao.observePayoutRequests()
    val creatorSettings: Flow<CreatorSettingsEntity> = dao.observeCreatorSettings().map { it ?: CreatorSettingsEntity() }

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

    suspend fun ensureMonetizationSeeded() {
        val now = System.currentTimeMillis()
        val hour = 60L * 60L * 1000L
        val day = 24L * hour
        if (dao.observeWallet().first() == null) {
            dao.upsertWallet(
                UserWalletEntity(
                    id = 1,
                    coinBalance = 1500,
                    lifetimeCoinsPurchased = 2200,
                    lifetimeCoinsSpent = 700,
                    pendingCreatorCents = 6840L,     // $68.40 eligible for $50 min payout
                    lifetimeCreatorCents = 14840L,   // $148.40 all-time creator net
                    totalPaidOutCents = 8000L,       // $80.00 already paid out
                    giftEarningsCents = 7140L,       // 70% share of gifts
                    subscriptionEarningsCents = 5600L, // 80% share of subs
                    privateShowEarningsCents = 2100L,  // 70% share of private 1-on-1 shows
                    referralInvitesCount = 7,
                    updatedAt = now
                )
            )
        }
        if (dao.observeTransactions().first().isEmpty()) {
            dao.insertTransactions(
                listOf(
                    WalletTransactionEntity(
                        id = "tx_seed_today_gift",
                        type = "GIFT_RECEIVED",
                        title = "Received Apex Crown (2,500 coins)",
                        counterpartyName = "Maya",
                        targetId = "live_maya",
                        coinDelta = 0,
                        grossCents = 2500L,
                        creatorShareCents = 1750L,
                        platformShareCents = 750L,
                        status = "COMPLETED",
                        giftId = "crown",
                        timestamp = now - 2 * hour
                    ),
                    WalletTransactionEntity(
                        id = "tx_seed_today_sub",
                        type = "SUB_EARNED",
                        title = "New Creator Subscriber",
                        counterpartyName = "Devon",
                        targetId = "me",
                        coinDelta = 0,
                        grossCents = 999L,
                        creatorShareCents = 799L,
                        platformShareCents = 200L,
                        status = "COMPLETED",
                        timestamp = now - 5 * hour
                    ),
                    WalletTransactionEntity(
                        id = "tx_seed_week_show",
                        type = "PRIVATE_SHOW_EARNED",
                        title = "Private 1-on-1 Session",
                        counterpartyName = "Priya",
                        targetId = "me",
                        coinDelta = 0,
                        grossCents = 3000L,
                        creatorShareCents = 2100L,
                        platformShareCents = 900L,
                        status = "COMPLETED",
                        timestamp = now - 3 * day
                    ),
                    WalletTransactionEntity(
                        id = "tx_seed_buy_coins",
                        type = "COIN_PURCHASE",
                        title = "Cyber Bundle (1,200 coins)",
                        counterpartyName = "Wallet Top-Up",
                        targetId = "coins_1200",
                        coinDelta = 1200,
                        grossCents = 999L,
                        creatorShareCents = 0L,
                        platformShareCents = 0L,
                        status = "COMPLETED",
                        timestamp = now - 4 * day
                    ),
                    WalletTransactionEntity(
                        id = "tx_seed_gift_sent",
                        type = "GIFT_SENT",
                        title = "Sent Neon Burst to Priya",
                        counterpartyName = "Priya",
                        targetId = "post_priya_1",
                        coinDelta = -500,
                        grossCents = 500L,
                        creatorShareCents = 350L,
                        platformShareCents = 150L,
                        status = "COMPLETED",
                        giftId = "fireworks",
                        timestamp = now - 5 * day
                    ),
                    WalletTransactionEntity(
                        id = "tx_seed_month_gift",
                        type = "GIFT_RECEIVED",
                        title = "Received Gift Bundle (7,700 coins)",
                        counterpartyName = "Community",
                        targetId = "post_me_1",
                        coinDelta = 0,
                        grossCents = 7700L,
                        creatorShareCents = 5390L,
                        platformShareCents = 2310L,
                        status = "COMPLETED",
                        giftId = "diamond",
                        timestamp = now - 16 * day
                    ),
                    WalletTransactionEntity(
                        id = "tx_seed_month_sub",
                        type = "SUB_EARNED",
                        title = "Monthly Creator Renewals (6)",
                        counterpartyName = "Subscribers",
                        targetId = "me",
                        coinDelta = 0,
                        grossCents = 6001L,
                        creatorShareCents = 4801L,
                        platformShareCents = 1200L,
                        status = "COMPLETED",
                        timestamp = now - 22 * day
                    ),
                    WalletTransactionEntity(
                        id = "tx_seed_payout",
                        type = "PAYOUT_COMPLETED",
                        title = "Creator Payout Sent",
                        counterpartyName = "Bank Transfer (masked)",
                        targetId = "payout_seed_1",
                        coinDelta = 0,
                        grossCents = 8000L,
                        creatorShareCents = 8000L,
                        platformShareCents = 0L,
                        status = "COMPLETED",
                        timestamp = now - 35 * day
                    )
                )
            )
        }
        if (dao.observePayoutRequests().first().isEmpty()) {
            dao.insertPayoutRequests(
                listOf(
                    PayoutRequestEntity(
                        id = "payout_seed_1",
                        amountCents = 8000L,
                        destinationLabel = "Bank Transfer (masked)",
                        status = "COMPLETED",
                        requestedAt = now - 37 * day,
                        completedAt = now - 35 * day
                    )
                )
            )
        }
        if (dao.observeCreatorSettings().first() == null) {
            val activeUser = dao.observeSession().first()?.activeUsername?.ifBlank { "nearby_vip" } ?: "nearby_vip"
            dao.upsertCreatorSettings(
                CreatorSettingsEntity(
                    id = 1,
                    monthlySubPriceCents = 999L,
                    privateShowRateCoins = 500,
                    privateShowsEnabled = true,
                    subscriberOnlyLivesEnabled = true,
                    referralCode = activeUser.lowercase().filter { it.isLetterOrDigit() || it == '_' }.ifBlank { "nearby_vip" },
                    payoutMethodLabel = "Bank Transfer (masked)"
                )
            )
        }
        val existingNotifs = dao.observeNotifications().first()
        if (existingNotifs.none { it.type == "GIFT" || it.type == "SUBSCRIBER" || it.type == "PAYOUT" }) {
            dao.insertNotifications(
                listOf(
                    AppNotificationEntity(
                        type = "GIFT",
                        title = "Maya sent you Apex Crown!",
                        body = "+1,750 coins eq. ($17.50 your 70% share) added to earnings.",
                        relatedId = "crown",
                        timestamp = now - 2 * hour
                    ),
                    AppNotificationEntity(
                        type = "SUBSCRIBER",
                        title = "Devon subscribed to you!",
                        body = "$9.99/mo plan — $7.99 (80%) goes straight to your creator wallet.",
                        relatedId = "demo_devon",
                        timestamp = now - 5 * hour
                    ),
                    AppNotificationEntity(
                        type = "PAYOUT",
                        title = "Payout completed ($80.00)",
                        body = "Sent to Bank Transfer (masked). Next eligible balance: $68.40.",
                        relatedId = "payout_seed_1",
                        isRead = true,
                        timestamp = now - 35 * day
                    )
                )
            )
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

    suspend fun sendMatchMessage(
        profileId: String,
        fromUser: Boolean,
        content: String,
        imageUri: String? = null,
        isRead: Boolean = true
    ) {
        dao.insertMatchMessage(
            MatchMessageEntity(
                profileId = profileId,
                fromUser = fromUser,
                content = content,
                imageUri = imageUri,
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

    // ---- Monetization CRUD Helpers ----
    suspend fun saveWallet(wallet: UserWalletEntity) {
        dao.upsertWallet(wallet.copy(id = 1, updatedAt = System.currentTimeMillis()))
    }

    suspend fun addTransaction(tx: WalletTransactionEntity) {
        dao.insertTransaction(tx)
    }

    suspend fun upsertSubscription(sub: CreatorSubscriptionEntity) {
        dao.upsertSubscription(sub)
    }

    suspend fun deleteSubscription(creatorId: String) {
        dao.deleteSubscription(creatorId)
    }

    suspend fun upsertPayoutRequest(request: PayoutRequestEntity) {
        dao.upsertPayoutRequest(request)
    }

    suspend fun saveCreatorSettings(settings: CreatorSettingsEntity) {
        dao.upsertCreatorSettings(settings.copy(id = 1))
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
