package com.example.f1project.widget

import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.PreferencesSerializer
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class WidgetRefreshTest {
    @get:Rule val folder = TemporaryFolder()

    // Okio na JVM potrafi zastąpić istniejący plik także w testach na Windowsie.
    private fun TestScope.store() = PreferenceDataStoreFactory.create(
        storage = OkioStorage(FileSystem.SYSTEM, PreferencesSerializer) {
            folder.root.resolve("widget.preferences_pb").toOkioPath()
        },
        scope = backgroundScope
    )

    @Test fun permitsFirstRequestAndWaitsForAFullHour() = runTest {
        val store = store()
        assertTrue(store.reserveWidgetFetch(0))
        assertFalse(store.reserveWidgetFetch(3_599_999))
        assertTrue(store.reserveWidgetFetch(3_600_000))
    }

    @Test fun respectsMigratedTimestampAndRecoversAfterClockChange() = runTest {
        val store = store()
        store.edit { it[longPreferencesKey("last_network_fetch_ms")] = 10_000L }
        assertFalse(store.reserveWidgetFetch(11_000))
        assertTrue(store.reserveWidgetFetch(9_000))
        assertFalse(store.reserveWidgetFetch(9_001))
    }

    @Test fun simultaneousUpdatesShareOneNetworkRequest() = runTest {
        val store = store()
        val accepted = List(8) { async { store.reserveWidgetFetch(50_000) } }.awaitAll()
        assertEquals(1, accepted.count { it })
    }
}
