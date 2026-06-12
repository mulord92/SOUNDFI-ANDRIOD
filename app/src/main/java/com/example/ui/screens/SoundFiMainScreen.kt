package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.Playlist
import com.example.data.Voucher
import com.example.data.UserStats
import com.example.player.Track
import com.example.ui.theme.*
import com.example.viewmodel.BottomTab
import com.example.viewmodel.SoundFiViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun SoundFiMainScreen(viewModel: SoundFiViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val isPlayerExpanded by viewModel.isPlayerExpanded.collectAsStateWithLifecycle()
    val currentTrack by viewModel.playerManager.currentTrack.collectAsStateWithLifecycle()
    val userStats by viewModel.userStats.collectAsStateWithLifecycle()

    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var playlistTitle by remember { mutableStateOf("") }
    var playlistDesc by remember { mutableStateOf("") }

    var rewardToShowCode by remember { mutableStateOf<Voucher?>(null) }
    var showNotEnoughTokensToast by remember { mutableStateOf(false) }

    // Coroutine for timed toasts
    LaunchedEffect(showNotEnoughTokensToast) {
        if (showNotEnoughTokensToast) {
            delay(2000)
            showNotEnoughTokensToast = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBackground)
    ) {
        // Main Screen Scaffold (visible when player is collapsed or slide sheet is down)
        Scaffold(
            bottomBar = {
                // Bottom bar wrapper respecting bottom Safe insets
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Transparent)
                ) {
                    SoundFiBottomNavigation(
                        currentTab = currentTab,
                        onTabSelected = { viewModel.selectTab(it) }
                    )
                    Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.safeDrawing))
                }
            },
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Standard High-End Header with profile, title, and alert
                    SoundFiHeader(stats = userStats, onProfileClicked = { viewModel.selectTab(BottomTab.PROFILE) })

                    // Render selected tab
                    Box(modifier = Modifier.weight(1f)) {
                        when (currentTab) {
                            BottomTab.HOME -> HomeScreen(viewModel = viewModel)
                            BottomTab.SEARCH -> SearchScreen(viewModel = viewModel)
                            BottomTab.LIBRARY -> LibraryScreen(
                                viewModel = viewModel,
                                onCreatePlaylistClicked = { showCreatePlaylistDialog = true }
                            )
                            BottomTab.REWARDS -> RewardsScreen(
                                viewModel = viewModel,
                                onShowCode = { rewardToShowCode = it },
                                onInsufficientFunds = { showNotEnoughTokensToast = true }
                            )
                            BottomTab.PROFILE -> ProfileScreen(viewModel = viewModel)
                        }
                    }

                    // Leave space for floating player so it doesn't clip content
                    Spacer(modifier = Modifier.height(76.dp))
                }

                // Floating glass mini-player (anchored above the bottom navigation bar)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    SoundFiFloatingMiniPlayer(
                        viewModel = viewModel,
                        onExpandClicked = { viewModel.setPlayerExpanded(true) }
                    )
                }
            }
        }

        // Full Screen "Now Playing" Overlay with beautiful Slide-In Animation!
        AnimatedVisibility(
            visible = isPlayerExpanded,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(durationMillis = 350)
            ) + fadeIn(),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(durationMillis = 350)
            ) + fadeOut()
        ) {
            NowPlayingScreen(
                viewModel = viewModel,
                onMinimizeClicked = { viewModel.setPlayerExpanded(false) }
            )
        }

        // --- CUSTOM INTERACTIVE DIALOGS ---

        // Create Playlist Dialog
        if (showCreatePlaylistDialog) {
            Dialog(onDismissRequest = { showCreatePlaylistDialog = false }) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceNormal,
                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.2f)),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Create Playlist",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = NobleGold,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        OutlinedTextField(
                            value = playlistTitle,
                            onValueChange = { playlistTitle = it },
                            label = { Text("Playlist Name", color = ContentNormal.copy(alpha = 0.6f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NobleGold,
                                unfocusedBorderColor = OutlineVariant,
                                focusedLabelColor = NobleGold,
                                cursorColor = NobleGold
                            ),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        )

                        OutlinedTextField(
                            value = playlistDesc,
                            onValueChange = { playlistDesc = it },
                            label = { Text("Description", color = ContentNormal.copy(alpha = 0.6f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NobleGold,
                                unfocusedBorderColor = OutlineVariant,
                                focusedLabelColor = NobleGold,
                                cursorColor = NobleGold
                            ),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                        )

                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextButton(
                                onClick = { showCreatePlaylistDialog = false },
                                colors = ButtonDefaults.textButtonColors(contentColor = ContentNormal.copy(alpha = 0.6f))
                            ) {
                                Text("Cancel")
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Button(
                                onClick = {
                                    if (playlistTitle.isNotBlank()) {
                                        viewModel.createPlaylist(playlistTitle, playlistDesc)
                                        playlistTitle = ""
                                        playlistDesc = ""
                                        showCreatePlaylistDialog = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NobleGold, contentColor = MidnightBackground)
                            ) {
                                Text("Create", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Voucher Code Dialog
        rewardToShowCode?.let { voucher ->
            Dialog(onDismissRequest = { rewardToShowCode = null }) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceHigh,
                    border = BorderStroke(1.dp, NobleGold.copy(alpha = 0.3f)),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(EmeraldGlow.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Check",
                                tint = EmeraldGlow,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Text(
                            text = "Redemption Successful",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = NobleGold,
                            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                        )

                        Text(
                            text = "Enjoy your rewards from ${voucher.partnerName}",
                            fontSize = 14.sp,
                            color = ContentNormal.copy(alpha = 0.6f),
                            modifier = Modifier.padding(bottom = 24.dp)
                        )

                        Text(
                            text = "Your Promo Code:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ContentNormal.copy(alpha = 0.4f),
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MidnightBackground)
                                .padding(vertical = 12.dp, horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = voucher.code.ifBlank { "SF-REDEEM-X" },
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGlow,
                                letterSpacing = 2.sp
                            )
                        }

                        Text(
                            text = "This code has been saved to your Rewards history for easy checkouts later.",
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            color = ContentNormal.copy(alpha = 0.5f),
                            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                        )

                        Button(
                            onClick = { rewardToShowCode = null },
                            colors = ButtonDefaults.buttonColors(containerColor = NobleGold, contentColor = MidnightBackground),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Done", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Insufficient funds dialog/banner
        AnimatedVisibility(
            visible = showNotEnoughTokensToast,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFFD32F2F),
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Alert",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Insufficient Rewards Balance! Stream Quran to earn more credits.",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ---------------- HEADER COMPONENT ----------------

@Composable
fun SoundFiHeader(stats: UserStats?, onProfileClicked: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onProfileClicked() }
        ) {
            // Profile Avatars with verified golden-green layers
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SurfaceNormal)
                    .border(1.dp, NobleGold.copy(alpha = 0.3f), CircleShape)
            ) {
                AsyncImage(
                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuBUcxd6aPYqebtjG7G_kc4WiRXO56yBvKqdYKLhdd51x7Rpmu3_N1c0eC3cfKQ1cJUzZB-Zjgxo8amIG4MiZsnNqaY4vhX64FrrH1JNX4c1dSJldrfmIMzo61OOKuP7i4O5RuGGZZxsy20lVEleaiGyFtNA7mH8FqaArHwAqQwj9ArEDyq0JYK1SKokwVbUKTiUIATBcimpxkG-MeyAHGofc4lJEK_optmIgnmeNcbcxlzMiRtdUJqGE1qHkEaV50IsO0MHF8R4NJw",
                    contentDescription = "Profile",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Welcome",
                    fontSize = 11.sp,
                    color = ContentNormal.copy(alpha = 0.4f),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Abdullah Ahmed",
                    fontSize = 14.sp,
                    color = ContentNormal,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Subdued Brand Watermark
        Text(
            text = "SoundFi",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = NobleGold,
            letterSpacing = 1.sp
        )

        // Notification Bell icon with active secondary badge
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(SurfaceNormal)
                .clickable { /* Notifications click */ },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Notifications",
                tint = ContentNormal
            )
            // Emerald live alert dot
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(EmeraldGlow)
                    .align(Alignment.TopEnd)
            )
        }
    }
}

// ---------------- BOTTOM NAVIGATION COMPONENT ----------------

@Composable
fun SoundFiBottomNavigation(currentTab: BottomTab, onTabSelected: (BottomTab) -> Unit) {
    // Glass Floating Bar
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xE0171C21))
            .border(BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.15f)), RoundedCornerShape(24.dp))
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                imageVector = Icons.Default.Home,
                label = "Home",
                selected = currentTab == BottomTab.HOME,
                onClick = { onTabSelected(BottomTab.HOME) }
            )

            BottomNavItem(
                imageVector = Icons.Default.Search,
                label = "Search",
                selected = currentTab == BottomTab.SEARCH,
                onClick = { onTabSelected(BottomTab.SEARCH) }
            )

            BottomNavItem(
                imageVector = Icons.Default.List,
                label = "Library",
                selected = currentTab == BottomTab.LIBRARY,
                onClick = { onTabSelected(BottomTab.LIBRARY) }
            )

            BottomNavItem(
                imageVector = Icons.Default.Star,
                label = "Rewards",
                selected = currentTab == BottomTab.REWARDS,
                onClick = { onTabSelected(BottomTab.REWARDS) }
            )

            BottomNavItem(
                imageVector = Icons.Default.Person,
                label = "Profile",
                selected = currentTab == BottomTab.PROFILE,
                onClick = { onTabSelected(BottomTab.PROFILE) }
            )
        }
    }
}

