package com.monteirosincera.salvaja

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

enum class Estado { FILA, BAIXANDO, CONCLUIDO, ERRO, CANCELADO }

data class DownloadItem(
    val id: String = UUID.randomUUID().toString(),
    val url: String,
    val titulo: String,
    val capa: String?,
    val qualidade: String,      // "1080", "720", "mp3", "melhor"...
    val rotulo: String,         // "1080p", "MP3"...
    val estado: Estado = Estado.FILA,
    val progresso: Float = 0f,  // 0..100
    val eta: Long = 0,
    val uri: String? = null,
    val tamanho: Long = 0,
    val erro: String? = null,
    val detalhe: String? = null,
    val velocidade: String = "",
    val duracao: Long = 0,
    val criadoEm: Long = System.currentTimeMillis(),
) {
    val audio get() = qualidade == "mp3" || qualidade == "m4a"
}

/** Lista de downloads guardada num arquivo do próprio app (nada vai para a internet). */
object DownloadStore {
    private val _itens = MutableStateFlow<List<DownloadItem>>(emptyList())
    val itens: StateFlow<List<DownloadItem>> = _itens
    private var arquivo: File? = null

    fun carregar(ctx: Context) {
        val f = File(ctx.filesDir, "downloads.json").also { arquivo = it }
        if (!f.exists()) return
        val lista = runCatching {
            val arr = JSONArray(f.readText())
            (0 until arr.length()).map { deJson(arr.getJSONObject(it)) }
        }.getOrDefault(emptyList())
        // o que estava baixando quando o app fechou volta para a fila
        _itens.value = lista.map {
            if (it.estado == Estado.BAIXANDO) it.copy(estado = Estado.FILA, progresso = 0f) else it
        }
    }

    fun adicionar(item: DownloadItem) { _itens.update { listOf(item) + it }; salvar() }

    fun atualizar(id: String, salvarAgora: Boolean = true, mudar: (DownloadItem) -> DownloadItem) {
        _itens.update { l -> l.map { if (it.id == id) mudar(it) else it } }
        if (salvarAgora) salvar()
    }

    fun remover(id: String) { _itens.update { l -> l.filterNot { it.id == id } }; salvar() }

    fun item(id: String) = _itens.value.firstOrNull { it.id == id }

    fun proximoNaFila(): DownloadItem? = _itens.value.lastOrNull { it.estado == Estado.FILA }

    @Synchronized
    private fun salvar() {
        val f = arquivo ?: return
        val arr = JSONArray()
        _itens.value.forEach { arr.put(paraJson(it)) }
        runCatching {
            val tmp = File(f.parentFile, f.name + ".tmp")
            tmp.writeText(arr.toString())
            tmp.renameTo(f)
        }
    }

    private fun paraJson(i: DownloadItem) = JSONObject().apply {
        put("id", i.id); put("url", i.url); put("titulo", i.titulo); put("capa", i.capa ?: "")
        put("qualidade", i.qualidade); put("rotulo", i.rotulo); put("estado", i.estado.name)
        put("progresso", i.progresso.toDouble()); put("uri", i.uri ?: ""); put("tamanho", i.tamanho)
        put("erro", i.erro ?: ""); put("criadoEm", i.criadoEm)
        put("detalhe", i.detalhe ?: ""); put("duracao", i.duracao)
    }

    private fun deJson(o: JSONObject) = DownloadItem(
        id = o.getString("id"),
        url = o.getString("url"),
        titulo = o.optString("titulo", "Vídeo"),
        capa = o.optString("capa").ifBlank { null },
        qualidade = o.optString("qualidade", "720"),
        rotulo = o.optString("rotulo", ""),
        estado = runCatching { Estado.valueOf(o.getString("estado")) }.getOrDefault(Estado.ERRO),
        progresso = o.optDouble("progresso", 0.0).toFloat(),
        uri = o.optString("uri").ifBlank { null },
        tamanho = o.optLong("tamanho", 0),
        erro = o.optString("erro").ifBlank { null },
        criadoEm = o.optLong("criadoEm", 0),
        detalhe = o.optString("detalhe").ifBlank { null },
        duracao = o.optLong("duracao", 0),
    )
}
