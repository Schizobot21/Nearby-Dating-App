package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NearbyDao {
    @Query("SELECT * FROM app_session WHERE id = 1")
    fun observeSession(): Flow<AppSessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: AppSessionEntity)

    @Query("SELECT * FROM user_accounts WHERE LOWER(username) = LOWER(:identifier) OR LOWER(contactValue) = LOWER(:identifier) LIMIT 1")
    suspend fun findAccountByIdentifier(identifier: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE LOWER(username) = LOWER(:username) LIMIT 1")
    fun observeAccountByUsername(username: String): Flow<UserAccountEntity?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: UserAccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateAccount(account: UserAccountEntity)

    @Query("DELETE FROM user_accounts")
    suspend fun deleteAllAccounts()

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM discovery_preferences WHERE id = 1")
    fun observePreferences(): Flow<DiscoveryPreferencesEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreferences(preferences: DiscoveryPreferencesEntity)

    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC, id ASC")
    fun observeChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatMessages()

    @Query("SELECT * FROM match_interactions ORDER BY timestamp DESC")
    fun observeInteractions(): Flow<List<MatchInteractionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInteraction(interaction: MatchInteractionEntity)

    @Query("DELETE FROM match_interactions WHERE profileId = :profileId")
    suspend fun deleteInteraction(profileId: String)

    @Query("SELECT * FROM match_messages WHERE profileId = :profileId ORDER BY timestamp ASC, id ASC")
    fun observeMatchMessages(profileId: String): Flow<List<MatchMessageEntity>>

    @Query("SELECT * FROM match_messages ORDER BY timestamp ASC, id ASC")
    fun observeAllMatchMessages(): Flow<List<MatchMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatchMessage(message: MatchMessageEntity): Long

    @Query("UPDATE match_messages SET isRead = 1 WHERE profileId = :profileId")
    suspend fun markMessagesRead(profileId: String)

    @Query("DELETE FROM match_messages WHERE profileId = :profileId")
    suspend fun deleteMessagesForProfile(profileId: String)

    // ---- Pulse Feed ----
    @Query("SELECT * FROM pulse_posts ORDER BY timestamp DESC")
    fun observePulsePosts(): Flow<List<PulsePostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPulsePost(post: PulsePostEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPulsePosts(posts: List<PulsePostEntity>)

    @Query("SELECT * FROM post_comments ORDER BY timestamp ASC, id ASC")
    fun observeAllPostComments(): Flow<List<PostCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPostComment(comment: PostCommentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPostComments(comments: List<PostCommentEntity>)

    // ---- 15-Slot Gallery Photos & Per-Photo Threads ----
    @Query("SELECT * FROM gallery_photos ORDER BY ownerId ASC, slotIndex ASC")
    fun observeAllGalleryPhotos(): Flow<List<GalleryPhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGalleryPhoto(photo: GalleryPhotoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGalleryPhotos(photos: List<GalleryPhotoEntity>)

    @Query("DELETE FROM gallery_photos WHERE id = :photoId")
    suspend fun deleteGalleryPhoto(photoId: String)

    @Query("SELECT * FROM photo_comments ORDER BY timestamp ASC, id ASC")
    fun observeAllPhotoComments(): Flow<List<PhotoCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhotoComment(comment: PhotoCommentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhotoComments(comments: List<PhotoCommentEntity>)

    // ---- Social Graph (Follows / Followers / Following) ----
    @Query("SELECT * FROM follows ORDER BY timestamp DESC")
    fun observeFollows(): Flow<List<FollowEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFollow(follow: FollowEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFollows(follows: List<FollowEntity>)

    // ---- Notifications ----
    @Query("SELECT * FROM app_notifications ORDER BY timestamp DESC")
    fun observeNotifications(): Flow<List<AppNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotificationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<AppNotificationEntity>)

    @Query("UPDATE app_notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    // ---- Live Streams & Live Chat ----
    @Query("SELECT * FROM live_streams ORDER BY isLive DESC, startedAt DESC")
    fun observeLiveStreams(): Flow<List<LiveStreamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLiveStream(stream: LiveStreamEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLiveStreams(streams: List<LiveStreamEntity>)

    @Query("SELECT * FROM live_chat_messages WHERE streamId = :streamId ORDER BY timestamp ASC, id ASC")
    fun observeLiveChatMessages(streamId: String): Flow<List<LiveChatMessageEntity>>

    @Query("SELECT * FROM live_chat_messages ORDER BY timestamp ASC, id ASC")
    fun observeAllLiveChatMessages(): Flow<List<LiveChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLiveChatMessage(message: LiveChatMessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLiveChatMessages(messages: List<LiveChatMessageEntity>)

    // ---- Monetization: Wallet, Ledger, Subscriptions, Payouts & Creator Settings ----
    @Query("SELECT * FROM user_wallet WHERE id = 1")
    fun observeWallet(): Flow<UserWalletEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWallet(wallet: UserWalletEntity)

    @Query("SELECT * FROM wallet_transactions ORDER BY timestamp DESC")
    fun observeTransactions(): Flow<List<WalletTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: WalletTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(txs: List<WalletTransactionEntity>)

    @Query("SELECT * FROM creator_subscriptions WHERE active = 1 ORDER BY startedAt DESC")
    fun observeSubscriptions(): Flow<List<CreatorSubscriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubscription(sub: CreatorSubscriptionEntity)

    @Query("DELETE FROM creator_subscriptions WHERE creatorId = :creatorId")
    suspend fun deleteSubscription(creatorId: String)

    @Query("SELECT * FROM payout_requests ORDER BY requestedAt DESC")
    fun observePayoutRequests(): Flow<List<PayoutRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPayoutRequest(request: PayoutRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayoutRequests(requests: List<PayoutRequestEntity>)

    @Query("SELECT * FROM creator_monetization_settings WHERE id = 1")
    fun observeCreatorSettings(): Flow<CreatorSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCreatorSettings(settings: CreatorSettingsEntity)
}
