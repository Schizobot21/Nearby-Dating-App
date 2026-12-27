package com.example.data.model

import com.example.R
import com.example.data.local.AppNotificationEntity
import com.example.data.local.FollowEntity
import com.example.data.local.GalleryPhotoEntity
import com.example.data.local.LiveChatMessageEntity
import com.example.data.local.LiveStreamEntity
import com.example.data.local.PhotoCommentEntity
import com.example.data.local.PostCommentEntity
import com.example.data.local.PulsePostEntity

object SocialSeedData {

    fun defaultFollows(): List<FollowEntity> = listOf(
        FollowEntity(
            targetProfileId = "demo_maya",
            targetName = "Maya",
            targetHandle = "@maya_clay",
            isFollowing = true,
            followsYou = true
        ),
        FollowEntity(
            targetProfileId = "demo_sam",
            targetName = "Sam",
            targetHandle = "@sam_flora",
            isFollowing = false,
            followsYou = true
        ),
        FollowEntity(
            targetProfileId = "demo_devon",
            targetName = "Devon",
            targetHandle = "@devon35mm",
            isFollowing = true,
            followsYou = true
        ),
        FollowEntity(
            targetProfileId = "demo_priya",
            targetName = "Priya",
            targetHandle = "@priya_synth",
            isFollowing = false,
            followsYou = true
        ),
        FollowEntity(
            targetProfileId = "demo_mateo",
            targetName = "Mateo",
            targetHandle = "@mateo_music",
            isFollowing = false,
            followsYou = false
        ),
        FollowEntity(
            targetProfileId = "demo_elena",
            targetName = "Elena",
            targetHandle = "@elena_moss",
            isFollowing = false,
            followsYou = false
        )
    )

