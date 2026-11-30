package com.example.f1project.ui.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.f1project.F1App
import com.example.f1project.R
import com.example.f1project.domain.model.DomainRace
import com.example.f1project.domain.model.DomainSession
import com.example.f1project.domain.startTime
import com.example.f1project.ui.label
import com.example.f1project.ui.season.SeasonTopBar
import com.example.f1project.ui.season.SeasonViewModel
import com.example.f1project.ui.theme.F1Dimens
import com.example.f1project.ui.theme.RefreshableScreen
import com.example.f1project.ui.theme.ScreenNotice
import com.example.f1project.ui.theme.LocalF1WindowSize
import com.example.f1project.ui.theme.screenPaddingH
import java.time.Clock
import java.time.LocalDate
import java.time.format.DateTimeParseException

@Composable
fun CalendarScreen(
    seasonViewModel: SeasonViewModel,
    viewModel: CalendarViewModel = viewModel(factory = CalendarViewModel.factory(
        (LocalContext.current.applicationContext as F1App).repository))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val season by seasonViewModel.selectedSeason.collectAsStateWithLifecycle()
    LaunchedEffect(season) { viewModel.loadSeason(season) }
    Scaffold(topBar = {
        SeasonTopBar(season, seasonViewModel.availableSeasons, seasonViewModel::selectSeason,
            stringResource(R.string.nav_calendar))
    }) { padding ->
        RefreshableScreen(state.isRefreshing, { viewModel.refresh(season) }, Modifier.padding(padding)) {
            val error = state.error
            when {
                state.isLoading && state.races.isEmpty() -> CircularProgressIndicator()
                state.races.isEmpty() -> ScreenNotice(error?.text() ?: stringResource(R.string.season_calendar_empty),
                    onRetry = { viewModel.refresh(season) }, isError = error != null)
                state.races.first().season != season -> CircularProgressIndicator()
                else -> key(season) {
                    val initial = remember(state.races) { initialRoundIndex(state.races, season, Clock.systemDefaultZone()) }
                    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initial)
                    Column(Modifier.fillMaxSize()) {
                        if (error != null) ScreenNotice(error.text(), isError = true)
                        val margin = LocalF1WindowSize.current.screenPaddingH
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize().padding(top = 12.dp),
                            contentPadding = PaddingValues(start = margin, end = margin, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.races, key = { it.round }) { RaceCard(it) }
                        }
                    }
                }
            }
        }
    }
}

// Pierwsze otwarcie bieżącego sezonu prowadzi do aktualnego weekendu. Gesty i odświeżanie zachowują pozycję.
internal fun initialRoundIndex(races: List<DomainRace>, season: String, clock: Clock): Int {
    val today = LocalDate.now(clock)
    if (season != today.year.toString()) return 0
    var lastDated = 0
    for ((index, race) in races.withIndex()) {
        val localDay = race.sessions.firstOrNull { it.isRace }?.startTime()?.withZoneSameInstant(clock.zone)?.toLocalDate()
            ?: try {
                race.raceDate?.let(LocalDate::parse)
            } catch (_: DateTimeParseException) { null }
        if (localDay != null) {
            if (!localDay.isBefore(today)) return index
            lastDated = index
        }
    }
    return lastDated
}

@Composable
private fun RaceCard(race: DomainRace) {
    val colors = MaterialTheme.colorScheme
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(F1Dimens.cardCornerRadius)) {
        Column(Modifier.fillMaxWidth().padding(F1Dimens.spacingL)) {
            Text(stringResource(R.string.race_round, race.round), style = MaterialTheme.typography.labelMedium, color = colors.primary)
            Text(race.name, Modifier.padding(top = 4.dp), style = MaterialTheme.typography.titleLarge)
            Text(listOf(race.circuitName, race.country).filter { it.isNotBlank() }.joinToString(", "),
                Modifier.padding(top = 4.dp), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            if (race.sessions.isNotEmpty()) {
                HorizontalDivider(Modifier.padding(vertical = 10.dp), color = colors.outlineVariant)
            }
            // Przy dużym tekście godzina przechodzi pod nazwę sesji.
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val stacked = maxWidth / LocalDensity.current.fontScale < 260.dp
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    race.sessions.forEach { SessionInfo(it, stacked) }
                }
            }
        }
    }
}

@Composable
private fun SessionInfo(session: DomainSession, stacked: Boolean) {
    val name = stringResource(session.kind.label)
    val date = formatUtcDateTime(session.date, session.time)
    val weight = if (session.isRace) FontWeight.Bold else FontWeight.Normal
    val color = if (session.isRace) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    val type = MaterialTheme.typography.bodyMedium
    if (stacked) {
        Column(Modifier.fillMaxWidth()) {
            Text(name, style = type, fontWeight = weight)
            Text(date, style = type, color = color, fontWeight = weight)
        }
    } else {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(name, Modifier.weight(1f), style = type, fontWeight = weight)
            Text(date, Modifier.weight(1.12f), style = type, color = color, fontWeight = weight, textAlign = TextAlign.End)
        }
    }
}
