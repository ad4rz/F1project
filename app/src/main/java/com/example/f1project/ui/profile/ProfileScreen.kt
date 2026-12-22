package com.example.f1project.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.f1project.R
import com.example.f1project.data.ProfileType
import com.example.f1project.domain.model.DomainConstructorProfile
import com.example.f1project.domain.model.DomainDriverProfile
import com.example.f1project.ui.theme.F1Dimens
import com.example.f1project.ui.theme.LocalF1WindowSize
import com.example.f1project.ui.theme.ResponsiveScreen
import com.example.f1project.ui.theme.screenPaddingH
import com.example.f1project.util.formatPoints

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProfileScreen(viewModel: ProfileViewModel, onNavigateBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val title = when (val profile = (state as? ProfileUiState.Content)?.profile) {
        is DomainDriverProfile -> profile.driver.fullName
        is DomainConstructorProfile -> profile.constructor.name
        null -> stringResource(if (viewModel.type == ProfileType.DRIVER) R.string.driver else R.string.constructor)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(title.uppercase(), style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        ResponsiveScreen {
            when (val current = state) {
                ProfileUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is ProfileUiState.Error -> Column(
                    Modifier.padding(padding).align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(current.message.text(), color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = viewModel::loadProfile) { Text(stringResource(R.string.retry)) }
                }
                is ProfileUiState.Content -> ProfileContent(current, padding)
            }
        }
    }
}

@Composable
private fun ProfileContent(state: ProfileUiState.Content, padding: PaddingValues) {
    val margin = LocalF1WindowSize.current.screenPaddingH
    val profile = state.profile
    val stats = profile.seasonStats
    LazyColumn(
        contentPadding = PaddingValues(
            start = margin, end = margin,
            top = padding.calculateTopPadding() + F1Dimens.spacingS,
            bottom = F1Dimens.spacingXl
        ),
        verticalArrangement = Arrangement.spacedBy(F1Dimens.spacingM)
    ) {
        item {
            when (profile) {
                is DomainDriverProfile -> DriverInfoCard(profile)
                is DomainConstructorProfile -> ConstructorInfoCard(profile)
            }
        }
        item { SeasonStatsCard(state.seasonPoints, stats.wins, stats.podiums) }
        if (state.partialData) {
            item { Text(stringResource(R.string.partial_sessions), style = MaterialTheme.typography.bodySmall) }
        }
        if (state.seasonPoints == null) {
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
        when (profile) {
            is DomainDriverProfile -> items(profile.raceResults) { DriverRaceResultItem(it) }
            is DomainConstructorProfile -> items(profile.raceResults) { ConstructorRaceResultItem(it) }
        }
    }
}

@Composable
private fun SeasonStatsCard(points: Double?, wins: Int, podiums: Int) {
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

// "P3" albo "—" gdy brak danych
internal fun positionLabel(position: Int?): String =
    if (position != null && position > 0) "P$position" else "—"
