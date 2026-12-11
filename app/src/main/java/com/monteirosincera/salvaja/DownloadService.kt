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
        DownloadStore.atualizar(item.id) {
            it.copy(estado = Estado.BAIXANDO, progresso = 0f, erro = null, detalhe = null, velocidade = "")
        }
        val pasta = File(cacheDir, "baixando/${item.id}").apply { deleteRecursively(); mkdirs() }
        try {
            Motor.aguardar()
            baixarComTentativas(item, pasta)

            if (DownloadStore.item(item.id)?.estado == Estado.CANCELADO) return
            mostrar(NOTIF_PROGRESSO, notificacao(item.titulo, "Salvando…", -1))

            val arquivo = pasta.listFiles()
                ?.filter { it.isFile && !it.name.endsWith(".part") && !it.name.endsWith(".ytdl") &&
                    it.extension.lowercase() !in setOf("jpg", "webp", "png", "json") &&
                    (!item.audio || it.extension.lowercase() in setOf("mp3", "m4a", "aac", "opus", "ogg", "webm", "mka", "flac", "wav")) }
                ?.maxByOrNull { it.length() }
                ?: error("Arquivo não encontrado")
            val tamanho = arquivo.length()
            val uri = Armazenamento.salvar(this, arquivo, item.audio)
            DownloadStore.atualizar(item.id) {
                it.copy(estado = Estado.CONCLUIDO, progresso = 100f, uri = uri.toString(), tamanho = tamanho, velocidade = "")
            }
            avisarPronto(item)
        } catch (e: Throwable) {
            android.util.Log.e("SalvaJa", "falha no download ${item.url}", e)
            if (DownloadStore.item(item.id)?.estado != Estado.CANCELADO) {
                DownloadStore.atualizar(item.id) {
                    it.copy(estado = Estado.ERRO, erro = Motor.mensagemAmigavel(e), detalhe = Motor.detalhe(e), velocidade = "")
                }
            }
        } finally {
            pasta.deleteRecursively()
        }
    }

    /**
     * O YouTube às vezes bloqueia (erro 403) um tipo de "cliente". Quando isso acontece,
     * o app tenta sozinho outros clientes, e por último a qualidade 360p.
     */
    private fun baixarComTentativas(item: DownloadItem, pasta: File) {
        val youtube = Sites.siteDe(item.url)?.nome == "YouTube"
        val clientes = if (youtube) listOf<String?>(null, "padrao") else listOf<String?>(null)
        var ultimoErro: Throwable? = null
        val qualidades = if (item.audio || item.qualidade == "360") listOf(item.qualidade) else listOf(item.qualidade, "seguro")
        for (q in qualidades) for (cliente in clientes) {
            if (DownloadStore.item(item.id)?.estado == Estado.CANCELADO) throw ultimoErro ?: IllegalStateException("cancelado")
            try {
                pasta.deleteRecursively(); pasta.mkdirs()
                executar(item, pasta, q, cliente)
                return
            } catch (e: Throwable) {
                ultimoErro = e
                val t = (e.message ?: "").lowercase()
                android.util.Log.w("SalvaJa", "falhou (qualidade=$q cliente=$cliente)", e)
                val bloqueio = "403" in t || "forbidden" in t || "po token" in t || "requested format" in t ||
                    "empty" in t || "unable to download" in t
                if (!bloqueio) throw e
                DownloadStore.atualizar(item.id, salvarAgora = false) { it.copy(velocidade = "Tentando outro jeito…", progresso = 0f) }
            }
        }
        throw ultimoErro ?: IllegalStateException("falhou")
    }

    private val regexVelocidade = Regex("""at\s+([\d.]+\s*[KMG]i?B/s)""")

    private fun executar(item: DownloadItem, pasta: File, qualidade: String, cliente: String?) {
        // Reaproveita o que já foi lido quando a janela de qualidade abriu (começa na hora)
        val info = if (cliente == null) {
            runCatching { kotlinx.coroutines.runBlocking { Motor.info(item.url) } }
            Motor.arquivoInfo(item.url)
        } else null
        val base = if (info != null) YoutubeDLRequest(emptyList<String>()).apply { addOption("--load-info-json", info.absolutePath) }
                   else YoutubeDLRequest(item.url)
        val clienteYt = cliente?.takeIf { it != "padrao" }
        val pedido = Motor.basico(base).apply {
            addOption("--no-mtime")
            addOption("--restrict-filenames")
            addOption("-N", "4") // baixa 4 pedaços ao mesmo tempo
            if (clienteYt != null) addOption("--extractor-args", "youtube:player_client=$clienteYt")
            addOption("-o", pasta.absolutePath + "/%(title).70B.%(ext)s")
            when (qualidade) {
                "mp3" -> {
                    addOption("-f", "ba[ext=m4a]/ba/b")
                    addOption("-x")
                    addOption("--audio-format", "mp3")
                    addOption("--audio-quality", "2")
                }
                "m4a" -> {
                    // "Rápido": pega só o som, sem converter (se vier vídeo, separa o áudio)
                    addOption("-f", "ba[ext=m4a]/ba/b")
                    addOption("-x")
                    addOption("--audio-format", "m4a")
                }
                "360", "seguro" -> addOption("-f", "18/b[height<=360][ext=mp4]/b[height<=480]/bv*[height<=360]+ba/b")
                else -> {
                    val q = qualidade.toIntOrNull() ?: 720
                    addOption("-f", "bv*[height<=$q][ext=mp4]+ba[ext=m4a]/bv*[height<=$q]+ba/b[height<=$q]/b")
                    addOption("--merge-output-format", "mp4")
                }
            }
        }
        YoutubeDL.getInstance().execute(pedido, item.id) { progresso, eta, linha ->
            val p = progresso.coerceIn(0f, 100f)
            val vel = regexVelocidade.find(linha)?.groupValues?.get(1)?.replace("i", "")?.uppercase() ?: ""
            DownloadStore.atualizar(item.id, salvarAgora = false) {
                it.copy(progresso = p, eta = eta, velocidade = if (vel.isNotBlank()) vel else it.velocidade)
            }
            val agora = System.currentTimeMillis()
            if (agora - ultimaNotificacao > 700) {
                ultimaNotificacao = agora
                val falta = if (eta > 0) " · falta ${com.monteirosincera.salvaja.ui.formatarTempo(eta)}" else ""
                mostrar(NOTIF_PROGRESSO, notificacao(item.titulo, "${p.toInt()}% · $vel$falta", p.toInt()))
            }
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
