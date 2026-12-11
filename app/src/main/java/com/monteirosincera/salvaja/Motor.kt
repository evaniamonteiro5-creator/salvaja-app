package com.monteirosincera.salvaja

import android.content.Context
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File

/** Uma opção da janela "Baixar vídeo como". */
data class Opcao(val id: String, val rotulo: String, val audio: Boolean)

object Opcoes {
    val M4A = Opcao("m4a", "Rápido", audio = true)
    val MP3 = Opcao("mp3", "MP3 clássico", audio = true)
    val V360 = Opcao("360", "Rápido (360p)", audio = false)
    val V720 = Opcao("720", "Alta qualidade (720p)", audio = false)
    val MAIS = listOf(
        Opcao("1080", "Full HD (1080p)", false),
        Opcao("1440", "2K (1440p)", false),
        Opcao("2160", "4K (2160p)", false),
        Opcao("480", "480p", false),
        Opcao("240", "Econômico (240p)", false),
    )
    val MUSICA = listOf(M4A, MP3)
    val VIDEO = listOf(V360, V720)
}

/** Informações do vídeo (buscadas em segundo plano só para mostrar os tamanhos). */
data class InfoVideo(
    val url: String,
    val titulo: String,
    val capa: String?,
    val duracao: Long,
    val alturaMax: Int,
    val tamanhos: Map<String, Long>,
)

/** Motor de download: yt-dlp + ffmpeg rodando dentro do próprio celular. */
object Motor {
    private val escopo = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _pronto = MutableStateFlow(false)
    val pronto: StateFlow<Boolean> = _pronto
    @Volatile var erroInicio: String? = null
        private set
    private var pastaCache: File? = null
    val caminhoCache: String? get() = pastaCache?.absolutePath

    fun iniciar(ctx: Context) {
        val app = ctx.applicationContext
        pastaCache = File(app.filesDir, "ytdlp-cache").apply { mkdirs() }
        pastaInfo = File(app.cacheDir, "info").apply { mkdirs() }
        escopo.launch {
            try {
                YoutubeDL.getInstance().init(app)
                FFmpeg.getInstance().init(app)
                _pronto.value = true
                atualizarSePreciso(app)
                aquecer(app)
            } catch (e: Throwable) {
                erroInicio = e.message ?: e.toString()
            }
        }
    }

    /** Opções comuns. O cache guarda dados do YouTube entre um vídeo e outro (fica bem mais rápido). */
    fun basico(req: YoutubeDLRequest, comConta: Boolean = true): YoutubeDLRequest = req.apply {
        pastaCache?.let { addOption("--cache-dir", it.absolutePath) }
        if (comConta) ContaYoutube.caminho?.let { addOption("--cookies", it) }
        addOption("--no-playlist")
        addOption("--no-warnings")
        addOption("--socket-timeout", "20")
        addOption("--retries", "5")
        addOption("--fragment-retries", "5")
    }

    /** Os sites mudam sempre; o yt-dlp é atualizado no máximo 1x por dia. */
    private fun atualizarSePreciso(ctx: Context) {
        val prefs = ctx.getSharedPreferences("motor", Context.MODE_PRIVATE)
        val ultima = prefs.getLong("ultima_atualizacao_nightly", 0)
        if (System.currentTimeMillis() - ultima < 12 * 60 * 60 * 1000L) return
        try {
            YoutubeDL.getInstance().updateYoutubeDL(ctx, YoutubeDL.UpdateChannel.NIGHTLY)
            prefs.edit().putLong("ultima_atualizacao_nightly", System.currentTimeMillis()).apply()
        } catch (_: Throwable) { /* sem internet: tenta na próxima */ }
    }

    /**
     * "Aquece" o motor: lê um vídeo curtinho em segundo plano para guardar no cache
     * os dados do YouTube. Assim o primeiro download da pessoa já começa rápido.
     */
    private fun aquecer(ctx: Context) {
        val prefs = ctx.getSharedPreferences("motor", Context.MODE_PRIVATE)
        if (System.currentTimeMillis() - prefs.getLong("ultimo_aquecimento_tv", 0) < 3 * 60 * 60 * 1000L) return
        runCatching {
            val req = basico(YoutubeDLRequest("https://www.youtube.com/watch?v=jNQXAC9IVRw")).apply {
                addOption("--extractor-args", "youtube:player_client=$CLIENTE_YT")
                addOption("--simulate"); addOption("--quiet")
            }
            YoutubeDL.getInstance().execute(req)
            prefs.edit().putLong("ultimo_aquecimento_tv", System.currentTimeMillis()).apply()
        }
    }

    suspend fun aguardar() {
        if (erroInicio != null) throw IllegalStateException("O motor não iniciou: $erroInicio")
        pronto.first { it }
    }

    private val cacheInfo = HashMap<String, InfoVideo>()
    private val emAndamento = HashMap<String, kotlinx.coroutines.Deferred<InfoVideo>>()
    private var pastaInfo: File? = null

    /** Arquivo com tudo que o motor leu do vídeo (reaproveitado no download, sem ler de novo). */
    fun arquivoInfo(url: String): File? = pastaInfo?.let { File(it, url.hashCode().toString() + ".json") }
        ?.takeIf { it.exists() && System.currentTimeMillis() - it.lastModified() < 2 * 60 * 60 * 1000L }

