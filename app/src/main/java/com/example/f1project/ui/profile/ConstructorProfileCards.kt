package com.example.f1project.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.f1project.R
import com.example.f1project.domain.model.DomainConstructorProfile
import com.example.f1project.domain.model.DomainConstructorRaceResult
import com.example.f1project.ui.theme.F1Dimens
import com.example.f1project.ui.theme.PodiumColors
import com.example.f1project.ui.theme.getFlag
import com.example.f1project.ui.theme.teamColors
import com.example.f1project.util.formatPoints

@Composable
internal fun ConstructorInfoCard(profile: DomainConstructorProfile) {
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
internal fun ConstructorRaceResultItem(result: DomainConstructorRaceResult) {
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
private fun ConstructorDriverResultRow(
    name: String,
    position: Int?,
    points: Double?,
    qualiPosition: Int?,
    highlightPodium: Boolean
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
