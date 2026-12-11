package com.monteirosincera.salvaja

import android.content.Context
import android.webkit.CookieManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File

/**
 * Conta do YouTube (opcional). Quando a pessoa entra, os "cookies" do login ficam
 * guardados só neste celular e o motor usa nos downloads. Isso evita o aviso
 * "Sign in to confirm you're not a bot".
 */
object ContaYoutube {
    private var arquivo: File? = null
    var conectado by mutableStateOf(false); private set

    val caminho: String? get() = arquivo?.takeIf { it.exists() && it.length() > 0 }?.absolutePath

    fun iniciar(ctx: Context) {
        arquivo = File(ctx.filesDir, "youtube_cookies.txt")
        conectado = arquivo?.exists() == true
    }

    /** Verdadeiro quando o login terminou (os cookies de conta existem). */
    fun loginConcluido(): Boolean {
        val c = CookieManager.getInstance().getCookie("https://www.youtube.com") ?: return false
        return "SAPISID=" in c || "__Secure-3PSID=" in c || "LOGIN_INFO=" in c
    }

    /** Copia os cookies do navegador do app para o arquivo que o motor lê. */
    fun salvar(): Boolean {
        val cm = CookieManager.getInstance()
        cm.flush()
        val linhas = StringBuilder("# Netscape HTTP Cookie File\n")
        val validade = System.currentTimeMillis() / 1000 + 180L * 24 * 3600
        var total = 0
        for ((endereco, dominio) in listOf(
            "https://www.youtube.com" to ".youtube.com",
            "https://accounts.google.com" to ".google.com",
        )) {
            val cookies = cm.getCookie(endereco) ?: continue
            cookies.split(";").map { it.trim() }.filter { "=" in it }.forEach { par ->
                val nome = par.substringBefore("=")
                val valor = par.substringAfter("=")
                linhas.append("$dominio\tTRUE\t/\tTRUE\t$validade\t$nome\t$valor\n")
                total++
            }
        }
        if (total == 0) return false
        arquivo?.writeText(linhas.toString())
        conectado = true
        return true
    }

    /** Importa um arquivo cookies.txt (formato Netscape) exportado de um navegador. */
    fun importar(texto: String): Boolean {
        val linhas = texto.lines().filter { l ->
            !l.startsWith("#") || l.startsWith("#HttpOnly_")
        }.filter { it.split("\t").size >= 7 }
        if (linhas.none { "youtube.com" in it }) return false
        arquivo?.writeText("# Netscape HTTP Cookie File\n" + linhas.joinToString("\n") + "\n")
        conectado = true
        return true
    }

    fun sair() {
        arquivo?.delete()
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
        conectado = false
    }
}