    /** Lê o vídeo uma vez só: se já está lendo, espera a mesma leitura. */
    suspend fun info(url: String): InfoVideo {
        cacheInfo[url]?.let { return it }
        val tarefa = synchronized(emAndamento) {
            emAndamento.getOrPut(url) { escopo.async { lerInfo(url) } }
        }
        return try { tarefa.await() } finally { synchronized(emAndamento) { if (tarefa.isCompleted) emAndamento.remove(url) } }
    }

    private data class Fmt(
        val id: String, val altura: Int, val video: Boolean, val audio: Boolean,
        val ext: String, val tam: Long, val tbr: Double,
    )

    private suspend fun lerInfo(url: String): InfoVideo = withContext(Dispatchers.IO) {
        aguardar()
        val bruto = lerRapido(url) ?: YoutubeDL.getInstance().execute(basico(YoutubeDLRequest(url)).apply { addOption("-J") }).out
        val j = JSONObject(bruto)
        runCatching { pastaInfo?.let { File(it, url.hashCode().toString() + ".json").writeText(bruto) } }
        val formatos = j.optJSONArray("formats")
        val lista = mutableListOf<Fmt>()
        if (formatos != null) for (k in 0 until formatos.length()) {
            val f = formatos.optJSONObject(k) ?: continue
            val vc = f.optString("vcodec", "none")
            val ac = f.optString("acodec", "none")
            val tam = f.optLong("filesize", 0).takeIf { it > 0 } ?: f.optLong("filesize_approx", 0)
            lista += Fmt(
                f.optString("format_id"), f.optInt("height", 0),
                vc != "none" && vc.isNotBlank(), ac != "none" && ac.isNotBlank(),
                f.optString("ext"), tam, f.optDouble("tbr", 0.0),
            )
        }
        val audios = lista.filter { it.audio && !it.video }.sortedByDescending { it.tbr }
        val tamAudio = (audios.firstOrNull { it.ext == "m4a" } ?: audios.firstOrNull())?.tam ?: 0
        fun tamVideo(h: Int): Long {
            val v = lista.filter { it.video && !it.audio && it.altura in 1..h }
                .sortedWith(compareByDescending<Fmt> { it.altura }.thenByDescending { it.ext == "mp4" }.thenByDescending { it.tbr })
                .firstOrNull() ?: return 0
            return if (v.tam > 0) v.tam + tamAudio else 0
        }
        val tamanhos = HashMap<String, Long>()
        tamanhos["m4a"] = tamAudio
        tamanhos["mp3"] = if (tamAudio > 0) (tamAudio * 1.1).toLong() else 0
        listOf(240, 360, 480, 720, 1080, 1440, 2160).forEach { tamanhos[it.toString()] = tamVideo(it) }
        lista.firstOrNull { it.id == "18" }?.tam?.takeIf { it > 0 }?.let { tamanhos["360"] = it }

        InfoVideo(
            url = url,
            titulo = j.optString("title", "Vídeo"),
            capa = j.optString("thumbnail").ifBlank { null },
            duracao = j.optDouble("duration", 0.0).toLong(),
            alturaMax = lista.filter { it.video }.maxOfOrNull { it.altura } ?: 0,
            tamanhos = tamanhos,
        ).also { cacheInfo[url] = it }
    }

    /** Caminho único do YouTube usado para ler os vídeos (aceita a conta e tem até 4K). */
    const val CLIENTE_YT = "tv"

    /**
     * Jeito rápido do YouTube: pede o vídeo por UM caminho só ("TV"), em vez de 2 ou 3.
     * Cada caminho tem um desafio que o celular precisa resolver, então um só = bem menos espera.
     * Se não der, o app usa o jeito normal (todos os caminhos).
     */
    private fun lerRapido(url: String): String? {
        if (Sites.siteDe(url)?.nome != "YouTube") return null
        return runCatching {
            val req = basico(YoutubeDLRequest(url)).apply {
                addOption("--extractor-args", "youtube:player_client=$CLIENTE_YT")
                addOption("-J")
            }
            val out = YoutubeDL.getInstance().execute(req).out
            val formatos = JSONObject(out).optJSONArray("formats")
            out.takeIf { formatos != null && formatos.length() > 3 }
        }.onFailure { android.util.Log.w("SalvaJa", "caminho único falhou, usando o normal", it) }.getOrNull()
    }

    /** Linha principal do erro (para mostrar como "detalhe"). */
    fun detalhe(e: Throwable): String {
        val linhas = (e.message ?: e.toString()).lines().map { it.trim() }.filter { it.isNotBlank() }
        return (linhas.lastOrNull { it.startsWith("ERROR") } ?: linhas.lastOrNull() ?: "").take(250)
    }

    fun mensagemAmigavel(e: Throwable): String {
        val t = (e.message ?: "").lowercase()
        return when {
            "not a bot" in t || "confirm you" in t ->
                if (ContaYoutube.conectado) "O YouTube pediu verificação. Espere uns minutos e tente de novo."
                else "O YouTube pediu login. Toque em \"Entrar no YouTube\" e depois tente de novo."
            "private" in t || "sign in" in t -> "Esse vídeo é privado ou pede login."
            "unavailable" in t || "not available" in t || "404" in t -> "Vídeo indisponível."
            "unsupported url" in t -> "Esse link não tem vídeo para baixar."
            "network" in t || "resolve" in t || "timed out" in t -> "Sem internet ou conexão fraca."
            "403" in t -> "O site bloqueou o download. Toque em tentar de novo."
            else -> "Não consegui baixar esse vídeo."
        }
    }
}
