package com.example.f1project.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.f1project.R
import com.example.f1project.domain.model.DomainDriverProfile
import com.example.f1project.domain.model.DomainRaceResult
import com.example.f1project.ui.theme.F1Dimens
import com.example.f1project.ui.theme.PodiumColors
import com.example.f1project.ui.theme.getFlag
import com.example.f1project.util.TimeFormatter
import com.example.f1project.util.formatPoints

@Composable
internal fun DriverInfoCard(profile: DomainDriverProfile) {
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
                    value = TimeFormatter.formatDateOnly(profile.driver.dateOfBirth)
                )
            }
        }
    }
}

@Composable
internal fun DriverRaceResultItem(result: DomainRaceResult) {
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

@Composable
private fun InfoRow(label: String, value: String) {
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
