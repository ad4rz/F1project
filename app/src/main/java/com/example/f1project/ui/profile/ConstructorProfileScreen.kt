package com.example.f1project.ui.profile

import com.example.f1project.R
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.f1project.util.formatPoints
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.f1project.domain.model.DomainConstructorProfile
import com.example.f1project.domain.model.DomainConstructorRaceResult
import com.example.f1project.ui.theme.F1Dimens
import com.example.f1project.ui.theme.LocalF1WindowSize
import com.example.f1project.ui.theme.ResponsiveScreen
import com.example.f1project.ui.theme.screenPaddingH
import com.example.f1project.ui.theme.PodiumColors
import com.example.f1project.ui.theme.getFlag
import com.example.f1project.ui.theme.teamColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConstructorProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: ConstructorProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val profile = uiState.profile

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = (profile?.constructor?.name ?: stringResource(R.string.constructor)).uppercase(),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        val windowSize = LocalF1WindowSize.current
        ResponsiveScreen {
            when {
                uiState.isLoading -> Box(
                    Modifier.fillMaxSize(), Alignment.Center
                ) { CircularProgressIndicator(color = MaterialTheme.colorScheme.primary) }
                uiState.error != null -> Box(
                    Modifier.fillMaxSize().padding(padding), Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(uiState.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                        androidx.compose.material3.TextButton(onClick = viewModel::loadProfile) { Text(stringResource(R.string.retry)) }
                    }
                }
                profile == null -> Box(
                    Modifier.fillMaxSize(), Alignment.Center
                ) { Text(stringResource(R.string.no_data), color = MaterialTheme.colorScheme.error) }
                else -> LazyColumn(
                    contentPadding = PaddingValues(
                        start = windowSize.screenPaddingH,
                        end = windowSize.screenPaddingH,
                        top = padding.calculateTopPadding() + F1Dimens.spacingS,
                        bottom = F1Dimens.spacingXl
                    ),
                    verticalArrangement = Arrangement.spacedBy(F1Dimens.spacingM)
                ) {
                    item { ConstructorInfoCard(profile = profile) }
                    item {
                        SeasonStatsCard(
                            points = uiState.seasonPoints,
                            wins = profile.seasonStats.wins,
                            podiums = profile.seasonStats.podiums
                        )
                    }
                    if (uiState.partialData) {
                        item { Text(stringResource(R.string.partial_sessions), style = MaterialTheme.typography.bodySmall) }
                    }
                    if (uiState.seasonPoints == null) {
                        item {
                            Text(
                                text = stringResource(R.string.points_missing),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    item {
                        Text(
                            text = stringResource(R.string.race_results),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = F1Dimens.spacingS)
                        )
                    }
                    items(profile.raceResults) { result ->
                        ConstructorRaceResultItem(result = result)
                    }
                }
            }
        }
    }
}

@Composable
fun ConstructorInfoCard(profile: DomainConstructorProfile) {
    val teamColor = teamColors[profile.constructor.constructorId]
        ?: MaterialTheme.colorScheme.primary
    val flag = getFlag(profile.constructor.nationality)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(F1Dimens.cardCornerRadius),
        elevation = CardDefaults.cardElevation(defaultElevation = F1Dimens.cardElevation)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(F1Dimens.teamBarWidth)
                    .fillMaxHeight()
                    .background(teamColor)
            )
            Column(
                modifier = Modifier.padding(
                    horizontal = F1Dimens.cardPaddingH,
                    vertical = F1Dimens.cardPaddingV
                )
            ) {
                Text(
                    text = "$flag ${profile.constructor.nationality}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = profile.constructor.name.uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(top = F1Dimens.spacingXs)
                )
            }
        }
    }
}

// Szerokości kolumn wspólne dla bloku wyścigu i sprintu, żeby wszystko było równo w pionie
private val RaceColumnWidth = 80.dp
private val QualiColumnWidth = 84.dp

@Composable
fun ConstructorRaceResultItem(result: DomainConstructorRaceResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(F1Dimens.cardCornerRadius),
        elevation = CardDefaults.cardElevation(defaultElevation = F1Dimens.cardElevation)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = F1Dimens.cardPaddingH,
                vertical = F1Dimens.cardPaddingV
            )
        ) {
            Text(
                text = stringResource(R.string.round_race, result.round, result.raceName),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = F1Dimens.spacingS)
            )
            HorizontalDivider(
                modifier = Modifier.padding(bottom = F1Dimens.spacingS),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                thickness = F1Dimens.dividerThickness
            )

            val drivers = listOfNotNull(result.driver1, result.driver2)

            // Wyścig główny na górze, kwalifikacje obok
            SessionColumnsHeader(mainLabel = stringResource(R.string.race).uppercase(), qualiLabel = stringResource(R.string.qualifying).uppercase())
            drivers.forEach { driver ->
                ConstructorDriverResultRow(
                    name = driver.fullName,
                    position = driver.position,
                    points = driver.points,
                    qualiPosition = driver.qualifyingPosition,
                    highlightPodium = true
                )
            }

            // Weekend ze sprintem: sprint poniżej, kwalifikacje do sprintu obok
            if (result.hasSprintWeekend) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = F1Dimens.spacingS),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                    thickness = F1Dimens.dividerThickness
                )
                SessionColumnsHeader(mainLabel = stringResource(R.string.sprint).uppercase(), qualiLabel = stringResource(R.string.sprint_qualifying).uppercase())
                drivers.forEach { driver ->
                    ConstructorDriverResultRow(
                        name = driver.fullName,
                        position = driver.sprintPosition,
                        points = driver.sprintPoints,
                        qualiPosition = driver.sprintQualifyingPosition,
                        highlightPodium = false
                    )
                }
            }
        }
    }
}

@Composable
private fun SessionColumnsHeader(mainLabel: String, qualiLabel: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = mainLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.width(RaceColumnWidth)
        )
        Text(
            text = qualiLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.width(QualiColumnWidth)
        )
    }
}

@Composable
fun ConstructorDriverResultRow(
    name: String,
    position: Int?,
    points: Double?,
    qualiPosition: Int?,
    highlightPodium: Boolean = false
) {
    val podiumColor = if (highlightPodium && position != null) {
        PodiumColors.forPosition(position)
    } else null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = F1Dimens.spacingXs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        // Pozycja w wyścigu / sprincie (+ punkty)
        Row(
            modifier = Modifier.width(RaceColumnWidth),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = positionLabel(position),
                style = MaterialTheme.typography.titleMedium,
                color = podiumColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (podiumColor != null) FontWeight.Bold else FontWeight.Normal
            )
            if (points != null && points > 0) {
                Text(
                    text = "+${formatPoints(points)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = F1Dimens.spacingXs)
                )
            }
        }
        // Pozycja w kwalifikacjach
        Text(
            text = positionLabel(qualiPosition),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(QualiColumnWidth)
        )
    }
}
