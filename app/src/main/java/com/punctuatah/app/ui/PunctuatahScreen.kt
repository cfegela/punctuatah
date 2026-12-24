package com.punctuatah.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.punctuatah.app.R
import com.punctuatah.app.engine.RoundPhase
import com.punctuatah.app.ui.components.ArchiveScreen
import com.punctuatah.app.ui.components.ComprehensionBonusCard
import com.punctuatah.app.ui.components.EditionNavBar
import com.punctuatah.app.ui.components.FeedbackToastBanner
import com.punctuatah.app.ui.components.FixPopoverDock
import com.punctuatah.app.ui.components.GiveUpConfirmDialog
import com.punctuatah.app.ui.components.HowToPlayDialog
import com.punctuatah.app.ui.components.RoundProgressStrip
import com.punctuatah.app.ui.components.RoundSummaryCard
import com.punctuatah.app.ui.components.StatsScreen
import com.punctuatah.app.ui.components.TokenizedArticleCard
import com.punctuatah.app.ui.theme.PunctuatahColors

@Composable
fun PunctuatahScreen(viewModel: GameViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    if (state.showHowToPlay) {
        HowToPlayDialog(onDismiss = { viewModel.toggleHowToPlay(false) })
    }

    if (state.showGiveUpDialog) {
        GiveUpConfirmDialog(
            remainingCount = state.remainingErrors,
            onConfirm = viewModel::confirmGiveUp,
            onDismiss = viewModel::dismissGiveUpDialog
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(PunctuatahColors.Background),
        containerColor = PunctuatahColors.Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            PunctuatahTopBar(
                hardMode = state.hardMode,
                showHardModeToggle = state.activeTab == AppTab.PLAY,
                onToggleHardMode = { viewModel.toggleHardMode(!state.hardMode) },
                onShowHelp = { viewModel.toggleHowToPlay(true) }
            )
        },
        bottomBar = {
            Column(modifier = Modifier.navigationBarsPadding()) {
                HorizontalDivider(color = PunctuatahColors.HairlineSubtle)
                NavigationBar(
                    containerColor = PunctuatahColors.CardSurface,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets(0, 0, 0, 0)
                ) {
                    val itemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PunctuatahColors.AccentBlue,
                        selectedTextColor = PunctuatahColors.AccentBlue,
                        unselectedIconColor = PunctuatahColors.TextMuted,
                        unselectedTextColor = PunctuatahColors.TextMuted,
                        indicatorColor = PunctuatahColors.AccentBlueBg
                    )
                    NavigationBarItem(
                        selected = state.activeTab == AppTab.PLAY,
                        onClick = { viewModel.selectTab(AppTab.PLAY) },
                        icon = { Icon(Icons.Rounded.EditNote, contentDescription = "Play") },
                        label = { Text("Play", fontWeight = FontWeight.SemiBold) },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = state.activeTab == AppTab.ARCHIVE,
                        onClick = { viewModel.selectTab(AppTab.ARCHIVE) },
                        icon = { Icon(Icons.Rounded.AutoStories, contentDescription = "Archive") },
                        label = { Text("Archive", fontWeight = FontWeight.SemiBold) },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = state.activeTab == AppTab.STATS,
                        onClick = { viewModel.selectTab(AppTab.STATS) },
                        icon = { Icon(Icons.Rounded.BarChart, contentDescription = "Stats") },
                        label = { Text("Stats", fontWeight = FontWeight.SemiBold) },
                        colors = itemColors
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            when (state.activeTab) {
                AppTab.PLAY -> {
                    PlayScreenContent(
                        state = state,
                        onTokenTapped = viewModel::onTokenTapped,
                        onSelectStandardOption = viewModel::submitStandardFix,
                        onHardModeInputChange = viewModel::updateHardModeInput,
                        onSubmitHardMode = viewModel::submitHardModeFix,
                        onDismissFixSheet = viewModel::dismissFixSheet,
                        onSelectBonusOption = viewModel::submitBonusAnswer,
                        onShare = {
                            val shareText = viewModel.buildShareSummary()
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Punctuatah score"))
                        },
                        onOpenSource = {
                            val url = state.puzzle.definition.sourceUrl
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        },
                        onPreviousPuzzle = viewModel::openPreviousPuzzle,
                        onNextPuzzle = viewModel::openNextPuzzle,
                        onNextUnsolvedPuzzle = viewModel::openNextUnsolvedPuzzle,
                        onOpenArchive = { viewModel.selectTab(AppTab.ARCHIVE) },
                        onReplay = viewModel::replayCurrentPuzzle,
                        onRequestGiveUp = viewModel::requestGiveUp
                    )
                }

                AppTab.ARCHIVE -> {
                    ArchiveScreen(
                        dailyEdition = state.dailyEdition,
                        allPuzzles = state.allPuzzles,
                        liveNewsLoaded = state.liveNewsLoaded,
                        isRefreshingNews = state.isRefreshingNews,
                        selectedCategory = state.selectedCategory,
                        records = state.records,
                        onSelectCategory = viewModel::selectCategoryFilter,
                        onOpenPuzzle = viewModel::openPuzzle,
                        onRefreshNews = { viewModel.refreshLiveNews(forceRefresh = true) }
                    )
                }

                AppTab.STATS -> {
                    StatsScreen(
                        stats = state.stats,
                        totalAvailablePuzzles = state.allPuzzles.size,
                        hardMode = state.hardMode,
                        onToggleHardMode = viewModel::toggleHardMode
                    )
                }
            }
        }
    }
}

@Composable
private fun PunctuatahTopBar(
    hardMode: Boolean,
    showHardModeToggle: Boolean,
    onToggleHardMode: () -> Unit,
    onShowHelp: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PunctuatahColors.Background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = "Punctuatah icon",
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(1.42f)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Punctuatah",
                    color = PunctuatahColors.TextPrimary,
                    fontSize = 20.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (showHardModeToggle) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onToggleHardMode),
                        shape = RoundedCornerShape(10.dp),
                        color = if (hardMode) PunctuatahColors.SelectedAmberBg else PunctuatahColors.CardSurface,
                        border = BorderStroke(
                            1.dp,
                            if (hardMode) PunctuatahColors.SelectedAmberBorder else PunctuatahColors.HairlineSubtle
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Keyboard,
                                contentDescription = "Toggle Hard Mode",
                                tint = if (hardMode) PunctuatahColors.SelectedAmber else PunctuatahColors.TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (hardMode) "Hard" else "Std",
                                color = if (hardMode) PunctuatahColors.SelectedAmber else PunctuatahColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onShowHelp,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "How to play",
                        tint = PunctuatahColors.TextSecondary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
        HorizontalDivider(color = PunctuatahColors.HairlineSubtle)
    }
}

@Composable
private fun PlayScreenContent(
    state: GameUiState,
    onTokenTapped: (Int) -> Unit,
    onSelectStandardOption: (String) -> Unit,
    onHardModeInputChange: (String) -> Unit,
    onSubmitHardMode: () -> Unit,
    onDismissFixSheet: () -> Unit,
    onSelectBonusOption: (Int) -> Unit,
    onShare: () -> Unit,
    onOpenSource: () -> Unit,
    onPreviousPuzzle: () -> Unit,
    onNextPuzzle: () -> Unit,
    onNextUnsolvedPuzzle: () -> Unit,
    onOpenArchive: () -> Unit,
    onReplay: () -> Unit,
    onRequestGiveUp: () -> Unit
) {
    val scrollState = rememberScrollState()

    // Always start at the top when opening a new story, replaying, or revealing answers after giving up
    LaunchedEffect(state.puzzle.definition.id, state.roundStartMs) {
        scrollState.scrollTo(0)
    }
    LaunchedEffect(state.gaveUp) {
        if (state.gaveUp) {
            scrollState.animateScrollTo(0)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EditionNavBar(
                currentIndex = state.currentQueueIndex,
                totalCount = state.allPuzzles.size,
                isLiveEdition = state.liveNewsLoaded,
                isInDailyEdition = state.isLiveDailyPuzzle,
                dailyIndex = state.currentEditionIndex.coerceAtLeast(0),
                dailyTotal = state.dailyEdition.size,
                isRefreshing = state.isRefreshingNews,
                onPrevious = onPreviousPuzzle,
                onNext = onNextPuzzle,
                onOpenArchive = onOpenArchive
            )

            RoundProgressStrip(
                puzzle = state.puzzle,
                fixedCount = state.fixedErrorIds.size,
                score = state.scoring.totalScore,
                streak = state.currentStreak,
                falsePositives = state.falsePositives
            )

            FeedbackToastBanner(feedback = state.lastFeedback)

            TokenizedArticleCard(
                puzzle = state.puzzle,
                isDaily = state.isLiveDailyPuzzle,
                phase = state.phase,
                fixedErrorIds = state.fixedErrorIds,
                revealedErrorIds = state.revealedErrorIds,
                selectedErrorId = state.selectedErrorId,
                shakenTokenIndex = state.shakenTokenIndex,
                shakeNonce = state.shakeNonce,
                onTokenTapped = onTokenTapped
            )

            when (state.phase) {
                RoundPhase.PLAYING -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onRequestGiveUp,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, PunctuatahColors.Hairline),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = PunctuatahColors.TextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Give Up & Reveal",
                                color = PunctuatahColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        OutlinedButton(
                            onClick = onNextPuzzle,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, PunctuatahColors.Hairline),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = "Skip Story",
                                color = PunctuatahColors.AccentBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = PunctuatahColors.AccentBlue,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    // Extra bottom breathing room so tapped words near bottom remain visible above the fix dock
                    Spacer(Modifier.height(if (state.selectedError != null) 250.dp else 20.dp))
                }
                RoundPhase.BONUS_CHECK -> {
                    ComprehensionBonusCard(
                        puzzle = state.puzzle,
                        onSelectOption = onSelectBonusOption
                    )
                    Spacer(Modifier.height(24.dp))
                }
                RoundPhase.SUMMARY -> {
                    RoundSummaryCard(
                        puzzle = state.puzzle,
                        scoring = state.scoring,
                        fixedErrorIds = state.fixedErrorIds,
                        revealedErrorIds = state.revealedErrorIds,
                        gaveUp = state.gaveUp,
                        falsePositives = state.falsePositives,
                        bonusCorrect = state.bonusCorrect == true,
                        hardMode = state.hardMode,
                        currentDailyStreak = state.stats.currentStreak,
                        onShare = onShare,
                        onOpenSource = onOpenSource,
                        onNextPuzzle = onNextUnsolvedPuzzle,
                        onReplay = onReplay
                    )
                    Spacer(Modifier.height(24.dp))
                }
            }
        }

        // Anchored floating Tap-to-Fix popover dock
        FixPopoverDock(
            error = state.selectedError,
            hardMode = state.hardMode,
            hardModeInput = state.hardModeInput,
            hardModeWrongAttempt = state.hardModeWrongAttempt,
            onSelectOption = onSelectStandardOption,
            onHardModeInputChange = onHardModeInputChange,
            onSubmitHardMode = onSubmitHardMode,
            onDismiss = onDismissFixSheet,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
