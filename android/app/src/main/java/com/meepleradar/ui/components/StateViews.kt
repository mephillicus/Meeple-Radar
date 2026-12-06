package com.meepleradar.ui.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meepleradar.ui.theme.BggGoldDarkText
import com.meepleradar.ui.theme.BggGoldText
import com.meepleradar.ui.theme.MeepleRadarTheme
import com.meepleradar.ui.theme.Violet40
import com.meepleradar.ui.theme.VioletContainerDark
import com.meepleradar.ui.theme.boardGameColors
import com.meepleradar.ui.theme.tabularNumbers
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val MeepleVector: ImageVector = ImageVector.Builder(
    name = "Meeple",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 512f,
    viewportHeight = 512f,
).run {
    path(
        fill = SolidColor(Color.White),
        stroke = null,
    ) {
        moveTo(256f, 54.99f)
        curveTo(229f, 54.99f, 209.582f, 69.277f, 198.367f, 87.22f)
        curveTo(188.337f, 103.267f, 184.164f, 121.88f, 183.35f, 138.182f)
        curveTo(152.742f, 153.317f, 118.835f, 168.576f, 91.535f, 184.176f)
        curveTo(77.215f, 192.359f, 64.73f, 200.59f, 55.332f, 209.436f)
        curveTo(45.934f, 218.28f, 39f, 228.24f, 39f, 239.99f)
        curveTo(39f, 244.99f, 41.44f, 249.065f, 44.19f, 252.055f)
        curveTo(46.944f, 255.045f, 50.244f, 257.367f, 54.002f, 259.535f)
        curveTo(61.517f, 263.871f, 70.992f, 267.485f, 81.414f, 270.611f)
        curveTo(96.897f, 275.257f, 114.237f, 278.71f, 129.314f, 280.187f)
        curveTo(114.318f, 306.027f, 94.361f, 329.761f, 76.867f, 352.502f)
        curveTo(56.65f, 378.785f, 39f, 403.99f, 39f, 431.99f)
        curveTo(39f, 435.99f, 38.956f, 439.113f, 39.31f, 442.25f)
        curveTo(39.665f, 445.387f, 40.566f, 449.303f, 43.72f, 452.406f)
        curveTo(46.875f, 455.51f, 50.737f, 456.344f, 53.883f, 456.686f)
        curveTo(57.029f, 457.031f, 60.198f, 456.99f, 64.263f, 456.99f)
        horizontalLineTo(175.805f)
        curveTo(183.902f, 456.99f, 189.831f, 457.482f, 195.93f, 453.56f)
        curveTo(202.03f, 449.64f, 204.254f, 444.285f, 208.6f, 436.285f)
        lineTo(208.688f, 436.125f)
        lineTo(208.768f, 435.959f)
        curveTo(218.491f, 416.181f, 230.491f, 396.191f, 235.968f, 389.269f)
        curveTo(238.708f, 385.809f, 241.272f, 383.065f, 243.118f, 381.515f)
        curveTo(243.682f, 381.043f, 243.938f, 380.955f, 244.302f, 380.755f)
        curveTo(244.665f, 380.955f, 244.922f, 381.043f, 245.486f, 381.515f)
        curveTo(247.332f, 383.065f, 249.896f, 385.809f, 252.636f, 389.269f)
        curveTo(258.113f, 396.191f, 264.41f, 405.959f, 270.188f, 415.767f)
        curveTo(281.788f, 435.385f, 291.512f, 455.154f, 291.512f, 455.154f)
        lineTo(291.592f, 455.319f)
        lineTo(291.68f, 455.479f)
        curveTo(296.026f, 463.479f, 298.23f, 468.802f, 304.29f, 472.733f)
        curveTo(303.348f, 476.663f, 309.264f, 476.183f, 317.247f, 476.183f)
        horizontalLineTo(448f)
        curveTo(452f, 476.183f, 455.12f, 476.226f, 458.244f, 475.879f)
        curveTo(461.367f, 475.532f, 465.242f, 474.669f, 468.364f, 471.547f)
        curveTo(471.484f, 468.425f, 472.348f, 464.55f, 472.694f, 461.427f)
        curveTo(473.042f, 458.305f, 473f, 455.183f, 473f, 451.183f)
        curveTo(473f, 423.183f, 455.35f, 397.978f, 435.133f, 371.695f)
        curveTo(417.64f, 348.955f, 397.683f, 325.221f, 382.686f, 299.38f)
        curveTo(397.763f, 297.902f, 415.103f, 294.45f, 430.586f, 289.804f)
        curveTo(441.008f, 286.679f, 450.483f, 283.064f, 457.998f, 278.729f)
        curveTo(461.756f, 276.561f, 465.056f, 274.239f, 467.808f, 271.249f)
        curveTo(470.561f, 268.259f, 473f, 264.184f, 473f, 259.184f)
        curveTo(473f, 247.434f, 466.066f, 237.474f, 456.668f, 228.63f)
        curveTo(447.27f, 219.784f, 434.785f, 211.553f, 420.465f, 203.37f)
        curveTo(393.165f, 187.77f, 359.258f, 172.51f, 328.65f, 157.376f)
        curveTo(327.836f, 141.076f, 323.662f, 122.461f, 313.633f, 106.414f)
        curveTo(302.418f, 88.476f, 283f, 74.19f, 256f, 74.19f)
        close()
    }
    build()
}

