package com.example.f1project.ui.start

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.f1project.R
import com.example.f1project.domain.ScheduledSession
import com.example.f1project.ui.label
import com.example.f1project.ui.theme.F1Dimens
import com.example.f1project.ui.theme.LocalF1WindowSize
import com.example.f1project.ui.theme.RefreshableScreen
import com.example.f1project.ui.theme.ScreenNotice
import com.example.f1project.ui.theme.screenPaddingH
import com.example.f1project.util.TimeFormatter
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.ZonedDateTime

@Composable
fun StartScreen(viewModel: StartViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val session = state.next.session
    var now by remember { mutableStateOf(ZonedDateTime.now()) }

    // Odliczanie działa tylko na widocznym ekranie. Po rozpoczęciu sesji pobieramy następną.
    LaunchedEffect(lifecycle, session) {
        val start = session?.dateTime ?: return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            now = ZonedDateTime.now()
            while (now.isBefore(start)) {
                delay(1_000)
                now = ZonedDateTime.now()
            }
            viewModel.load()
        }
    }
    RefreshableScreen(state.isRefreshing, viewModel::refresh) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val height = maxHeight
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .heightIn(min = height)
                    .padding(horizontal = LocalF1WindowSize.current.screenPaddingH, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                ProjectLogo()
                Spacer(Modifier.height(24.dp))
                val error = state.error
                when {
                    state.isLoading -> CircularProgressIndicator()
                    error != null -> ScreenNotice(error, onRetry = viewModel::refresh, isError = true)
                    session == null -> ScreenNotice(stringResource(R.string.awaiting_schedule), onRetry = viewModel::refresh)
                    else -> {
                        val race = state.next.race ?: session.takeIf { it.isRace }
                        race?.let { RaceCountdown(it, now) }
                        if (!session.isRace) {
                            if (race != null) Spacer(Modifier.height(24.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(stringResource(R.string.next_session_heading),
                                    style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Text(stringResource(session.kind.label), style = MaterialTheme.typography.titleLarge)
                                if (race?.raceName != session.raceName) {
                                    Text(session.raceName, textAlign = TextAlign.Center)
                                }
                                Text(TimeFormatter.formatSessionDateTime(session.dateTime),
                                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(TimeFormatter.formatCountdown(LocalContext.current, Duration.between(now, session.dateTime)),
                                    style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectLogo() {
    Box(Modifier.width(124.dp).aspectRatio(430f / 194f)) {
        Icon(painterResource(R.drawable.f1_logo_ink), stringResource(R.string.app_name),
            modifier = Modifier.matchParentSize(), tint = MaterialTheme.colorScheme.onBackground)
        Icon(painterResource(R.drawable.f1_logo_red), null, Modifier.matchParentSize(), tint = Color.Unspecified)
    }
}

@Composable
private fun RaceCountdown(race: ScheduledSession, now: ZonedDateTime) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier = Modifier.fillMaxWidth(), color = colors.surface,
        shape = RoundedCornerShape(F1Dimens.cardCornerRadius)) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.next_race), style = MaterialTheme.typography.labelLarge, color = colors.primary)
            Spacer(Modifier.height(8.dp))
            Text(race.raceName, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(TimeFormatter.formatSessionDateTime(race.dateTime), style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant)
            HorizontalDivider(Modifier.padding(vertical = 18.dp), color = colors.outlineVariant)
            CountdownClock(Duration.between(now, race.dateTime))
        }
    }
}

@Composable
private fun CountdownClock(duration: Duration) {
    val seconds = duration.seconds.coerceAtLeast(0)
    val units = buildList {
        if (seconds >= 86_400) add(seconds / 86_400 to R.string.timer_days_label)
        add(seconds / 3_600 % 24 to R.string.timer_hours_label)
        add(seconds / 60 % 60 to R.string.timer_minutes_label)
        add(seconds % 60 to R.string.timer_seconds_label)
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Po powiększeniu czcionki zegar może zająć dwa wiersze.
        val columns = if (maxWidth / LocalDensity.current.fontScale < 225.dp) 2 else units.size
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (row in units.chunked(columns)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    for ((value, label) in row) {
                        Column(Modifier.weight(1f).semantics(mergeDescendants = true) {},
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(value.toString().padStart(2, '0'),
                                style = MaterialTheme.typography.headlineLarge.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold)
                            Text(stringResource(label), style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (row.size < columns) Spacer(Modifier.weight((columns - row.size).toFloat()))
                }
            }
        }
    }
}
