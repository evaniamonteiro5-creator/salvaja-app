package com.monteirosincera.salvaja

import android.net.Uri

data class Site(val nome: String, val endereco: String, val cor: Long, val dominios: List<String>)

object Sites {
    val lista = listOf(
        Site("YouTube", "https://m.youtube.com", 0xFFFF0033, listOf("youtube.com", "youtu.be")),
        Site("TikTok", "https://www.tiktok.com", 0xFF111111, listOf("tiktok.com")),
        Site("Instagram", "https://www.instagram.com", 0xFFE1306C, listOf("instagram.com")),
        Site("Kwai", "https://www.kwai.com", 0xFFFF7A00, listOf("kwai.com", "kw.ai", "kwai-video.com")),
        Site("Facebook", "https://m.facebook.com/watch", 0xFF1877F2, listOf("facebook.com", "fb.watch", "fb.com")),
        Site("X", "https://x.com", 0xFF000000, listOf("x.com", "twitter.com")),
        Site("Pinterest", "https://www.pinterest.com", 0xFFE60023, listOf("pinterest.com", "pin.it")),
        Site("Dailymotion", "https://www.dailymotion.com", 0xFF0A0A0A, listOf("dailymotion.com", "dai.ly")),
        Site("Vimeo", "https://vimeo.com", 0xFF1AB7EA, listOf("vimeo.com")),
        Site("SoundCloud", "https://m.soundcloud.com", 0xFFFF5500, listOf("soundcloud.com")),
        Site("Twitch", "https://m.twitch.tv", 0xFF9146FF, listOf("twitch.tv")),
        Site("Reddit", "https://www.reddit.com", 0xFFFF4500, listOf("reddit.com", "redd.it")),
    )

    private val linkRegex = Regex("""https?://\S+""")

    fun extrairLink(texto: String?): String? =
        texto?.let { linkRegex.find(it)?.value?.trimEnd(')', '.', ',', ';', '!', '"', '\'') }

    fun siteDe(url: String?): Site? {
        val host = runCatching { Uri.parse(url).host?.lowercase() }.getOrNull() ?: return null
        return lista.firstOrNull { s -> s.dominios.any { host == it || host.endsWith(".$it") } }
    }

    /** Página parece ser de um vídeo? (para mostrar o botão de baixar no navegador) */
    fun pareceVideo(url: String?): Boolean {
        if (url == null) return false
        val site = siteDe(url) ?: return false
        val u = Uri.parse(url)
        val caminho = u.path ?: ""
        return when (site.nome) {
            "YouTube" -> u.getQueryParameter("v") != null || caminho.startsWith("/shorts/") ||
                caminho.startsWith("/live/") || (u.host?.contains("youtu.be") == true && caminho.length > 1)
            "TikTok" -> "/video/" in caminho || u.host?.startsWith("vm.") == true || u.host?.startsWith("vt.") == true
            "Instagram" -> caminho.startsWith("/reel") || caminho.startsWith("/p/") || caminho.startsWith("/tv/") ||
                "/reel/" in caminho
            "Facebook" -> "/videos/" in caminho || "/reel/" in caminho || "watch" in caminho && u.getQueryParameter("v") != null ||
                u.host?.contains("fb.watch") == true
            "X" -> "/status/" in caminho
            else -> caminho.length > 1
        }
    }

    fun pesquisaYoutube(texto: String): String =
        "https://m.youtube.com/results?search_query=" + Uri.encode(texto)
}
