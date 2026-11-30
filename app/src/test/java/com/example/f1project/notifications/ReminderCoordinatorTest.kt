package com.example.f1project.notifications

import android.content.Context
import com.example.f1project.data.RepositoryResult
import com.example.f1project.data.UpcomingSchedule
import com.example.f1project.domain.NextSessions
import com.example.f1project.domain.ScheduledSession
import com.example.f1project.domain.SessionKind
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.*

class ReminderCoordinatorTest {
    private val clock = Clock.fixed(Instant.parse("2026-01-01T10:00:00Z"), ZoneOffset.UTC)
    private val context = mockk<Context>(relaxed = true)
    private val store = mockk<NotificationSettingsStore>(relaxUnitFun = true)
    private val calendar = mockk<UpcomingSchedule>()
    private val alarms = mockk<ReminderAlarms>(relaxUnitFun = true)
    private val coordinator = ReminderCoordinator(context, store, calendar, clock, alarms)
    private val next = PendingSession(clock.millis() + 60_000L, SessionKind.RACE, "GP")
    private val settings = ReminderSettings(true, false, LocalTime.of(8, 0), next, null)

    @Before fun setup() {
        mockkObject(ReminderWorker.Companion, NotificationHelper)
        every { ReminderWorker.recovery(any(), any()) } just Runs
        every { ReminderWorker.enqueue(any(), any(), any()) } just Runs
        every { NotificationHelper.session(any(), any()) } just Runs
    }

    @After fun teardown() { unmockkObject(ReminderWorker.Companion, NotificationHelper) }

    @Test fun startupRestoresTheSavedAlarmWithoutNetwork() = runTest {
        coEvery { store.read() } returns settings
        assertTrue(coordinator.reconcile(false))
        verify { alarms.session(next) }
        coVerify(exactly = 0) { calendar.load(any(), any(), any()) }
    }

    @Test fun failedRefreshPreservesAnExistingAlarm() = runTest {
        coEvery { store.read() } returns settings
        coEvery { calendar.load(lead = reminderLead) } returns RepositoryResult.Error("offline")
        assertFalse(coordinator.reconcile(true))
        verify { alarms.session(next) }
        coVerify(exactly = 0) { store.setSession(any(), any()) }
    }

    @Test fun deliveryIsConsumedBeforeRetryAndTheSuccessorIsPersisted() = runTest {
        val due = next.copy(triggerAt = clock.millis() - 1000)
        var saved = settings.copy(pending = due)
        coEvery { store.read() } answers { saved }
        coEvery { store.setSession(any(), any()) } answers { saved = saved.copy(sessions = firstArg(), pending = secondArg()) }
        val session = ScheduledSession("Next GP", SessionKind.PRACTICE_1, ZonedDateTime.now(clock).plusDays(2))
        coEvery { calendar.load(lead = reminderLead) } returnsMany listOf(
            RepositoryResult.Error("offline"), RepositoryResult.Fresh(NextSessions(session, null)))
        assertFalse(coordinator.reconcile(false))
        assertNull(saved.pending)
        assertTrue(coordinator.reconcile(false))
        verify(exactly = 1) { NotificationHelper.session(context, due) }
        assertEquals(session.dateTime.toInstant().minus(reminderLead).toEpochMilli(), saved.pending?.triggerAt)
        verify { alarms.session(saved.pending) }
    }

    @Test fun emptyCalendarKeepsRecoveryAndAnInitialNetworkErrorKeepsTheSwitchOff() = runTest {
        coEvery { calendar.load(lead = reminderLead) } returnsMany listOf(
            RepositoryResult.Error("offline"), RepositoryResult.Fresh(NextSessions()))
        assertEquals("offline", coordinator.enableSessions(true))
        coVerify(exactly = 0) { store.setSession(any(), any()) }
        coordinator.enableSessions(true)
        coVerify { store.setSession(true, null) }
        verify { ReminderWorker.recovery(context, true) }
    }

    @Test fun disabledSessionsIgnoreAnAlreadyQueuedBroadcast() = runTest {
        coEvery { store.read() } returns settings.copy(sessions = false)
        assertTrue(coordinator.reconcile(false))
        verify { alarms.session(null) }
        verify(exactly = 0) { NotificationHelper.session(any(), any()) }
        coVerify(exactly = 0) { calendar.load(any(), any(), any()) }
    }

    @Test fun startupDoesNotSkipADelayedDailyAlarm() = runTest {
        val zone = ZoneId.systemDefault()
        val local = clock.instant().atZone(zone).toLocalDateTime().minusMinutes(1)
        val due = local.atZone(zone).toInstant().toEpochMilli()
        val tomorrow = local.plusDays(1).atZone(zone).toInstant().toEpochMilli()
        coEvery { store.read() } returns settings.copy(sessions = false, daily = true, time = local.toLocalTime(), dailyAt = due)
        assertTrue(coordinator.reconcile(false))
        verify { alarms.daily(tomorrow) }
        verify { ReminderWorker.enqueue(context, ReminderWorker.DAILY, due) }
    }

    @Test fun dailyNetworkFailureLeavesTomorrowArmedAndCanRetryToday() = runTest {
        val zone = ZoneId.systemDefault()
        val local = clock.instant().atZone(zone).toLocalDateTime().minusMinutes(1)
        val due = local.atZone(zone).toInstant().toEpochMilli()
        val tomorrow = local.plusDays(1).atZone(zone).toInstant().toEpochMilli()
        coEvery { store.read() } returns settings.copy(daily = true, time = local.toLocalTime(), dailyAt = due)
        coEvery { calendar.load() } returns RepositoryResult.Error("offline")
        assertFalse(coordinator.deliverDaily(due))
        verify { alarms.daily(tomorrow) }
        coVerify(exactly = 0) { store.markDaily(any()) }
    }
}
