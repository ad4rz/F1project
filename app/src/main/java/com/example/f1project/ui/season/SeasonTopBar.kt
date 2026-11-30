package com.example.f1project.ui.season

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.f1project.R
import com.example.f1project.ui.theme.F1Dimens
import com.example.f1project.ui.theme.LocalF1WindowSize
import com.example.f1project.ui.theme.screenPaddingH

@Composable
fun SeasonTopBar(
    selectedSeason: String,
    availableSeasons: List<String>,
    onSeasonSelected: (String) -> Unit,
    title: String
) {
    var expanded by remember { mutableStateOf(false) }
    val description = stringResource(R.string.season_choice, selectedSeason)
    Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.widthIn(max = F1Dimens.maxContentWidth).fillMaxWidth()
            .heightIn(min = 64.dp).padding(horizontal = LocalF1WindowSize.current.screenPaddingH, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
            Box {
                OutlinedButton(onClick = { expanded = true }, shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = description },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                    Text(selectedSeason, style = MaterialTheme.typography.titleMedium)
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    availableSeasons.forEach { season ->
                        DropdownMenuItem(text = { Text(season) },
                            trailingIcon = if (season == selectedSeason) {
                                { Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary) }
                            } else null,
                            onClick = {
                                expanded = false
                                if (season != selectedSeason) onSeasonSelected(season)
                            })
                    }
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}
