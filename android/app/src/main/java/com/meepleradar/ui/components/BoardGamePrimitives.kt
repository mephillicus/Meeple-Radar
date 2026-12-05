package com.meepleradar.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.meepleradar.ui.theme.Violet40
import com.meepleradar.ui.theme.VioletContainerDark
import com.meepleradar.ui.theme.boardGameColors
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BoardGameOrnamentDivider(
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.boardGameColors.goldAccent,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            accentColor.copy(alpha = 0.65f),
                        ),
                    ),
                ),
        )
        Text(
            text = "✦",
            color = accentColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            accentColor.copy(alpha = 0.65f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
    }
}

@Composable
fun BoardGameMedallion(
    borderColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector = MeepleVector,
    iconTint: Color = Color.White,
    badgeBrush: Brush = Brush.verticalGradient(listOf(Violet40, VioletContainerDark)),
    size: Dp = 60.dp,
    iconSize: Dp = 30.dp,
    borderWidth: Dp = 2.5.dp,
) {
    Surface(
        shape = CircleShape,
        shadowElevation = 10.dp,
        border = BorderStroke(borderWidth, borderColor),
        color = Color.Transparent,
        modifier = modifier.size(size),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(badgeBrush),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

@Suppress("unused")
@Composable
fun BoardGameCardFrame(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    accentGlowColor: Color? = null,
    showTopSheen: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val bgColors = MaterialTheme.boardGameColors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "BoardGameCardPressScale",
    )

    val resolvedBorder = borderColor ?: bgColors.cardBorderSubtle
    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .then(clickModifier),
        shape = shape,
        color = Color.Transparent,
        shadowElevation = if (bgColors.isDark) 4.dp else 2.dp,
        border = BorderStroke(borderWidth, resolvedBorder),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(bgColors.cardGradientTop, bgColors.cardGradientBottom),
                    ),
                ),
        ) {
            if (accentGlowColor != null) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(accentGlowColor, Color.Transparent),
                                center = Offset(60f, 0f),
                                radius = 420f,
                            ),
                        ),
                )
            }
            if (showTopSheen) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    bgColors.cardTopSheen,
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
            }
            content()
        }
    }
}