@Composable
fun RowScope.BottomNavItem(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val contentColor = if (selected) NobleGold else ContentNormal.copy(alpha = 0.4f)
    Column(
        modifier = Modifier
            .weight(1f)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = contentColor,
            letterSpacing = 0.5.sp
        )
    }
}

// ---------------- FLOATING MINI-PLAYER COMPONENT ----------------

@Composable
fun SoundFiFloatingMiniPlayer(viewModel: SoundFiViewModel, onExpandClicked: () -> Unit) {
    val currentTrack by viewModel.playerManager.currentTrack.collectAsStateWithLifecycle()
    val isPlaying by viewModel.playerManager.isPlaying.collectAsStateWithLifecycle()
    val isLoading by viewModel.playerManager.isLoading.collectAsStateWithLifecycle()

    currentTrack?.let { track ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xD9252A30))
                .border(BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.2f)), RoundedCornerShape(16.dp))
                .clickable { onExpandClicked() }
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mini album art
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MidnightBackground)
                    ) {
                        AsyncImage(
                            model = track.coverUrl,
                            contentDescription = "Cover Art",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = track.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = ContentNormal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track.artist,
                            fontSize = 11.sp,
                            color = ContentVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = { viewModel.playerManager.skipPrevious() }) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "Previous",
                            tint = ContentNormal
                        )
                    }

                    Box(contentAlignment = Alignment.Center) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(36.dp),
                                color = NobleGold,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldGlow)
                                    .clickable {
                                        if (isPlaying) viewModel.playerManager.pause() else viewModel.playerManager.resume()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = MidnightBackground,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    IconButton(onClick = { viewModel.playerManager.skipNext() }) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next",
                            tint = ContentNormal
                        )
                    }
                }
            }
        }
    }
}