val EyeVector: ImageVector = ImageVector.Builder(
    name = "Eye",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).run {
    path(
        fill = SolidColor(Color.White),
        stroke = null,
    ) {
        moveTo(12f, 4.5f)
        curveTo(7f, 4.5f, 2.73f, 7.61f, 1f, 12f)
        curveTo(2.73f, 16.39f, 7f, 19.5f, 12f, 19.5f)
        curveTo(17f, 19.5f, 21.27f, 16.39f, 23f, 12f)
        curveTo(21.27f, 7.61f, 17f, 4.5f, 12f, 4.5f)
        close()
        moveTo(12f, 17f)
        curveTo(9.24f, 17f, 7f, 14.76f, 7f, 12f)
        curveTo(7f, 9.24f, 9.24f, 7f, 12f, 7f)
        curveTo(14.76f, 7f, 17f, 9.24f, 17f, 12f)
        curveTo(17f, 14.76f, 14.76f, 17f, 12f, 17f)
        close()
        moveTo(12f, 9f)
        curveTo(10.34f, 9f, 9f, 10.34f, 9f, 12f)
        curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
        curveTo(13.66f, 15f, 15f, 13.66f, 15f, 12f)
        curveTo(15f, 10.34f, 13.66f, 9f, 12f, 9f)
        close()
    }
    build()
}

val BlockVector: ImageVector = ImageVector.Builder(
    name = "Block",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).run {
    path(
        fill = SolidColor(Color.White),
        stroke = null,
    ) {
        moveTo(12f, 2f)
        curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
        curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
        curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
        curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
        close()
        moveTo(4f, 12f)
        curveTo(4f, 7.58f, 7.58f, 4f, 12f, 4f)
        curveTo(13.85f, 4f, 15.55f, 4.63f, 16.9f, 5.69f)
        lineTo(5.69f, 16.9f)
        curveTo(4.63f, 15.55f, 4f, 13.85f, 4f, 12f)
        close()
        moveTo(12f, 20f)
        curveTo(10.15f, 20f, 8.45f, 19.37f, 7.1f, 18.31f)
        lineTo(18.31f, 7.1f)
        curveTo(19.37f, 8.45f, 20f, 10.15f, 20f, 12f)
        curveTo(20f, 16.42f, 16.42f, 20f, 12f, 20f)
        close()
    }
    build()
}