@Composable
fun BoardGameDialogShell(
    animationKey: Any,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isErrorTone: Boolean = false,
    medallionIcon: ImageVector = MeepleVector,
    showCloseButton: Boolean = true,
    maxHeight: Dp = 620.dp,
    headerContent: @Composable ColumnScope.() -> Unit,
    bodyContent: @Composable ColumnScope.(dismissAnimated: ((() -> Unit)?) -> Unit) -> Unit,
    footerContent: (@Composable (dismissAnimated: ((() -> Unit)?) -> Unit) -> Unit)? = null,
) {
    val coroutineScope = rememberCoroutineScope()
    val cardProgress = remember(animationKey) { Animatable(0f) }
    val medallionScale = remember(animationKey) { Animatable(0.55f) }
    var isDismissing by remember(animationKey) { mutableStateOf(false) }

    LaunchedEffect(animationKey) {
        launch {
            cardProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.76f,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
        launch {
            delay(75.milliseconds)
            medallionScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.52f,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
    }

    fun dismissAnimated(afterDismiss: (() -> Unit)? = null) {
        if (isDismissing) return
        isDismissing = true
        coroutineScope.launch {
            launch {
                medallionScale.animateTo(
                    targetValue = 0.78f,
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                )
            }
            cardProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
            )
            onDismiss()
            afterDismiss?.invoke()
        }
    }

    Dialog(
        onDismissRequest = { dismissAnimated() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BoardGameDialogSurface(
            isErrorTone = isErrorTone,
            medallionIcon = medallionIcon,
            showCloseButton = showCloseButton,
            maxHeight = maxHeight,
            enterProgress = cardProgress.value,
            medallionScale = medallionScale.value,
            onCloseClick = { dismissAnimated() },
            headerContent = headerContent,
            bodyContent = { bodyContent { afterDismiss -> dismissAnimated(afterDismiss) } },
            footerContent = footerContent?.let { renderFooter ->
                { renderFooter { afterDismiss -> dismissAnimated(afterDismiss) } }
            },
            modifier = modifier
                .fillMaxWidth(0.93f)
                .widthIn(max = 460.dp),
        )
    }
}

@Composable
internal fun BoardGameDialogSurface(
    isErrorTone: Boolean,
    medallionIcon: ImageVector,
    showCloseButton: Boolean,
    maxHeight: Dp,
    onCloseClick: () -> Unit,
    headerContent: @Composable ColumnScope.() -> Unit,
    bodyContent: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    enterProgress: Float = 1f,
    medallionScale: Float = 1f,
    footerContent: (@Composable () -> Unit)? = null,
) {
    val bgColors = MaterialTheme.boardGameColors
    val primaryColor = MaterialTheme.colorScheme.primary
    val errorColor = MaterialTheme.colorScheme.error

    val frameBorderBrush = bgColors.dialogBorderBrush(
        primaryColor = primaryColor,
        errorColor = if (isErrorTone) errorColor else null,
    )
    val topGlowColor = if (isErrorTone) {
        errorColor.copy(alpha = if (bgColors.isDark) 0.22f else 0.12f)
    } else {
        primaryColor.copy(alpha = if (bgColors.isDark) 0.22f else 0.11f)
    }
    val medallionBorderColor = if (isErrorTone) errorColor else bgColors.goldAccent
    val medallionBrush = if (isErrorTone) {
        Brush.verticalGradient(listOf(errorColor, errorColor.copy(alpha = 0.8f)))
    } else {
        Brush.verticalGradient(listOf(Violet40, VioletContainerDark))
    }

    Box(
        modifier = modifier.graphicsLayer {
            val clamped = enterProgress.coerceIn(0f, 1f)
            val cardScale = 0.88f + 0.12f * enterProgress
            alpha = clamped
            scaleX = cardScale
            scaleY = cardScale
            translationY = (1f - enterProgress) * 56.dp.toPx()
            rotationX = (1f - clamped) * 12f
            cameraDistance = 14f * density
        },
        contentAlignment = Alignment.TopCenter,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 30.dp),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 16.dp,
            border = BorderStroke(1.5.dp, frameBorderBrush),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(128.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(topGlowColor, Color.Transparent),
                            ),
                        ),
                )

                if (showCloseButton) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                        ),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 12.dp, end = 12.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onCloseClick),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Chiudi",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxHeight),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 40.dp, bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        content = headerContent,
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        content = bodyContent,
                    )

                    footerContent?.invoke()
                }
            }
        }

        BoardGameMedallion(
            icon = medallionIcon,
            borderColor = medallionBorderColor,
            badgeBrush = medallionBrush,
            modifier = Modifier.graphicsLayer {
                scaleX = medallionScale
                scaleY = medallionScale
                alpha = enterProgress.coerceIn(0f, 1f)
            },
        )
    }
}

@Suppress("unused")
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
) {
    val bgColors = MaterialTheme.boardGameColors
    val transition = rememberInfiniteTransition(label = "ShimmerTransition")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ShimmerProgress",
    )

    val startX = -300f + progress * 900f
    val brush = Brush.linearGradient(
        colors = listOf(
            bgColors.shimmerBase,
            bgColors.shimmerHighlight,
            bgColors.shimmerBase,
        ),
        start = Offset(startX, 0f),
        end = Offset(startX + 320f, 240f),
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(brush),
    )
}

@Suppress("unused")
@Composable
fun AnimatedFavoriteIconButton(
    isFavorite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 16.dp,
    contentDescription: String = "Preferito",
) {
    val scale = remember { Animatable(1f) }
    var previousFavorite by remember { mutableStateOf(isFavorite) }

    LaunchedEffect(isFavorite) {
        if (isFavorite && !previousFavorite) {
            scale.snapTo(0.75f)
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.38f,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
        previousFavorite = isFavorite
    }

    val tint by animateColorAsState(
        targetValue = if (isFavorite) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = 180),
        label = "FavoriteIconTint",
    )

    IconButton(
        onClick = onToggle,
        modifier = modifier,
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                },
        )
    }
}