// ---------------- SCREENS IMPLEMENTATION ----------------

// 1. HOME SCREEN
@Composable
fun HomeScreen(viewModel: SoundFiViewModel) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp)
    ) {
        // Sharia-Compliant Streaming Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceLow)
                .border(BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.2f)), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "TRENDING ON WEB3",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = NobleGold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Sharia-Compliant\nStreaming",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = ContentNormal,
                    lineHeight = 36.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Text(
                    text = "Discover the future of ethical audio. Tokenized rewards for listeners and creators alike.",
                    fontSize = 14.sp,
                    color = ContentNormal.copy(alpha = 0.6f),
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Row {
                    Button(
                        onClick = { viewModel.playerManager.playTrack(viewModel.playerManager.playlist[0]) },
                        colors = ButtonDefaults.buttonColors(containerColor = NobleGold, contentColor = MidnightBackground),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text("Play Now", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp))
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    OutlinedButton(
                        onClick = { /* Follow stats updates */ },
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, OutlineVariant),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ContentNormal),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text("Follow", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // New Releases Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = "LATEST ECHOES",
                    fontSize = 11.sp,
                    color = EmeraldGlow,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "New Releases",
                    fontFamily = FontFamily.Serif,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = ContentNormal
                )
            }
            Text(
                text = "See All",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = NobleGold,
                modifier = Modifier.clickable { /* See all releases */ }
            )
        }

        // Horizontal Row Scroll
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Skips first track as it's the main featured Ar-Rahman
            items(viewModel.playerManager.playlist.takeLast(4)) { track ->
                TrackHorizontalCard(track = track, onTrackClicked = { viewModel.playerManager.playTrack(track) })
            }
        }

        // Top Charts Header
        Column(
            modifier = Modifier.padding(top = 32.dp, bottom = 12.dp)
        ) {
            Text(
                text = "GLOBAL PULSE",
                fontSize = 11.sp,
                color = NobleGold,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
            Text(
                text = "Top Charts",
                fontFamily = FontFamily.Serif,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = ContentNormal
            )
        }

        // Ranked Tracks List
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val list = viewModel.playerManager.playlist.filter { it.id == "medina_nights" || it.id == "morning_dua" }
            list.forEachIndexed { rankIndex, track ->
                ChartRankItem(
                    rank = rankIndex + 1,
                    track = track,
                    onTrackClicked = { viewModel.playerManager.playTrack(track) }
                )
            }
        }

        // Personalized Mixes Grid
        Column(
            modifier = Modifier.padding(top = 32.dp, bottom = 16.dp)
        ) {
            Text(
                text = "CURATED FOR YOU",
                fontSize = 11.sp,
                color = EmeraldGlow,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
            Text(
                text = "Personalized Mixes",
                fontFamily = FontFamily.Serif,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = ContentNormal
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf("Spiritual Deep Dive", "Focus & Flow", "Friday Favorites").forEach { mixName ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceNormal)
                        .border(BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.15f)), RoundedCornerShape(12.dp))
                        .clickable { /* Select mix */ }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(NobleGold.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "*",
                                tint = NobleGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = mixName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ContentNormal,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TrackHorizontalCard(track: Track, onTrackClicked: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceNormal),
        border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.15f)),
        modifier = Modifier
            .width(140.dp)
            .clickable { onTrackClicked() }
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MidnightBackground)
            ) {
                AsyncImage(
                    model = track.coverUrl,
                    contentDescription = track.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MidnightBackground.copy(alpha = 0.8f))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(text = track.costGold, fontSize = 9.sp, color = NobleGold, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = track.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = ContentNormal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = track.artist,
                fontSize = 11.sp,
                color = ContentVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ChartRankItem(rank: Int, track: Track, onTrackClicked: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceNormal)
            .clickable { onTrackClicked() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = rank.toString(),
                fontFamily = FontFamily.Serif,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = NobleGold.copy(alpha = 0.4f),
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MidnightBackground)
            ) {
                AsyncImage(
                    model = track.coverUrl,
                    contentDescription = track.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = track.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ContentNormal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.artist,
                    fontSize = 12.sp,
                    color = ContentVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = "Play",
            tint = EmeraldGlow,
            modifier = Modifier.size(24.dp)
        )
    }
}

