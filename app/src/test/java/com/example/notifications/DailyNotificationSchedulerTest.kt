package com.example.notifications

import com.example.data.MarketPulseService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyNotificationSchedulerTest {

    @Test
    fun automaticCadence_runsAtLeastThreeTimesPerDay() {
        val runsPerDay = 24L / DailyNotificationScheduler.AUTO_INTERVAL_HOURS
        assertEquals(6L, DailyNotificationScheduler.AUTO_INTERVAL_HOURS)
        assertTrue("Automatic alerts must run at least 3 times daily, got $runsPerDay", runsPerDay >= 3L)
        assertTrue(DailyNotificationScheduler.CURRENT_SCHEDULE_VERSION >= 2)
    }

    @Test
    fun notificationIdForHour_separatesDailyAlertSlots() {
        val earlyMorningId = DailyCareerNotifications.notificationIdForHour(3)
        val morningId = DailyCareerNotifications.notificationIdForHour(9)
        val afternoonId = DailyCareerNotifications.notificationIdForHour(15)
        val nightId = DailyCareerNotifications.notificationIdForHour(21)

        val distinctIds = setOf(earlyMorningId, morningId, afternoonId, nightId)
        assertEquals(4, distinctIds.size)
        assertEquals(DailyCareerNotifications.BASE_NOTIFICATION_ID, earlyMorningId)
        assertEquals(DailyCareerNotifications.BASE_NOTIFICATION_ID + 1, morningId)
        assertEquals(DailyCareerNotifications.BASE_NOTIFICATION_ID + 2, afternoonId)
        assertEquals(DailyCareerNotifications.BASE_NOTIFICATION_ID + 3, nightId)
    }

    @Test
    fun dailyNewsDigest_tracksLiveCareerAndLayoffHeadlines() {
        val liveDigest = MarketPulseService.buildDailyDigestFromItems(
            targetCareer = "MLOps Engineer",
            layoffsHeadline = "Cloud division announces workforce reduction",
            careerHeadline = "Hiring rises for Kubernetes and MLOps specialists"
        )
        assertTrue(liveDigest.isLive)
        assertEquals("Hiring rises for Kubernetes and MLOps specialists", liveDigest.careerHeadline)
        assertEquals("Cloud division announces workforce reduction", liveDigest.layoffsHeadline)
        assertTrue(liveDigest.title.contains("MLOps Engineer"))

        val fallbackDigest = MarketPulseService.buildDailyDigestFromItems(
            targetCareer = "Backend Developer",
            layoffsHeadline = null,
            careerHeadline = null
        )
        assertFalse(fallbackDigest.isLive)
        assertTrue(fallbackDigest.body.contains("Backend Developer"))
    }
}
