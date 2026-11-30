package com.example.f1project.widget

import com.example.f1project.R
import androidx.glance.LocalContext
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.ColorFilter
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.f1project.MainActivity
import com.example.f1project.ui.theme.F1Brand

class F1Widget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> =
        PreferencesGlanceStateDefinition

    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val prefs = currentState<Preferences>()
            val isLoading = prefs[F1WidgetKeys.KEY_IS_LOADING] != "false"

            if (isLoading) {
                LoadingContent()
            } else {
                WidgetMainContent(
                    unavailable = prefs[F1WidgetKeys.KEY_UNAVAILABLE] == true,
                    sessionName = prefs[F1WidgetKeys.KEY_SESSION_NAME] ?: "",
                    sessionRaceName = prefs[F1WidgetKeys.KEY_SESSION_RACE_NAME] ?: "",
                    sessionDate = prefs[F1WidgetKeys.KEY_SESSION_DATE] ?: "—",
                    sessionTime = prefs[F1WidgetKeys.KEY_SESSION_TIME] ?: "—",
                    raceName = prefs[F1WidgetKeys.KEY_RACE_NAME] ?: "",
                    raceDate = prefs[F1WidgetKeys.KEY_RACE_DATE] ?: "—",
                    raceTime = prefs[F1WidgetKeys.KEY_RACE_TIME] ?: "—"
                )
            }
        }
    }
}

@Composable
fun LoadingContent() {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(F1Brand.carbon))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = LocalContext.current.getString(R.string.loading),
            style = TextStyle(
                color = ColorProvider(F1Brand.silver),
                fontSize = 12.sp
            )
        )
    }
}

@Composable
fun WidgetMainContent(
    unavailable: Boolean,
    sessionName: String,
    sessionRaceName: String,
    sessionDate: String,
    sessionTime: String,
    raceName: String,
    raceDate: String,
    raceTime: String
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(F1Brand.carbon))
            .clickable(actionStartActivity<MainActivity>())
            .padding(12.dp)
    ) {
        // Nagłówek
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = GlanceModifier.width(43.dp).height(19.dp)) {
                Image(ImageProvider(R.drawable.f1_logo_ink), LocalContext.current.getString(R.string.app_name),
                    modifier = GlanceModifier.fillMaxSize(), colorFilter = ColorFilter.tint(ColorProvider(F1Brand.chalk)))
                Image(ImageProvider(R.drawable.f1_logo_red), null, modifier = GlanceModifier.fillMaxSize())
            }
            Spacer(modifier = GlanceModifier.width(6.dp))
            Text(
                text = LocalContext.current.getString(if (unavailable) R.string.widget_unavailable else R.string.widget_title),
                style = TextStyle(
                    color = ColorProvider(F1Brand.silver),
                    fontSize = 11.sp
                )
            )
        }

        Spacer(modifier = GlanceModifier.height(6.dp))

        // Blok: najbliższa sesja
        SessionBlock(
            label = sessionName.ifBlank { LocalContext.current.getString(R.string.session) },
            raceName = sessionRaceName,
            date = sessionDate,
            time = sessionTime,
            accentColor = F1Brand.chalk
        )

        Spacer(modifier = GlanceModifier.height(6.dp))

        // Separator
        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(1.dp)
                .background(ColorProvider(F1Brand.carbonHigh))
        ) {}

        Spacer(modifier = GlanceModifier.height(6.dp))

        // Blok: wyścig główny
        SessionBlock(
            label = LocalContext.current.getString(R.string.race),
            raceName = raceName,
            date = raceDate,
            time = raceTime,
            accentColor = F1Brand.racingRed
        )
    }
}

@Composable
fun SessionBlock(
    label: String,
    raceName: String,
    date: String,
    time: String,
    accentColor: Color
) {
    Column(modifier = GlanceModifier.fillMaxWidth()) {
        // Etykieta z kolorowym paskiem
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = GlanceModifier
                    .width(3.dp)
                    .height(14.dp)
                    .background(ColorProvider(accentColor))
            ) {}
            Spacer(modifier = GlanceModifier.width(6.dp))
            Text(
                text = label,
                style = TextStyle(
                    color = ColorProvider(accentColor),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(modifier = GlanceModifier.height(3.dp))

        // Nazwa wyścigu
        if (raceName.isNotBlank()) {
            Text(
                text = raceName,
                style = TextStyle(
                    color = ColorProvider(Color(0xFFFFFFFF)),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.height(2.dp))
        }

        // Data i godzina w jednym wierszu
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = date,
                style = TextStyle(
                    color = ColorProvider(Color(0xFFFFFFFF)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            Text(
                text = time,
                style = TextStyle(
                    color = ColorProvider(accentColor),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