// 2. SEARCH SCREEN
@Composable
fun SearchScreen(viewModel: SoundFiViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val filteredTracks by viewModel.filteredTracks.collectAsStateWithLifecycle()

    val categories = listOf("Quran Recitations", "Nasheed Hits", "Daily Duas", "Calm Lo-Fi")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        // Screen Title
        Text(
            text = "Explore",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            color = ContentNormal,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        // Prominent Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = { Text("What do you want to listen to?", color = ContentNormal.copy(alpha = 0.4f)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = NobleGold) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(Icons.Default.Add, contentDescription = "Clear", modifier = Modifier.blur(0.dp)) // Can just draw simple back button or cross
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceNormal,
                unfocusedContainerColor = SurfaceNormal,
                focusedBorderColor = NobleGold,
                unfocusedBorderColor = OutlineVariant,
                cursorColor = NobleGold
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )

        // Subcategories row selection
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            items(categories) { category ->
                val isSelected = selectedCategory == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) NobleGold else SurfaceNormal)
                        .clickable {
                            if (isSelected) viewModel.selectCategory(null) else viewModel.selectCategory(category)
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = category,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MidnightBackground else ContentNormal
                    )
                }
            }
        }

        // Double column search category blocks if search is empty
        if (searchQuery.isEmpty() && selectedCategory == null) {
            Text(
                text = "Browse All",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = ContentNormal,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(categories) { category ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.3f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = when (category) {
                                        "Quran Recitations" -> listOf(SurfaceNormal, Color(0xFF1B5E20))
                                        "Nasheed Hits" -> listOf(SurfaceNormal, Color(0xFFD4AF37))
                                        "Daily Duas" -> listOf(SurfaceNormal, Color(0xFF00695C))
                                        else -> listOf(SurfaceNormal, Color(0xFF283593))
                                    }
                                )
                            )
                            .clickable { viewModel.selectCategory(category) }
                            .padding(16.dp)
                    ) {
                        Text(
                            text = category,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = ContentNormal,
                            modifier = Modifier.align(Alignment.TopStart)
                        )
                    }
                }
            }
        } else {
            // Show searched/filtered tracks list
            Text(
                text = "Search Results",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ContentVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredTracks) { track ->
                    ChartRankItem(
                        rank = viewModel.playerManager.playlist.indexOfFirst { it.id == track.id } + 1,
                        track = track,
                        onTrackClicked = { viewModel.playerManager.playTrack(track) }
                    )
                }
            }
        }
    }
}

