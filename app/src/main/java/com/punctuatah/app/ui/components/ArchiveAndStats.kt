package com.punctuatah.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punctuatah.app.data.PlayRecord
import com.punctuatah.app.data.PlayerStats
import com.punctuatah.app.engine.CompiledPuzzle
import com.punctuatah.app.engine.NewsCategory
import com.punctuatah.app.engine.PuzzleCatalog
import com.punctuatah.app.ui.theme.PunctuatahColors
import com.punctuatah.app.ui.theme.badgeColors

@Composable
fun ArchiveScreen(
    dailyEdition: List<CompiledPuzzle>,
    allPuzzles: List<CompiledPuzzle>,
    liveNewsLoaded: Boolean,
    isRefreshingNews: Boolean,
    selectedCategory: NewsCategory?,
    records: Map<String, PlayRecord>,
    onSelectCategory: (NewsCategory?) -> Unit,
    onOpenPuzzle: (String) -> Unit,
    onRefreshNews: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dailyIds = dailyEdition.map { it.definition.id }.toSet()
    val filtered = if (selectedCategory == null) {
        allPuzzles
    } else {
        allPuzzles.filter { it.definition.category == selectedCategory }
    }
    val todayFiltered = filtered.filter { it.definition.id in dailyIds }
    val classicFiltered = filtered.filter { it.definition.id !in dailyIds }
    val listState = rememberLazyListState()

    // Reset archive scroll to top when changing category filter or refreshing live stories
    LaunchedEffect(selectedCategory, dailyEdition.firstOrNull()?.definition?.id) {
        listState.scrollToItem(0)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header with refresh news button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = if (liveNewsLoaded) "Today's Live News" else "Daily Edition",
                    color = PunctuatahColors.TextPrimary,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${dailyEdition.size} stories today · ${allPuzzles.size} total",
                    color = PunctuatahColors.TextSecondary,
                    fontSize = 11.sp
                )
            }
            OutlinedButton(
                onClick = onRefreshNews,
                enabled = !isRefreshingNews,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, PunctuatahColors.Hairline),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                if (isRefreshingNews) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = PunctuatahColors.AccentBlue
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh news",
                        tint = PunctuatahColors.AccentBlue,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isRefreshingNews) "Fetching…" else "Refresh",
                    color = PunctuatahColors.AccentBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Category filter strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterPill(
                label = "All (${allPuzzles.size})",
                selected = selectedCategory == null,
                onClick = { onSelectCategory(null) }
            )
            NewsCategory.entries.forEach { cat ->
                FilterPill(
                    label = cat.label,
                    selected = selectedCategory == cat,
                    onClick = { onSelectCategory(if (selectedCategory == cat) null else cat) }
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (todayFiltered.isNotEmpty()) {
                item(key = "hdr-today") {
                    Text(
                        text = if (liveNewsLoaded) "TODAY'S LIVE EDITION (${todayFiltered.size})" else "TODAY'S EDITION (${todayFiltered.size})",
                        color = PunctuatahColors.AccentBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                    )
                }
                items(todayFiltered, key = { it.definition.id }) { puzzle ->
                    ArchivePuzzleRow(
                        puzzle = puzzle,
                        isDaily = true,
                        isLive = liveNewsLoaded,
                        record = records[puzzle.definition.id],
                        onClick = { onOpenPuzzle(puzzle.definition.id) }
                    )
                }
            }

            if (classicFiltered.isNotEmpty()) {
                item(key = "hdr-classics") {
                    Text(
                        text = "CURATED ARCHIVE (${classicFiltered.size})",
                        color = PunctuatahColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                    )
                }
                items(classicFiltered, key = { it.definition.id }) { puzzle ->
                    ArchivePuzzleRow(
                        puzzle = puzzle,
                        isDaily = false,
                        isLive = false,
                        record = records[puzzle.definition.id],
                        onClick = { onOpenPuzzle(puzzle.definition.id) }
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) PunctuatahColors.BrandBlue else PunctuatahColors.CardSurface,
        border = BorderStroke(
            1.dp,
            if (selected) PunctuatahColors.BrandBlue else PunctuatahColors.Hairline
        )
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else PunctuatahColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun ArchivePuzzleRow(
    puzzle: CompiledPuzzle,
    isDaily: Boolean,
    isLive: Boolean,
    record: PlayRecord?,
    onClick: () -> Unit
) {
    val def = puzzle.definition
    val (catBg, catFg) = def.category.badgeColors()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = PunctuatahColors.CardSurface,
        border = BorderStroke(
            1.dp,
            if (isDaily) PunctuatahColors.AccentBlue.copy(alpha = 0.6f) else PunctuatahColors.HairlineSubtle
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (record != null) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (record != null) "Solved" else "Unsolved",
                tint = if (record != null) PunctuatahColors.FixedGreen else PunctuatahColors.TextMuted,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "#${def.number}",
                        color = PunctuatahColors.TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(catBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = def.category.label.uppercase(),
                            color = catFg,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (isDaily) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (isLive) PunctuatahColors.FixedGreenBg else PunctuatahColors.AccentBlueBg)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isLive) "LIVE" else "TODAY",
                                color = if (isLive) PunctuatahColors.FixedGreen else PunctuatahColors.AccentBlue,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = def.sourceName,
                        color = PunctuatahColors.TextMuted,
                        fontSize = 11.sp
                    )
                }

                Spacer(Modifier.height(5.dp))

                Text(
                    text = def.headline,
                    color = PunctuatahColors.TextPrimary,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${puzzle.errorCount} errors · ${puzzle.wordCount} words",
                        color = PunctuatahColors.TextSecondary,
                        fontSize = 11.sp
                    )
                    if (record != null) {
                        Text(
                            text = "Best: ${record.bestScore} pts",
                            color = PunctuatahColors.FixedGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (record.bonusCorrect) {
                            Icon(
                                imageVector = Icons.Rounded.Psychology,
                                contentDescription = "Bonus earned",
                                tint = PunctuatahColors.BonusPurple,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatsScreen(
    stats: PlayerStats,
    totalAvailablePuzzles: Int,
    hardMode: Boolean,
    onToggleHardMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Your Proofreading Desk",
            color = PunctuatahColors.TextPrimary,
            fontSize = 22.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold
        )

        // 2x2 Stat grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatTile(
                value = "${stats.currentStreak}",
                label = "Current Streak",
                sublabel = "Best: ${stats.bestStreak} days",
                accent = PunctuatahColors.SelectedAmber,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                value = "${stats.storiesRead}",
                label = "Stories Read",
                sublabel = "${stats.totalBestScore} pts · $totalAvailablePuzzles available",
                accent = PunctuatahColors.AccentBlue,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatTile(
                value = "${stats.averageAccuracyPercent}%",
                label = "Fix Accuracy",
                sublabel = "${stats.totalFixes} fixes · ${stats.totalFalsePositives} slips",
                accent = PunctuatahColors.FixedGreen,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                value = "${stats.bonusRatePercent}%",
                label = "Bonus Rate",
                sublabel = "${stats.bonusCorrectCount} takeaways nailed",
                accent = PunctuatahColors.BonusPurple,
                modifier = Modifier.weight(1f)
            )
        }

        // Mode & Settings card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = PunctuatahColors.CardSurface,
            border = BorderStroke(1.dp, PunctuatahColors.Hairline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(PunctuatahColors.SelectedAmberBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Keyboard,
                        contentDescription = null,
                        tint = PunctuatahColors.SelectedAmber,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hard Mode (Type-to-Fix)",
                        color = PunctuatahColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Type exact corrections yourself instead of picking from 3 choices.",
                        color = PunctuatahColors.TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = hardMode,
                    onCheckedChange = onToggleHardMode,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PunctuatahColors.BrandBlue,
                        uncheckedThumbColor = PunctuatahColors.TextSecondary,
                        uncheckedTrackColor = PunctuatahColors.SurfaceMuted
                    )
                )
            }
        }

        // Design philosophy & scoring rules card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = PunctuatahColors.CardSurface,
            border = BorderStroke(1.dp, PunctuatahColors.Hairline)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "SCORING & RULES",
                    color = PunctuatahColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Spacer(Modifier.height(10.dp))
                RuleRow("+100 pts", "Each error spotted and fixed", PunctuatahColors.FixedGreen)
                RuleRow("+25 pts", "Consecutive streak bonus (2+ in a row)", PunctuatahColors.SelectedAmber)
                RuleRow("-25 pts", "False positive tap or wrong fix", PunctuatahColors.ErrorRed)
                RuleRow("+50 pts", "Post-round comprehension bonus", PunctuatahColors.BonusPurple)

                HorizontalDivider(
                    color = PunctuatahColors.HairlineSubtle,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                Text(
                    text = "Comprehension-First Mix (~70/30)",
                    color = PunctuatahColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Roughly 70% of edits require reading for meaning (homophones, subject-verb agreement, tense, and punctuation) and only ~30% are spelling slips — so you retain the story while sharpening your eye.",
                    color = PunctuatahColors.TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun StatTile(
    value: String,
    label: String,
    sublabel: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = PunctuatahColors.CardSurface,
        border = BorderStroke(1.dp, PunctuatahColors.HairlineSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                color = accent,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                color = PunctuatahColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = sublabel,
                color = PunctuatahColors.TextMuted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun RuleRow(points: String, desc: String, accent: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = points,
            color = accent,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(74.dp)
        )
        Text(
            text = desc,
            color = PunctuatahColors.TextBody,
            fontSize = 13.sp
        )
    }
}

@Composable
fun HowToPlayDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PunctuatahColors.SurfaceElevated,
        titleContentColor = PunctuatahColors.TextPrimary,
        textContentColor = PunctuatahColors.TextBody,
        shape = RoundedCornerShape(20.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = PunctuatahColors.AccentBlue,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "How to Play Punctuatah",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "1. Read the news brief carefully for meaning — most errors hide in homophones, grammar agreement, tense, and apostrophes.",
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
                Text(
                    text = "2. Tap any word or punctuation group that looks wrong to choose (or type in Hard Mode) its correction. Avoid tapping clean words (-25 pts).",
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
                Text(
                    text = "3. Chain accurate fixes for +25 streak bonuses, then nail the post-round Comprehension Check (+50 pts) to complete the edition.",
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got it", color = PunctuatahColors.AccentBlue, fontWeight = FontWeight.Bold)
            }
        }
    )
}
