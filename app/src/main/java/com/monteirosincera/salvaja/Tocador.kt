package com.monteirosincera.salvaja

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture

/** Liga as telas ao player que roda no PlaybackService. */
object Tocador {
    var controle by mutableStateOf<MediaController?>(null); private set
    var titulo by mutableStateOf(""); private set
    var tocando by mutableStateOf(false); private set
    var temMidia by mutableStateOf(false); private set
    var ehVideo by mutableStateOf(false); private set

    private var futuro: ListenableFuture<MediaController>? = null
    private var aoConectar: ((MediaController) -> Unit)? = null

    private var usuarios = 0

    /** Cada tela chama conectar() no onStart e desconectar() no onStop. */
    fun conectar(ctx: Context) {
        usuarios++
        abrirConexao(ctx)
    }

    private fun abrirConexao(ctx: Context) {
        if (futuro != null) return
        val app = ctx.applicationContext
        val token = SessionToken(app, ComponentName(app, PlaybackService::class.java))
        val f = MediaController.Builder(app, token).buildAsync()
        futuro = f
        f.addListener({
            val c = runCatching { f.get() }.getOrNull() ?: run { futuro = null; return@addListener }
            controle = c
            c.addListener(object : Player.Listener {
                override fun onEvents(player: Player, events: Player.Events) = atualizar(player)
            })
            atualizar(c)
            aoConectar?.invoke(c); aoConectar = null
        }, ContextCompat.getMainExecutor(app))
    }

    fun desconectar() {
        usuarios = (usuarios - 1).coerceAtLeast(0)
        if (usuarios > 0) return
        futuro?.let { MediaController.releaseFuture(it) }
        futuro = null
        controle = null
    }

    private fun atualizar(p: Player) {
        tocando = p.isPlaying
        temMidia = p.mediaItemCount > 0
        titulo = p.mediaMetadata.title?.toString() ?: ""
    }

    /** Toca uma lista (ex.: todas as músicas) começando pelo item escolhido. */
    fun tocar(ctx: Context, itens: List<DownloadItem>, inicio: Int, video: Boolean) {
        val midias = itens.map { i ->
            MediaItem.Builder()
                .setMediaId(i.id)
                .setUri(Uri.parse(i.uri))
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(i.titulo)
                        .setArtworkUri(i.capa?.let { Uri.parse(it) })
                        .build()
                )
                .build()
        }
        ehVideo = video
        val acao: (MediaController) -> Unit = { c ->
            c.setMediaItems(midias, inicio.coerceIn(0, midias.lastIndex), 0L)
            c.prepare()
            c.play()
        }
        val c = controle
        if (c != null) acao(c) else { aoConectar = acao; abrirConexao(ctx) }
        if (video) ctx.startActivity(Intent(ctx, PlayerActivity::class.java))
    }

    fun alternar() {
        val c = controle ?: return
        if (c.isPlaying) c.pause() else c.play()
    }

    fun parar() {
        controle?.run { stop(); clearMediaItems() }
    }
}
