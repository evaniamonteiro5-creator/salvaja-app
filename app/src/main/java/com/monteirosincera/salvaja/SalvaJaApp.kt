package com.monteirosincera.salvaja

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class SalvaJaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        registrarErros()
        criarCanais()
        DownloadStore.carregar(this)
        Feed.iniciar(this)
        ContaYoutube.iniciar(this)
        Motor.iniciar(this)
    }

    /** Se o app fechar sozinho, guarda o motivo para mostrar na próxima vez. */
    private fun registrarErros() {
        val anterior = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, erro ->
            runCatching {
                val texto = "SalvaJá ${packageManager.getPackageInfo(packageName, 0).versionName} · " +
                    "Android ${android.os.Build.VERSION.RELEASE} · ${android.os.Build.MODEL}\n\n" +
                    android.util.Log.getStackTraceString(erro)
                java.io.File(filesDir, ARQUIVO_ERRO).writeText(texto.take(6000))
            }
            anterior?.uncaughtException(thread, erro)
        }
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
        const val ARQUIVO_ERRO = "ultimo_erro.txt"
    }
}
