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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ai.configureAppCheck
import com.example.data.cloud.signOutGoogle
import com.example.data.model.CreatorOffer
import com.example.data.model.DemoProfile
import com.example.data.model.MonetizationCatalog
import com.example.data.model.NearbyCatalog
import com.example.data.model.VirtualGift
import com.example.ui.components.CreatorSubscribeSheet
import com.example.ui.components.GiftPickerSheet
import com.example.ui.components.IcebreakerBottomSheet
import com.example.ui.components.MatchCelebrationDialog
import com.example.ui.screens.AgeGateScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatHubScreen
import com.example.ui.screens.CreatorDashboardScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.GoLiveStudioScreen
import com.example.ui.screens.LiveRoomView
import com.example.ui.screens.MatchesScreen
import com.example.ui.screens.MembershipPaywallSheet
import com.example.ui.screens.ProfileCustomizeScreen
import com.example.ui.screens.ProfileWizardScreen
import com.example.ui.screens.PulseScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TermsConsentScreen
import com.example.ui.screens.VideoCallScreen
import com.example.ui.screens.WalletAndCoinsSheet
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.NearbyTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.viewmodel.NearbyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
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
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val dataState by viewModel.dataState.collectAsStateWithLifecycle()
    val socialState by viewModel.socialState.collectAsStateWithLifecycle()
    val isPulseRefreshing by viewModel.isPulseRefreshing.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    val streamingReply by viewModel.streamingReply.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val icebreakerState by viewModel.icebreakerState.collectAsStateWithLifecycle()
    val bioPolishState by viewModel.bioPolishState.collectAsStateWithLifecycle()
    val justMatchedProfile by viewModel.justMatchedProfile.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    // Reactive Firebase Auth state — gates all Firestore-backed UI
    var firebaseUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            firebaseUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val scope = rememberCoroutineScope()
    var currentTab by rememberSaveable { mutableStateOf(NearbyDestination.PULSE) }
    var activeMatchId by rememberSaveable { mutableStateOf<String?>(null) }
    var matchPrefillDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var showGoLiveStudio by rememberSaveable { mutableStateOf(false) }
    var hostingStreamId by rememberSaveable { mutableStateOf<String?>(null) }
    var watchingStreamId by rememberSaveable { mutableStateOf<String?>(null) }
    var videoCallPeerId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAiCoachOverlay by rememberSaveable { mutableStateOf(false) }
    var showPaywallSheet by rememberSaveable { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    // Sync profile to Firestore if returning with an already-active Firebase session
    LaunchedEffect(firebaseUser?.uid) {
        val user = firebaseUser
        if (user != null) {
            viewModel.onGoogleAuthSuccess(user.uid, user.displayName, user.email)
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

        // Gate 2: Mandatory Terms & Conditions + Privacy Consent Checkbox
        if (!session.termsAccepted) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                TermsConsentScreen(
                    glowIntensity = session.glowIntensity,
                    darkMode = session.darkMode,
                    onAccept = { analytics, crash ->
                        viewModel.acceptTerms(analytics, crash)
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            return@NearbyTheme
        }

        // Gate 3: Real Google Sign-In via Credential Manager (gates all Firestore access)
        val signedInUser = firebaseUser
        if (signedInUser == null) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                AuthScreen(
                    glowIntensity = session.glowIntensity,
                    onGoogleAuthSuccess = { user ->
                        firebaseUser = user
                        viewModel.onGoogleAuthSuccess(user.uid, user.displayName, user.email)
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            return@NearbyTheme
        }

        // Scope authenticated state cleanly to the active Firebase UID
        key(signedInUser.uid) {
            AuthenticatedAppContent(
                signedInUser = signedInUser,
                viewModel = viewModel,
                credentialManager = credentialManager,
                snackbarHostState = snackbarHostState
            )
        }
    }
}

@Composable
private fun AuthenticatedAppContent(
    signedInUser: FirebaseUser,
    viewModel: NearbyViewModel,
    credentialManager: CredentialManager,
    snackbarHostState: SnackbarHostState
) {
    val dataState by viewModel.dataState.collectAsStateWithLifecycle()
    val socialState by viewModel.socialState.collectAsStateWithLifecycle()
    val monetizationState by viewModel.monetizationState.collectAsStateWithLifecycle()
    val isPulseRefreshing by viewModel.isPulseRefreshing.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    val streamingReply by viewModel.streamingReply.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val icebreakerState by viewModel.icebreakerState.collectAsStateWithLifecycle()
    val bioPolishState by viewModel.bioPolishState.collectAsStateWithLifecycle()
    val justMatchedProfile by viewModel.justMatchedProfile.collectAsStateWithLifecycle()
    val session = dataState.session
    val subscribedIds = remember(monetizationState.subscriptions) {
        monetizationState.subscriptions.filter { it.active }.map { it.creatorId }.toSet()
    }

    val scope = rememberCoroutineScope()
    var currentTab by rememberSaveable { mutableStateOf(NearbyDestination.PULSE) }
    var activeMatchId by rememberSaveable { mutableStateOf<String?>(null) }
    var matchPrefillDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var showGoLiveStudio by rememberSaveable { mutableStateOf(false) }
    var hostingStreamId by rememberSaveable { mutableStateOf<String?>(null) }
    var watchingStreamId by rememberSaveable { mutableStateOf<String?>(null) }
    var videoCallPeerId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAiCoachOverlay by rememberSaveable { mutableStateOf(false) }
    var showPaywallSheet by rememberSaveable { mutableStateOf(false) }
    var showWalletSheet by rememberSaveable { mutableStateOf(false) }
    var showCreatorDashboard by rememberSaveable { mutableStateOf(false) }
    var giftTarget by remember { mutableStateOf<PendingGiftTarget?>(null) }
    var subscribeOffer by remember { mutableStateOf<CreatorOffer?>(null) }
    var lastLiveGift by remember { mutableStateOf<VirtualGift?>(null) }

    // Gate 4: Step-by-Step Profile Setup Wizard (with Skip to Edit All)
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
        return
    }

            // Fullscreen Overlay: FREE 1-on-1 Video Chat
            val videoPeer: DemoProfile? = videoCallPeerId?.let { id ->
                NearbyCatalog.demoProfiles.find { it.id == id }
            }
            if (videoPeer != null) {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    VideoCallScreen(
                        peer = videoPeer,
                        glowIntensity = session.glowIntensity,
                        onEndCall = { videoCallPeerId = null },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                return
            }

            // Fullscreen Overlay: Go Live Studio (FREE Public & Private Invite-Only)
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
                        invitableMembers = NearbyCatalog.demoProfiles,
                        glowIntensity = session.glowIntensity,
                        onStartBroadcast = { title, category, isPrivate, allowedIds ->
                            scope.launch {
                                hostingStreamId = viewModel.startLiveStream(title, category, isPrivate, allowedIds)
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
                return
            }

            // Fullscreen Overlay: Watch Live Stream (Viewer)
            val watchedStream = watchingStreamId?.let { id -> socialState.liveStreams.find { it.id == id } }
            if (watchedStream != null) {
                val streamOffer = MonetizationCatalog.offerForCreator(
                    watchedStream.hostId,
                    watchedStream.hostName,
                    watchedStream.hostHandle
                )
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
                        lastSentGift = lastLiveGift,
                        onClearSentGift = { lastLiveGift = null },
                        onOpenGiftPicker = {
                            giftTarget = PendingGiftTarget(
                                targetType = "STREAM",
                                targetId = watchedStream.id,
                                recipientId = watchedStream.hostId,
                                recipientName = watchedStream.hostName,
                                contextLabel = "Live Stream"
                            )
                        },
                        onBookPrivateShow = {
                            viewModel.bookPrivateShow(
                                creatorId = watchedStream.hostId,
                                creatorName = watchedStream.hostName,
                                coinPrice = streamOffer.privateShowCoins,
                                onInsufficientCoins = { showWalletSheet = true },
                                onSuccess = {
                                    watchingStreamId = null
                                    if (NearbyCatalog.demoProfiles.any { it.id == watchedStream.hostId }) {
                                        videoCallPeerId = watchedStream.hostId
                                    }
                                }
                            )
                        },
                        privateShowCoins = streamOffer.privateShowCoins,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                giftTarget?.let { target ->
                    GiftPickerSheet(
                        recipientName = target.recipientName,
                        contextLabel = target.contextLabel,
                        coinBalance = monetizationState.wallet.coinBalance,
                        isVip = session.isPaidMember,
                        glowIntensity = session.glowIntensity,
                        onSendGift = { gift ->
                            viewModel.sendVirtualGift(
                                gift = gift,
                                targetType = target.targetType,
                                targetId = target.targetId,
                                recipientId = target.recipientId,
                                recipientName = target.recipientName,
                                isVip = session.isPaidMember,
                                onRequiresVip = {
                                    giftTarget = null
                                    showPaywallSheet = true
                                },
                                onInsufficientCoins = {
                                    giftTarget = null
                                    showWalletSheet = true
                                },
                                onSuccess = {
                                    lastLiveGift = gift
                                    giftTarget = null
                                }
                            )
                        },
                        onTopUpCoins = {
                            giftTarget = null
                            showWalletSheet = true
                        },
                        onUpgradeVip = {
                            giftTarget = null
                            showPaywallSheet = true
                        },
                        onDismiss = { giftTarget = null }
                    )
                }
                if (showWalletSheet) {
                    WalletAndCoinsSheet(
                        state = monetizationState,
                        glowIntensity = session.glowIntensity,
                        onBuyPack = { viewModel.purchaseCoinPack(it) },
                        onOpenCreatorDashboard = {
                            watchingStreamId = null
                            showWalletSheet = false
                            showCreatorDashboard = true
                        },
                        onDismiss = { showWalletSheet = false }
                    )
                }
                if (showPaywallSheet) {
                    MembershipPaywallSheet(
                        currentTier = session.membershipTier,
                        glowIntensity = session.glowIntensity,
                        onDismiss = { showPaywallSheet = false },
                        onSelectTier = { tier ->
                            viewModel.activateMembership(tier)
                            showPaywallSheet = false
                        },
                        onCancelMembership = {
                            viewModel.cancelMembership()
                            showPaywallSheet = false
                        }
                    )
                }
                return
            }

            // Fullscreen Overlay: Creator Dashboard
            if (showCreatorDashboard) {
                CreatorDashboardScreen(
                    monetizationState = monetizationState,
                    socialState = socialState,
                    glowIntensity = session.glowIntensity,
                    onSaveSettings = { subPrice, showCoins, privateEnabled, subLivesEnabled, methodLabel ->
                        viewModel.updateCreatorSettings(subPrice, showCoins, privateEnabled, subLivesEnabled, methodLabel)
                    },
                    onRequestPayout = { amountCents, label ->
                        viewModel.requestPayout(amountCents, label)
                    },
                    onOpenWallet = { showWalletSheet = true },
                    onTrackReferralShare = { viewModel.incrementReferralShareCount() },
                    onClose = { showCreatorDashboard = false }
                )
                if (showWalletSheet) {
                    WalletAndCoinsSheet(
                        state = monetizationState,
                        glowIntensity = session.glowIntensity,
                        onBuyPack = { viewModel.purchaseCoinPack(it) },
                        onOpenCreatorDashboard = { showWalletSheet = false },
                        onDismiss = { showWalletSheet = false }
                    )
                }
                return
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
                return
            }

            // Main 5-Tab App: Pulse · Discover · Inbox · Profile · Settings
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
                                                    NearbyDestination.INBOX -> dataState.unreadInboxCount + dataState.heartsYouProfiles.size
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
                                    onMarkNotificationsRead = { viewModel.markAllNotificationsRead() },
                                    coinBalance = monetizationState.wallet.coinBalance,
                                    userInterests = dataState.userProfile.interestList() + dataState.userProfile.customInterestList(),
                                    subscribedCreatorIds = subscribedIds,
                                    onOpenWallet = { showWalletSheet = true },
                                    onGiftPost = { post ->
                                        giftTarget = PendingGiftTarget(
                                            targetType = "POST",
                                            targetId = post.id,
                                            recipientId = post.authorId,
                                            recipientName = post.authorName,
                                            contextLabel = "Pulse Post"
                                        )
                                    },
                                    onSubscribeCreator = { creatorId, name, handle ->
                                        subscribeOffer = MonetizationCatalog.offerForCreator(creatorId, name, handle)
                                    }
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
                                    },
                                    subscribedCreatorIds = subscribedIds,
                                    onSubscribeCreator = { profile ->
                                        subscribeOffer = MonetizationCatalog.offerForCreator(
                                            profile.id,
                                            profile.name,
                                            "@${profile.name.lowercase().replace(" ", "_")}"
                                        )
                                    },
                                    onSendGiftToProfile = { profile ->
                                        giftTarget = PendingGiftTarget(
                                            targetType = "PROFILE",
                                            targetId = profile.id,
                                            recipientId = profile.id,
                                            recipientName = profile.name,
                                            contextLabel = "Creator Profile"
                                        )
                                    }
                                )

                                NearbyDestination.INBOX -> MatchesScreen(
                                    matchedProfiles = dataState.matchedProfiles,
                                    heartsYouProfiles = dataState.heartsYouProfiles,
                                    isPaidMember = session.isPaidMember,
                                    allMessages = dataState.allMatchMessages,
                                    selectedProfileId = activeMatchId,
                                    prefillDraft = matchPrefillDraft,
                                    glowIntensity = session.glowIntensity,
                                    darkMode = session.darkMode,
                                    onSelectProfile = { activeMatchId = it },
                                    onMarkThreadRead = { viewModel.markThreadRead(it) },
                                    onConsumePrefill = { matchPrefillDraft = null },
                                    onSendMatchMessage = { id, text, imageUri ->
                                        viewModel.sendMatchMessage(id, text, imageUri)
                                    },
                                    onLikeBack = { viewModel.likeProfile(it) },
                                    onStartVideoCall = { videoCallPeerId = it.id },
                                    onOpenPaywall = { showPaywallSheet = true },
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
                                    username = session.activeUsername,
                                    isPaidMember = session.isPaidMember,
                                    onlyVisibleToPaidMembers = session.onlyVisibleToPaidMembers,
                                    onOpenPaywall = { showPaywallSheet = true },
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
                                    onOpenGoLive = { showGoLiveStudio = true },
                                    coinBalance = monetizationState.wallet.coinBalance,
                                    pendingCreatorCents = monetizationState.wallet.pendingCreatorCents,
                                    onOpenWallet = { showWalletSheet = true },
                                    onOpenCreatorDashboard = { showCreatorDashboard = true },
                                    onGiftPhoto = { photo ->
                                        giftTarget = PendingGiftTarget(
                                            targetType = "PHOTO",
                                            targetId = photo.id,
                                            recipientId = photo.ownerId,
                                            recipientName = if (photo.ownerId == "me") "Your Photo" else "Creator",
                                            contextLabel = "Gallery Photo #${photo.slotIndex + 1}"
                                        )
                                    }
                                )

                                NearbyDestination.SETTINGS -> SettingsScreen(
                                    session = session,
                                    signedInEmail = signedInUser.email,
                                    signedInUid = signedInUser.uid,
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
                                    onOpenPaywall = { showPaywallSheet = true },
                                    onToggleOnlyVisibleToPaid = { viewModel.setOnlyVisibleToPaidMembers(it) },
                                    onToggleAnalytics = { viewModel.setAnalyticsOptIn(it) },
                                    onToggleCrashDiagnostics = { viewModel.setCrashDiagnosticsOptIn(it) },
                                    onLogout = {
                                        signOutGoogle(credentialManager, scope) {
                                            viewModel.onGoogleSignedOut()
                                        }
                                    },
                                    onRestartOnboarding = { viewModel.restartOnboarding() },
                                    onDeleteAccountAndCloudData = {
                                        viewModel.deleteAccountAndCloudData {
                                            signOutGoogle(credentialManager, scope)
                                        }
                                    },
                                    coinBalance = monetizationState.wallet.coinBalance,
                                    pendingCreatorCents = monetizationState.wallet.pendingCreatorCents,
                                    onOpenWallet = { showWalletSheet = true },
                                    onOpenCreatorDashboard = { showCreatorDashboard = true }
                                )
                            }
                        }
                    }
                }
            }

            if (showPaywallSheet) {
                MembershipPaywallSheet(
                    currentTier = session.membershipTier,
                    glowIntensity = session.glowIntensity,
                    onDismiss = { showPaywallSheet = false },
                    onSelectTier = { tier ->
                        viewModel.activateMembership(tier)
                        showPaywallSheet = false
                    },
                    onCancelMembership = {
                        viewModel.cancelMembership()
                        showPaywallSheet = false
                    }
                )
            }

            if (showWalletSheet) {
                WalletAndCoinsSheet(
                    state = monetizationState,
                    glowIntensity = session.glowIntensity,
                    onBuyPack = { viewModel.purchaseCoinPack(it) },
                    onOpenCreatorDashboard = { showCreatorDashboard = true },
                    onDismiss = { showWalletSheet = false }
                )
            }

            giftTarget?.let { target ->
                GiftPickerSheet(
                    recipientName = target.recipientName,
                    contextLabel = target.contextLabel,
                    coinBalance = monetizationState.wallet.coinBalance,
                    isVip = session.isPaidMember,
                    glowIntensity = session.glowIntensity,
                    onSendGift = { gift ->
                        viewModel.sendVirtualGift(
                            gift = gift,
                            targetType = target.targetType,
                            targetId = target.targetId,
                            recipientId = target.recipientId,
                            recipientName = target.recipientName,
                            isVip = session.isPaidMember,
                            onRequiresVip = {
                                giftTarget = null
                                showPaywallSheet = true
                            },
                            onInsufficientCoins = {
                                giftTarget = null
                                showWalletSheet = true
                            },
                            onSuccess = { giftTarget = null }
                        )
                    },
                    onTopUpCoins = {
                        giftTarget = null
                        showWalletSheet = true
                    },
                    onUpgradeVip = {
                        giftTarget = null
                        showPaywallSheet = true
                    },
                    onDismiss = { giftTarget = null }
                )
            }

            subscribeOffer?.let { offer ->
                CreatorSubscribeSheet(
                    offer = offer,
                    isSubscribed = offer.creatorId in subscribedIds,
                    glowIntensity = session.glowIntensity,
                    onSubscribe = { viewModel.subscribeToCreator(offer) },
                    onUnsubscribe = { viewModel.unsubscribeFromCreator(offer.creatorId, offer.displayName) },
                    onDismiss = { subscribeOffer = null }
                )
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

private data class PendingGiftTarget(
    val targetType: String,
    val targetId: String,
    val recipientId: String,
    val recipientName: String,
    val contextLabel: String
)
