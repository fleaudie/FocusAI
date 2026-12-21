package com.fleaudie.focusai.data.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.*
import com.fleaudie.focusai.core.model.*
import com.fleaudie.focusai.domain.repository.WorkspaceRepository
import com.fleaudie.focusai.domain.usecase.Productivity
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WorkerDependencies {
    fun workspaceRepository(): WorkspaceRepository
}

object ReminderScheduler {
    private const val PERIODIC = "focusai-reminders"
    private const val TIMER = "focusai-timer"
    fun schedule(context: Context, enabled: Boolean, timer: ActiveTimer?) {
        val manager = WorkManager.getInstance(context)
        if (enabled) {
            manager.enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<ReminderWorker>(15, TimeUnit.MINUTES).build())
        } else manager.cancelUniqueWork(PERIODIC)
        val end = timer?.endsAt
        if (end == null) manager.cancelUniqueWork(TIMER)
        else manager.enqueueUniqueWork(TIMER, ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<ReminderWorker>().setInitialDelay((end - System.currentTimeMillis()).coerceAtLeast(0), TimeUnit.MILLISECONDS)
                .setInputData(workDataOf("timerOnly" to true)).build())
    }
}

class ReminderWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        return try {
            val repository = EntryPointAccessors.fromApplication(applicationContext, WorkerDependencies::class.java).workspaceRepository()
            val now = System.currentTimeMillis()
            var finished = false
            repository.update { w ->
                val end = w.timer?.endsAt
                if (end != null && end <= now) {
                    finished = true
                    Productivity.finishTimer(w, now, Instant.ofEpochMilli(end).atZone(ZoneId.systemDefault()).toLocalDate())
                } else w
            }
            if (finished) notify("timer", "Session complete", "Take a moment to reset.")
            if (!inputData.getBoolean("timerOnly", false)) {
                val w = repository.snapshot()
                if (w.profile.reminders) {
                    val date = LocalDate.now()
                    val time = LocalTime.now()
                    val minute = time.hour * 60 + time.minute
                    val prefs = applicationContext.getSharedPreferences("reminder_delivery", Context.MODE_PRIVATE)
                    fun deliver(key: String, title: String, body: String) {
                        if (prefs.getString(key, null) != date.toString() && notify(key, title, body)) {
                            prefs.edit().putString(key, date.toString()).apply()
                        }
                    }
                    w.tasks.filter { !it.completed && it.date == date && (it.reminderMinute?.let { r -> minute >= r } == true) }
                        .forEach { deliver("task:${it.id}", it.title, "Scheduled task reminder") }
                    w.habits.filter { !date.isBefore(it.started) && date.dayOfWeek.value in it.days &&
                        (it.reminderMinute?.let { r -> minute >= r } == true) && Productivity.count(w, it, date) < it.target }
                        .forEach { deliver("habit:${it.id}", it.title, "Time for your habit check-in") }
                }
            }
            Result.success()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private fun notify(key: String, title: String, body: String): Boolean {
        val context = applicationContext
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return false
        val manager = context.getSystemService(NotificationManager::class.java)
        if (!manager.areNotificationsEnabled()) return false
        manager.createNotificationChannel(NotificationChannel("focusai_reminders", "FocusAI reminders", NotificationManager.IMPORTANCE_DEFAULT))
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pending = intent?.let { PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT) }
        manager.notify(key.hashCode(), NotificationCompat.Builder(context, "focusai_reminders")
            .setSmallIcon(com.fleaudie.focusai.data.R.drawable.ic_focusai_notification).setContentTitle(title).setContentText(body)
            .setContentIntent(pending).setAutoCancel(true).setVisibility(NotificationCompat.VISIBILITY_PRIVATE).build())
        return true
    }
}
