package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.MainActivity
import com.example.R
import com.example.data.DailyNewsDigest
import com.example.data.MarketPulseService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.concurrent.TimeUnit

object DailyCareerNotifications {
    const val CHANNEL_ID = "horizon_daily_career_pulse"
    const val CHANNEL_NAME = "Career & Layoff Alerts"
    const val BASE_NOTIFICATION_ID = 4108
    const val EXTRA_OPEN_SCREEN = "open_screen"
    const val TARGET_MARKET_PULSE = "MarketPulse"
    const val WORK_NAME = "horizon_daily_career_pulse_work"
    const val WORK_TAG = "horizon_daily_career_pulse_tag"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Automatic career industry updates and tech layoff alerts"
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun notificationIdForHour(hourOfDay: Int): Int {
        val slot = (hourOfDay.coerceIn(0, 23) / 6).coerceIn(0, 3)
        return BASE_NOTIFICATION_ID + slot
    }

    fun postDigestNotification(context: Context, digest: DailyNewsDigest): Boolean {
        return postDigestNotification(
            context = context,
            title = digest.title,
            body = digest.body,
            careerHeadline = digest.careerHeadline,
            layoffsHeadline = digest.layoffsHeadline
        )
    }

    fun postDigestNotification(
        context: Context,
        title: String,
        body: String,
        careerHeadline: String? = null,
        layoffsHeadline: String? = null
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false

        ensureChannel(context)

        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val notificationId = notificationIdForHour(currentHour)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_SCREEN, TARGET_MARKET_PULSE)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cleanCareer = careerHeadline?.trim()?.takeIf { it.isNotBlank() }
        val cleanLayoffs = layoffsHeadline?.trim()?.takeIf { it.isNotBlank() }

        val style: NotificationCompat.Style = if (cleanCareer != null || cleanLayoffs != null) {
            val inbox = NotificationCompat.InboxStyle()
                .setBigContentTitle(title)
                .setSummaryText("Tap to open Market Pulse")
            if (cleanCareer != null) inbox.addLine("Industry: $cleanCareer")
            if (cleanLayoffs != null) inbox.addLine("Layoffs: $cleanLayoffs")
            inbox
        } else {
            NotificationCompat.BigTextStyle().bigText(body)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_pulse)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(style)
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .addAction(
                R.drawable.ic_notification_pulse,
                "Open Market Pulse",
                pendingIntent
            )
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}

class DailyCareerPulseWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        if (!DailyNotificationScheduler.isDailyAlertsEnabled(applicationContext)) {
            return Result.success()
        }
        if (!DailyCareerNotifications.hasNotificationPermission(applicationContext)) {
            return Result.success()
        }

        val targetCareer = inputData.getString(KEY_INPUT_CAREER)
            ?.takeIf { it.isNotBlank() }
            ?: DailyNotificationScheduler.getSavedTargetCareer(applicationContext)

        val digest = MarketPulseService.fetchDailyNotificationDigest(
            context = applicationContext,
            targetCareer = targetCareer
        )

        if (!digest.isLive && runAttemptCount < MAX_TRANSIENT_RETRIES) {
            return Result.retry()
        }

        val posted = DailyCareerNotifications.postDigestNotification(
            context = applicationContext,
            digest = digest
        )
        if (posted) {
            DailyNotificationScheduler.recordDigestDelivered(applicationContext)
        }
        return Result.success(
            workDataOf(
                KEY_OUTPUT_LIVE to digest.isLive,
                KEY_OUTPUT_TITLE to digest.title
            )
        )
    }

    companion object {
        const val KEY_INPUT_CAREER = "target_career"
        const val KEY_OUTPUT_LIVE = "digest_is_live"
        const val KEY_OUTPUT_TITLE = "digest_title"
        private const val MAX_TRANSIENT_RETRIES = 2
    }
}

object DailyNotificationScheduler {
    private const val PREFS_NAME = "horizon_notifications_prefs"
    private const val KEY_DAILY_ALERTS_ENABLED = "daily_alerts_enabled"
    private const val KEY_TARGET_CAREER = "saved_target_career"
    private const val KEY_PERMISSION_PROMPTED = "notification_permission_prompted"
    private const val KEY_LAST_DIGEST_AT = "last_digest_sent_at"
    private const val KEY_SCHEDULE_VERSION = "schedule_cadence_version"

    // Automatic 6-hour background cadence delivers 3-4 alerts per 24h day, even when app is closed.
    const val AUTO_INTERVAL_HOURS = 6L
    const val FLEX_INTERVAL_MINUTES = 45L
    const val INITIAL_DELAY_MINUTES = 15L
    const val CURRENT_SCHEDULE_VERSION = 2

    fun isDailyAlertsEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_DAILY_ALERTS_ENABLED, true)
    }

    fun setDailyAlertsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DAILY_ALERTS_ENABLED, enabled)
            .apply()
        if (enabled) {
            ensureScheduled(context, replaceExisting = true)
        } else {
            WorkManager.getInstance(context)
                .cancelUniqueWork(DailyCareerNotifications.WORK_NAME)
        }
    }

    fun getSavedTargetCareer(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_TARGET_CAREER, "Software & AI Engineering")
            ?: "Software & AI Engineering"
    }

    fun updateTargetCareer(context: Context, targetCareer: String) {
        if (targetCareer.isBlank()) return
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TARGET_CAREER, targetCareer)
            .apply()
    }

    fun wasPermissionPrompted(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_PERMISSION_PROMPTED, false)
    }

    fun markPermissionPrompted(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PERMISSION_PROMPTED, true)
            .apply()
    }

    fun recordDigestDelivered(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_DIGEST_AT, System.currentTimeMillis())
            .apply()
    }

    fun buildAutomaticPeriodicRequest(targetCareer: String) =
        PeriodicWorkRequestBuilder<DailyCareerPulseWorker>(
            AUTO_INTERVAL_HOURS, TimeUnit.HOURS,
            FLEX_INTERVAL_MINUTES, TimeUnit.MINUTES
        )
            .setInitialDelay(INITIAL_DELAY_MINUTES, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .addTag(DailyCareerNotifications.WORK_TAG)
            .setInputData(
                workDataOf(DailyCareerPulseWorker.KEY_INPUT_CAREER to targetCareer)
            )
            .build()

    fun ensureScheduled(context: Context, replaceExisting: Boolean = false) {
        DailyCareerNotifications.ensureChannel(context)
        if (!isDailyAlertsEnabled(context)) return

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedVersion = prefs.getInt(KEY_SCHEDULE_VERSION, 1)
        val needsUpgrade = savedVersion < CURRENT_SCHEDULE_VERSION

        val request = buildAutomaticPeriodicRequest(getSavedTargetCareer(context))

        val policy = if (replaceExisting || needsUpgrade) {
            ExistingPeriodicWorkPolicy.UPDATE
        } else {
            ExistingPeriodicWorkPolicy.KEEP
        }

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            DailyCareerNotifications.WORK_NAME,
            policy,
            request
        )

        if (needsUpgrade) {
            prefs.edit().putInt(KEY_SCHEDULE_VERSION, CURRENT_SCHEDULE_VERSION).apply()
        }
    }

    fun observeDailyWorkScheduled(context: Context): Flow<Boolean> {
        return WorkManager.getInstance(context)
            .getWorkInfosForUniqueWorkFlow(DailyCareerNotifications.WORK_NAME)
            .map { infos ->
                infos.any {
                    it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING
                }
            }
    }
}
