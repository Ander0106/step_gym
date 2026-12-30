package com.step_gym.app

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.content.Intent
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.core.content.getSystemService
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.app.recordatorio.RecordatorioReceiver
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Activar el recordatorio, recibir el aviso y no recibirlo si ya se está entrenando. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "es-w400dp-h860dp")
class RecordatorioAppTest {
    @get:Rule
    val regla = createAndroidComposeRule<MainActivity>()

    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val alarmas get() = shadowOf(app.getSystemService<AlarmManager>()).scheduledAlarms
    private val avisos get() = shadowOf(app.getSystemService<NotificationManager>())

    @Test
    fun `avisa los dias elegidos salvo si ya esta entrenando`() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        regla.elegirPlan()
        assertEquals(0, alarmas.size)
        regla.tocar("Ajustes")
        regla.tocar("Recordatorios")
        regla.onNodeWithText("Recordarme entrenar").performClick()
        regla.esperar("Hora")
        regla.waitUntil(10_000) { alarmas.size == 1 }
        avisar()
        regla.waitUntil(10_000) { avisos.size() == 1 }
        assertEquals("Hoy es día de entrenar", avisos.allNotifications.single().extras.getString("android.title"))
        assertEquals("Solo queda programado el siguiente", 1, alarmas.size)

        app.getSystemService<NotificationManager>()!!.cancelAll()
        regla.onNodeWithContentDescription("Volver").performClick()
        // Ajustes muestra la hora elegida en lugar de "No".
        regla.esperar("Recordatorios")
        regla.waitUntil(5_000) { regla.onAllNodes(hasText("No")).fetchSemanticsNodes().isEmpty() }
        regla.tocar("Hoy")
        regla.tocar("Empezar")
        regla.esperar("Serie 1")
        avisar()
        assertEquals(0, avisos.size())
    }

    private fun avisar() {
        app.sendBroadcast(Intent(app, RecordatorioReceiver::class.java).setAction(RecordatorioReceiver.RECORDAR))
        regla.waitForIdle()
        shadowOf(android.os.Looper.getMainLooper()).idle()
        Thread.sleep(500)
    }
}
