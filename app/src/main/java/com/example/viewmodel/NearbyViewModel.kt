package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiCoachRepository
import com.example.data.local.AppNotificationEntity
import com.example.data.local.AppSessionEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.DiscoveryPreferencesEntity
import com.example.data.local.FollowEntity
import com.example.data.local.GalleryPhotoEntity
import com.example.data.local.LiveChatMessageEntity
import com.example.data.local.LiveStreamEntity
import com.example.data.local.MatchInteractionEntity
import com.example.data.local.MatchMessageEntity
import com.example.data.local.NearbyDatabase
import com.example.data.local.NearbyRepository
import com.example.data.local.PhotoCommentEntity
import com.example.data.local.PostCommentEntity
import com.example.data.local.PulsePostEntity
import com.example.data.local.UserAccountEntity
import com.example.data.local.UserProfileEntity
import com.example.data.location.LocationHelper
import com.example.data.model.DemoProfile
import com.example.data.model.GenderFilterOption
import com.example.data.model.IcebreakerPack
import com.example.data.model.InteractionStatus
import com.example.data.model.NearbyCatalog
import com.example.data.model.RelationshipGoal
import com.example.data.model.SocialSeedData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "NearbyViewModel"

data class SocialDataState(
    val posts: List<PulsePostEntity> = emptyList(),
    val postComments: List<PostCommentEntity> = emptyList(),
    val galleryPhotos: List<GalleryPhotoEntity> = emptyList(),
    val photoComments: List<PhotoCommentEntity> = emptyList(),
    val follows: List<FollowEntity> = emptyList(),
    val notifications: List<AppNotificationEntity> = emptyList(),
    val liveStreams: List<LiveStreamEntity> = emptyList(),
    val liveChatMessages: List<LiveChatMessageEntity> = emptyList()
) {
    val activeLiveStreams: List<LiveStreamEntity> get() = liveStreams.filter { it.isLive }
    val followingCount: Int get() = follows.count { it.isFollowing }
    val followerCount: Int get() = follows.count { it.followsYou }
    val unreadNotificationsCount: Int get() = notifications.count { !it.isRead }
    fun isFollowing(profileId: String): Boolean = follows.any { it.targetProfileId == profileId && it.isFollowing }
    fun myGalleryPhotos(): List<GalleryPhotoEntity> = galleryPhotos.filter { it.ownerId == "me" }.sortedBy { it.slotIndex }
    fun commentsForPost(postId: String): List<PostCommentEntity> = postComments.filter { it.postId == postId }
    fun commentsForPhoto(photoId: String): List<PhotoCommentEntity> = photoComments.filter { it.photoId == photoId }
    fun chatForStream(streamId: String): List<LiveChatMessageEntity> = liveChatMessages.filter { it.streamId == streamId }
}

sealed interface IcebreakerUiState {
    data object Idle : IcebreakerUiState
    data class Loading(val profile: DemoProfile) : IcebreakerUiState
    data class Ready(val profile: DemoProfile, val pack: IcebreakerPack) : IcebreakerUiState
    data class Error(val profile: DemoProfile, val message: String) : IcebreakerUiState
}

sealed interface BioPolishState {
    data object Idle : BioPolishState
    data object Loading : BioPolishState
    data class Streaming(val text: String) : BioPolishState
    data class Ready(val text: String) : BioPolishState
    data class Error(val message: String) : BioPolishState
}