@Composable
fun CompactSearchBar(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    var isFocused by remember { mutableStateOf(false) }
    val bgColors = MaterialTheme.boardGameColors
    val isActive = isFocused || query.isNotEmpty()
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) {
            bgColors.goldAccent.copy(alpha = 0.85f)
        } else if (query.isNotEmpty()) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.50f)
        } else {
            bgColors.cardBorderSubtle
        },
        animationSpec = tween(durationMillis = 180),
        label = "SearchBarBorder",
    )
    val containerColor by animateColorAsState(
        targetValue = if (isFocused) bgColors.cardGradientTop else bgColors.topBarInsetFieldBg,
        animationSpec = tween(durationMillis = 180),
        label = "SearchBarContainer",
    )
    val iconTint by animateColorAsState(
        targetValue = if (isActive) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = 180),
        label = "SearchIconTint",
    )
    val elevation by animateDpAsState(
        targetValue = if (isFocused) 4.dp else 0.dp,
        animationSpec = tween(durationMillis = 180),
        label = "SearchBarElevation",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(13.dp),
            border = BorderStroke(if (isFocused) 1.5.dp else 1.dp, borderColor),
            color = containerColor,
            shadowElevation = elevation,
            modifier = Modifier
                .weight(1f)
                .height(40.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Cerca",
                    modifier = Modifier.size(16.dp),
                    tint = iconTint,
                )

                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { isFocused = it.isFocused },
                    decorationBox = { innerTextField ->
                        if (query.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    },
                )

                AnimatedVisibility(
                    visible = query.isNotEmpty(),
                    enter = fadeIn(tween(150)) + scaleIn(tween(150), initialScale = 0.75f),
                    exit = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.75f),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .clickable(
                                onClickLabel = "Cancella",
                                role = Role.Button,
                            ) { onQueryChange("") },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Cancella",
                                modifier = Modifier.size(13.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        trailingContent?.invoke()
    }
}

val ScreenContentInsets: WindowInsets
    @Composable get() = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)

private val BOARDGAME_LOADING_PHRASES = listOf(
    "Lancio i dadi…",
    "Preparo la plancia…",
    "Mescolo le carte…",
    "Sposto i meeple…",
)

private val DICE_ROLL_SEQUENCE = listOf(6, 3, 5, 2, 4, 1)

