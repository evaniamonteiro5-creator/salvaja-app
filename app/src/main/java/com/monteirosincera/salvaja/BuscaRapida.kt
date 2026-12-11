package com.monteirosincera.salvaja

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Pesquisa direto no YouTube (como o SnapTube faz), sem passar pelo motor de download.
 * Leva 1 ou 2 segundos. Se o YouTube mudar o formato, o app volta a usar o motor.
 */
object BuscaRapida {
    private const val ENDERECO = "https://www.youtube.com/youtubei/v1/search?prettyPrint=false"

    fun buscar(texto: String, quantidade: Int): List<VideoCard> {
        val corpo = JSONObject()
            .put("context", JSONObject().put("client", JSONObject()
                .put("clientName", "WEB")
                .put("clientVersion", "2.20251210.01.00")
                .put("hl", "pt")
                .put("gl", "BR")))
            .put("query", texto)
            .put("params", "EgIQAQ%3D%3D") // só vídeos
            .toString()

        val con = (URL(ENDERECO).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 8000
            readTimeout = 10000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36")
            setRequestProperty("Accept-Language", "pt-BR,pt;q=0.9")
        }
        try {
            con.outputStream.use { it.write(corpo.toByteArray()) }
            if (con.responseCode != 200) return emptyList()
            val texto = con.inputStream.bufferedReader().use { it.readText() }
            val achados = mutableListOf<JSONObject>()
            juntarVideos(JSONObject(texto), achados)
            return achados.mapNotNull { converter(it) }.distinctBy { it.id }.take(quantidade)
        } finally {
            con.disconnect()
        }
    }

    /** Procura todos os "videoRenderer" em qualquer lugar da resposta. */
    private fun juntarVideos(no: Any?, saida: MutableList<JSONObject>) {
        when (no) {
            is JSONObject -> {
                no.optJSONObject("videoRenderer")?.let { saida += it }
                val chaves = no.keys()
                while (chaves.hasNext()) {
                    val k = chaves.next()
                    if (k != "videoRenderer") juntarVideos(no.opt(k), saida)
                }
            }
            is JSONArray -> for (i in 0 until no.length()) juntarVideos(no.opt(i), saida)
        }
    }

    private fun texto(o: JSONObject?): String {
        if (o == null) return ""
        o.optString("simpleText").takeIf { it.isNotBlank() }?.let { return it }
        val runs = o.optJSONArray("runs") ?: return ""
        return (0 until runs.length()).joinToString("") { runs.optJSONObject(it)?.optString("text") ?: "" }
    }

    private fun converter(v: JSONObject): VideoCard? {
        val id = v.optString("videoId").takeIf { it.length == 11 } ?: return null
        val duracaoTxt = texto(v.optJSONObject("lengthText"))
        val segundos = duracaoTxt.split(":").mapNotNull { it.trim().toLongOrNull() }
            .fold(0L) { acc, p -> acc * 60 + p }
        val views = texto(v.optJSONObject("viewCountText")).filter { it.isDigit() }.toLongOrNull() ?: 0
        return VideoCard(
            id = id,
            url = "https://www.youtube.com/watch?v=$id",
            titulo = texto(v.optJSONObject("title")).ifBlank { "Vídeo" },
            canal = texto(v.optJSONObject("ownerText")).ifBlank { texto(v.optJSONObject("longBylineText")) },
            duracao = segundos,
            views = views,
        )
    }
}
