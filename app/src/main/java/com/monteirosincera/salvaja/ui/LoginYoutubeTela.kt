package com.monteirosincera.salvaja.ui

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.monteirosincera.salvaja.ContaYoutube

private const val ENDERECO_LOGIN =
    "https://accounts.google.com/ServiceLogin?service=youtube&hl=pt-BR&continue=https%3A%2F%2Fm.youtube.com%2F"

// Navegador "comum" (sem a marca de app), senão o Google às vezes recusa o login.
private const val AGENTE =
    "Mozilla/5.0 (Linux; Android 14; SM-A546E) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

/** Tela para entrar na conta do YouTube (uma vez só). */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LoginYoutubeTela(aoTerminar: () -> Unit) {
    val ctx = LocalContext.current
    BackHandler(onBack = aoTerminar)
    val feito = androidx.compose.runtime.remember { booleanArrayOf(false) }

    fun concluir() {
        if (feito[0]) return
        feito[0] = true
        if (ContaYoutube.salvar()) Toast.makeText(ctx, "Conta conectada ✔ Pode baixar de novo", Toast.LENGTH_LONG).show()
        else Toast.makeText(ctx, "Ainda não entrou na conta", Toast.LENGTH_SHORT).show()
        aoTerminar()
    }

    Column(Modifier.fillMaxSize().background(Cores.Fundo)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().height(56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = aoTerminar) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Cores.Texto) }
            Text("Entrar no YouTube", color = Cores.Texto, fontSize = 18.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = { concluir() }) { Text("Concluir", color = Cores.RoxoClaro, fontWeight = FontWeight.Bold) }
        }
        Text(
            "Entre com sua conta Google. O acesso fica guardado só neste celular e serve para o YouTube não bloquear os downloads.",
            color = Cores.Suave, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        )
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { c ->
                WebView(c).apply {
                    layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.userAgentString = AGENTE
                    CookieManager.getInstance().setAcceptCookie(true)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView, url: String?) {
                            // voltou para o YouTube já logado → salva e fecha sozinho
                            if (url != null && "youtube.com" in url && ContaYoutube.loginConcluido()) concluir()
                        }
                    }
                    loadUrl(ENDERECO_LOGIN)
                }
            },
        )
    }
}
