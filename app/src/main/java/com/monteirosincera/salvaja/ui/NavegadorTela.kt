package com.monteirosincera.salvaja.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.monteirosincera.salvaja.R
import com.monteirosincera.salvaja.Sites
import java.io.ByteArrayInputStream

/** Endereços de propaganda e rastreamento bloqueados dentro do navegador. */
private val BLOQUEADOS = listOf(
    "doubleclick.net", "googlesyndication.com", "googleadservices.com", "adservice.google.com",
    "google-analytics.com", "googletagmanager.com", "adnxs.com", "taboola.com", "outbrain.com",
    "popads.net", "popcash.net", "propellerads.com", "adsterra.com", "exoclick.com",
    "scorecardresearch.com", "criteo.com", "amazon-adsystem.com", "moatads.com",
)

/** Guarda o navegador vivo enquanto o app estiver aberto (não recarrega ao trocar de aba). */
@Stable
class EstadoNavegador {
    var url by mutableStateOf("https://m.youtube.com")
    var titulo by mutableStateOf("")
    var carregando by mutableFloatStateOf(0f)
    var podeVoltar by mutableStateOf(false)
    private var web: WebView? = null

    fun abrir(endereco: String) {
        url = endereco
        web?.loadUrl(endereco)
    }

    fun voltar(): Boolean {
        val w = web ?: return false
        return if (w.canGoBack()) { w.goBack(); true } else false
    }

    fun recarregar() = web?.reload()

    @SuppressLint("SetJavaScriptEnabled")
    fun webView(ctx: Context): WebView {
        web?.let { (it.parent as? ViewGroup)?.removeView(it); return it }
        val w = WebView(ctx).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.setSupportMultipleWindows(false)
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, req: WebResourceRequest): Boolean {
                    // bloqueia "intent://", "market://" e outros que tentam abrir apps fora
                    val esquema = req.url.scheme ?: return true
                    return esquema != "http" && esquema != "https"
                }

                override fun shouldInterceptRequest(view: WebView, req: WebResourceRequest): WebResourceResponse? {
                    val host = req.url.host ?: return null
                    if (BLOQUEADOS.any { host == it || host.endsWith(".$it") }) {
                        return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                    }
                    return null
                }

                override fun onPageStarted(view: WebView, u: String?, favicon: Bitmap?) { atualizar(view, u) }
                override fun onPageFinished(view: WebView, u: String?) { atualizar(view, u) }
                override fun doUpdateVisitedHistory(view: WebView, u: String?, isReload: Boolean) { atualizar(view, u) }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView, p: Int) { carregando = if (p >= 100) 0f else p / 100f }
                override fun onReceivedTitle(view: WebView, t: String?) { titulo = t ?: "" }
            }
            val inicial = this@EstadoNavegador.url
            if (inicial.isNotBlank()) loadUrl(inicial)
        }
        web = w
        return w
    }

    private fun atualizar(v: WebView, u: String?) {
        if (u != null) url = u
        podeVoltar = v.canGoBack()
    }
}

/** Navegador dos outros sites (TikTok, Instagram...), com o botão Baixar sempre no canto. */
@Composable
fun NavegadorTela(estado: EstadoNavegador, aoBaixar: (String) -> Unit, aoFechar: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    BackHandler { if (!estado.voltar()) aoFechar() }
    val ehVideo = Sites.pareceVideo(estado.url)

    Column(Modifier.fillMaxSize().background(Cores.Fundo)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().height(56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { if (!estado.voltar()) aoFechar() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Cores.Texto)
            }
            Column(
                Modifier.weight(1f).background(Cores.Borda, RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(estado.titulo.ifBlank { "Carregando…" }, color = Cores.Texto, fontSize = 14.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(Uri.parse(estado.url).host ?: "", color = Cores.Suave, fontSize = 11.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = { estado.recarregar() }) { Icon(Icons.Filled.Refresh, "Recarregar", tint = Cores.Texto) }
            IconButton(onClick = aoFechar) { Icon(Icons.Filled.Home, "Início", tint = Cores.Texto) }
        }
        if (estado.carregando > 0f) {
            LinearProgressIndicator(progress = { estado.carregando }, modifier = Modifier.fillMaxWidth().height(2.dp),
                color = Cores.Roxo, trackColor = Color.Transparent)
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(factory = { estado.webView(it) }, modifier = Modifier.fillMaxSize())
            androidx.compose.material3.ExtendedFloatingActionButton(
                onClick = {
                    if (ehVideo) aoBaixar(estado.url)
                    else android.widget.Toast.makeText(ctx, "Abra um vídeo e toque em Baixar", android.widget.Toast.LENGTH_SHORT).show()
                },
                containerColor = if (ehVideo) Cores.Roxo else Cores.RoxoEscuro,
                contentColor = Color.White,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
                icon = { Icon(painterResource(R.drawable.ic_baixar), null, Modifier.size(24.dp)) },
                text = { Text("Baixar", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
            )
        }
    }
}
