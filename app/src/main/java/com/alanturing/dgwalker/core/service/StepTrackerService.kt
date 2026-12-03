package com.alanturing.dgwalker.core.service

import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import androidx.core.app.ServiceCompat
import com.alanturing.dgwalker.R
import com.alanturing.dgwalker.features.data.local.TokenManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@AndroidEntryPoint
class StepTrackerService : Service(), SensorEventListener {

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
    }

    @Inject
    lateinit var tokenManager: TokenManager
    @Inject
    lateinit var stepRewardProcessor: StepRewardProcessor

    private lateinit var sensorManager: SensorManager
    private var stepCounterSensor: Sensor? = null
    private var stepDetectorSensor: Sensor? = null

    private var currentDate = LocalDate.now().toString()
    private var baseSteps = 0
    private var isBaseStepsLoaded = false
    private var initialStepCount = -1f
    private var sessionSteps = 0
    private var lastProcessedCheckSteps = -1

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        stepDetectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        StepNotificationHelper.createNotificationChannels(this)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                if (!isBaseStepsLoaded) {
                    serviceScope.launch {
                        baseSteps = tokenManager.getUserStepsSync()
                        isBaseStepsLoaded = true
                        currentDate = LocalDate.now().toString()
                        updateNotification()
                    }
                }
                startServiceForeground()
                registerSensors()
            }
            ACTION_STOP -> {
                saveStepsToDataStore()
                unregisterSensors()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun startServiceForeground() {
        val currentTotalSteps = baseSteps + sessionSteps
        val notification = StepNotificationHelper.buildNotification(this, currentTotalSteps)
        ServiceCompat.startForeground(
            this,
            StepNotificationHelper.NOTIFICATION_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH,
        )
    }

    private fun registerSensors() {
        stepCounterSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        stepDetectorSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    private fun unregisterSensors() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if ((event == null) || !isBaseStepsLoaded) return

        val today = LocalDate.now().toString()
        if (today != currentDate) {
            currentDate = today
            baseSteps = 0
            sessionSteps = 0
            initialStepCount = if (event.sensor.type == Sensor.TYPE_STEP_COUNTER) event.values[0] else -1f
            serviceScope.launch {
                tokenManager.checkAndResetIfNewDay()
                updateNotification(0)
            }
            return
        }

        if (event.sensor.type == Sensor.TYPE_STEP_COUNTER) {
            val totalStepsFromSensor = event.values[0]
            if (initialStepCount == -1f) {
                initialStepCount = totalStepsFromSensor
            }
            val counterSteps = (totalStepsFromSensor - initialStepCount).toInt().coerceAtLeast(0)
            sessionSteps = maxOf(sessionSteps, counterSteps)
        } else if (event.sensor.type == Sensor.TYPE_STEP_DETECTOR) {
            sessionSteps++
        }

        val currentTotalSteps = baseSteps + sessionSteps
        saveStepsToDataStore(currentTotalSteps)
        updateNotification(currentTotalSteps)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun saveStepsToDataStore(totalSteps: Int = baseSteps + sessionSteps) {
        if (totalSteps < 0) return
        serviceScope.launch {
            tokenManager.saveUserSteps(totalSteps)

            if ((lastProcessedCheckSteps == -1) || ((totalSteps - lastProcessedCheckSteps) >= 10)) {
                val result = stepRewardProcessor() ?: return@launch
                lastProcessedCheckSteps = totalSteps

                if (result.levelUps.isNotEmpty()) {
                    val names = result.levelUps.joinToString { "${it.nickname} (Nv.${it.newLevel})" }
                    StepNotificationHelper.notifyRewardEvent(
                        context = this@StepTrackerService,
                        notificationId = StepNotificationHelper.LEVEL_UP_NOTIFICATION_ID,
                        title = getString(R.string.notification_level_up_title),
                        message = getString(R.string.notification_level_up_text, names),
                    )
                }

                if (result.hasRareDrop) {
                    val rareNames = result.rareDrops.joinToString { "${it.item.name} x${it.quantity}" }

                    StepNotificationHelper.notifyRewardEvent(
                        context = this@StepTrackerService,
                        notificationId = StepNotificationHelper.RARE_DROP_NOTIFICATION_ID,
                        title = getString(R.string.notification_rare_drop_title),
                        message = getString(R.string.notification_rare_drop_text, rareNames),
                    )
                }
            }
        }
    }

    private fun updateNotification(totalSteps: Int = baseSteps + sessionSteps) {
        val notification = StepNotificationHelper.buildNotification(this, totalSteps)
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(StepNotificationHelper.NOTIFICATION_ID, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterSensors()
        saveStepsToDataStore()
        serviceScope.cancel()
    }
}
