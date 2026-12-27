package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ai.configureAppCheck
import com.example.ui.components.IcebreakerBottomSheet
import com.example.ui.components.MatchCelebrationDialog
import com.example.ui.screens.AgeGateScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatHubScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.GoLiveStudioScreen
import com.example.ui.screens.LiveRoomView
import com.example.ui.screens.MatchesScreen
import com.example.ui.screens.ProfileCustomizeScreen
import com.example.ui.screens.ProfileWizardScreen
import com.example.ui.screens.PulseScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.NearbyTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.viewmodel.NearbyViewModel
import kotlinx.coroutines.launch

enum class NearbyDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    PULSE("Pulse", Icons.Rounded.Bolt, Icons.Outlined.Bolt, "nav_pulse"),
    DISCOVER("Discover", Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_discover"),
    INBOX("Inbox", Icons.Rounded.Mail, Icons.Outlined.MailOutline, "nav_inbox"),
    PROFILE("Profile", Icons.Rounded.Person, Icons.Outlined.PersonOutline, "nav_profile"),
    SETTINGS("Settings", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check before Compose UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            NearbyAppRoot()
        }
    }
}

@Composable
private fun NearbyAppRoot(
    viewModel: NearbyViewModel = viewModel()
) {
    val dataState by viewModel.dataState.collectAsStateWithLifecycle()
    val socialState by viewModel.socialState.collectAsStateWithLifecycle()
    val isPulseRefreshing by viewModel.isPulseRefreshing.collectAsStateWithLifecycle()
    val activeAccount by viewModel.activeAccount.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val isAuthenticating by viewModel.isAuthenticating.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    val streamingReply by viewModel.streamingReply.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val icebreakerState by viewModel.icebreakerState.collectAsStateWithLifecycle()
    val bioPolishState by viewModel.bioPolishState.collectAsStateWithLifecycle()
    val justMatchedProfile by viewModel.justMatchedProfile.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    var currentTab by rememberSaveable { mutableStateOf(NearbyDestination.PULSE) }
    var activeMatchId by rememberSaveable { mutableStateOf<String?>(null) }
    var matchPrefillDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var showGoLiveStudio by rememberSaveable { mutableStateOf(false) }
    var hostingStreamId by rememberSaveable { mutableStateOf<String?>(null) }
    var watchingStreamId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAiCoachOverlay by rememberSaveable { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    NearbyTheme(darkTheme = dataState.session.darkMode) {
        if (!dataState.isHydrated) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NeonCyan)
                }
            }
            return@NearbyTheme
        }

        val session = dataState.session

        // Gate 1: Mandatory 18+ Age Verification
        if (!session.ageVerified) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                AgeGateScreen(
                    glowIntensity = session.glowIntensity,
                    onVerified = { iso, age -> viewModel.verifyAdultAge(iso, age) },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            return@NearbyTheme
        }

        // Gate 2: Login or Create Profile (Email OR Phone + salted hashed password)
        if (session.activeUsername == null) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                AuthScreen(
                    glowIntensity = session.glowIntensity,
                    isLoading = isAuthenticating,
                    errorMessage = authError,
                    onClearError = { viewModel.clearAuthError() },
                    onLogin = { id, pw -> viewModel.login(id, pw) },
                    onCreateAccount = { user, type, contact, pw ->
                        viewModel.createAccount(user, type, contact, pw)
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            return@NearbyTheme
        }

        // Gate 3: Step-by-Step Profile Setup Wizard (with Skip to Edit All)
        if (!session.onboardingComplete) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                ProfileWizardScreen(
                    initialProfile = dataState.userProfile,
                    glowIntensity = session.glowIntensity,
                    onFinish = { profile, skipped ->
                        viewModel.completeProfileWizard(profile, openEditAllAfter = skipped)
                        currentTab = if (skipped) NearbyDestination.PROFILE else NearbyDestination.PULSE
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            return@NearbyTheme
        }

        // Fullscreen Overlay: Go Live Studio (Host)
        if (showGoLiveStudio) {
            val activeHostStream = hostingStreamId?.let { id ->
                socialState.liveStreams.find { it.id == id }
            }
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                GoLiveStudioScreen(
                    activeStream = activeHostStream,
                    chatMessages = hostingStreamId?.let { socialState.chatForStream(it) } ?: emptyList(),
                    glowIntensity = session.glowIntensity,
                    onStartBroadcast = { title, category ->
                        scope.launch {
                            hostingStreamId = viewModel.startLiveStream(title, category)
                        }
                    },
                    onEndBroadcast = { id ->
                        viewModel.endLiveStream(id)
                        hostingStreamId = null
                    },
                    onSendChat = { id, text -> viewModel.sendLiveChatMessage(id, text) },
                    onTickStream = { id, sendChat -> viewModel.tickLiveStream(id, sendChat) },
                    onClose = {
                        showGoLiveStudio = false
                        hostingStreamId = null
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            return@NearbyTheme
        }

        // Fullscreen Overlay: Watch Live Stream (Viewer)
        val watchedStream = watchingStreamId?.let { id -> socialState.liveStreams.find { it.id == id } }
        if (watchedStream != null) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                LiveRoomView(
                    stream = watchedStream,
                    isHost = false,
                    isFollowing = socialState.isFollowing(watchedStream.hostId),
                    chatMessages = socialState.chatForStream(watchedStream.id),
                    glowIntensity = session.glowIntensity,
                    onToggleFollow = {
                        viewModel.toggleFollow(watchedStream.hostId, watchedStream.hostName, watchedStream.hostHandle)
                    },
                    onSendChat = { text -> viewModel.sendLiveChatMessage(watchedStream.id, text) },
                    onTick = { sendChat -> viewModel.tickLiveStream(watchedStream.id, sendChat) },
                    onExitOrEnd = { watchingStreamId = null },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            return@NearbyTheme
        }

        // Fullscreen Overlay: Optional AI Coach
        if (showAiCoachOverlay) {
            BackHandler { showAiCoachOverlay = false }
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    Surface(color = MaterialTheme.colorScheme.surface) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { showAiCoachOverlay = false }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                            }
                            Text("Optional AI Coach", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    ChatHubScreen(
                        messages = dataState.chatMessages,
                        isLoading = isChatLoading,
                        streamingReply = streamingReply,
                        errorMessage = chatError,
                        locationEnabled = dataState.preferences.locationEnabled,
                        approxAreaLabel = dataState.preferences.approxAreaLabel,
                        glowIntensity = session.glowIntensity,
                        onSendPrompt = { viewModel.sendChatPrompt(it) },
                        onRetry = { viewModel.retryLastChatPrompt() },
                        onResetChat = { viewModel.resetChatConversation() },
                        onNavigateToDiscover = {
                            showAiCoachOverlay = false
                            currentTab = NearbyDestination.DISCOVER
                        },
                        onNavigateToProfile = {
                            showAiCoachOverlay = false
                            currentTab = NearbyDestination.PROFILE
                        },
                        onNavigateToSafety = {
                            showAiCoachOverlay = false
                            currentTab = NearbyDestination.SETTINGS
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            return@NearbyTheme
        }

        // Main 5-Tab App: Pulse · Discover · Inbox · Profile · Settings (farthest right)
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useNavigationRail) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.5.dp)
                                    .background(Brush.horizontalGradient(listOf(NeonCyan, NeonMagenta)))
                            )
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                NearbyDestination.entries.forEach { dest ->
                                    val selected = currentTab == dest
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = dest },
                                        icon = {
                                            val iconVector = if (selected) dest.selectedIcon else dest.unselectedIcon
                                            val badgeCount = when (dest) {
                                                NearbyDestination.INBOX -> dataState.unreadInboxCount
                                                NearbyDestination.PULSE -> socialState.unreadNotificationsCount
                                                else -> 0
                                            }
                                            if (badgeCount > 0) {
                                                BadgedBox(
                                                    badge = {
                                                        Badge(containerColor = NeonMagenta, contentColor = CyberVoid) {
                                                            Text("$badgeCount")
                                                        }
                                                    }
                                                ) {
                                                    Icon(iconVector, contentDescription = dest.label)
                                                }
                                            } else {
                                                Icon(iconVector, contentDescription = dest.label)
                                            }
                                        },
                                        label = { Text(text = dest.label, maxLines = 1) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            NearbyDestination.entries.forEach { dest ->
                                val selected = currentTab == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = dest },
                                    icon = {
                                        val iconVector = if (selected) dest.selectedIcon else dest.unselectedIcon
                                        Icon(iconVector, contentDescription = dest.label)
                                    },
                                    label = { Text(dest.label) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (currentTab) {
                            NearbyDestination.PULSE -> PulseScreen(
                                socialState = socialState,
                                isRefreshing = isPulseRefreshing,
                                darkMode = session.darkMode,
                                glowIntensity = session.glowIntensity,
                                onRefresh = { viewModel.refreshPulse() },
                                onOpenGoLive = { showGoLiveStudio = true },
                                onOpenLiveStream = { watchingStreamId = it.id },
                                onCreatePost = { cap, type, uris -> viewModel.createPulsePost(cap, type, uris) },
                                onToggleLikePost = { viewModel.toggleLikePost(it) },
                                onToggleSavePost = { viewModel.toggleSavePost(it) },
                                onSharePost = { viewModel.incrementShareCount(it) },
                                onAddPostComment = { id, text -> viewModel.addPostComment(id, text) },
                                onToggleFollow = { id, name, handle -> viewModel.toggleFollow(id, name, handle) },
                                onMarkNotificationsRead = { viewModel.markAllNotificationsRead() }
                            )

                            NearbyDestination.DISCOVER -> DiscoverScreen(
                                profiles = dataState.discoverQueue,
                                preferences = dataState.preferences,
                                userInterests = dataState.userProfile.interestList().toSet(),
                                activeFilterCount = dataState.activeFilterCount,
                                glowIntensity = session.glowIntensity,
                                darkMode = session.darkMode,
                                isFollowing = { socialState.isFollowing(it) },
                                onToggleFollow = { id, name, handle -> viewModel.toggleFollow(id, name, handle) },
                                onLocationPermissionResult = { viewModel.onLocationPermissionResult(it) },
                                onSavePreferences = { viewModel.savePreferences(it) },
                                onResetPreferences = { viewModel.resetPreferences() },
                                onLikeProfile = { viewModel.likeProfile(it) },
                                onPassProfile = { viewModel.passProfile(it) },
                                onResetPassed = { viewModel.resetPassedProfiles() },
                                onAskIcebreakers = { viewModel.generateIcebreakers(it) },
                                onBlockOrReport = { profile, reason ->
                                    viewModel.blockOrReportProfile(profile, reason)
                                }
                            )

                            NearbyDestination.INBOX -> MatchesScreen(
                                matchedProfiles = dataState.matchedProfiles,
                                allMessages = dataState.allMatchMessages,
                                selectedProfileId = activeMatchId,
                                prefillDraft = matchPrefillDraft,
                                glowIntensity = session.glowIntensity,
                                darkMode = session.darkMode,
                                onSelectProfile = { activeMatchId = it },
                                onMarkThreadRead = { viewModel.markThreadRead(it) },
                                onConsumePrefill = { matchPrefillDraft = null },
                                onSendMatchMessage = { id, text -> viewModel.sendMatchMessage(id, text) },
                                onAskIcebreakers = { viewModel.generateIcebreakers(it) },
                                onBlockOrReport = { profile, reason ->
                                    viewModel.blockOrReportProfile(profile, reason)
                                },
                                onOpenDiscover = { currentTab = NearbyDestination.DISCOVER },
                                onOpenSafety = { currentTab = NearbyDestination.SETTINGS },
                                onOpenAiCoach = { showAiCoachOverlay = true }
                            )

                            NearbyDestination.PROFILE -> ProfileCustomizeScreen(
                                userProfile = dataState.userProfile,
                                socialState = socialState,
                                bioPolishState = bioPolishState,
                                glowIntensity = session.glowIntensity,
                                darkMode = session.darkMode,
                                username = activeAccount?.username ?: session.activeUsername,
                                onSaveProfile = { viewModel.saveUserProfile(it) },
                                onRequestBioPolish = { viewModel.requestBioPolish(it) },
                                onDismissBioPolish = { viewModel.dismissBioPolish() },
                                onSetGalleryPhoto = { idx, uri -> viewModel.setGalleryPhoto(idx, uri) },
                                onToggleLikeGalleryPhoto = { viewModel.toggleLikeGalleryPhoto(it) },
                                onAddPhotoComment = { id, text -> viewModel.addPhotoComment(id, text) },
                                onDeleteGalleryPhoto = { viewModel.removeGalleryPhoto(it) },
                                onToggleFollow = { id, name, handle -> viewModel.toggleFollow(id, name, handle) },
                                onAddCustomInterest = { viewModel.addCustomInterest(it) },
                                onRemoveCustomInterest = { viewModel.removeCustomInterest(it) },
                                onCreatePost = { cap, type, uris -> viewModel.createPulsePost(cap, type, uris) },
                                onToggleLikePost = { viewModel.toggleLikePost(it) },
                                onToggleSavePost = { viewModel.toggleSavePost(it) },
                                onSharePost = { viewModel.incrementShareCount(it) },
                                onAddPostComment = { id, text -> viewModel.addPostComment(id, text) },
                                onOpenGoLive = { showGoLiveStudio = true }
                            )

                            NearbyDestination.SETTINGS -> SettingsScreen(
                                activeAccount = activeAccount,
                                preferences = dataState.preferences,
                                glowIntensity = session.glowIntensity,
                                darkMode = session.darkMode,
                                blockedProfiles = dataState.blockedOrReported,
                                onGlowIntensityChange = { viewModel.updateGlowIntensity(it) },
                                onDarkModeChange = { viewModel.setDarkMode(it) },
                                onLocationPermissionResult = { viewModel.onLocationPermissionResult(it) },
                                onDisableLocation = { viewModel.disableLocation() },
                                onResetPreferences = { viewModel.resetPreferences() },
                                onResetSkippedDeck = { viewModel.resetPassedProfiles() },
                                onClearAiChat = { viewModel.resetChatConversation() },
                                onUnblockProfile = { id, name -> viewModel.unblockProfile(id, name) },
                                onTalkSafetyWithAi = {
                                    showAiCoachOverlay = true
                                    viewModel.sendChatPrompt(
                                        "I'd like supportive safety advice for handling uncomfortable messages or planning a safe first meetup."
                                    )
                                },
                                onChangePassword = { curr, next, cb ->
                                    viewModel.changePassword(curr, next, cb)
                                },
                                onLogout = { viewModel.logout() },
                                onRestartOnboarding = { viewModel.restartOnboarding() },
                                onResetLocalAccount = { viewModel.resetAllLocalData() }
                            )
                        }
                    }
                }
            }
        }

        IcebreakerBottomSheet(
            state = icebreakerState,
            onDismiss = { viewModel.dismissIcebreakerSheet() },
            onRetry = { viewModel.generateIcebreakers(it) },
            onUseOpener = { profile, opener ->
                viewModel.dismissIcebreakerSheet()
                val alreadyMatched = dataState.matchedProfiles.any { it.id == profile.id }
                if (!alreadyMatched) {
                    viewModel.likeProfile(profile, showCelebration = false)
                }
                activeMatchId = profile.id
                matchPrefillDraft = opener
                currentTab = NearbyDestination.INBOX
            },
            onCopied = { viewModel.showMessage(it) }
        )

        justMatchedProfile?.let { profile ->
            MatchCelebrationDialog(
                profile = profile,
                onDismiss = { viewModel.dismissMatchDialog() },
                onOpenMatchChat = {
                    viewModel.dismissMatchDialog()
                    activeMatchId = profile.id
                    currentTab = NearbyDestination.INBOX
                },
                onAskIcebreakers = {
                    viewModel.dismissMatchDialog()
                    viewModel.generateIcebreakers(profile)
                }
            )
        }
    }
}
