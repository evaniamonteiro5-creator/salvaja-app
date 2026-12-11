package com.monteirosincera.salvaja

import android.content.Context
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Um vídeo da lista da tela inicial / pesquisa. */
data class VideoCard(
    val id: String,
    val url: String,
    val titulo: String,
    val canal: String,
    val duracao: Long,
    val views: Long,
) {
    val capa get() = "https://i.ytimg.com/vi/$id/hqdefault.jpg"
}

data class Categoria(val nome: String, val busca: String)

/** Lista de vídeos do app (sem abrir o site do YouTube e sem login). */
object Feed {
    val categorias = listOf(
        Categoria("Em alta", "vídeos em alta hoje brasil"),
        Categoria("Música", "músicas mais tocadas 2026"),
        Categoria("Funk", "funk 2026 lançamento"),
        Categoria("Sertanejo", "sertanejo 2026 lançamento"),
        Categoria("Games", "roblox brasil"),
        Categoria("Humor", "humor brasileiro"),
        Categoria("Gospel", "louvores mais tocados"),
        Categoria("Infantil", "desenho infantil"),
    )

    private val memoria = HashMap<String, List<VideoCard>>()
    private var pastaCache: File? = null

    fun iniciar(ctx: Context) { pastaCache = File(ctx.cacheDir, "feed").apply { mkdirs() } }

    /** Lista guardada da última vez (aparece na hora enquanto atualiza). */
    fun guardado(busca: String): List<VideoCard>? =
        memoria[busca] ?: runCatching { ler(arquivo(busca).readText()) }.getOrNull()?.also { memoria[busca] = it }

    suspend fun buscar(busca: String, quantidade: Int = 20): List<VideoCard> = withContext(Dispatchers.IO) {
        // 1º: pesquisa rápida direto no YouTube (1-2 segundos)
        val rapida = runCatching { BuscaRapida.buscar(busca, quantidade) }
            .onFailure { android.util.Log.w("SalvaJa", "busca rápida falhou", it) }.getOrNull()
        if (!rapida.isNullOrEmpty()) {
            memoria[busca] = rapida
            runCatching { arquivo(busca).writeText(salvar(rapida)) }
            return@withContext rapida
        }
        // 2º: se não deu, usa o motor (mais lento)
        Motor.aguardar()
        val pedido = YoutubeDLRequest("ytsearch$quantidade:$busca").apply {
            addOption("--flat-playlist")
            addOption("--dump-single-json")
            addOption("--no-warnings")
            Motor.caminhoCache?.let { addOption("--cache-dir", it) }
            ContaYoutube.caminho?.let { addOption("--cookies", it) }
        }
        val resposta = YoutubeDL.getInstance().execute(pedido)
        val json = JSONObject(resposta.out)
        val lista = converter(json.optJSONArray("entries") ?: JSONArray())
        if (lista.isNotEmpty()) {
            memoria[busca] = lista
            runCatching { arquivo(busca).writeText(salvar(lista)) }
        }
        lista
    }

    private fun arquivo(busca: String) = File(pastaCache, busca.hashCode().toString() + ".json")

    private fun converter(arr: JSONArray): List<VideoCard> = (0 until arr.length()).mapNotNull { i ->
        val o = arr.optJSONObject(i) ?: return@mapNotNull null
        val id = o.optString("id").ifBlank { return@mapNotNull null }
        if (id.length != 11) return@mapNotNull null // ignora canais e playlists
        VideoCard(
            id = id,
            url = "https://www.youtube.com/watch?v=$id",
            titulo = o.optString("title", "Vídeo"),
            canal = o.optString("channel").ifBlank { o.optString("uploader") },
            duracao = o.optDouble("duration", 0.0).toLong(),
            views = o.optLong("view_count", 0),
        )
    }

    private fun salvar(l: List<VideoCard>) = JSONObject().put("entries", JSONArray().apply {
        l.forEach {
            put(JSONObject().put("id", it.id).put("title", it.titulo).put("channel", it.canal)
                .put("duration", it.duracao).put("view_count", it.views))
        }
    }).toString()

    private fun ler(t: String) = converter(JSONObject(t).optJSONArray("entries") ?: JSONArray())
}