data class NearbyDataState(
    val session: AppSessionEntity = AppSessionEntity(),
    val userProfile: UserProfileEntity = UserProfileEntity(),
    val preferences: DiscoveryPreferencesEntity = DiscoveryPreferencesEntity(),
    val chatMessages: List<ChatMessageEntity> = emptyList(),
    val interactions: List<MatchInteractionEntity> = emptyList(),
    val allMatchMessages: List<MatchMessageEntity> = emptyList(),
    val isHydrated: Boolean = false
) {
    val interactionsById: Map<String, MatchInteractionEntity>
        get() = interactions.associateBy { it.profileId }

    val blockedOrReported: List<Pair<DemoProfile, MatchInteractionEntity>>
        get() = interactions
            .filter {
                it.status == InteractionStatus.BLOCKED.name ||
                    it.status == InteractionStatus.REPORTED.name
            }
            .mapNotNull { interaction ->
                NearbyCatalog.demoProfiles.find { it.id == interaction.profileId }?.let { it to interaction }
            }

    val matchedProfiles: List<DemoProfile>
        get() = NearbyCatalog.demoProfiles.filter { profile ->
            interactionsById[profile.id]?.status == InteractionStatus.MATCHED.name
        }

    val unreadInboxCount: Int
        get() = allMatchMessages.count { !it.fromUser && !it.isRead }

    val discoverQueue: List<DemoProfile>
        get() {
            val genderFilter = preferences.genderFilterEnum()
            val goalFilter = preferences.goalFilterEnum()
            val bodyFilter = preferences.preferredBodyType

            return NearbyCatalog.demoProfiles.filter { profile ->
                val status = interactionsById[profile.id]?.status
                val notHidden = status == null
                val distanceOk = profile.approxDistanceKm <= preferences.maxDistanceKm
                val ageOk = profile.age in preferences.minAge..preferences.maxAge
                val genderOk = genderFilter == GenderFilterOption.EVERYONE ||
                    profile.genderCategory == genderFilter
                val goalOk = goalFilter == RelationshipGoal.ANY ||
                    profile.relationshipGoal == goalFilter
                val bodyOk = bodyFilter == "Any" || profile.bodyType.equals(bodyFilter, ignoreCase = true)
                notHidden && distanceOk && ageOk && genderOk && goalOk && bodyOk
            }.sortedBy { it.approxDistanceKm } // Always closest to furthest
        }

    val activeFilterCount: Int
        get() {
            var count = 0
            if (preferences.maxDistanceKm != 35) count++
            if (preferences.minAge != 18 || preferences.maxAge != 45) count++
            if (preferences.genderFilterEnum() != GenderFilterOption.EVERYONE) count++
            if (preferences.goalFilterEnum() != RelationshipGoal.ANY) count++
            if (preferences.preferredBodyType != "Any") count++
            if (preferences.preferredInterests().isNotEmpty()) count++
            return count
        }
}

class NearbyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NearbyRepository(NearbyDatabase.getInstance(application).nearbyDao())
    private val aiCoach = AiCoachRepository()

    val dataState: StateFlow<NearbyDataState> = combine(
        repository.session,
        repository.userProfile,
        repository.preferences,
        repository.chatMessages,
        repository.interactions,
        repository.allMatchMessages
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        NearbyDataState(
            session = values[0] as AppSessionEntity,
            userProfile = values[1] as UserProfileEntity,
            preferences = values[2] as DiscoveryPreferencesEntity,
            chatMessages = values[3] as List<ChatMessageEntity>,
            interactions = values[4] as List<MatchInteractionEntity>,
            allMatchMessages = values[5] as List<MatchMessageEntity>,
            isHydrated = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NearbyDataState()
    )

    private val socialPartA = combine(
        repository.pulsePosts,
        repository.allPostComments,
        repository.allGalleryPhotos,
        repository.allPhotoComments
    ) { posts, postComments, galleryPhotos, photoComments ->
        SocialPartA(posts, postComments, galleryPhotos, photoComments)
    }

    private val socialPartB = combine(
        repository.follows,
        repository.notifications,
        repository.liveStreams,
        repository.allLiveChatMessages
    ) { follows, notifications, streams, liveChat ->
        SocialPartB(follows, notifications, streams, liveChat)
    }

    val socialState: StateFlow<SocialDataState> = combine(socialPartA, socialPartB) { a, b ->
        SocialDataState(
            posts = a.posts,
            postComments = a.postComments,
            galleryPhotos = a.galleryPhotos,
            photoComments = a.photoComments,
            follows = b.follows,
            notifications = b.notifications,
            liveStreams = b.streams,
            liveChatMessages = b.liveChat
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SocialDataState()
    )

    private val _isPulseRefreshing = MutableStateFlow(false)
    val isPulseRefreshing: StateFlow<Boolean> = _isPulseRefreshing.asStateFlow()

    private val _activeAccount = MutableStateFlow<UserAccountEntity?>(null)
    val activeAccount: StateFlow<UserAccountEntity?> = _activeAccount.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _isAuthenticating = MutableStateFlow(false)
    val isAuthenticating: StateFlow<Boolean> = _isAuthenticating.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _streamingReply = MutableStateFlow<String?>(null)
    val streamingReply: StateFlow<String?> = _streamingReply.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _lastFailedPrompt = MutableStateFlow<String?>(null)

    private val _icebreakerState = MutableStateFlow<IcebreakerUiState>(IcebreakerUiState.Idle)
    val icebreakerState: StateFlow<IcebreakerUiState> = _icebreakerState.asStateFlow()

    private val _bioPolishState = MutableStateFlow<BioPolishState>(BioPolishState.Idle)
    val bioPolishState: StateFlow<BioPolishState> = _bioPolishState.asStateFlow()

    private val _justMatchedProfile = MutableStateFlow<DemoProfile?>(null)
    val justMatchedProfile: StateFlow<DemoProfile?> = _justMatchedProfile.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSocialSeeded()
            val existing = repository.chatMessages.first()
            if (existing.isEmpty()) {
                repository.addChatMessage(
                    role = "model",
                    content = AiCoachRepository.WELCOME_MESSAGE
                )
            }
            val sess = repository.session.first()
            sess.activeUsername?.let { username ->
                _activeAccount.value = repository.findAccount(username)
            }
            if (LocationHelper.hasCoarseLocationPermission(getApplication())) {
                val prefs = repository.preferences.first()
                if (prefs.locationEnabled && prefs.approxAreaLabel == "Demo Grid Zone") {
                    val label = LocationHelper.resolveApproximateArea(getApplication())
                    repository.savePreferences(prefs.copy(approxAreaLabel = label))
                }
            }
        }
    }

    private data class SocialPartA(
        val posts: List<PulsePostEntity>,
        val postComments: List<PostCommentEntity>,
        val galleryPhotos: List<GalleryPhotoEntity>,
        val photoComments: List<PhotoCommentEntity>
    )

    private data class SocialPartB(
        val follows: List<FollowEntity>,
        val notifications: List<AppNotificationEntity>,
        val streams: List<LiveStreamEntity>,
        val liveChat: List<LiveChatMessageEntity>
    )

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun dismissMatchDialog() {
        _justMatchedProfile.value = null
    }

    fun dismissIcebreakerSheet() {
        _icebreakerState.value = IcebreakerUiState.Idle
    }

    fun dismissBioPolish() {
        _bioPolishState.value = BioPolishState.Idle
    }

    // ---- 18+ Age Verification Gate ----
    fun verifyAdultAge(birthdayIso: String, computedAge: Int) {
        viewModelScope.launch {
            val currentSession = repository.session.first()
            repository.saveSession(
                currentSession.copy(
                    ageVerified = true,
                    verifiedBirthdayIso = birthdayIso
                )
            )
            val currentProfile = repository.userProfile.first()
            if (currentProfile.birthdayIso.isBlank()) {
                repository.saveUserProfile(
                    currentProfile.copy(
                        birthdayIso = birthdayIso,
                        age = computedAge.coerceIn(18, 99)
                    )
                )
            }
        }
    }

    // ---- Local Salted-Hash Auth ----
    fun createAccount(
        username: String,
        contactType: String,
        contactValue: String,
        password: String
    ) {
        if (_isAuthenticating.value) return
        viewModelScope.launch {
            _isAuthenticating.value = true
            _authError.value = null
            val result = repository.createAccount(username, contactType, contactValue, password)
            result.onSuccess { account ->
                _activeAccount.value = account
                val currentSession = repository.session.first()
                repository.saveSession(
                    currentSession.copy(
                        activeUsername = account.username,
                        onboardingComplete = false
                    )
                )
                val profile = repository.userProfile.first()
                if (profile.displayName.isBlank()) {
                    repository.saveUserProfile(profile.copy(displayName = account.username))
                }
                _snackbarMessage.value = "Account created for @${account.username}"
            }.onFailure { err ->
                _authError.value = err.message ?: "Unable to create account."
            }
            _isAuthenticating.value = false
        }
    }

    fun login(identifier: String, password: String) {
        if (_isAuthenticating.value) return
        viewModelScope.launch {
            _isAuthenticating.value = true
            _authError.value = null
            val result = repository.authenticate(identifier, password)
            result.onSuccess { account ->
                _activeAccount.value = account
                val currentSession = repository.session.first()
                repository.saveSession(
                    currentSession.copy(
                        activeUsername = account.username,
                        onboardingComplete = true
                    )
                )
                _snackbarMessage.value = "Welcome back, @${account.username}"
            }.onFailure { err ->
                _authError.value = err.message ?: "Unable to log in."
            }
            _isAuthenticating.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            val currentSession = repository.session.first()
            repository.saveSession(currentSession.copy(activeUsername = null))
            _activeAccount.value = null
            _authError.value = null
            _snackbarMessage.value = "Signed out safely"
        }
    }

    fun restartOnboarding() {
        viewModelScope.launch {
            val currentSession = repository.session.first()
            repository.saveSession(
                currentSession.copy(
                    ageVerified = false,
                    activeUsername = null,
                    onboardingComplete = false
                )
            )
            _activeAccount.value = null
            _authError.value = null
        }
    }

    fun changePassword(currentPassword: String, newPassword: String, onComplete: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val username = dataState.value.session.activeUsername
            if (username == null) {
                onComplete(false, "No active account.")
                return@launch
            }
            val result = repository.updatePassword(username, currentPassword, newPassword)
            result.onSuccess {
                _snackbarMessage.value = "Password updated"
                onComplete(true, "Password updated successfully.")
            }.onFailure { err ->
                onComplete(false, err.message ?: "Couldn't update password.")
            }
        }
    }

    fun completeProfileWizard(profile: UserProfileEntity, openEditAllAfter: Boolean = false) {
        viewModelScope.launch {
            val age = NearbyCatalog.calculateAge(profile.birthdayIso) ?: profile.age
            repository.saveUserProfile(profile.copy(age = age.coerceIn(18, 99)))
            val prefs = repository.preferences.first()
            val mappedGender = when (profile.sexualOrientation.lowercase()) {
                "women" -> GenderFilterOption.WOMEN.name
                "men" -> GenderFilterOption.MEN.name
                else -> GenderFilterOption.EVERYONE.name
            }
            repository.savePreferences(prefs.copy(genderPreference = mappedGender))
            val currentSession = repository.session.first()
            repository.saveSession(currentSession.copy(onboardingComplete = true))
            _snackbarMessage.value = if (openEditAllAfter) {
                "Skipped ahead — edit any profile details here"
            } else {
                "Profile ready! Welcome to Nearby"
            }
        }
    }

    fun updateGlowIntensity(intensity: Float) {
        viewModelScope.launch {
            val currentSession = repository.session.first()
            repository.saveSession(currentSession.copy(glowIntensity = intensity.coerceIn(0f, 1f)))
        }
    }

    fun resetAllLocalData() {
        viewModelScope.launch {
            repository.resetAllLocalAccountData()
            repository.addChatMessage(
                role = "model",
                content = AiCoachRepository.WELCOME_MESSAGE
            )
            _activeAccount.value = null
            _snackbarMessage.value = "Local demo account and profile reset"
        }
    }

    // ---- Optional AI Coach ----
    private fun inferActionHint(userPrompt: String, reply: String): String? {
        val combined = "$userPrompt $reply".lowercase()
        val safetyTerms = listOf(
            "unsafe", "creepy", "harass", "stalk", "threat", "scared",
            "uncomfortable", "pressure", "block", "report"
        )
        return when {
            safetyTerms.any { it in combined } -> "safety"
            "profile" in userPrompt.lowercase() || "bio" in userPrompt.lowercase() -> "profile"
            "discover" in userPrompt.lowercase() || "nearby" in userPrompt.lowercase() -> "discover"
            else -> null
        }
    }

    fun sendChatPrompt(rawPrompt: String, isRetry: Boolean = false) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty() || _isChatLoading.value) return

        viewModelScope.launch {
            _chatError.value = null
            _lastFailedPrompt.value = prompt
            val snapshot = dataState.value
            val priorHistory = snapshot.chatMessages

            if (!isRetry) {
                repository.addChatMessage(role = "user", content = prompt)
            }

            _isChatLoading.value = true
            _streamingReply.value = ""

            try {
                val matchedNames = snapshot.matchedProfiles.map { it.name }
                val finalReply = aiCoach.streamChatReply(
                    historyMessages = if (isRetry) priorHistory.dropLastWhile { it.role == "user" } else priorHistory,
                    userPrompt = prompt,
                    profile = snapshot.userProfile,
                    preferences = snapshot.preferences,
                    matchedNames = matchedNames,
                    onPartialText = { partial ->
                        _streamingReply.value = partial
                    }
                )

                if (finalReply.isNotBlank()) {
                    val hint = inferActionHint(prompt, finalReply)
                    repository.addChatMessage(role = "model", content = finalReply, actionHint = hint)
                    _lastFailedPrompt.value = null
                } else {
                    _chatError.value = "Nearby couldn't craft a reply just now. Please try again."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat reply timed out", e)
                _chatError.value = "That took a bit too long. Tap Retry to ask Nearby again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat generation failed", e)
                _chatError.value = e.localizedMessage
                    ?: "Couldn't reach Nearby AI. Check your connection and try again."
            } finally {
                _isChatLoading.value = false
                _streamingReply.value = null
            }
        }
    }

    fun retryLastChatPrompt() {
        val failed = _lastFailedPrompt.value ?: return
        sendChatPrompt(failed, isRetry = true)
    }

    fun resetChatConversation() {
        viewModelScope.launch {
            repository.clearChatHistory()
            repository.addChatMessage(
                role = "model",
                content = AiCoachRepository.WELCOME_MESSAGE
            )
            _chatError.value = null
            _streamingReply.value = null
            _lastFailedPrompt.value = null
            _snackbarMessage.value = "Started a fresh AI Coach session"
        }
    }

    // ---- Location & Filters ----
    fun onLocationPermissionResult(granted: Boolean) {
        viewModelScope.launch {
            val current = repository.preferences.first()
            if (granted) {
                val approxLabel = LocationHelper.resolveApproximateArea(getApplication())
                repository.savePreferences(
                    current.copy(locationEnabled = true, approxAreaLabel = approxLabel)
                )
                _snackbarMessage.value = "Approximate location on ($approxLabel)"
            } else {
                repository.savePreferences(
                    current.copy(locationEnabled = false, approxAreaLabel = "Manual Demo Zone")
                )
                _snackbarMessage.value = "Browsing in manual demo mode"
            }
        }
    }

    fun disableLocation() {
        viewModelScope.launch {
            val current = repository.preferences.first()
            repository.savePreferences(
                current.copy(locationEnabled = false, approxAreaLabel = "Demo Grid Zone")
            )
            _snackbarMessage.value = "Location sharing turned off"
        }
    }

    fun savePreferences(preferences: DiscoveryPreferencesEntity) {
        viewModelScope.launch {
            repository.savePreferences(preferences)
            _snackbarMessage.value = "Discovery filters updated"
        }
    }

    fun resetPreferences() {
        viewModelScope.launch {
            val current = repository.preferences.first()
            repository.savePreferences(
                DiscoveryPreferencesEntity(
                    locationEnabled = current.locationEnabled,
                    approxAreaLabel = current.approxAreaLabel
                )
            )
            _snackbarMessage.value = "Filters reset to defaults"
        }
    }

    fun saveUserProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            val age = if (profile.birthdayIso.isNotBlank()) {
                NearbyCatalog.calculateAge(profile.birthdayIso) ?: profile.age
            } else profile.age
            repository.saveUserProfile(profile.copy(age = age.coerceIn(18, 99)))
            _snackbarMessage.value = "Profile & custom CSS saved locally"
        }
    }

    fun requestBioPolish(draftProfile: UserProfileEntity) {
        if (_bioPolishState.value is BioPolishState.Loading || _bioPolishState.value is BioPolishState.Streaming) return
        viewModelScope.launch {
            _bioPolishState.value = BioPolishState.Loading
            try {
                val polished = aiCoach.polishBio(draftProfile) { partial ->
                    _bioPolishState.value = BioPolishState.Streaming(partial)
                }
                if (polished.isNotBlank()) {
                    _bioPolishState.value = BioPolishState.Ready(polished)
                } else {
                    _bioPolishState.value = BioPolishState.Error("Couldn't generate a bio suggestion.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Bio polish timed out", e)
                _bioPolishState.value = BioPolishState.Error("Timed out generating bio. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Bio polish failed", e)
                _bioPolishState.value = BioPolishState.Error(e.localizedMessage ?: "Failed to polish bio.")
            }
        }
    }

    // ---- Swipe / Like / Pass / Inbox ----
    fun likeProfile(profile: DemoProfile, showCelebration: Boolean = true) {
        viewModelScope.launch {
            repository.recordInteraction(profile.id, InteractionStatus.MATCHED)
            if (showCelebration) {
                _justMatchedProfile.value = profile
            }
            val existingMessages = repository.observeMatchMessages(profile.id).first()
            if (existingMessages.isEmpty()) {
                repository.sendMatchMessage(
                    profileId = profile.id,
                    fromUser = false,
                    content = "Simulated match! Say hello using a shared interest like ${profile.interests.firstOrNull() ?: "music"}, or tap AI Icebreakers.",
                    isRead = false
                )
            }
        }
    }

    fun passProfile(profile: DemoProfile) {
        viewModelScope.launch {
            repository.recordInteraction(profile.id, InteractionStatus.PASSED)
            _snackbarMessage.value = "Passed on ${profile.name}"
        }
    }

    fun resetPassedProfiles() {
        viewModelScope.launch {
            val current = repository.interactions.first()
            current.filter { it.status == InteractionStatus.PASSED.name }.forEach {
                repository.unblockProfile(it.profileId)
            }
            _snackbarMessage.value = "Discovery deck refreshed"
        }
    }

    fun blockOrReportProfile(profile: DemoProfile, reason: String?) {
        viewModelScope.launch {
            val status = if (reason.isNullOrBlank()) InteractionStatus.BLOCKED else InteractionStatus.REPORTED
            repository.recordInteraction(profile.id, status, reason)
            repository.deleteMessagesForProfile(profile.id)
            _snackbarMessage.value = if (reason.isNullOrBlank()) {
                "${profile.name} blocked and hidden"
            } else {
                "${profile.name} reported & blocked"
            }
        }
    }

    fun unblockProfile(profileId: String, name: String) {
        viewModelScope.launch {
            repository.unblockProfile(profileId)
            _snackbarMessage.value = "$name unblocked"
        }
    }

    fun markThreadRead(profileId: String) {
        viewModelScope.launch {
            repository.markThreadRead(profileId)
        }
    }

    fun sendMatchMessage(profileId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repository.sendMatchMessage(profileId, fromUser = true, content = clean, isRead = true)
            repository.markThreadRead(profileId)
        }
    }

    fun generateIcebreakers(profile: DemoProfile) {
        viewModelScope.launch {
            _icebreakerState.value = IcebreakerUiState.Loading(profile)
            try {
                val pack = aiCoach.generateIcebreakers(profile, dataState.value.userProfile)
                if (pack.openers.isNotEmpty()) {
                    _icebreakerState.value = IcebreakerUiState.Ready(profile, pack)
                } else {
                    _icebreakerState.value = IcebreakerUiState.Error(
                        profile,
                        "Couldn't generate openers right now. Please retry."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Icebreaker request timed out", e)
                _icebreakerState.value = IcebreakerUiState.Error(
                    profile,
                    "Icebreaker generation timed out. Tap Retry to try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Icebreaker generation failed", e)
                _icebreakerState.value = IcebreakerUiState.Error(
                    profile,
                    e.localizedMessage ?: "Failed to generate icebreakers."
                )
            }
        }
    }

    // ---- Theme Toggle (Dark-Mode First + Optional Light Mode) ----
    fun setDarkMode(darkMode: Boolean) {
        viewModelScope.launch {
            val current = repository.session.first()
            repository.saveSession(current.copy(darkMode = darkMode))
        }
    }

    // ---- Pulse Feed ----
    fun refreshPulse() {
        if (_isPulseRefreshing.value) return
        viewModelScope.launch {
            _isPulseRefreshing.value = true
            delay(650)
            repository.ensureSocialSeeded()
            _isPulseRefreshing.value = false
        }
    }

    fun createPulsePost(caption: String, mediaType: String, mediaUris: List<String>) {
        val cleanCaption = caption.trim()
        if (cleanCaption.isEmpty() && mediaUris.isEmpty()) return
        viewModelScope.launch {
            val profile = repository.userProfile.first()
            val username = dataState.value.session.activeUsername ?: "nearby_user"
            val post = PulsePostEntity(
                id = "post_${UUID.randomUUID()}",
                authorId = "me",
                authorName = profile.displayName.ifBlank { username },
                authorHandle = "@$username",
                authorAge = profile.age,
                mediaType = mediaType,
                caption = cleanCaption,
                mediaUrisCsv = mediaUris.joinToString("|"),
                likeCount = 0,
                timestamp = System.currentTimeMillis()
            )
            repository.upsertPost(post)
            _snackbarMessage.value = "Posted to Pulse"
        }
    }

    fun toggleLikePost(post: PulsePostEntity) {
        viewModelScope.launch {
            val nextLiked = !post.likedByUser
            val nextCount = (post.likeCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
            repository.upsertPost(post.copy(likedByUser = nextLiked, likeCount = nextCount))
        }
    }

    fun toggleSavePost(post: PulsePostEntity) {
        viewModelScope.launch {
            val nextSaved = !post.savedByUser
            repository.upsertPost(post.copy(savedByUser = nextSaved))
            _snackbarMessage.value = if (nextSaved) "Saved post" else "Removed from saved"
        }
    }

    fun incrementShareCount(post: PulsePostEntity) {
        viewModelScope.launch {
            repository.upsertPost(post.copy(shareCount = post.shareCount + 1))
        }
    }

    fun addPostComment(postId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val profile = repository.userProfile.first()
            val username = dataState.value.session.activeUsername ?: "me"
            repository.addPostComment(
                postId = postId,
                authorName = profile.displayName.ifBlank { username },
                authorHandle = "@$username",
                text = clean
            )
        }
    }

    // ---- 15-Slot Profile Photo Gallery & Per-Photo Threads ----
    fun setGalleryPhoto(slotIndex: Int, uri: String, caption: String = "") {
        viewModelScope.launch {
            val id = "me_slot_$slotIndex"
            val existing = socialState.value.galleryPhotos.find { it.id == id }
            repository.upsertGalleryPhoto(
                GalleryPhotoEntity(
                    id = id,
                    ownerId = "me",
                    slotIndex = slotIndex,
                    uri = uri,
                    caption = caption.ifBlank { existing?.caption ?: "Photo #${slotIndex + 1}" },
                    likedByUser = existing?.likedByUser ?: false,
                    likeCount = existing?.likeCount ?: 0,
                    timestamp = System.currentTimeMillis()
                )
            )
            // Keep first 2 slots synced with UserProfileEntity avatars
            val profile = repository.userProfile.first()
            if (slotIndex == 0) repository.saveUserProfile(profile.copy(photoUri1 = uri))
            if (slotIndex == 1) repository.saveUserProfile(profile.copy(photoUri2 = uri))
            _snackbarMessage.value = "Photo saved to slot #${slotIndex + 1}"
        }
    }

    fun removeGalleryPhoto(photoId: String) {
        viewModelScope.launch {
            repository.deleteGalleryPhoto(photoId)
            _snackbarMessage.value = "Photo removed"
        }
    }

    fun toggleLikeGalleryPhoto(photo: GalleryPhotoEntity) {
        viewModelScope.launch {
            val nextLiked = !photo.likedByUser
            val nextCount = (photo.likeCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
            repository.upsertGalleryPhoto(photo.copy(likedByUser = nextLiked, likeCount = nextCount))
        }
    }

    fun addPhotoComment(photoId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val profile = repository.userProfile.first()
            val username = dataState.value.session.activeUsername ?: "me"
            repository.addPhotoComment(
                photoId = photoId,
                authorName = profile.displayName.ifBlank { username },
                text = clean
            )
        }
    }

    // ---- Social Graph (Follow / Unfollow) & Notifications ----
    fun toggleFollow(targetProfileId: String, targetName: String, targetHandle: String) {
        viewModelScope.launch {
            val existing = socialState.value.follows.find { it.targetProfileId == targetProfileId }
            val nextFollowing = !(existing?.isFollowing ?: false)
            repository.upsertFollow(
                FollowEntity(
                    targetProfileId = targetProfileId,
                    targetName = targetName,
                    targetHandle = targetHandle,
                    isFollowing = nextFollowing,
                    followsYou = existing?.followsYou ?: false,
                    timestamp = System.currentTimeMillis()
                )
            )
            if (nextFollowing) {
                repository.addNotification(
                    type = "FOLLOW",
                    title = "You followed $targetName",
                    body = "You'll see $targetHandle updates on Pulse and when they go live.",
                    relatedId = targetProfileId
                )
            }
            _snackbarMessage.value = if (nextFollowing) "Following $targetName" else "Unfollowed $targetName"
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    // ---- Live Streams (Go Live, Live Chat, Viewer Count, Save VOD) ----
    suspend fun startLiveStream(title: String, category: String): String {
        val profile = repository.userProfile.first()
        val username = dataState.value.session.activeUsername ?: "host"
        val streamId = "live_me_${UUID.randomUUID()}"
        val stream = LiveStreamEntity(
            id = streamId,
            hostId = "me",
            hostName = profile.displayName.ifBlank { username },
            hostHandle = "@$username",
            title = title.trim().ifBlank { "Live hangout with ${profile.displayName.ifBlank { username }}" },
            category = category.ifBlank { "Chill Chat" },
            isLive = true,
            viewerCount = 4,
            peakViewers = 4,
            startedAt = System.currentTimeMillis()
        )
        repository.upsertLiveStream(stream)
        repository.addLiveChatMessage(streamId, "Nearby", "You're live! Keep it respectful & safe.")
        repository.addNotification(
            type = "LIVE",
            title = "You went LIVE",
            body = "${stream.title} — viewers are joining now",
            relatedId = streamId
        )
        return streamId
    }

    fun endLiveStream(streamId: String) {
        viewModelScope.launch {
            val stream = socialState.value.liveStreams.find { it.id == streamId } ?: return@launch
            val now = System.currentTimeMillis()
            val durationSec = ((now - stream.startedAt) / 1000L).toInt().coerceAtLeast(12)
            val vodId = "vod_${UUID.randomUUID()}"

            // Save VOD to Pulse feed + user's profile!
            val vodPost = PulsePostEntity(
                id = vodId,
                authorId = stream.hostId,
                authorName = stream.hostName,
                authorHandle = stream.hostHandle,
                authorPhotoRes = stream.hostPhotoRes,
                mediaType = "VOD",
                caption = "VOD Replay: ${stream.title} (${stream.category}) • Peak ${stream.peakViewers} viewers",
                mediaResCsv = "${com.example.R.drawable.img_cyber_cube}",
                likeCount = 1,
                isVod = true,
                vodDurationSec = durationSec,
                timestamp = now
            )
            repository.upsertPost(vodPost)
            repository.upsertLiveStream(
                stream.copy(
                    isLive = false,
                    endedAt = now,
                    savedAsVodPostId = vodId
                )
            )
            _snackbarMessage.value = "Stream ended — VOD saved to Pulse & your Profile"
        }
    }

    fun sendLiveChatMessage(streamId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val profile = repository.userProfile.first()
            val username = dataState.value.session.activeUsername ?: "You"
            repository.addLiveChatMessage(streamId, profile.displayName.ifBlank { username }, clean)
        }
    }

    fun tickLiveStream(streamId: String, postSimulatedChat: Boolean) {
        viewModelScope.launch {
            val stream = socialState.value.liveStreams.find { it.id == streamId } ?: return@launch
            if (!stream.isLive) return@launch
            val delta = (-2..5).random()
            val nextViewers = (stream.viewerCount + delta).coerceIn(1, 240)
            repository.upsertLiveStream(
                stream.copy(
                    viewerCount = nextViewers,
                    peakViewers = maxOf(stream.peakViewers, nextViewers)
                )
            )
            if (postSimulatedChat) {
                val (sender, msg) = SocialSeedData.liveSimulatedChatPool.random()
                repository.addLiveChatMessage(streamId, sender, msg)
            }
        }
    }

    // ---- Free-Text Custom Interests ----
    fun addCustomInterest(raw: String) {
        val clean = raw.trim().replace(",", "")
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val profile = repository.userProfile.first()
            val current = profile.customInterestList()
            if (current.any { it.equals(clean, ignoreCase = true) } ||
                profile.predefinedInterestList().any { it.equals(clean, ignoreCase = true) }
            ) return@launch
            val updated = (current + clean).joinToString(",")
            repository.saveUserProfile(profile.copy(customInterestsCsv = updated))
            _snackbarMessage.value = "Added interest: $clean"
        }
    }

    fun removeCustomInterest(interest: String) {
        viewModelScope.launch {
            val profile = repository.userProfile.first()
            val updated = profile.customInterestList()
                .filterNot { it.equals(interest, ignoreCase = true) }
                .joinToString(",")
            repository.saveUserProfile(profile.copy(customInterestsCsv = updated))
        }
    }
}
