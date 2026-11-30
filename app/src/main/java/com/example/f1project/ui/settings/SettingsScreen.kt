package com.example.f1project.ui.settings

import com.example.f1project.R
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.f1project.ui.theme.F1Dimens
import com.example.f1project.ui.theme.LocalF1WindowSize
import com.example.f1project.ui.theme.ResponsiveScreen
import com.example.f1project.ui.theme.screenPaddingH
import com.example.f1project.ui.theme.ThemeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeViewModel: ThemeViewModel,
    viewModel: SettingsViewModel = viewModel()
) {
    val uiState     by viewModel.uiState.collectAsStateWithLifecycle()
    val isDarkTheme by themeViewModel.isDarkTheme.collectAsStateWithLifecycle()
    val context     = LocalContext.current
    val lifecycle   = LocalLifecycleOwner.current

    var showTimePicker by remember { mutableStateOf(false) }

    // Odśwież stan uprawnień gdy wracamy z Ustawień systemowych
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.refreshPermissions()
        }
    }

    // Schowaj "wysłano" po 3 sekundach
    LaunchedEffect(uiState.testNotificationSent) {
        if (uiState.testNotificationSent) {
            kotlinx.coroutines.delay(3000)
            viewModel.clearTestFlag()
        }
    }

    val postNotifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshPermissions()
        if (granted) viewModel.toggleNotifications(true)
    }

    val dailyNotifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshPermissions()
        if (granted) viewModel.toggleDailyNotifications(true)
    }

    // Time Picker

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour   = uiState.dailyNotificationHour,
            initialMinute = uiState.dailyNotificationMinute,
            is24Hour      = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setDailyNotificationTime(
                        timePickerState.hour, timePickerState.minute
                    )
                    showTimePicker = false
                }) { Text(stringResource(R.string.confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(stringResource(R.string.cancel)) }
            },
            title = { Text(stringResource(R.string.daily_time)) },
            text  = { TimePicker(state = timePickerState) }
        )
    }

    val windowSize = LocalF1WindowSize.current
    ResponsiveScreen {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = windowSize.screenPaddingH, vertical = F1Dimens.listPaddingV),
            verticalArrangement = Arrangement.spacedBy(F1Dimens.spacingM)
        ) {
            Text(
                text = stringResource(R.string.nav_settings),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() }.padding(bottom = F1Dimens.spacingXs)
            )

            // Banery uprawnień

            if (!uiState.hasNotificationPermission) {
                PermissionBanner(
                    icon    = Icons.Default.Warning,
                    message = stringResource(R.string.notification_access),
                    color   = MaterialTheme.colorScheme.error,
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null))
                        context.startActivity(intent)
                    }
                )
            }

            if (!uiState.canScheduleExactAlarms) {
                PermissionBanner(
                    icon    = Icons.Default.Warning,
                    message = stringResource(R.string.exact_access),
                    color   = MaterialTheme.colorScheme.error,
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")))
                        }
                    }
                )
            }


            uiState.message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            if (uiState.saving) CircularProgressIndicator()

            // Motyw

            SettingCard(
                icon     = if (isDarkTheme) Icons.Default.Brightness4 else Icons.Default.Brightness7,
                title    = stringResource(R.string.theme),
                subtitle = if (isDarkTheme) stringResource(R.string.dark) else stringResource(R.string.light),
                checked  = isDarkTheme,
                onToggle = { themeViewModel.toggleTheme() }
            )

            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color    = MaterialTheme.colorScheme.primary
                )
                return@Column
            }

            // Powiadomienia przed sesjami

            SettingCard(
                icon     = Icons.Default.NotificationsActive,
                title    = stringResource(R.string.session_alerts),
                subtitle = stringResource(R.string.session_alerts_hint),
                checked  = uiState.notificationsEnabled,
                onToggle = { shouldEnable ->
                    if (shouldEnable && !uiState.hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        postNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.toggleNotifications(shouldEnable)
                    }
                }
            )

            // Codzienne powiadomienie

            DailyNotificationCard(
                enabled     = uiState.dailyNotificationsEnabled,
                hour        = uiState.dailyNotificationHour,
                minute      = uiState.dailyNotificationMinute,
                onToggle    = { shouldEnable ->
                    if (shouldEnable && !uiState.hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        dailyNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.toggleDailyNotifications(shouldEnable)
                    }
                },
                onTimeClick = { showTimePicker = true }
            )

            // Test powiadomień

            TestNotificationCard(
                sent    = uiState.testNotificationSent,
                onClick = { viewModel.sendTestNotification() }
            )
        }
    }
}

