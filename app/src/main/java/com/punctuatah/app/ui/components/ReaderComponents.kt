package com.punctuatah.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.punctuatah.app.engine.CompiledPuzzle
import com.punctuatah.app.engine.RoundPhase
import com.punctuatah.app.engine.ScoringResult
import com.punctuatah.app.engine.TokenSpan
import com.punctuatah.app.engine.VerifiedError
import com.punctuatah.app.ui.FeedbackBanner
import com.punctuatah.app.ui.FeedbackKind
import com.punctuatah.app.ui.theme.PunctuatahColors
import com.punctuatah.app.ui.theme.badgeColors
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun EditionNavBar(
    currentIndex: Int,
    totalCount: Int,
    isLiveEdition: Boolean,
    isInDailyEdition: Boolean,
    dailyIndex: Int,
    dailyTotal: Int,
    isRefreshing: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onOpenArchive: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PunctuatahColors.SurfaceElevated)
            .border(1.dp, PunctuatahColors.Hairline, RoundedCornerShape(14.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onPrevious,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ChevronLeft,
                contentDescription = "Previous story",
                tint = PunctuatahColors.TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenArchive)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (isRefreshing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(12.dp),
                    strokeWidth = 2.dp,
                    color = PunctuatahColors.AccentBlue
                )
            } else if (isLiveEdition && isInDailyEdition) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(PunctuatahColors.FixedGreen)
                )
            }

            val label = when {
                isLiveEdition && isInDailyEdition -> "TODAY'S NEWS · ${dailyIndex + 1} of $dailyTotal"
                isInDailyEdition -> "DAILY EDITION · ${dailyIndex + 1} of $dailyTotal"
                else -> "ARCHIVE · ${currentIndex + 1} of $totalCount"
            }
            Text(
                text = label,
                color = PunctuatahColors.TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(PunctuatahColors.AccentBlueBg)
                .clickable(onClick = onNext)
                .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Next",
                color = PunctuatahColors.AccentBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Next story",
                tint = PunctuatahColors.AccentBlue,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun RoundProgressStrip(
    puzzle: CompiledPuzzle,
    fixedCount: Int,
    score: Int,
    streak: Int,
    falsePositives: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PunctuatahColors.CardSurface)
            .border(1.dp, PunctuatahColors.HairlineSubtle, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Error progress dots
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(puzzle.errorCount) { idx ->
                val filled = idx < fixedCount
                val dotColor by animateColorAsState(
                    targetValue = if (filled) PunctuatahColors.FixedGreen else PunctuatahColors.SurfaceMuted,
                    animationSpec = tween(250),
                    label = "dot"
                )
                Box(
                    modifier = Modifier
                        .size(width = 16.dp, height = 7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = "$fixedCount/${puzzle.errorCount}",
                color = PunctuatahColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Streak & Score
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (streak >= 2) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(PunctuatahColors.SelectedAmberBg)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = PunctuatahColors.SelectedAmber,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "${streak}x",
                        color = PunctuatahColors.SelectedAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (falsePositives > 0) {
                Text(
                    text = "$falsePositives slip${if (falsePositives == 1) "" else "s"}",
                    color = PunctuatahColors.ErrorRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = "$score pts",
                color = PunctuatahColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TokenizedArticleCard(
    puzzle: CompiledPuzzle,
    isDaily: Boolean,
    phase: RoundPhase,
    fixedErrorIds: Set<Int>,
    revealedErrorIds: Set<Int>,
    selectedErrorId: Int?,
    shakenTokenIndex: Int?,
    shakeNonce: Int,
    onTokenTapped: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val def = puzzle.definition
    val (catBg, catFg) = def.category.badgeColors()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = PunctuatahColors.CardSurface,
        border = BorderStroke(1.dp, PunctuatahColors.Hairline)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            // Top editorial metadata row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(catBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = def.category.label.uppercase(),
                            color = catFg,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }
                    if (isDaily) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(PunctuatahColors.AccentBlueBg)
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "DAILY #${def.number}",
                                color = PunctuatahColors.AccentBlue,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                        }
                    } else {
                        Text(
                            text = "#${def.number}",
                            color = PunctuatahColors.TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = def.sourceName,
                    color = PunctuatahColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(12.dp))

            // Headline
            Text(
                text = def.headline,
                color = PunctuatahColors.TextPrimary,
                fontSize = 21.sp,
                lineHeight = 27.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            // Subtle reading prompt
            val subtitle = when (phase) {
                RoundPhase.PLAYING -> {
                    val left = puzzle.errorCount - fixedErrorIds.size
                    "Read for meaning · Tap $left remaining error${if (left == 1) "" else "s"} to fix"
                }
                RoundPhase.BONUS_CHECK -> "Clean edition restored · Answer the takeaway below"
                RoundPhase.SUMMARY -> if (revealedErrorIds.isNotEmpty()) {
                    "Answers revealed · Green = fixed, red = missed · Tap any highlight for notes"
                } else {
                    "Clean edition restored · Tap any green word for its note"
                }
            }
            Text(
                text = subtitle,
                color = when {
                    phase == RoundPhase.PLAYING -> PunctuatahColors.TextMuted
                    revealedErrorIds.isNotEmpty() -> PunctuatahColors.SelectedAmber
                    else -> PunctuatahColors.FixedGreen
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = PunctuatahColors.HairlineSubtle)
            Spacer(Modifier.height(16.dp))

            // Interactive flowing paragraph of word/punctuation spans
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                puzzle.tokens.forEach { token ->
                    val isFixed = token.errorId != null && token.errorId in fixedErrorIds
                    val isRevealed = token.errorId != null && token.errorId in revealedErrorIds
                    val isSelected = token.errorId != null && token.errorId == selectedErrorId && !isFixed && !isRevealed
                    val isShaking = shakenTokenIndex == token.index

                    InteractiveTokenSpan(
                        token = token,
                        isFixed = isFixed,
                        isRevealed = isRevealed,
                        isSelected = isSelected,
                        isShaking = isShaking,
                        shakeNonce = shakeNonce,
                        onClick = { onTokenTapped(token.index) }
                    )
                }
            }
        }
    }
}

@Composable
private fun InteractiveTokenSpan(
    token: TokenSpan,
    isFixed: Boolean,
    isRevealed: Boolean,
    isSelected: Boolean,
    isShaking: Boolean,
    shakeNonce: Int,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val shakeOffset = remember { Animatable(0f) }
    var flashError by remember { mutableStateOf(false) }

    LaunchedEffect(isShaking, shakeNonce) {
        if (isShaking && shakeNonce > 0) {
            flashError = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            val keyframes = listOf(-10f, 10f, -7f, 7f, -3f, 0f)
            for (target in keyframes) {
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 36))
            }
            delay(280)
            flashError = false
        }
    }

    val displayText = if (isFixed || isRevealed) token.cleanText else token.corruptedText

    val bgColor by animateColorAsState(
        targetValue = when {
            flashError || isRevealed -> PunctuatahColors.ErrorRedBg
            isFixed -> PunctuatahColors.FixedGreenBg
            isSelected -> PunctuatahColors.SelectedAmberBg
            else -> Color.Transparent
        },
        animationSpec = tween(180),
        label = "tokBg"
    )

    val textColor by animateColorAsState(
        targetValue = when {
            flashError || isRevealed -> PunctuatahColors.ErrorRed
            isFixed -> PunctuatahColors.FixedGreen
            isSelected -> PunctuatahColors.SelectedAmber
            else -> PunctuatahColors.TextBody
        },
        animationSpec = tween(180),
        label = "tokText"
    )

    val borderColor = when {
        flashError || isRevealed -> PunctuatahColors.ErrorRedBorder
        isFixed -> PunctuatahColors.FixedGreenBorder
        isSelected -> PunctuatahColors.SelectedAmberBorder
        else -> Color.Transparent
    }

    val shape = RoundedCornerShape(6.dp)
    val horizontalPad = if (isFixed || isRevealed || isSelected || flashError) 5.dp else 1.dp

    Box(
        modifier = Modifier
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .clip(shape)
            .background(bgColor)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(1.dp, borderColor, shape)
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = horizontalPad, vertical = 2.dp)
    ) {
        Text(
            text = displayText,
            color = textColor,
            fontSize = 18.sp,
            lineHeight = 26.sp,
            fontWeight = if (isFixed || isRevealed || isSelected) FontWeight.SemiBold else FontWeight.Normal,
            textDecoration = if (isSelected) TextDecoration.Underline else TextDecoration.None
        )
    }
}

@Composable
fun FeedbackToastBanner(
    feedback: FeedbackBanner?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = feedback != null,
        enter = fadeIn(tween(180)) + slideInVertically { -it / 3 },
        exit = fadeOut(tween(150)),
        modifier = modifier
    ) {
        if (feedback != null) {
            val (bg, border, accent, icon) = when (feedback.kind) {
                FeedbackKind.SUCCESS -> Quad(
                    PunctuatahColors.FixedGreenBg,
                    PunctuatahColors.FixedGreenBorder,
                    PunctuatahColors.FixedGreen,
                    Icons.Rounded.CheckCircle
                )
                FeedbackKind.ERROR -> Quad(
                    PunctuatahColors.ErrorRedBg,
                    PunctuatahColors.ErrorRedBorder,
                    PunctuatahColors.ErrorRed,
                    Icons.Rounded.ErrorOutline
                )
                FeedbackKind.INFO -> Quad(
                    PunctuatahColors.AccentBlueBg,
                    PunctuatahColors.Hairline,
                    PunctuatahColors.AccentBlue,
                    Icons.Rounded.Info
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = bg,
                border = BorderStroke(1.dp, border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = feedback.title,
                                color = PunctuatahColors.TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            if (feedback.deltaText != null) {
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = feedback.deltaText,
                                    color = accent,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = feedback.detail,
                            color = PunctuatahColors.TextBody,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun FixPopoverDock(
    error: VerifiedError?,
    hardMode: Boolean,
    hardModeInput: String,
    hardModeWrongAttempt: Boolean,
    onSelectOption: (String) -> Unit,
    onHardModeInputChange: (String) -> Unit,
    onSubmitHardMode: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = error != null,
        enter = slideInVertically { it } + fadeIn(tween(180)),
        exit = slideOutVertically { it } + fadeOut(tween(150)),
        modifier = modifier
    ) {
        if (error != null) {
            val (typeBg, typeFg) = error.errorType.badgeColors()
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(20.dp),
                color = PunctuatahColors.SurfaceElevated,
                border = BorderStroke(1.dp, PunctuatahColors.SelectedAmberBorder),
                shadowElevation = 14.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Fix \"${error.corruptedPhrase}\"",
                                color = PunctuatahColors.SelectedAmber,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (hardMode) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(typeBg)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = error.errorType.label,
                                        color = typeFg,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = PunctuatahColors.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    if (!hardMode) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            error.options.forEach { option ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelectOption(option) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = PunctuatahColors.CardSurface,
                                    border = BorderStroke(1.dp, PunctuatahColors.Hairline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = option,
                                            color = PunctuatahColors.TextPrimary,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = PunctuatahColors.TextMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = hardModeInput,
                                onValueChange = onHardModeInputChange,
                                placeholder = {
                                    Text(
                                        text = "Type correction...",
                                        color = PunctuatahColors.TextMuted
                                    )
                                },
                                isError = hardModeWrongAttempt,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { onSubmitHardMode() }),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = PunctuatahColors.TextPrimary,
                                    unfocusedTextColor = PunctuatahColors.TextPrimary,
                                    focusedBorderColor = PunctuatahColors.AccentBlue,
                                    unfocusedBorderColor = PunctuatahColors.Hairline,
                                    errorBorderColor = PunctuatahColors.ErrorRed,
                                    focusedContainerColor = PunctuatahColors.CardSurface,
                                    unfocusedContainerColor = PunctuatahColors.CardSurface
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = onSubmitHardMode,
                                enabled = hardModeInput.isNotBlank(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PunctuatahColors.BrandBlue,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
                            ) {
                                Text("Fix", fontWeight = FontWeight.Bold)
                            }
                        }
                        if (hardModeWrongAttempt) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Try again — check exact spelling, agreement, or punctuation.",
                                color = PunctuatahColors.ErrorRed,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ComprehensionBonusCard(
    puzzle: CompiledPuzzle,
    onSelectOption: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val question = puzzle.definition.bonusQuestion
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = PunctuatahColors.SurfaceElevated,
        border = BorderStroke(1.dp, PunctuatahColors.BonusPurple.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(PunctuatahColors.BonusPurpleBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Psychology,
                        contentDescription = null,
                        tint = PunctuatahColors.BonusPurple,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = "COMPREHENSION BONUS · +50 PTS",
                        color = PunctuatahColors.BonusPurple,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "All ${puzzle.errorCount} errors fixed! Lock in the takeaway:",
                        color = PunctuatahColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = question.prompt,
                color = PunctuatahColors.TextPrimary,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                question.options.forEachIndexed { idx, option ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectOption(idx) },
                        shape = RoundedCornerShape(12.dp),
                        color = PunctuatahColors.CardSurface,
                        border = BorderStroke(1.dp, PunctuatahColors.Hairline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${('A' + idx)}.",
                                color = PunctuatahColors.BonusPurple,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = option,
                                color = PunctuatahColors.TextBody,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoundSummaryCard(
    puzzle: CompiledPuzzle,
    scoring: ScoringResult,
    fixedErrorIds: Set<Int>,
    revealedErrorIds: Set<Int>,
    gaveUp: Boolean,
    falsePositives: Int,
    bonusCorrect: Boolean,
    hardMode: Boolean,
    currentDailyStreak: Int,
    onShare: () -> Unit,
    onOpenSource: () -> Unit,
    onNextPuzzle: () -> Unit,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val summaryBorder = if (gaveUp) PunctuatahColors.SelectedAmberBorder else PunctuatahColors.FixedGreenBorder
    val summaryAccent = if (gaveUp) PunctuatahColors.SelectedAmber else PunctuatahColors.FixedGreen

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Score & CTA card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = PunctuatahColors.SurfaceElevated,
            border = BorderStroke(1.dp, summaryBorder)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (gaveUp) Icons.Rounded.Flag else Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = summaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when {
                                    gaveUp -> "ANSWERS REVEALED · ${fixedErrorIds.size}/${puzzle.errorCount} FOUND"
                                    hardMode -> "EDITION COMPLETE · HARD MODE"
                                    else -> "EDITION COMPLETE"
                                },
                                color = summaryAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${scoring.totalScore} pts",
                            color = PunctuatahColors.TextPrimary,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    if (currentDailyStreak > 0) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(PunctuatahColors.SelectedAmberBg)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "🔥 $currentDailyStreak",
                                color = PunctuatahColors.SelectedAmber,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "day streak",
                                color = PunctuatahColors.TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Score breakdown row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScorePill(
                        label = "Fixes",
                        value = "+${scoring.basePoints}",
                        accent = PunctuatahColors.FixedGreen,
                        modifier = Modifier.weight(1f)
                    )
                    ScorePill(
                        label = "Streak",
                        value = "+${scoring.streakBonusPoints}",
                        accent = PunctuatahColors.SelectedAmber,
                        modifier = Modifier.weight(1f)
                    )
                    ScorePill(
                        label = "Bonus",
                        value = if (bonusCorrect) "+${scoring.bonusPoints}" else "0",
                        accent = if (bonusCorrect) PunctuatahColors.BonusPurple else PunctuatahColors.TextMuted,
                        modifier = Modifier.weight(1f)
                    )
                    ScorePill(
                        label = "Slips",
                        value = if (falsePositives == 0) "0" else "-${scoring.falsePositivePenalty}",
                        accent = if (falsePositives == 0) PunctuatahColors.FixedGreen else PunctuatahColors.ErrorRed,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Primary action row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onNextPuzzle,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PunctuatahColors.BrandBlue,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 13.dp)
                    ) {
                        Text("Next Story", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = onShare,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PunctuatahColors.Hairline),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share result",
                            tint = PunctuatahColors.TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Share", color = PunctuatahColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenSource,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PunctuatahColors.HairlineSubtle),
                        contentPadding = PaddingValues(vertical = 11.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = PunctuatahColors.AccentBlue,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Read ${puzzle.definition.sourceName}",
                            color = PunctuatahColors.AccentBlue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedButton(
                        onClick = onReplay,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PunctuatahColors.HairlineSubtle),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Replay",
                            tint = PunctuatahColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Editorial Fix Explanations card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = PunctuatahColors.CardSurface,
            border = BorderStroke(1.dp, PunctuatahColors.Hairline)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "PROOFREADING NOTES",
                    color = PunctuatahColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Spacer(Modifier.height(12.dp))
                puzzle.errors.forEachIndexed { idx, err ->
                    val (badgeBg, badgeFg) = err.errorType.badgeColors()
                    if (idx > 0) {
                        HorizontalDivider(
                            color = PunctuatahColors.HairlineSubtle,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                    Column {
                        val wasMissed = err.errorId in revealedErrorIds
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = err.corruptedPhrase,
                                color = PunctuatahColors.ErrorRed,
                                fontSize = 14.sp,
                                textDecoration = TextDecoration.LineThrough
                            )
                            Text(
                                text = "→",
                                color = PunctuatahColors.TextMuted,
                                fontSize = 13.sp
                            )
                            Text(
                                text = err.originalPhrase,
                                color = if (wasMissed) PunctuatahColors.SelectedAmber else PunctuatahColors.FixedGreen,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.weight(1f))
                            if (wasMissed) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(PunctuatahColors.ErrorRedBg)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "MISSED",
                                        color = PunctuatahColors.ErrorRed,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(badgeBg)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = err.errorType.label,
                                    color = badgeFg,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = err.explanation,
                            color = PunctuatahColors.TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GiveUpConfirmDialog(
    remainingCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PunctuatahColors.SurfaceElevated,
        titleContentColor = PunctuatahColors.TextPrimary,
        textContentColor = PunctuatahColors.TextBody,
        shape = RoundedCornerShape(20.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Flag,
                    contentDescription = null,
                    tint = PunctuatahColors.ErrorRed,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Give up on this story?",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )
            }
        },
        text = {
            Text(
                text = "We'll reveal the $remainingCount remaining error${if (remainingCount == 1) "" else "s"} along with proofreading notes. You can replay anytime to earn a full completion.",
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Reveal Answers", color = PunctuatahColors.ErrorRed, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Trying", color = PunctuatahColors.AccentBlue, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
private fun ScorePill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(PunctuatahColors.CardSurface)
            .border(1.dp, PunctuatahColors.HairlineSubtle, RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = accent,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = PunctuatahColors.TextMuted,
            fontSize = 10.sp
        )
    }
}
