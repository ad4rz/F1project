package com.example.f1project.ui.standings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.f1project.F1App
import com.example.f1project.R
import com.example.f1project.ui.season.SeasonTopBar
import com.example.f1project.ui.season.SeasonViewModel
import com.example.f1project.ui.theme.F1Dimens
import com.example.f1project.ui.theme.RefreshableScreen
import com.example.f1project.ui.theme.ScreenNotice
import com.example.f1project.ui.theme.getFlag
import com.example.f1project.ui.theme.rememberResponsiveContentPadding
import com.example.f1project.ui.theme.teamColors
import com.example.f1project.util.formatPoints

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StandingsScreen(
    seasonViewModel: SeasonViewModel,
    onDriverClick: (String) -> Unit = {},
    onConstructorClick: (String) -> Unit = {},
    viewModel: StandingsViewModel = viewModel(factory = StandingsViewModel.factory(
        (LocalContext.current.applicationContext as F1App).repository))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val season by seasonViewModel.selectedSeason.collectAsStateWithLifecycle()
    var teams by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(season) { viewModel.loadSeason(season) }
    Scaffold(topBar = {
        SeasonTopBar(season, seasonViewModel.availableSeasons, seasonViewModel::selectSeason,
            stringResource(R.string.nav_standings))
    }) { padding ->
        RefreshableScreen(state.isRefreshing, { viewModel.refresh(season) }, Modifier.padding(padding)) {
            Column(Modifier.fillMaxSize()) {
                PrimaryTabRow(selectedTabIndex = if (teams) 1 else 0, containerColor = MaterialTheme.colorScheme.background) {
                    Tab(selected = !teams, onClick = { teams = false },
                        selectedContentColor = MaterialTheme.colorScheme.primary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        text = { Text(stringResource(R.string.standings_drivers), style = MaterialTheme.typography.labelLarge) })
                    Tab(selected = teams, onClick = { teams = true },
                        selectedContentColor = MaterialTheme.colorScheme.primary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        text = { Text(stringResource(R.string.standings_constructors), style = MaterialTheme.typography.labelLarge) })
                }
                val empty = if (teams) state.constructors.isEmpty() else state.drivers.isEmpty()
                val error = state.error
                if (empty) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (state.isLoading) CircularProgressIndicator()
                        else ScreenNotice(error?.text() ?: stringResource(R.string.standings_empty),
                            onRetry = { viewModel.refresh(season) }, isError = error != null)
                    }
                } else {
                    if (error != null) ScreenNotice(error.text(), isError = true)
                    key(teams, season) {
                        LazyColumn(contentPadding = rememberResponsiveContentPadding(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (teams) {
                                items(state.constructors, key = { it.constructor.constructorId }) { row ->
                                    StandingRow(row.position, row.constructor.name, null, row.constructor.nationality,
                                        row.constructor.constructorId, row.points) { onConstructorClick(row.constructor.constructorId) }
                                }
                            } else {
                                items(state.drivers, key = { it.driver.driverId }) { row ->
                                    StandingRow(row.position, row.driver.fullName, row.constructor?.name ?: "—",
                                        row.driver.nationality, row.constructor?.constructorId, row.points) {
                                        onDriverClick(row.driver.driverId)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StandingRow(
    position: Int?, name: String, teamName: String?, nationality: String, teamId: String?,
    points: Double, onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val flag = getFlag(nationality)
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(F1Dimens.cardCornerRadius)) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(4.dp).fillMaxHeight().background(teamColors[teamId] ?: colors.outline))
            Text(position?.toString() ?: "—", Modifier.widthIn(min = 44.dp).padding(horizontal = 6.dp),
                style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, color = colors.onSurface)
            Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
                Text(listOf(flag, name).filter { it.isNotBlank() }.joinToString(" "),
                    style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                if (teamName != null) Text(teamName, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            Text(stringResource(R.string.point_count, formatPoints(points)), Modifier.padding(start = 8.dp, end = 14.dp),
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"), color = colors.primary)
        }
    }
}
