package com.example.f1project.ui.results

import com.example.f1project.R
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.example.f1project.ui.label
import com.example.f1project.domain.model.DomainRace
import com.example.f1project.domain.SessionKind
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.f1project.F1App
import com.example.f1project.ui.theme.ScreenNotice
import com.example.f1project.ui.season.SeasonTopBar
import com.example.f1project.ui.season.SeasonViewModel
import com.example.f1project.ui.theme.F1Dimens
import com.example.f1project.ui.theme.RefreshableScreen
import com.example.f1project.ui.theme.rememberResponsiveContentPadding


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsListScreen(
    seasonViewModel: SeasonViewModel,
    onSessionClick: (season: String, round: String, sessionType: String, location: String, date: String?) -> Unit,
    viewModel: ResultsListViewModel = viewModel(
        factory = ResultsListViewModel.factory(
            (LocalContext.current.applicationContext as F1App).repository
        )
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedSeason by seasonViewModel.selectedSeason.collectAsStateWithLifecycle()
    var expandedRaceRound by rememberSaveable(selectedSeason) { mutableStateOf<Int?>(null) }
    LaunchedEffect(selectedSeason) { viewModel.loadSeason(selectedSeason) }

    Scaffold(
        topBar = {
            SeasonTopBar(
                selectedSeason = selectedSeason,
                availableSeasons = seasonViewModel.availableSeasons,
                onSeasonSelected = { seasonViewModel.selectSeason(it) },
                title = stringResource(R.string.nav_results)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        RefreshableScreen(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.refresh(selectedSeason) },
            modifier = Modifier
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            val error = uiState.error
            when {
                uiState.isLoading && uiState.finishedRaces.isEmpty() -> CircularProgressIndicator()
                uiState.finishedRaces.isEmpty() -> ScreenNotice(
                    error?.text() ?: stringResource(R.string.season_results_empty),
                    onRetry = { viewModel.refresh(selectedSeason) }, isError = error != null)
                else -> Column {
                    if (error != null) ScreenNotice(error.text(), isError = true)
                    androidx.compose.runtime.key(selectedSeason) {
                        LazyColumn(
                            contentPadding = rememberResponsiveContentPadding(),
                            verticalArrangement = Arrangement.spacedBy(F1Dimens.listItemSpacing)
                        ) {
                            items(uiState.finishedRaces, key = { it.round }) { race ->
                                ResultRaceCard(race, isExpanded = expandedRaceRound == race.round,
                                    onHeaderClick = { expandedRaceRound = if (expandedRaceRound == race.round) null else race.round },
                                    onSessionClick = onSessionClick)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ResultRaceCard(
    race: DomainRace,
    isExpanded: Boolean,
    onHeaderClick: () -> Unit,
    onSessionClick: (season: String, round: String, sessionType: String, location: String, date: String?) -> Unit
) {
    val availableSessions = remember(race) {
        buildList {
            add(SessionKind.QUALIFYING)
            if (race.sessions.any { it.kind == SessionKind.SPRINT_QUALIFYING }) add(SessionKind.SPRINT_QUALIFYING)
            if (race.sessions.any { it.kind == SessionKind.SPRINT }) add(SessionKind.SPRINT)
            add(SessionKind.RACE)
        }.sortedBy { it.ordinal }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(F1Dimens.cardCornerRadius),
        elevation = CardDefaults.cardElevation(defaultElevation = F1Dimens.cardElevation)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onHeaderClick)
                    .heightIn(min = 56.dp)
                    .padding(
                        horizontal = F1Dimens.cardPaddingH,
                        vertical = F1Dimens.cardPaddingV
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(F1Dimens.spacingM)
            ) {
                // Numer rundy — okrągły badge
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = race.round.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Nazwa + kraj
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = race.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = race.country,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = F1Dimens.spacingXs)
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess
                    else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) stringResource(R.string.collapse) else stringResource(R.string.expand),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(F1Dimens.iconSize)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        thickness = F1Dimens.dividerThickness
                    )
                    Column(
                        modifier = Modifier.padding(
                            horizontal = F1Dimens.cardPaddingH,
                            vertical = F1Dimens.spacingM
                        ),
                        verticalArrangement = Arrangement.spacedBy(F1Dimens.spacingS)
                    ) {
                        availableSessions.forEach { session ->
                            val isRace = session == SessionKind.RACE
                            Button(
                                onClick = {
                                    onSessionClick(
                                        race.season,
                                        race.round.toString(),
                                        requireNotNull(session.resultKey),
                                        race.locality,
                                        race.sessions.firstOrNull { it.kind == session }?.date
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                                shape = RoundedCornerShape(F1Dimens.cardCornerRadiusS),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isRace) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                                    contentColor = if (isRace) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface
                                ),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = if (isRace) F1Dimens.cardElevation else 0.dp
                                )
                            ) {
                                Text(
                                    text = stringResource(session.label),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isRace) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