@Composable
fun LoadingView(
    modifier: Modifier = Modifier,
    message: String? = null,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val goldAccent = if (isDark) BggGoldDarkText else BggGoldText
    val primaryColor = MaterialTheme.colorScheme.primary

    var phraseIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(message) {
        if (message == null) {
            while (true) {
                delay(1800.milliseconds)
                phraseIndex = (phraseIndex + 1) % BOARDGAME_LOADING_PHRASES.size
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            border = BorderStroke(
                width = 1.25.dp,
                brush = Brush.linearGradient(
                    listOf(
                        goldAccent.copy(alpha = if (isDark) 0.7f else 0.6f),
                        primaryColor.copy(alpha = if (isDark) 0.75f else 0.55f),
                        goldAccent.copy(alpha = if (isDark) 0.6f else 0.5f),
                    ),
                ),
            ),
        ) {
            Box(
                modifier = Modifier.background(
                    Brush.verticalGradient(
                        listOf(
                            primaryColor.copy(alpha = if (isDark) 0.16f else 0.08f),
                            Color.Transparent,
                        ),
                    ),
                ),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 36.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    BoardGameDiceLoader(goldAccent = goldAccent)

                    Spacer(Modifier.height(14.dp))

                    val activePhrase = message ?: BOARDGAME_LOADING_PHRASES[phraseIndex]
                    AnimatedContent(
                        targetState = activePhrase,
                        transitionSpec = {
                            (slideInVertically(tween(240)) { it / 2 } + fadeIn(tween(220))) togetherWith
                                (slideOutVertically(tween(200)) { -it / 2 } + fadeOut(tween(180)))
                        },
                        label = "LoadingPhrase",
                    ) { phrase ->
                        Text(
                            text = phrase,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "✦  Meeple Radar  ✦",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                        ),
                        color = goldAccent.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardGameDiceLoader(
    goldAccent: Color,
    modifier: Modifier = Modifier,
) {
    val jumpProgress = remember { Animatable(0f) } // 0 = a terra, 1 = apice del salto
    val rotation = remember { Animatable(0f) }
    val squashX = remember { Animatable(1f) }
    val squashY = remember { Animatable(1f) }
    var rollStep by remember { mutableIntStateOf(0) }
    val currentFace = DICE_ROLL_SEQUENCE[rollStep % DICE_ROLL_SEQUENCE.size]

    LaunchedEffect(Unit) {
        while (true) {
            // Slancio e salto verso l'alto con rotazione di 90°
            val nextRotation = rotation.value + 90f
            val liftJob = launch {
                jumpProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
                )
            }
            val spinJob = launch {
                rotation.animateTo(
                    targetValue = nextRotation,
                    animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
                )
            }
            launch {
                squashX.animateTo(0.92f, tween(160))
            }
            launch {
                squashY.animateTo(1.08f, tween(160))
            }
            liftJob.join()

            // A mezz'aria il dado cambia faccia
            rollStep = (rollStep + 1) % DICE_ROLL_SEQUENCE.size

            // Ricaduta elastica sul tavolo
            val fallJob = launch {
                jumpProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.48f,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
            }
            launch {
                delay(140.milliseconds)
                squashX.animateTo(1.10f, tween(80))
                squashX.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
            }
            launch {
                delay(140.milliseconds)
                squashY.animateTo(0.90f, tween(80))
                squashY.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
            }
            fallJob.join()
            spinJob.join()

            // Breve pausa sul tavolo per leggere il numero uscito
            delay(280.milliseconds)
        }
    }

    val shadowColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f)

    Box(
        modifier = modifier.size(width = 96.dp, height = 92.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // Ombra ovale sul tavolo che si rimpicciolisce quando il dado salta
        Canvas(
            modifier = Modifier
                .padding(bottom = 4.dp)
                .size(width = 52.dp, height = 12.dp),
        ) {
            val scale = 1f - 0.42f * jumpProgress.value.coerceIn(0f, 1f)
            val ovalWidth = size.width * scale
            val ovalHeight = size.height * scale
            drawOval(
                color = shadowColor.copy(alpha = shadowColor.alpha * scale),
                topLeft = Offset((size.width - ovalWidth) / 2f, (size.height - ovalHeight) / 2f),
                size = Size(ovalWidth, ovalHeight),
            )
        }

        // Dado d6 vero e proprio
        Canvas(
            modifier = Modifier
                .padding(bottom = 12.dp)
                .size(56.dp)
                .graphicsLayer {
                    translationY = -jumpProgress.value * 26.dp.toPx()
                    rotationZ = rotation.value
                    scaleX = squashX.value
                    scaleY = squashY.value
                },
        ) {
            val corner = 13.dp.toPx()
            val strokeW = 2.2.dp.toPx()

            // Corpo del dado sfumato viola
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Violet40, VioletContainerDark),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                ),
                cornerRadius = CornerRadius(corner, corner),
            )

            // Riflesso morbido in alto a sinistra per volume 3D
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.Transparent,
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width * 0.65f, size.height * 0.65f),
                ),
                cornerRadius = CornerRadius(corner, corner),
            )

            // Bordo dorato BGG
            drawRoundRect(
                color = goldAccent,
                topLeft = Offset(strokeW / 2f, strokeW / 2f),
                size = Size(size.width - strokeW, size.height - strokeW),
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(width = strokeW),
            )

            // Pallini (pips) per facce 1..6
            val isGoldFace = currentFace == 1 || currentFace == 6
            val pipColor = if (isGoldFace) BggGoldDarkText else Color.White
            val pipRadius = if (currentFace == 1) size.minDimension * 0.115f else size.minDimension * 0.082f
            val lo = size.minDimension * 0.28f
            val mid = size.minDimension * 0.50f
            val hi = size.minDimension * 0.72f

            val pips = when (currentFace) {
                1 -> listOf(Offset(mid, mid))
                2 -> listOf(Offset(lo, lo), Offset(hi, hi))
                3 -> listOf(Offset(lo, lo), Offset(mid, mid), Offset(hi, hi))
                4 -> listOf(Offset(lo, lo), Offset(hi, lo), Offset(lo, hi), Offset(hi, hi))
                5 -> listOf(Offset(lo, lo), Offset(hi, lo), Offset(mid, mid), Offset(lo, hi), Offset(hi, hi))
                else -> listOf(
                    Offset(lo, lo),
                    Offset(hi, lo),
                    Offset(lo, mid),
                    Offset(hi, mid),
                    Offset(lo, hi),
                    Offset(hi, hi),
                )
            }

            pips.forEach { center ->
                drawCircle(
                    color = pipColor,
                    radius = pipRadius,
                    center = center,
                )
            }
        }
    }
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val bgColors = MaterialTheme.boardGameColors
    val errorColor = MaterialTheme.colorScheme.error

    Box(
        modifier = modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoardGameCardFrame(
            shape = RoundedCornerShape(24.dp),
            borderColor = errorColor.copy(alpha = if (bgColors.isDark) 0.55f else 0.45f),
            accentGlowColor = errorColor.copy(alpha = if (bgColors.isDark) 0.16f else 0.09f),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 26.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BoardGameMedallion(
                    icon = Icons.Filled.Info,
                    borderColor = errorColor,
                    badgeBrush = Brush.verticalGradient(
                        listOf(errorColor, errorColor.copy(alpha = 0.78f)),
                    ),
                    size = 56.dp,
                    iconSize = 26.dp,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "✦ Qualcosa è andato storto",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = errorColor,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(14.dp))
                BoardGameOrnamentDivider(accentColor = errorColor.copy(alpha = 0.75f))
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Riprova")
                }
            }
        }
    }
}

