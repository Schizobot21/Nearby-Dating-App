package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AppSessionEntity::class,
        UserAccountEntity::class,
        UserProfileEntity::class,
        DiscoveryPreferencesEntity::class,
        ChatMessageEntity::class,
        MatchInteractionEntity::class,
        MatchMessageEntity::class,
        PulsePostEntity::class,
        PostCommentEntity::class,
        GalleryPhotoEntity::class,
        PhotoCommentEntity::class,
        FollowEntity::class,
        AppNotificationEntity::class,
        LiveStreamEntity::class,
        LiveChatMessageEntity::class,
        UserWalletEntity::class,
        WalletTransactionEntity::class,
        CreatorSubscriptionEntity::class,
        PayoutRequestEntity::class,
        CreatorSettingsEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class NearbyDatabase : RoomDatabase() {
    abstract fun nearbyDao(): NearbyDao

    companion object {
        @Volatile
        private var INSTANCE: NearbyDatabase? = null

        fun getInstance(context: Context): NearbyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NearbyDatabase::class.java,
                    "nearby_local.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