// 3. LIBRARY SCREEN
@Composable
fun LibraryScreen(viewModel: SoundFiViewModel, onCreatePlaylistClicked: () -> Unit) {
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()

    var activeSubTab by remember { mutableStateOf("Playlists") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        // Headers hierarchy
        Text(
            text = "YOUR SANCTUARY",
            fontSize = 11.sp,
            color = NobleGold,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(top = 12.dp)
        )
        Text(
            text = "Library",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            color = ContentNormal,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Sub horizontal navigation tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            listOf("Playlists", "Reciters", "Albums").forEach { tab ->
                val isSelected = activeSubTab == tab
                Column(
                    modifier = Modifier.clickable { activeSubTab = tab },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = tab,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) NobleGold else ContentNormal.copy(alpha = 0.4f)
                    )
                    if (isSelected) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(width = 16.dp, height = 2.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(NobleGold)
                        )
                    }
                }
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            item {
                Text(
                    text = "Your Collections",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = ContentNormal,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            // Create New Playlist Card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceNormal)
                        .clickable { onCreatePlaylistClicked() }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add",
                            tint = NobleGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = "Create New Playlist",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = ContentNormal
                        )
                        Text(
                            text = "Start your custom journey",
                            fontSize = 12.sp,
                            color = ContentVariant
                        )
                    }
                }
            }

            // Prepopulated and user-entered playlists
            items(playlists) { playlist ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceNormal)
                        .clickable { /* Select playlist */ }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MidnightBackground)
                    ) {
                        AsyncImage(
                            model = playlist.coverUrl,
                            contentDescription = playlist.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = playlist.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = ContentNormal
                        )
                        Text(
                            text = playlist.description,
                            fontSize = 12.sp,
                            color = ContentVariant
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Options",
                        tint = ContentNormal.copy(alpha = 0.4f)
                    )
                }
            }

            // Featured Reciter Card banner
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Followed Reciter",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = ContentNormal,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.6f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(SurfaceNormal)
                ) {
                    // Portrait of bearded الشيخ مشاري العفاسي
                    AsyncImage(
                        model = "https://lh3.googleusercontent.com/aida-public/AB6AXuAsylLEbLzms7RV0PPvH4AG90bKsmA0eq-sAPd2MFAisdBWOaJEAM4GkLhmA0gTdz5FW3xr2EtcYIbK8_OpA_mshLYaGVSSGJ528E_vDwFlLpBN_I_v34zfCJUPdmKhIkOZwH79Rk8Gxi3Q4JzOXvLtCLvTQw19zFzjh3rj1dUNaVtFQWhPK_POAt-_ZvoRCXoqxe2jYB035PmwqDYpIjp56TRjNl1AWEL55Mu0DAdKCRba8UkDcfdvysPyM80UKuRyHKZoiYmXS04",
                        contentDescription = "Sheikh Mishary Alafasy",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Noble Gradient Overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, MidnightBackground.copy(alpha = 0.9f))
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldContainer.copy(alpha = 0.3f))
                                .border(1.dp, EmeraldGlow.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(text = "FEATURED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = EmeraldGlow)
                        }

                        Text(
                            text = "Sheikh Mishary Alafasy",
                            fontSize = 20.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = ContentNormal,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Text(
                            text = "Renowned for his melodic voice and emotional resonance.",
                            fontSize = 11.sp,
                            color = ContentNormal.copy(alpha = 0.6f)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = { viewModel.playerManager.playTrack(viewModel.playerManager.playlist[0]) },
                            colors = ButtonDefaults.buttonColors(containerColor = NobleGold, contentColor = MidnightBackground),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Listen Now", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// 4. REWARDS SCREEN (DIGITAL DIWAN)
@Composable
fun RewardsScreen(
    viewModel: SoundFiViewModel,
    onShowCode: (Voucher) -> Unit,
    onInsufficientFunds: () -> Unit
) {
    val vouchers by viewModel.vouchers.collectAsStateWithLifecycle()
    val stats by viewModel.userStats.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        // Headers Hierarchy
        Text(
            text = "PARTNER SPOTLIGHT",
            fontSize = 11.sp,
            color = NobleGold,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(top = 12.dp)
        )
        Text(
            text = "Digital Diwan",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            color = ContentNormal,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            // Spotlight Hero Box
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(SurfaceNormal)
                        .border(BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.15f)), RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SurfaceHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuDbO3AgaESvh61NShB0kms_79OT8Hg-E4cSUoMDab3IOCE4GnEMOK3fWQH3FmMWyzQ-haefGAaEhcNFtNtW28cIZmuxoR15yr4KmX5kqZzRaiCyOY3obQ0eXM1PAaUd3cixbtxMEBehSpu4uU3zqellN4oQAO3uNSxzUh8EXHK19yFg8Rk9IRslHbKznbP83wWUFsaEYOAiplfIDgHla_D8aRTbkkyWyMoeXTnDmOPOOW78oA-2kW_oJ0wNOkyceewXvkTmzMvdV8M",
                                    contentDescription = "Panda logo",
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "HeroPanda Audio",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ContentNormal
                                )
                                Text(
                                    text = "Premium Strategic Partner",
                                    fontSize = 11.sp,
                                    color = NobleGold,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Text(
                            text = "Elevate Your Audio with HeroPanda",
                            fontFamily = FontFamily.Serif,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = ContentNormal,
                            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                        )

                        Text(
                            text = "Unlock exclusive 20% discounts on premium gear and SoundFi subscriptions through our primary partner.",
                            fontSize = 12.sp,
                            color = ContentNormal.copy(alpha = 0.6f),
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { /* Claim partner voucher hook */ },
                            colors = ButtonDefaults.buttonColors(containerColor = NobleGold, contentColor = MidnightBackground),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Claim Partner Gift", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Bento Process - How it works
            item {
                Text(
                    text = "How it Works",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = ContentNormal,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val steps = listOf(
                        Triple(Icons.Default.Star, "Earn Credits", "Listen to curated Surahs to earn Gold FBT rewards."),
                        Triple(Icons.Default.Receipt, "Select Voucher", "Browse gear discounts & subscription trials."),
                        Triple(Icons.Default.Check, "Instant Access", "Redeem and apply promo code at checkout.")
                    )

                    steps.forEachIndexed { i, step ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceLow)
                                .padding(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(NobleGold.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = step.first,
                                    contentDescription = step.second,
                                    tint = NobleGold,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = "0${i + 1}",
                                fontSize = 10.sp,
                                color = ContentNormal.copy(alpha = 0.2f),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Text(
                                text = step.second,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ContentNormal,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                            Text(
                                text = step.third,
                                fontSize = 9.sp,
                                color = ContentNormal.copy(alpha = 0.5f),
                                lineHeight = 12.sp
                            )
                        }
                    }
                }
            }

            // Available Vouchers Section
            item {
                Text(
                    text = "Available Vouchers",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = ContentNormal,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                )
            }

            // Load unredeemed vouchers from Database!
            val activeVouchers = vouchers.filter { !it.isRedeemed }
            items(activeVouchers) { voucher ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceNormal),
                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.15f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            // Logo Box
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SurfaceHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Receipt,
                                    contentDescription = "Coupon",
                                    tint = NobleGold.copy(alpha = 0.6f)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = voucher.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ContentNormal
                                )
                                Text(
                                    text = voucher.discountDesc,
                                    fontSize = 12.sp,
                                    color = ContentVariant
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "${voucher.costGold} Gold",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = NobleGold,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )

                            val currentStats = stats
                            Button(
                                onClick = {
                                    if (currentStats != null && currentStats.fbtRewards >= voucher.costGold) {
                                        viewModel.redeemVoucher(voucher)
                                        // Trigger success popup code display
                                        val generatedMockCode = "SF-" + ('A'..'Z').map { it }.shuffled().subList(0, 8).joinToString("")
                                        onShowCode(voucher.copy(code = generatedMockCode))
                                    } else {
                                        onInsufficientFunds()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ContentNormal, contentColor = MidnightBackground),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("REDEEM", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
                            }
                        }
                    }
                }
            }

            // History Section
            item {
                Text(
                    text = "Redeemed History",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = ContentNormal,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                )
            }

            val redeemedVouchers = vouchers.filter { it.isRedeemed }
            items(redeemedVouchers) { voucher ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceLow)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(EmeraldContainer.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Redeemed",
                                tint = EmeraldGlow,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = voucher.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = ContentNormal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Applied: ${voucher.dateApplied}",
                                fontSize = 10.sp,
                                color = ContentVariant
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .border(BorderStroke(1.dp, OutlineVariant), RoundedCornerShape(12.dp))
                            .clickable { onShowCode(voucher) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(text = "VIEW CODE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = ContentNormal)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// 5. PROFILE SCREEN
@Composable
fun ProfileScreen(viewModel: SoundFiViewModel) {
    val stats by viewModel.userStats.collectAsStateWithLifecycle()

    var activeSettingToAlert by remember { mutableStateOf<String?>(null) }

    activeSettingToAlert?.let { title ->
        Dialog(onDismissRequest = { activeSettingToAlert = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceNormal,
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = NobleGold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Text(
                        text = "This preference node is locked under your Sharia Premium Account. Fully secured and offline synchronized.",
                        fontSize = 13.sp,
                        color = ContentNormal.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                    Button(
                        onClick = { activeSettingToAlert = null },
                        colors = ButtonDefaults.buttonColors(containerColor = NobleGold, contentColor = MidnightBackground)
                    ) {
                        Text("Dismiss", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Hero profile portrait
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 24.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .border(2.dp, NobleGold.copy(alpha = 0.3f), CircleShape)
                    .padding(3.dp)
            ) {
                AsyncImage(
                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuBUcxd6aPYqebtjG7G_kc4WiRXO56yBvKqdYKLhdd51x7Rpmu3_N1c0eC3cfKQ1cJUzZB-Zjgxo8amIG4MiZsnNqaY4vhX64FrrH1JNX4c1dSJldrfmIMzo61OOKuP7i4O5RuGGZZxsy20lVEleaiGyFtNA7mH8FqaArHwAqQwj9ArEDyq0JYK1SKokwVbUKTiUIATBcimpxkG-MeyAHGofc4lJEK_optmIgnmeNcbcxlzMiRtdUJqGE1qHkEaV50IsO0MHF8R4NJw",
                    contentDescription = "Abdullah Ahmed",
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
            // Verified badge
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .blur(0.dp) // Reset blur
                    .clip(CircleShape)
                    .background(EmeraldGlow)
                    .border(3.dp, MidnightBackground, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Verified badge",
                    tint = MidnightBackground,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        // Profile Name & Premium banner
        Text(
            text = "Abdullah Ahmed",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = ContentNormal,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 4.dp)
        )

        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(NobleGold, GoldContainer)
                    )
                )
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "*",
                    tint = MidnightBackground,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "PREMIUM MEMBER",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MidnightBackground,
                    letterSpacing = 1.sp
                )
            }
        }

        // Stats Bento Grid
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val listenTimeHrs = stats?.let { it.totalListenSecs / 3600 } ?: 124
            val goldCoins = stats?.let { it.fbtRewards } ?: 1250
            val reciters = stats?.let { it.recitersFollowed } ?: 18

            StatBentoItem(label = "Total Listen Time", value = "${listenTimeHrs}h", icon = Icons.Default.Notifications)
            StatBentoItem(label = "FBT Rewards", value = "$goldCoins", icon = Icons.Default.AccountBalanceWallet)
            StatBentoItem(label = "Reciters", value = "$reciters", icon = Icons.Default.Person)
        }

        // Menu Preference settings as requested in the HTML list
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "PREFERENCES & ACCOUNT",
            fontSize = 11.sp,
            color = ContentVariant.copy(alpha = 0.6f),
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val list = listOf(
                Pair(Icons.Default.Settings, "Account Settings"),
                Pair(Icons.Default.History, "Your Rewards History"),
                Pair(Icons.Default.Notifications, "Downloaded Quran Surahs"),
                Pair(Icons.Default.Star, "Subscription Plan"),
                Pair(Icons.Default.Help, "Help & Support")
            )
            list.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceNormal)
                        .clickable { activeSettingToAlert = item.second }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.first,
                                contentDescription = item.second,
                                tint = NobleGold.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = item.second,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ContentNormal
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open",
                        tint = ContentNormal.copy(alpha = 0.3f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Logout Button
        Spacer(modifier = Modifier.height(28.dp))
        OutlinedButton(
            onClick = { viewModel.selectTab(BottomTab.HOME) },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ErrorColor.copy(alpha = 0.3f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            Text("Logout", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun RowScope.StatBentoItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceNormal)
            .border(BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.15f)), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = NobleGold,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = label, fontSize = 9.sp, color = ContentNormal.copy(alpha = 0.5f), textAlign = TextAlign.Center)
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ContentNormal, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

// 6. NOW PLAYING SCREEN (FULL VIEW SCREEN)
@Composable
fun NowPlayingScreen(viewModel: SoundFiViewModel, onMinimizeClicked: () -> Unit) {
    val currentTrack by viewModel.playerManager.currentTrack.collectAsStateWithLifecycle()
    val isPlaying by viewModel.playerManager.isPlaying.collectAsStateWithLifecycle()
    val currentPosition by viewModel.playerManager.currentPosition.collectAsStateWithLifecycle()
    val duration by viewModel.playerManager.duration.collectAsStateWithLifecycle()
    val isShuffled by viewModel.playerManager.isShuffled.collectAsStateWithLifecycle()
    val isRepeated by viewModel.playerManager.isRepeated.collectAsStateWithLifecycle()
    val isLoading by viewModel.playerManager.isLoading.collectAsStateWithLifecycle()

    var isFavorite by remember { mutableStateOf(false) }

    currentTrack?.let { track ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(SurfaceNormal, MidnightBackground)
                    )
                )
                .statusBarsPadding()
        ) {
            // Header: minimize & options
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onMinimizeClicked) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Minimize",
                        tint = ContentNormal,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = "SoundFi Player",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = NobleGold,
                    letterSpacing = 1.sp
                )

                IconButton(onClick = { /* Additional actions options */ }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More",
                        tint = ContentNormal,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Centralized Album Art
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, NobleGold.copy(alpha = 0.2f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                ) {
                    AsyncImage(
                        model = track.coverUrl,
                        contentDescription = track.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            // Track Artist Info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = track.title,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = ContentNormal,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = track.artist,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = NobleGold,
                    textAlign = TextAlign.Center
                )
            }

            // Slider & Timers
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                // Seek Bar Slider
                val progress = if (duration > 0) currentPosition.toFloat() / duration else 0f
                Slider(
                    value = progress,
                    onValueChange = {
                        val pos = (it * duration).toInt()
                        viewModel.playerManager.seekTo(pos)
                    },
                    colors = SliderDefaults.colors(
                        activeTrackColor = NobleGold,
                        inactiveTrackColor = OutlineVariant,
                        thumbColor = NobleGold
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Seek Timers Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val currentStr = formatTime(currentPosition)
                    val durationStr = formatTime(duration)
                    Text(text = currentStr, fontSize = 11.sp, color = ContentVariant)
                    Text(text = durationStr, fontSize = 11.sp, color = ContentVariant)
                }
            }

            // Transport Control buttons (shuffle, previous, big gold glow play, next, repeat)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.playerManager.toggleShuffle() }) {
                    Icon(
                        imageVector = Icons.Default.Star, // Represent Shuffle nicely
                        contentDescription = "Shuffle",
                        tint = if (isShuffled) NobleGold else ContentNormal.copy(alpha = 0.4f),
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(onClick = { viewModel.playerManager.skipPrevious() }) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        tint = ContentNormal,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Big Gold Glow Play/Pause Button
                Box(contentAlignment = Alignment.Center) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(76.dp),
                            color = NobleGold,
                            strokeWidth = 3.dp
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(NobleGold, GoldContainer)
                                    )
                                )
                                .clickable {
                                    if (isPlaying) viewModel.playerManager.pause() else viewModel.playerManager.resume()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = MidnightBackground,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }

                IconButton(onClick = { viewModel.playerManager.skipNext() }) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next",
                        tint = ContentNormal,
                        modifier = Modifier.size(32.dp)
                    )
                }

                IconButton(onClick = { viewModel.playerManager.toggleRepeat() }) {
                    Icon(
                        imageVector = Icons.Default.Notifications, // Represent Repeat nicely
                        contentDescription = "Repeat",
                        tint = if (isRepeated) NobleGold else ContentNormal.copy(alpha = 0.4f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Bottom glass control panel (Volume, share, like!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0x99252A30))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Volume",
                            tint = ContentNormal.copy(alpha = 0.8f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .height(4.dp)
                                .weight(1f)
                                .clip(RoundedCornerShape(2.dp))
                                .background(OutlineVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(0.7f) // 70% volume level as shown in html
                                    .background(EmeraldGlow)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Row {
                        IconButton(onClick = { /* Share track */ }) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                tint = ContentNormal,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(onClick = { isFavorite = !isFavorite }) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) EmeraldGlow else ContentNormal,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Convert Milliseconds to mm:ss String format nicely
fun formatTime(milliseconds: Int): String {
    val totalSeconds = milliseconds / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}