@Composable
fun EmptyView(message: String, modifier: Modifier = Modifier) {
    val bgColors = MaterialTheme.boardGameColors
    Box(
        modifier = modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoardGameCardFrame(
            shape = RoundedCornerShape(24.dp),
            accentGlowColor = bgColors.heroGlowPrimary,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                BoardGameMedallion(
                    icon = Icons.Filled.Search,
                    borderColor = bgColors.goldAccent,
                    size = 56.dp,
                    iconSize = 26.dp,
                )
                Spacer(Modifier.height(14.dp))
                BoardGameOrnamentDivider()
                Spacer(Modifier.height(12.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
fun BoardGameTopBarPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val bgColors = MaterialTheme.boardGameColors
    val shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = Color.Transparent,
        shadowElevation = if (bgColors.isDark) 6.dp else 3.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(bgColors.cardGradientTop, bgColors.cardGradientBottom),
                    ),
                ),
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(bgColors.heroGlowPrimary, Color.Transparent),
                            center = Offset(70f, 10f),
                            radius = 520f,
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                bgColors.heroGlowGold.copy(alpha = if (bgColors.isDark) 0.14f else 0.10f),
                                Color.Transparent,
                            ),
                            center = Offset(900f, 0f),
                            radius = 440f,
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                content = content,
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                                bgColors.goldAccent.copy(alpha = 0.78f),
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun ScreenHeader(
    title: String,
    onRefresh: () -> Unit,
    subtitle: String = "MEEPLE RADAR",
    timestampText: String? = null,
    countBadge: Int? = null,
    titleContent: @Composable (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val bgColors = MaterialTheme.boardGameColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "✦ $subtitle",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = bgColors.goldAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (titleContent != null) {
                titleContent()
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (countBadge != null) {
                        HeaderCountPill(count = countBadge)
                    }
                }
            }
            if (timestampText != null) {
                Text(
                    text = timestampText,
                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            trailingContent?.invoke()
        }
    }
}

@Composable
fun HeaderCountPill(
    count: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
        ),
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun HeaderActionCapsule(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    height: Dp = 34.dp,
    content: @Composable RowScope.() -> Unit,
) {
    val bgColors = MaterialTheme.boardGameColors
    val containerColor by animateColorAsState(
        targetValue = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            bgColors.topBarPillBg.copy(alpha = if (bgColors.isDark) 0.92f else 0.96f)
        },
        animationSpec = tween(durationMillis = 180),
        label = "HeaderActionCapsuleBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (highlighted) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        } else {
            bgColors.cardBorderSubtle
        },
        animationSpec = tween(durationMillis = 180),
        label = "HeaderActionCapsuleBorder",
    )

    Surface(
        shape = RoundedCornerShape(if (height >= 38.dp) 13.dp else 12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .height(height)
            .defaultMinSize(minWidth = height),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
            content = content,
        )
    }
}

