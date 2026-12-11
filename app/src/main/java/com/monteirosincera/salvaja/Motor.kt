package com.monteirosincera.salvaja

import android.content.Context
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class Opcao(val id: String, val rotulo: String, val audio: Boolean, val tamanho: Long = 0)

data class InfoVideo(
    val url: String,
    val titulo: String,
    val autor: String,
    val capa: String?,
    val duracao: Int,
    val opcoes: List<Opcao>,
)

/** Motor de download: yt-dlp + ffmpeg rodando dentro do próprio celular. */
object Motor {
    private val escopo = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _pronto = MutableStateFlow(false)
    val pronto: StateFlow<Boolean> = _pronto
    @Volatile var erroInicio: String? = null
        private set

    private val QUALIDADES = listOf(2160, 1440, 1080, 720, 480, 360, 240)

    fun iniciar(ctx: Context) {
        val app = ctx.applicationContext
        escopo.launch {
            try {
                YoutubeDL.getInstance().init(app)
                FFmpeg.getInstance().init(app)
                _pronto.value = true
                atualizarSePreciso(app)
            } catch (e: Throwable) {
                erroInicio = e.message ?: e.toString()
            }
        }
    }

    /** Os sites mudam sempre; o yt-dlp é atualizado no máximo 1x por dia. */
    private fun atualizarSePreciso(ctx: Context) {
        val prefs = ctx.getSharedPreferences("motor", Context.MODE_PRIVATE)
        val ultima = prefs.getLong("ultima_atualizacao", 0)
        if (System.currentTimeMillis() - ultima < 24 * 60 * 60 * 1000L) return
        try {
            YoutubeDL.getInstance().updateYoutubeDL(ctx, YoutubeDL.UpdateChannel.STABLE)
            prefs.edit().putLong("ultima_atualizacao", System.currentTimeMillis()).apply()
        } catch (_: Throwable) { /* sem internet: tenta na próxima */ }
    }

    suspend fun aguardar() {
        if (erroInicio != null) throw IllegalStateException("O motor não iniciou: $erroInicio")
        pronto.first { it }
    }

    suspend fun info(url: String): InfoVideo = withContext(Dispatchers.IO) {
        aguardar()
        val i = YoutubeDL.getInstance().getInfo(url)
        val formatos = i.formats ?: arrayListOf()
        val alturas = formatos
            .filter { (it.vcodec ?: "none") != "none" && it.height > 0 }
            .map { it.height }
            .toSet()
        val maior = alturas.maxOrNull() ?: 0
        val opcoes = mutableListOf<Opcao>()
        for (q in QUALIDADES) {
            if (q <= maior && alturas.any { it >= q }) {
                val rotulo = when (q) { 2160 -> "4K"; 1440 -> "2K"; else -> "${q}p" }
                opcoes += Opcao(q.toString(), rotulo, audio = false)
            }
        }
        if (opcoes.isEmpty()) opcoes += Opcao("melhor", "Melhor qualidade", audio = false)
        opcoes += Opcao("mp3", "MP3", audio = true)
        InfoVideo(
            url = url,
            titulo = i.title ?: "Vídeo",
            autor = i.uploader ?: "",
            capa = i.thumbnail,
            duracao = i.duration,
            opcoes = opcoes,
        )
    }

    fun mensagemAmigavel(e: Throwable): String {
        val t = (e.message ?: "").lowercase()
        return when {
            "not a bot" in t || "confirm you" in t -> "O YouTube pediu verificação. Espere uns minutos e tente de novo."
            "private" in t || "login" in t || "sign in" in t -> "Esse vídeo é privado ou pede login."
            "unavailable" in t || "not available" in t || "404" in t -> "Vídeo não encontrado ou removido."
            "unsupported url" in t -> "Esse link não tem vídeo para baixar."
            "network" in t || "resolve" in t || "timed out" in t -> "Sem internet ou conexão fraca."
            else -> "Não consegui pegar esse vídeo agora. Tente de novo."
        }
    }
}
