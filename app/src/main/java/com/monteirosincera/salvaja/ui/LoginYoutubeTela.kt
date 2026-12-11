package com.monteirosincera.salvaja.ui

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.monteirosincera.salvaja.ContaYoutube

private const val LOGIN_GOOGLE =
    "https://accounts.google.com/ServiceLogin?service=youtube&hl=pt-BR&continue=https%3A%2F%2Fm.youtube.com%2F"
private const val LOGIN_YOUTUBE = "https://m.youtube.com/"

// Navegador "comum": sem a marca de app ("wv"), senão o Google recusa o login.
private const val AGENTE =
    "Mozilla/5.0 (Linux; Android 14; SM-A546E) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

/** Tela "Conta do YouTube": escolher como entrar. */
@Composable
fun LoginYoutubeTela(aoTerminar: () -> Unit) {
    val ctx = LocalContext.current
    var endereco by rememberSaveable { mutableStateOf<String?>(null) }
    var ajudaImportar by rememberSaveable { mutableStateOf(false) }

    val escolherArquivo = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val texto = runCatching { ctx.contentResolver.openInputStream(uri)?.use { it.readBytes().decodeToString() } }.getOrNull()
        if (texto != null && ContaYoutube.importar(texto)) {
            Toast.makeText(ctx, "Conta conectada ✔ Pode baixar de novo", Toast.LENGTH_LONG).show()
            aoTerminar()
        } else {
            Toast.makeText(ctx, "Esse arquivo não tem o login do YouTube", Toast.LENGTH_LONG).show()
        }
    }

    val e = endereco
    if (e != null) {
        NavegadorLogin(e, aoVoltar = { endereco = null }, aoTerminar = aoTerminar)
        return
    }

    BackHandler(onBack = aoTerminar)
    Column(Modifier.fillMaxSize().background(Cores.Fundo).verticalScroll(rememberScrollState())) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().height(56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = aoTerminar) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Cores.Texto) }
            Text("Conta do YouTube", color = Cores.Texto, fontSize = 19.sp)
        }
        Text(
            "Entrar com uma conta faz o YouTube parar de bloquear os downloads (\"confirm you're not a bot\"). " +
                "O acesso fica guardado só neste celular.",
            color = Cores.Suave, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        )
        Spacer(Modifier.height(10.dp))

        OpcaoLogin("G", Color(0xFF4285F4), "Entrar com Google", "Tela de login do Google, com e-mail e senha") {
            endereco = LOGIN_GOOGLE
        }
        OpcaoLogin("▶", Color(0xFFFF0033), "Entrar pelo YouTube", "Abre o YouTube: toque no menu ⋮ → \"Fazer login\"") {
            endereco = LOGIN_YOUTUBE
        }
        OpcaoLogin("📄", Cores.Roxo, "Importar login do navegador", "Plano C que sempre funciona (arquivo cookies.txt)") {
            ajudaImportar = true
        }

        if (ajudaImportar) {
            Column(
                Modifier.padding(16.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Cores.Cartao).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("Como pegar o arquivo:", color = Cores.Texto, fontWeight = FontWeight.Bold)
                Text("1. Instale um navegador que aceite extensões (ex.: Kiwi Browser ou Lemur).", color = Cores.Suave, fontSize = 14.sp)
                Text("2. Nele, instale a extensão \"Get cookies.txt LOCALLY\".", color = Cores.Suave, fontSize = 14.sp)
                Text("3. Entre no youtube.com com sua conta.", color = Cores.Suave, fontSize = 14.sp)
                Text("4. Toque na extensão → Export. O arquivo vai para Downloads.", color = Cores.Suave, fontSize = 14.sp)
                Text("5. Volte aqui e toque em Escolher arquivo.", color = Cores.Suave, fontSize = 14.sp)
                Text(
                    "Escolher arquivo", color = Color.White, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp).clip(RoundedCornerShape(20.dp)).background(Cores.Roxo)
                        .clickable { escolherArquivo.launch(arrayOf("text/plain", "*/*")) }
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                )
            }
        }

        if (ContaYoutube.conectado) {
            TextButton(onClick = { ContaYoutube.sair(); aoTerminar() }, modifier = Modifier.padding(12.dp)) {
                Text("Sair da conta conectada", color = Cores.Erro)
            }
        }
    }
}

@Composable
private fun OpcaoLogin(icone: String, cor: Color, titulo: String, sub: String, aoClicar: () -> Unit) {
    Row(
        Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Cores.Cartao).clickable(onClick = aoClicar).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(cor), contentAlignment = Alignment.Center) {
            Text(icone, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, color = Cores.Texto, fontSize = 17.sp, fontWeight = FontWeight.Medium)
            Text(sub, color = Cores.Suave, fontSize = 13.sp)
        }
    }
}

/** Navegador de login (sem a "marca" de app que o Google bloqueia). */
@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun NavegadorLogin(endereco: String, aoVoltar: () -> Unit, aoTerminar: () -> Unit) {
    val ctx = LocalContext.current
    val feito = remember { booleanArrayOf(false) }
    val web = remember { arrayOfNulls<WebView>(1) }

    fun concluir(silencioso: Boolean) {
        if (feito[0]) return
        if (ContaYoutube.loginConcluido() && ContaYoutube.salvar()) {
            feito[0] = true
            Toast.makeText(ctx, "Conta conectada ✔ Pode baixar de novo", Toast.LENGTH_LONG).show()
            aoTerminar()
        } else if (!silencioso) {
            Toast.makeText(ctx, "Ainda não entrou na conta", Toast.LENGTH_SHORT).show()
        }
    }

    BackHandler {
        val w = web[0]
        if (w != null && w.canGoBack()) w.goBack() else aoVoltar()
    }

    Column(Modifier.fillMaxSize().background(Cores.Fundo)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().height(56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = aoVoltar) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Cores.Texto) }
            Text("Entrar", color = Cores.Texto, fontSize = 18.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = { concluir(false) }) { Text("Concluir", color = Cores.RoxoClaro, fontWeight = FontWeight.Bold) }
        }
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { c ->
                WebView(c).apply {
                    web[0] = this
                    layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.userAgentString = AGENTE
                    // tira o aviso "X-Requested-With" que denuncia que é um app
                    if (WebViewFeature.isFeatureSupported(WebViewFeature.REQUESTED_WITH_HEADER_ALLOW_LIST)) {
                        WebSettingsCompat.setRequestedWithHeaderOriginAllowList(settings, emptySet())
                    }
                    CookieManager.getInstance().setAcceptCookie(true)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView, url: String?) {
                            if (url != null && "youtube.com" in url) concluir(true)
                        }
                    }
                    loadUrl(endereco)
                }
            },
        )
    }
}