@Composable
fun EnglishFilterPill(
    hideEnglish: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColors = MaterialTheme.boardGameColors
    val containerColor by animateColorAsState(
        targetValue = if (hideEnglish) {
            MaterialTheme.colorScheme.primary
        } else {
            bgColors.topBarPillBg.copy(alpha = if (bgColors.isDark) 0.92f else 0.96f)
        },
        animationSpec = tween(durationMillis = 180),
        label = "EnglishPillBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (hideEnglish) {
            MaterialTheme.colorScheme.primary
        } else {
            bgColors.cardBorderSubtle
        },
        animationSpec = tween(durationMillis = 180),
        label = "EnglishPillBorder",
    )
    val textColor by animateColorAsState(
        targetValue = if (hideEnglish) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = 180),
        label = "EnglishPillText",
    )

    Surface(
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .height(34.dp)
            .clip(CircleShape)
            .clickable(onClick = onToggle),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 9.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "EN",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1,
                softWrap = false,
                textDecoration = if (hideEnglish) TextDecoration.LineThrough else TextDecoration.None,
                color = textColor,
            )
        }
    }
}

@Composable
fun UnseenFilterPill(
    unseenCount: Int,
    hideSeen: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColors = MaterialTheme.boardGameColors
    val containerColor by animateColorAsState(
        targetValue = if (hideSeen) {
            MaterialTheme.colorScheme.primary
        } else {
            bgColors.topBarPillBg.copy(alpha = if (bgColors.isDark) 0.92f else 0.96f)
        },
        animationSpec = tween(durationMillis = 180),
        label = "UnseenPillBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (hideSeen) {
            MaterialTheme.colorScheme.primary
        } else if (unseenCount > 0) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        } else {
            bgColors.cardBorderSubtle
        },
        animationSpec = tween(durationMillis = 180),
        label = "UnseenPillBorder",
    )
    val dotColor by animateColorAsState(
        targetValue = when {
            hideSeen -> MaterialTheme.colorScheme.onPrimary
            unseenCount > 0 -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        },
        animationSpec = tween(durationMillis = 180),
        label = "UnseenPillDot",
    )
    val textColor by animateColorAsState(
        targetValue = when {
            hideSeen -> MaterialTheme.colorScheme.onPrimary
            unseenCount > 0 -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = 180),
        label = "UnseenPillText",
    )

    Surface(
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .height(34.dp)
            .clip(CircleShape)
            .clickable(onClick = onToggle),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = dotColor,
                modifier = Modifier.size(7.dp),
            ) {}
            Text(
                text = unseenCount.toString(),
                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1,
                softWrap = false,
                color = textColor,
            )
        }
    }
}

