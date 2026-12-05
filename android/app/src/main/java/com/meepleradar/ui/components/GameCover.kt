package com.meepleradar.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.meepleradar.data.remote.BoardGameImageLookup
import com.meepleradar.ui.theme.boardGameColors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun GameCover(
    imageUrl: String?,
    title: String,
    bggId: Int?,
    imageLookup: BoardGameImageLookup,
    modifier: Modifier = Modifier,
    shape: Shape? = null,
) {
    val bgColors = MaterialTheme.boardGameColors
    val state = produceState<CoverState>(
        initialValue = imageUrl?.takeIf(String::isNotBlank)?.let(CoverState::Ready) ?: CoverState.Loading,
        imageUrl,
        title,
        bggId,
        imageLookup,
    ) {
        if (imageUrl.isNullOrBlank()) {
            value = try {
                val found = withTimeoutOrNull(2500L) {
                    imageLookup.findImage(title, bggId)
                }
                found?.let(CoverState::Ready) ?: CoverState.Placeholder
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                CoverState.Placeholder
            }
        } else {
            value = CoverState.Ready(imageUrl)
        }
    }

    val framedModifier = if (shape != null) {
        val borderColor = if (bgColors.isDark) {
            Color.White.copy(alpha = 0.12f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)
        }
        modifier
            .clip(shape)
            .border(width = 1.dp, color = borderColor, shape = shape)
    } else {
        modifier
    }

    Box(
        modifier = framedModifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Crossfade(
            targetState = state.value,
            animationSpec = tween(durationMillis = 220),
            label = "GameCoverCrossfade",
        ) { cover ->
            when (cover) {
                is CoverState.Ready -> AsyncImage(
                    model = cover.url,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                CoverState.Loading -> ShimmerBox(
                    modifier = Modifier.fillMaxSize(),
                    shape = shape ?: RectangleShape,
                )

                CoverState.Placeholder -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    bgColors.cardGradientBottom,
                                ),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MeepleVector,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
                        modifier = Modifier.fillMaxSize(0.42f),
                    )
                }
            }
        }
    }
}

private sealed interface CoverState {
    data class Ready(val url: String) : CoverState
    data object Loading : CoverState
    data object Placeholder : CoverState
}
