package com.monteirosincera.salvaja

import android.Manifest
import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File

/**
 * Baixa um vídeo de cada vez, mostrando o progresso na notificação.
 * Para sozinho quando a fila acaba (não fica rodando escondido).
 */
class DownloadService : Service() {

    private val escopo = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var trabalho: Job? = null
    private var ultimaNotificacao = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val tipo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC else 0
        ServiceCompat.startForeground(this, NOTIF_PROGRESSO, notificacao("Preparando…", "", -1), tipo)

        if (trabalho?.isActive != true) {
            trabalho = escopo.launch {
                while (true) {
                    val proximo = DownloadStore.proximoNaFila() ?: break
                    baixar(proximo)
                }
                ServiceCompat.stopForeground(this@DownloadService, ServiceCompat.STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private suspend fun baixar(item: DownloadItem) {
        DownloadStore.atualizar(item.id) { it.copy(estado = Estado.BAIXANDO, progresso = 0f, erro = null) }
        val pasta = File(cacheDir, "baixando/${item.id}").apply { deleteRecursively(); mkdirs() }
        try {
            Motor.aguardar()
            val pedido = YoutubeDLRequest(item.url).apply {
                addOption("--no-playlist")
                addOption("--no-mtime")
                addOption("--restrict-filenames")
                addOption("-o", pasta.absolutePath + "/%(title).70B.%(ext)s")
                when (item.qualidade) {
                    "mp3" -> {
                        addOption("-x")
                        addOption("--audio-format", "mp3")
                        addOption("--audio-quality", "0")
                        addOption("--embed-thumbnail")
                    }
                    "melhor" -> {
                        addOption("-f", "bv*+ba/b")
                        addOption("--merge-output-format", "mp4")
                    }
                    else -> {
                        val q = item.qualidade
                        addOption("-f", "bv*[height<=$q][ext=mp4]+ba[ext=m4a]/bv*[height<=$q]+ba/b[height<=$q]/b")
                        addOption("--merge-output-format", "mp4")
                    }
                }
            }

            YoutubeDL.getInstance().execute(pedido, item.id) { progresso, eta, _ ->
                val p = progresso.coerceIn(0f, 100f)
                DownloadStore.atualizar(item.id, salvarAgora = false) { it.copy(progresso = p, eta = eta) }
                val agora = System.currentTimeMillis()
                if (agora - ultimaNotificacao > 700) {
                    ultimaNotificacao = agora
                    mostrar(NOTIF_PROGRESSO, notificacao(item.titulo, "${p.toInt()}%", p.toInt()))
                }
            }

            if (DownloadStore.item(item.id)?.estado == Estado.CANCELADO) return
            mostrar(NOTIF_PROGRESSO, notificacao(item.titulo, "Salvando…", -1))

            val arquivo = pasta.listFiles()
                ?.filter { it.isFile && !it.name.endsWith(".part") && !it.name.endsWith(".ytdl") &&
                    it.extension.lowercase() !in setOf("jpg", "webp", "png") }
                ?.maxByOrNull { it.length() }
                ?: error("Arquivo não encontrado")
            val tamanho = arquivo.length()
            val uri = Armazenamento.salvar(this, arquivo, item.audio)
            DownloadStore.atualizar(item.id) {
                it.copy(estado = Estado.CONCLUIDO, progresso = 100f, uri = uri.toString(), tamanho = tamanho)
            }
            avisarPronto(item)
        } catch (e: Throwable) {
            android.util.Log.e("SalvaJa", "falha no download ${item.url}", e)
            if (DownloadStore.item(item.id)?.estado != Estado.CANCELADO) {
                DownloadStore.atualizar(item.id) { it.copy(estado = Estado.ERRO, erro = Motor.mensagemAmigavel(e)) }
            }
        } finally {
            pasta.deleteRecursively()
        }
    }

    private fun abrirApp(): PendingIntent = PendingIntent.getActivity(
        this, 0,
        Intent(this, MainActivity::class.java).putExtra(MainActivity.EXTRA_ABA, "downloads")
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun notificacao(titulo: String, texto: String, progresso: Int): Notification {
        val fila = DownloadStore.itens.value.count { it.estado == Estado.FILA }
        return NotificationCompat.Builder(this, SalvaJaApp.CANAL_DOWNLOADS)
            .setSmallIcon(R.drawable.ic_notificacao)
            .setContentTitle(titulo)
            .setContentText(if (fila > 0) "$texto · mais $fila na fila" else texto)
            .setProgress(100, progresso.coerceAtLeast(0), progresso < 0)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(abrirApp())
            .build()
    }

    private fun avisarPronto(item: DownloadItem) {
        val n = NotificationCompat.Builder(this, SalvaJaApp.CANAL_PRONTO)
            .setSmallIcon(R.drawable.ic_notificacao)
            .setContentTitle("Download concluído ✔")
            .setContentText(item.titulo)
            .setAutoCancel(true)
            .setContentIntent(abrirApp())
            .build()
        mostrar(item.id.hashCode(), n)
    }

    private fun mostrar(id: Int, n: Notification) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        NotificationManagerCompat.from(this).notify(id, n)
    }

    override fun onDestroy() {
        escopo.cancel()
        super.onDestroy()
    }

    companion object {
        private const val NOTIF_PROGRESSO = 1001

        fun baixar(ctx: Context, item: DownloadItem) {
            DownloadStore.adicionar(item)
            acordar(ctx)
        }

        fun acordar(ctx: Context) {
            ContextCompat.startForegroundService(ctx, Intent(ctx, DownloadService::class.java))
        }

        fun cancelar(id: String) {
            DownloadStore.atualizar(id) { it.copy(estado = Estado.CANCELADO) }
            runCatching { YoutubeDL.getInstance().destroyProcessById(id) }
        }

        fun tentarDeNovo(ctx: Context, id: String) {
            DownloadStore.atualizar(id) { it.copy(estado = Estado.FILA, progresso = 0f, erro = null) }
            acordar(ctx)
        }
    }
}