@Composable
fun MarkAllSeenButton(
    unseenCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColors = MaterialTheme.boardGameColors
    Surface(
        shape = CircleShape,
        color = bgColors.topBarPillBg.copy(alpha = if (bgColors.isDark) 0.92f else 0.96f),
        border = BorderStroke(1.dp, bgColors.cardBorderSubtle),
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = EyeVector,
                contentDescription = "Segna tutti come già visti",
                tint = if (unseenCount > 0) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                },
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
fun MarkAllSeenConfirmDialog(
    unseenCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val bgColors = MaterialTheme.boardGameColors
    BoardGameDialogShell(
        animationKey = unseenCount,
        onDismiss = onDismiss,
        medallionIcon = EyeVector,
        headerContent = {
            Text(
                text = "✦ STATO LETTURA",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = bgColors.goldAccent,
            )
            Text(
                text = if (unseenCount > 0) "Segna tutti come già visti" else "Tutti già visti",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        },
        bodyContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BoardGameOrnamentDivider()
                Text(
                    text = when {
                        unseenCount == 1 -> "Vuoi segnare 1 gioco non ancora visualizzato come già visto?"
                        unseenCount > 1 -> "Vuoi segnare tutti i $unseenCount giochi non ancora visualizzati come già visti?"
                        else -> "Tutti i giochi presenti in questa lista risultano già visti."
                    },
                    style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        },
        footerContent = { dismissAnimated ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (unseenCount > 0) {
                    OutlinedButton(
                        onClick = { dismissAnimated(null) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Annulla")
                    }
                    Button(
                        onClick = { dismissAnimated(onConfirm) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Segna visti")
                    }
                } else {
                    Button(
                        onClick = { dismissAnimated(null) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("OK")
                    }
                }
            }
        },
    )
}

@Composable
fun HideFilterChipsSection(
    hideUndated: Boolean,
    hidePriceless: Boolean,
    hideSeen: Boolean,
    hideEnglish: Boolean = false,
    onlyDiscounted: Boolean = false,
    onToggleUndated: () -> Unit,
    onTogglePriceless: () -> Unit,
    onToggleSeen: () -> Unit,
    onToggleEnglish: (() -> Unit)? = null,
    onToggleDiscounted: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "Filtri e Nascondi",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )

        val options = buildList {
            if (onToggleDiscounted != null) {
                add(Triple("🏷️ Sconto", onlyDiscounted, onToggleDiscounted))
            }
            add(Triple("🚫📅 Data", hideUndated, onToggleUndated))
            add(Triple("🚫€ Prezzo", hidePriceless, onTogglePriceless))
            add(Triple("🚫👁 Visti", hideSeen, onToggleSeen))
            if (onToggleEnglish != null) {
                add(Triple("🚫EN", hideEnglish, onToggleEnglish))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEach { (label, selected, onClick) ->
                CompactTogglePill(
                    label = label,
                    selected = selected,
                    onClick = onClick,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
internal fun CompactTogglePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingDotColor: Color? = null,
    showCheckWhenSelected: Boolean = false,
) {
    val bgColors = MaterialTheme.boardGameColors
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        animationSpec = tween(durationMillis = 160),
        label = "CompactToggleBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
        } else {
            bgColors.cardBorderSubtle
        },
        animationSpec = tween(durationMillis = 160),
        label = "CompactToggleBorder",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = 160),
        label = "CompactToggleText",
    )

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .height(29.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingDotColor != null) {
                Surface(
                    shape = CircleShape,
                    color = leadingDotColor,
                    modifier = Modifier.size(6.dp),
                ) {}
                Spacer(Modifier.width(4.dp))
            } else if (showCheckWhenSelected && selected) {
                Text(
                    text = "✓ ",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                softWrap = false,
            )
        }
    }
}

val NewsIconVector: ImageVector = ImageVector.Builder(
    name = "NewsIcon",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 512f,
    viewportHeight = 512f,
).run {
    path(
        fill = SolidColor(Color.White),
        stroke = SolidColor(Color(0xFFE2E8F0)),
        strokeLineWidth = 8f,
    ) {
        moveTo(80f, 16f)
        horizontalLineTo(432f)
        arcTo(64f, 64f, 0f, false, true, 496f, 80f)
        verticalLineTo(432f)
        arcTo(64f, 64f, 0f, false, true, 432f, 496f)
        horizontalLineTo(80f)
        arcTo(64f, 64f, 0f, false, true, 16f, 432f)
        verticalLineTo(80f)
        arcTo(64f, 64f, 0f, false, true, 80f, 16f)
        close()
    }
    path(
        fill = SolidColor(Color(0xFFB06543)),
    ) {
        moveTo(44f, 289f)
        horizontalLineTo(104f)
        verticalLineTo(356f)
        arcTo(14f, 14f, 0f, false, true, 90f, 370f)
        horizontalLineTo(58f)
        arcTo(14f, 14f, 0f, false, true, 44f, 356f)
        close()
        moveTo(408f, 289f)
        horizontalLineTo(468f)
        verticalLineTo(356f)
        arcTo(14f, 14f, 0f, false, true, 454f, 370f)
        horizontalLineTo(422f)
        arcTo(14f, 14f, 0f, false, true, 408f, 356f)
        close()
    }
    path(
        fill = SolidColor(Color(0xFFE28965)),
    ) {
        moveTo(164f, 260f)
        horizontalLineTo(348f)
        arcTo(14f, 14f, 0f, false, true, 362f, 274f)
        verticalLineTo(274f)
        arcTo(14f, 14f, 0f, false, true, 348f, 288f)
        horizontalLineTo(164f)
        arcTo(14f, 14f, 0f, false, true, 150f, 274f)
        verticalLineTo(274f)
        arcTo(14f, 14f, 0f, false, true, 164f, 260f)
        close()
    }
    path(
        fill = SolidColor(Color(0xFFEF4444)),
    ) {
        moveTo(125f, 170f)
        curveTo(125f, 170f, 80f, 175f, 65f, 220f)
        verticalLineTo(270f)
        curveTo(95f, 275f, 125f, 270f, 135f, 255f)
        close()
    }
    path(
        fill = SolidColor(Color(0xFFFACC15)),
    ) {
        moveTo(390f, 175f)
        curveTo(390f, 175f, 435f, 178f, 448f, 220f)
        verticalLineTo(290f)
        curveTo(420f, 295f, 390f, 290f, 380f, 275f)
        close()
    }
    path(
        fill = SolidColor(Color(0xFFE11D48)),
    ) {
        moveTo(160f, 220f)
        horizontalLineTo(180f)
        lineTo(210f, 270f)
        verticalLineTo(220f)
        horizontalLineTo(225f)
        verticalLineTo(285f)
        horizontalLineTo(205f)
        lineTo(175f, 235f)
        verticalLineTo(285f)
        horizontalLineTo(160f)
        close()
    }
    build()
}

@Composable
fun SettingsOrAlertsIconButton(
    unreadAlertCount: Int,
    hasActiveFilters: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasAlerts = unreadAlertCount > 0
    IconButton(
        onClick = onClick,
        modifier = modifier.size(30.dp),
    ) {
        if (hasAlerts) {
            val transition = rememberInfiniteTransition(label = "alertBellSwing")
            val angleState = transition.animateFloat(
                initialValue = 0f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = keyframes {
                        durationMillis = 2200
                        0f at 0
                        18f at 110
                        (-16f) at 220
                        12f at 330
                        (-8f) at 440
                        4f at 530
                        0f at 620
                        0f at 2200
                    },
                    repeatMode = RepeatMode.Restart,
                ),
                label = "alertBellAngle",
            )

            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = if (unreadAlertCount == 1) {
                        "1 avviso non letto"
                    } else {
                        "$unreadAlertCount avvisi non letti"
                    },
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer {
                            rotationZ = angleState.value
                            transformOrigin = TransformOrigin(0.5f, 0.15f)
                        },
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .size(6.dp)
                        .align(Alignment.TopEnd),
                ) {}
            }
        } else {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = "Filtri",
                tint = if (hasActiveFilters) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(15.dp),
            )
        }
    }
}

@Preview(name = "Header Controls — Light", showBackground = true)
@Preview(
    name = "Header Controls — Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun HeaderControlsPreview() {
    MeepleRadarTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UnseenFilterPill(unseenCount = 12, hideSeen = false, onToggle = {})
                    UnseenFilterPill(unseenCount = 12, hideSeen = true, onToggle = {})
                    MarkAllSeenButton(unseenCount = 12, onClick = {})
                    SettingsOrAlertsIconButton(unreadAlertCount = 0, hasActiveFilters = false, onClick = {})
                    SettingsOrAlertsIconButton(unreadAlertCount = 2, hasActiveFilters = false, onClick = {})
                }
                CompactSearchBar(
                    query = "",
                    placeholder = "Cerca nella lista...",
                    onQueryChange = {},
                    trailingContent = {
                        HeaderActionCapsule(height = 40.dp) {
                            SettingsOrAlertsIconButton(
                                unreadAlertCount = 0,
                                hasActiveFilters = false,
                                onClick = {},
                            )
                        }
                    },
                )
            }
        }
    }
}
