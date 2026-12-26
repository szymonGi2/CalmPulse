package com.example.calmpulse.service

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.calmpulse.MainActivity
import com.example.calmpulse.R
import com.example.calmpulse.model.LoudAlertPolicy
import com.example.calmpulse.model.NoiseLevel
import com.example.calmpulse.model.NoiseMonitor
import com.example.calmpulse.model.Sensitivity
import com.example.calmpulse.model.SensitivityStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Foreground Service that keeps [NoiseMonitor] measuring while the app is in the background.
 *
 * Android requires a visible (silent) notification for as long as the microphone is in use. The audio itself is
 * only analysed in RAM and never recorded (ADR-001, ADR-006).
 *
 * Start it from a visible screen only (Android 12+ forbids starting a microphone service from the background).
 */
class NoiseMonitorService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var alertJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    // InlinedApi: the constant (API 30) is inlined at compile time; ServiceCompat ignores the type below API 29.
    @SuppressLint("InlinedApi")
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        createChannel()
        try {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                buildNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            )
        } catch (e: Exception) {
            // Missing microphone permission or start not allowed (e.g. from the background): give up quietly.
            stopSelf()
            return START_NOT_STICKY
        }

        // If the measurement ends by itself (e.g. no microphone), do not keep a useless notification around.
        NoiseMonitor.start(scope, onFinished = { stopSelf() })
        watchLoudness()
        // Not sticky: after being killed we must not restart from the background (the microphone would be refused).
        return START_NOT_STICKY
    }

    /**
     * Sends ONE gentle notification when the noise stays above the limit of the chosen [Sensitivity], and another
     * one only after it has calmed down for [CALM_HOLD_MS] without interruption (see [LoudAlertPolicy]).
     */
    private fun watchLoudness() {
        if (alertJob?.isActive == true) return

        val policy = LoudAlertPolicy(CALM_HOLD_MS)
        alertJob = scope.launch {
            val sensitivity = SensitivityStore.sensitivity(this@NoiseMonitorService)
                .stateIn(this, SharingStarted.Eagerly, Sensitivity.DEFAULT)
            NoiseMonitor.smoothedDb.collect { db ->
                val chosen = sensitivity.value
                if (policy.shouldNotify(db, chosen.thresholdDb, chosen.holdMs, SystemClock.elapsedRealtime())) {
                    notifyLoud(NoiseMonitor.noiseLevel.value)
                }
            }
        }
    }

    @SuppressLint("MissingPermission") // checked with areNotificationsEnabled(); the permission is optional
    private fun notifyLoud(level: NoiseLevel) {
        val manager = NotificationManagerCompat.from(this)
        if (!manager.areNotificationsEnabled()) return

        // Gentle on purpose (docs/skills/autism-ux-guidelines.md): no sound, only a short soft vibration.
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(ALERT_CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(getString(R.string.notif_alert_channel_name))
                .setDescription(getString(R.string.notif_alert_channel_description))
                .setShowBadge(false)
                .setSound(null, null)
                .setVibrationEnabled(true)
                .setVibrationPattern(longArrayOf(0, 180))
                .build()
        )

        val notification = NotificationCompat.Builder(this, ALERT_CHANNEL_ID)
            .setSmallIcon(R.drawable.unmuted_icon)
            .setContentTitle(getString(R.string.notif_alert_title))
            .setContentText(getString(R.string.notif_alert_text, getString(level.soundLabelRes).lowercase(Locale.getDefault())))
            .setColor(0xFFD4A373.toInt()) // SoftTerracotta
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setSilent(false) // the channel decides: no sound, soft vibration
            .setContentIntent(
                PendingIntent.getActivity(
                    this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
                )
            )
            .build()
        manager.notify(ALERT_NOTIFICATION_ID, notification)
    }

    override fun onDestroy() {
        NoiseMonitor.stop()
        scope.cancel()
        super.onDestroy()
    }

    private fun createChannel() {
        val channel = NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_LOW)
            .setName(getString(R.string.notif_channel_name))
            .setDescription(getString(R.string.notif_channel_description))
            .setShowBadge(false)
            .setSound(null, null)
            .setVibrationEnabled(false)
            .build()
        NotificationManagerCompat.from(this).createNotificationChannel(channel)
    }

    private fun buildNotification() = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(R.drawable.unmuted_icon)
        .setContentTitle(getString(R.string.notif_title))
        .setContentText(getString(R.string.notif_text))
        .setOngoing(true)
        .setSilent(true)
        .setOnlyAlertOnce(true)
        .setCategory(NotificationCompat.CATEGORY_SERVICE)
        .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        .setContentIntent(
            PendingIntent.getActivity(
                this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
            )
        )
        .addAction(
            0, getString(R.string.notif_stop),
            PendingIntent.getService(
                this, 1,
                Intent(this, NoiseMonitorService::class.java).setAction(ACTION_STOP),
                PendingIntent.FLAG_IMMUTABLE
            )
        )
        .build()

    companion object {
        private const val CHANNEL_ID = "noise_monitoring"
        private const val NOTIFICATION_ID = 1

        private const val ALERT_CHANNEL_ID = "loud_environment"
        private const val ALERT_NOTIFICATION_ID = 2

        /** How long the environment must stay calm (below LOUD) before a new loud episode may notify again. */
        private const val CALM_HOLD_MS = 30_000L
        private const val ACTION_STOP = "com.example.calmpulse.action.STOP_MONITORING"

        /** Starts listening (also in the background). Call from a visible screen, with `RECORD_AUDIO` granted. */
        fun start(context: Context) {
            // Without the microphone permission the service could not call startForeground() with the microphone
            // type, and Android would crash the app ("did not call startForeground in time"). So do not start it.
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
            if (!granted) return
            ContextCompat.startForegroundService(context, Intent(context, NoiseMonitorService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, NoiseMonitorService::class.java))
        }
    }
}
