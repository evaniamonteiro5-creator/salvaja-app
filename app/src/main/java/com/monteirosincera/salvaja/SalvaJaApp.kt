package com.monteirosincera.salvaja

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class SalvaJaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        criarCanais()
        DownloadStore.carregar(this)
        Motor.iniciar(this)
    }

    private fun criarCanais() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CANAL_DOWNLOADS, "Downloads", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Progresso dos downloads"
                setShowBadge(false)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(CANAL_PRONTO, "Downloads concluídos", NotificationManager.IMPORTANCE_DEFAULT)
        )
    }

    companion object {
        const val CANAL_DOWNLOADS = "downloads"
        const val CANAL_PRONTO = "prontos"
    }
}
