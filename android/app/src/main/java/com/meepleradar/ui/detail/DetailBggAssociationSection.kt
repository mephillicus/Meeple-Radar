package com.meepleradar.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.meepleradar.data.remote.BoardGameDetails
import com.meepleradar.ui.components.BoardGameCardFrame
import com.meepleradar.ui.components.BoardGameOrnamentDivider
import com.meepleradar.ui.components.ShimmerBox
import com.meepleradar.ui.theme.boardGameColors
import com.meepleradar.ui.theme.tabularNumbers

@Composable
internal fun BggAssociationCard(
    content: DetailUiState.Content,
    onSearch: (String) -> Unit,
    onSelect: (BoardGameDetails) -> Unit,
    onSaveToDb: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }

    BoardGameCardFrame(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "✦ Associazione BoardGameGeek",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Text(
                text = "Questo gioco non è ancora associato a BoardGameGeek.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Text(
                text = "Cerca il gioco su BGG per associarlo.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            BggInlineSearchRow(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                enabled = searchQuery.isNotBlank() && !content.isSearchingBgg,
                onSearch = { onSearch(searchQuery) },
            )

            content.bggSearchError?.let { error ->
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            if (content.isSearchingBgg) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Ricerca su BoardGameGeek…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    repeat(2) {
                        ShimmerBox(
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                        )
                    }
                }
            }

            if (content.bggCandidates.isNotEmpty()) {
                BoardGameOrnamentDivider()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Corrispondenze trovate:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    content.bggCandidates.forEach { candidate ->
                        val name = candidate.primaryName
                            ?: candidate.alternateNames.firstOrNull()
                            ?: "Gioco BGG"
                        BoardGameCardFrame(
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = buildString {
                                        append("BGG #${candidate.bggId}")
                                        candidate.yearPublished?.let { append(" ($it)") }
                                    },
                                    style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Button(
                                    onClick = { onSelect(candidate) },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("Seleziona")
                                }
                            }
                        }
                    }
                }
            }

            content.detailsError?.let { error ->
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Button(
                onClick = onSaveToDb,
                enabled = content.boardGameDetails != null && !content.isSavingToDb,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (content.isSavingToDb) {
                    Text("Salvataggio in corso…")
                } else {
                    Text("Salva associazione")
                }
            }
        }
    }
}

@Composable
internal fun BggCandidateSelector(
    candidates: List<BoardGameDetails>,
    isLoading: Boolean,
    error: String?,
    isSearching: Boolean,
    searchError: String?,
    onSelect: (BoardGameDetails) -> Unit,
    onSearch: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    if (error != null) {
        Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    }
    BggInlineSearchRow(
        query = searchQuery,
        onQueryChange = { searchQuery = it },
        enabled = searchQuery.isNotBlank() && !isSearching,
        onSearch = { onSearch(searchQuery) },
    )
    if (searchError != null) {
        Text(searchError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    }
    when {
        isSearching -> Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                "Ricerca su BoardGameGeek…",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ShimmerBox(
                modifier = Modifier.fillMaxWidth().height(36.dp),
                shape = RoundedCornerShape(10.dp),
            )
        }
        isLoading -> Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                "Ricerca corrispondenze BGG…",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ShimmerBox(
                modifier = Modifier.fillMaxWidth().height(36.dp),
                shape = RoundedCornerShape(10.dp),
            )
        }
        candidates.isNotEmpty() -> Box {
            Button(onClick = { expanded = true }) {
                Text("Seleziona corrispondenza BGG")
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 56.dp * 8),
            ) {
                candidates.forEach { candidate ->
                    val name = candidate.primaryName
                        ?: candidate.alternateNames.firstOrNull()
                        ?: "Gioco BGG"
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = buildString {
                                    append(name)
                                    candidate.yearPublished?.let { append(" ($it)") }
                                    append(" · BGG #${candidate.bggId}")
                                },
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        onClick = {
                            expanded = false
                            onSelect(candidate)
                        },
                    )
                }
            }
        }
        !isLoading && error == null -> Text(
            "Nessuna corrispondenza BGG vicina trovata.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BggInlineSearchRow(
    query: String,
    onQueryChange: (String) -> Unit,
    enabled: Boolean,
    onSearch: () -> Unit,
) {
    val bgColors = MaterialTheme.boardGameColors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            modifier = Modifier.weight(1f).height(40.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
                1.dp,
                if (query.isNotEmpty()) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else bgColors.cardBorderSubtle,
            ),
            color = bgColors.cardGradientTop,
        ) {
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                textStyle = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                singleLine = true,
                decorationBox = { innerTextField ->
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Cerca su BGG...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                maxLines = 1,
                            )
                        }
                        innerTextField()
                    }
                },
            )
        }
        Button(
            onClick = onSearch,
            enabled = enabled,
            shape = CircleShape,
        ) {
            Text("Cerca")
        }
    }
}
