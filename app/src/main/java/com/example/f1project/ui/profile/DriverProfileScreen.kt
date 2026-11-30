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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.f1project.domain.model.DomainDriverProfile
import com.example.f1project.domain.model.DomainRaceResult
import com.example.f1project.ui.theme.F1Dimens
import com.example.f1project.ui.theme.LocalF1WindowSize
import com.example.f1project.ui.theme.ResponsiveScreen
import com.example.f1project.ui.theme.screenPaddingH
import com.example.f1project.ui.theme.PodiumColors
import com.example.f1project.ui.theme.getFlag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: DriverProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val profile = uiState.profile

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = (profile?.driver?.fullName ?: stringResource(R.string.driver)).uppercase(),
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
                    item { DriverInfoCard(profile = profile) }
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
                        DriverRaceResultItem(result = result)
                    }
                }
            }
        }
    }
}

@Composable
fun DriverInfoCard(profile: DomainDriverProfile) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    val flag = getFlag(profile.driver.nationality)
                    Text(
                        text = "$flag ${profile.driver.nationality}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = profile.currentTeam.ifBlank { "—" },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = F1Dimens.spacingXs)
                    )
                }
                if (profile.driver.number.isNotBlank()) {
                    Text(
                        text = "#${profile.driver.number}",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (profile.driver.dateOfBirth.isNotBlank()) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = F1Dimens.spacingM),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                    thickness = F1Dimens.dividerThickness
                )
                InfoRow(
                    label = stringResource(R.string.birth_date),
                    value = formatDate(profile.driver.dateOfBirth)
                )
            }
        }
    }
}

@Composable
fun SeasonStatsCard(points: Double?, wins: Int, podiums: Int) {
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
                text = stringResource(R.string.season),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = F1Dimens.spacingM)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(value = formatPoints(points), label = stringResource(R.string.points), modifier = Modifier.weight(1f))
                StatItem(value = wins.toString(), label = stringResource(R.string.wins), modifier = Modifier.weight(1f))
                StatItem(value = podiums.toString(), label = stringResource(R.string.podium), modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatItem(value: String, label: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun DriverRaceResultItem(result: DomainRaceResult) {
    val podiumColor = PodiumColors.forPosition(result.position)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(F1Dimens.cardCornerRadius),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (podiumColor != null) F1Dimens.cardElevationHigh
            else F1Dimens.cardElevation
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            if (podiumColor != null) {
                Box(
                    modifier = Modifier
                        .width(F1Dimens.teamBarWidth)
                        .fillMaxHeight()
                        .background(podiumColor)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = F1Dimens.cardPaddingH,
                        vertical = F1Dimens.spacingM
                    )
            ) {
                Text(
                    text = stringResource(R.string.race_round, result.round),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = result.raceName,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = result.status,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = F1Dimens.spacingS),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                    thickness = F1Dimens.dividerThickness
                )

                // Wyścig główny na górze, kwalifikacje obok
                DriverSessionRow(
                    label = stringResource(R.string.race).uppercase(),
                    position = result.position,
                    points = result.points,
                    qualiLabel = stringResource(R.string.qualifying).uppercase(),
                    qualiPosition = result.qualifyingPosition,
                    accent = podiumColor
                )

                // Weekend ze sprintem: sprint poniżej, kwalifikacje do sprintu obok
                if (result.hasSprintWeekend) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = F1Dimens.spacingS),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                        thickness = F1Dimens.dividerThickness
                    )
                    DriverSessionRow(
                        label = stringResource(R.string.sprint).uppercase(),
                        position = result.sprint?.position,
                        points = result.sprint?.points,
                        qualiLabel = stringResource(R.string.sprint_qualifying).uppercase(),
                        qualiPosition = result.sprintQualifyingPosition
                    )
                }
            }
        }
    }
}

// Jeden wiersz: sesja (wyścig/sprint) po lewej, kwalifikacje do niej po prawej
@Composable
private fun DriverSessionRow(
    label: String,
    position: Int?,
    points: Double?,
    qualiLabel: String,
    qualiPosition: Int?,
    accent: Color? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = positionLabel(position),
                    style = MaterialTheme.typography.titleLarge,
                    color = accent ?: MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (accent != null) FontWeight.Bold else FontWeight.Normal
                )
                if (points != null && points > 0) {
                    Text(
                        text = "+${formatPoints(points)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = F1Dimens.spacingS)
                    )
                }
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = qualiLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = positionLabel(qualiPosition),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// "P3" albo "—" gdy brak danych
internal fun positionLabel(position: Int?): String =
    if (position != null && position > 0) "P$position" else "—"

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

fun formatDate(dateString: String): String = com.example.f1project.util.TimeFormatter.formatDateOnly(dateString)
