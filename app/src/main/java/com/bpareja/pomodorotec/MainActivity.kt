package com.bpareja.pomodorotec

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.bpareja.pomodorotec.pomodoro.PomodoroViewModel
import androidx.activity.viewModels
import com.bpareja.pomodorotec.pomodoro.PomodoroScreen


class MainActivity : ComponentActivity() {

    private val viewModel: PomodoroViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.updateTimerData()

        setContent {
            PomodoroScreen(viewModel)
        }
        // Crear el canal de notificaciones
        createNotificationChannels()
        // Solicitar permiso para notificaciones en Android 13+
        requestNotificationPermission()

        }


    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.deleteNotificationChannel("pomodoro_channel") // canal viejo

            val focusChannel = NotificationChannel(
                CHANNEL_FOCUS, "Concentración", NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Avisos cuando empieza una sesión de concentración"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 100, 100, 100)
                enableLights(true)
                lightColor = android.graphics.Color.rgb(178, 34, 34)
            }
            val breakChannel = NotificationChannel(
                CHANNEL_BREAK, "Descanso", NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Avisos cuando empieza un descanso"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 500)
                enableLights(true)
                lightColor = android.graphics.Color.rgb(46, 139, 87)
            }
            manager.createNotificationChannels(listOf(focusChannel, breakChannel))
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    REQUEST_CODE
                )
            }
        }
    }

    companion object {
        const val CHANNEL_FOCUS = "pomodoro_focus"
        const val CHANNEL_BREAK = "pomodoro_break"
        private const val REQUEST_CODE = 1
        const val NOTIFICATION_ID = 1
    }
}