    fun defaultPosts(): List<PulsePostEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            PulsePostEntity(
                id = "post_maya_1",
                authorId = "demo_maya",
                authorName = "Maya",
                authorHandle = "@maya_clay",
                authorAge = 28,
                authorPhotoRes = R.drawable.img_profile_maya_1798300707125,
                mediaType = "PHOTOS",
                caption = "Fresh glaze pull at the studio tonight. Neon reflections + oat latte fuel. Who's hitting the night market?",
                mediaResCsv = "${R.drawable.img_profile_maya_1798300707125},${R.drawable.img_cyber_cube}",
                likeCount = 42,
                shareCount = 5,
                timestamp = now - 1000L * 60 * 18
            ),
            PulsePostEntity(
                id = "post_devon_vod",
                authorId = "demo_devon",
                authorName = "Devon",
                authorHandle = "@devon35mm",
                authorAge = 31,
                authorPhotoRes = R.drawable.img_profile_devon_1798300708118,
                mediaType = "VOD",
                caption = "VOD replay: Midnight neon street photography walk & 35mm film camera Q&A. Thanks for hanging out live!",
                mediaResCsv = "${R.drawable.img_cyber_corridor}",
                likeCount = 67,
                shareCount = 12,
                isVod = true,
                vodDurationSec = 425,
                timestamp = now - 1000L * 60 * 75
            ),
            PulsePostEntity(
                id = "post_sam_1",
                authorId = "demo_sam",
                authorName = "Sam",
                authorHandle = "@sam_flora",
                authorAge = 27,
                authorPhotoRes = R.drawable.img_profile_sam_1798300708503,
                mediaType = "PHOTOS",
                caption = "Sunday bookstore haul + co-op board game marathon. Drop your favorite cozy night recommendation below.",
                mediaResCsv = "${R.drawable.img_profile_sam_1798300708503},${R.drawable.img_cyber_grid}",
                likeCount = 29,
                shareCount = 3,
                timestamp = now - 1000L * 60 * 180
            ),
            PulsePostEntity(
                id = "post_priya_1",
                authorId = "demo_priya",
                authorName = "Priya",
                authorHandle = "@priya_synth",
                authorAge = 29,
                authorPhotoRes = null,
                mediaType = "TEXT",
                caption = "Building a late-night synthwave playlist for the weekend ride. Best cyberpunk track of the year? Tell me!",
                likeCount = 19,
                shareCount = 2,
                timestamp = now - 1000L * 60 * 320
            ),
            PulsePostEntity(
                id = "post_elena_1",
                authorId = "demo_elena",
                authorName = "Elena",
                authorHandle = "@elena_moss",
                authorAge = 25,
                authorPhotoRes = null,
                mediaType = "PHOTOS",
                caption = "After-hours glasshouse lighting test. Electric cyan hits different against midnight fog.",
                mediaResCsv = "${R.drawable.img_cyber_grid},${R.drawable.img_cyber_corridor}",
                likeCount = 38,
                shareCount = 6,
                timestamp = now - 1000L * 60 * 500
            )
        )
    }

    fun defaultPostComments(): List<PostCommentEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            PostCommentEntity(
                postId = "post_maya_1",
                authorName = "Devon",
                authorHandle = "@devon35mm",
                text = "That glaze finish is unreal! Save me a spot at the night market.",
                timestamp = now - 1000L * 60 * 12
            ),
            PostCommentEntity(
                postId = "post_devon_vod",
                authorName = "Maya",
                authorHandle = "@maya_clay",
                text = "Loved the shutter speed breakdown in this stream!",
                timestamp = now - 1000L * 60 * 50
            ),
            PostCommentEntity(
                postId = "post_sam_1",
                authorName = "Priya",
                authorHandle = "@priya_synth",
                text = "Definitely try Cascadia or Wingspan for a cozy duo night.",
                timestamp = now - 1000L * 60 * 120
            )
        )
    }

    fun defaultGalleryPhotos(): List<GalleryPhotoEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            GalleryPhotoEntity(
                id = "demo_maya_0",
                ownerId = "demo_maya",
                slotIndex = 0,
                photoRes = R.drawable.img_profile_maya_1798300707125,
                caption = "Studio coffee break",
                likeCount = 31,
                timestamp = now - 1000L * 60 * 240
            ),
            GalleryPhotoEntity(
                id = "demo_maya_1",
                ownerId = "demo_maya",
                slotIndex = 1,
                photoRes = R.drawable.img_cyber_cube,
                caption = "Late-night synth visual",
                likeCount = 19,
                timestamp = now - 1000L * 60 * 180
            ),
            GalleryPhotoEntity(
                id = "demo_devon_0",
                ownerId = "demo_devon",
                slotIndex = 0,
                photoRes = R.drawable.img_profile_devon_1798300708118,
                caption = "Golden hour film roll",
                likeCount = 44,
                timestamp = now - 1000L * 60 * 300
            ),
            GalleryPhotoEntity(
                id = "demo_sam_0",
                ownerId = "demo_sam",
                slotIndex = 0,
                photoRes = R.drawable.img_profile_sam_1798300708503,
                caption = "Botanical bookstore",
                likeCount = 26,
                timestamp = now - 1000L * 60 * 200
            )
        )
    }

    fun defaultPhotoComments(): List<PhotoCommentEntity> = listOf(
        PhotoCommentEntity(
            photoId = "demo_maya_0",
            authorName = "Sam",
            text = "The warm studio lighting looks amazing!"
        ),
        PhotoCommentEntity(
            photoId = "demo_devon_0",
            authorName = "Priya",
            text = "Classic camera vibe—what film stock was this?"
        )
    )

    fun defaultLiveStreams(): List<LiveStreamEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            LiveStreamEntity(
                id = "live_maya",
                hostId = "demo_maya",
                hostName = "Maya",
                hostHandle = "@maya_clay",
                hostPhotoRes = R.drawable.img_profile_maya_1798300707125,
                title = "Late-Night Pottery & Chill Chat",
                category = "Studio Hang",
                isLive = true,
                viewerCount = 38,
                peakViewers = 49,
                startedAt = now - 1000L * 60 * 14
            ),
            LiveStreamEntity(
                id = "live_priya",
                hostId = "demo_priya",
                hostName = "Priya",
                hostHandle = "@priya_synth",
                hostPhotoRes = null,
                title = "Synthwave Mix & Track Requests",
                category = "Music",
                isLive = true,
                viewerCount = 24,
                peakViewers = 31,
                startedAt = now - 1000L * 60 * 9
            )
        )
    }

    fun defaultLiveChat(): List<LiveChatMessageEntity> = listOf(
        LiveChatMessageEntity(streamId = "live_maya", senderName = "Devon", text = "Lighting in the studio looks so crisp tonight!"),
        LiveChatMessageEntity(streamId = "live_maya", senderName = "Sam", text = "Just grabbed tea, ready to vibe"),
        LiveChatMessageEntity(streamId = "live_priya", senderName = "Elena", text = "Drop something bass-heavy next!")
    )

    fun defaultNotifications(): List<AppNotificationEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            AppNotificationEntity(
                type = "LIVE",
                title = "Maya is LIVE now",
                body = "Late-Night Pottery & Chill Chat — tap to join the stream",
                relatedId = "live_maya",
                isRead = false,
                timestamp = now - 1000L * 60 * 5
            ),
            AppNotificationEntity(
                type = "FOLLOW",
                title = "Sam started following you",
                body = "@sam_flora checked out your profile interests",
                relatedId = "demo_sam",
                isRead = false,
                timestamp = now - 1000L * 60 * 35
            ),
            AppNotificationEntity(
                type = "LIKE",
                title = "Devon liked your profile setup",
                body = "Check out their 35mm photography post on Pulse",
                relatedId = "post_devon_vod",
                isRead = true,
                timestamp = now - 1000L * 60 * 90
            )
        )
    }

    val liveSimulatedChatPool = listOf(
        "Devon" to "Loving the energy in here!",
        "Sam" to "This neon setup is 10/10",
        "Priya" to "Shoutout to everyone tuning in tonight!",
        "Elena" to "Adding this to my weekend plans",
        "Mateo" to "Audio sounds super clean on my end",
        "Maya" to "Great question—drop more in the chat!"
    )
}