// Komponenty

@Composable
private fun PermissionBanner(
    icon: ImageVector,
    message: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier  = Modifier.fillMaxWidth().clickable { onClick() },
        colors    = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f)),
        shape     = RoundedCornerShape(F1Dimens.cardCornerRadius)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = F1Dimens.cardPaddingH,
                vertical   = F1Dimens.spacingM
            ),
            horizontalArrangement = Arrangement.spacedBy(F1Dimens.spacingM),
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = color)
            Text(
                text  = message,
                style = MaterialTheme.typography.bodySmall,
                color = color
            )
        }
    }
}

@Composable
private fun SettingCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().toggleable(value = checked, role = Role.Switch, onValueChange = onToggle),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape     = RoundedCornerShape(F1Dimens.cardCornerRadius),
        elevation = CardDefaults.cardElevation(defaultElevation = F1Dimens.cardElevation)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = F1Dimens.cardPaddingH, vertical = F1Dimens.cardPaddingV),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(F1Dimens.spacingM),
                modifier              = Modifier.weight(1f)
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text(title,    style = MaterialTheme.typography.bodyLarge)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall,
                        color    = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = F1Dimens.spacingXs))
                }
            }
            Switch(
                checked         = checked,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                    checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}

@Composable
private fun DailyNotificationCard(
    enabled: Boolean,
    hour: Int,
    minute: Int,
    onToggle: (Boolean) -> Unit,
    onTimeClick: () -> Unit
) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape     = RoundedCornerShape(F1Dimens.cardCornerRadius),
        elevation = CardDefaults.cardElevation(defaultElevation = F1Dimens.cardElevation)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = F1Dimens.cardPaddingH,
                vertical   = F1Dimens.cardPaddingV
            ),
            verticalArrangement = Arrangement.spacedBy(F1Dimens.spacingM)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .toggleable(value = enabled, role = Role.Switch, onValueChange = onToggle),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(F1Dimens.spacingM),
                    modifier              = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Today, contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text(stringResource(R.string.daily_alert),
                            style = MaterialTheme.typography.bodyLarge)
                        Text(stringResource(R.string.daily_hint),
                            style    = MaterialTheme.typography.bodySmall,
                            color    = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = F1Dimens.spacingXs))
                    }
                }
                Switch(
                    checked         = enabled,
                    onCheckedChange = null,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }

            if (enabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button, onClick = onTimeClick)
                        .heightIn(min = 48.dp)
                        .padding(vertical = F1Dimens.spacingXs),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(F1Dimens.spacingM)
                    ) {
                        Icon(Icons.Default.AccessTime, contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(stringResource(R.string.daily_time),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text  = "%02d:%02d".format(hour, minute),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun TestNotificationCard(
    sent: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape     = RoundedCornerShape(F1Dimens.cardCornerRadius),
        elevation = CardDefaults.cardElevation(defaultElevation = F1Dimens.cardElevation)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = F1Dimens.cardPaddingH,
                vertical   = F1Dimens.cardPaddingV
            ),
            verticalArrangement = Arrangement.spacedBy(F1Dimens.spacingS)
        ) {
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(F1Dimens.spacingM)
            ) {
                Icon(Icons.Default.BugReport, contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Column {
                    Text(stringResource(R.string.test_alerts),
                        style = MaterialTheme.typography.bodyLarge)
                    Text(stringResource(R.string.test_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = F1Dimens.spacingXs))
                }
            }

            if (sent) {
                Text(
                    text     = stringResource(R.string.test_sent),
                    style    = MaterialTheme.typography.bodySmall,
                    color    = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = F1Dimens.spacingXs)
                )
            }

            OutlinedButton(
                onClick  = onClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.send_test))
            }
        }
    }
}
