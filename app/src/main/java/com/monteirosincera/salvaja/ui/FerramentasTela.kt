package com.monteirosincera.salvaja.ui

import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monteirosincera.salvaja.Sites

/** Seus perfis — aparecem em Ferramentas → Apoie. */
object Perfis {
    const val YOUTUBE = "https://www.youtube.com/@monteirosinceraoficial"
    const val INSTAGRAM = "https://www.instagram.com/monteirosinceraoficial"
    const val TIKTOK = "https://www.tiktok.com/@monteirosinceraoficial"
}

/** Aba "Ferramentas". */
@Composable
fun FerramentasTela(aoBaixarLink: (String) -> Unit, aoAbrirSite: (String) -> Unit, aoEntrarYoutube: () -> Unit = {}) {
    val ctx = LocalContext.current
    fun abrirFora(url: String) = runCatching {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
    fun colar() {
        val cm = ctx.getSystemService(ClipboardManager::class.java)
        val texto = runCatching { cm?.primaryClip?.getItemAt(0)?.coerceToText(ctx)?.toString() }.getOrNull()
        val link = Sites.extrairLink(texto)
        if (link != null) aoBaixarLink(link)
        else Toast.makeText(ctx, "Copie o link de um vídeo primeiro", Toast.LENGTH_SHORT).show()
    }

    Column(Modifier.fillMaxSize().background(Cores.Fundo).verticalScroll(rememberScrollState())) {
        Text("Ferramentas", color = Cores.Texto, fontSize = 22.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.statusBarsPadding().padding(start = 20.dp, top = 18.dp, bottom = 12.dp))

        // conta do YouTube (evita o bloqueio "confirm you're not a bot")
        Row(
            Modifier.padding(horizontal = 14.dp).padding(bottom = 12.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp))
                .background(Cores.Cartao).padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Conta do YouTube", color = Cores.Texto, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text(
                    if (com.monteirosincera.salvaja.ContaYoutube.conectado) "Conectada ✔ downloads sem bloqueio"
                    else "Entre para o YouTube não bloquear os downloads",
                    color = Cores.Suave, fontSize = 13.sp,
                )
            }
            if (com.monteirosincera.salvaja.ContaYoutube.conectado) {
                Text("Sair", color = Cores.Suave, fontSize = 15.sp,
                    modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable { com.monteirosincera.salvaja.ContaYoutube.sair() }
                        .padding(horizontal = 12.dp, vertical = 8.dp))
            } else {
                Text("Entrar", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(Cores.Roxo).clickable(onClick = aoEntrarYoutube)
                        .padding(horizontal = 16.dp, vertical = 8.dp))
            }
        }

        val itens = listOf(
            Triple("Colar link e baixar", "📋", { colar() }),
            Triple("Navegador", "🌐", { aoAbrirSite("https://www.google.com") }),
            Triple("YouTube no navegador", "▶️", { aoAbrirSite("https://m.youtube.com") }),
            Triple("TikTok no navegador", "🎵", { aoAbrirSite("https://www.tiktok.com") }),
        )
        itens.chunked(2).forEach { linha ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                linha.forEach { (nome, emoji, acao) ->
                    Column(
                        Modifier.weight(1f).padding(bottom = 12.dp).clip(RoundedCornerShape(18.dp)).background(Cores.Cartao)
                            .clickable(onClick = acao).padding(18.dp),
                    ) {
                        Box(Modifier.size(44.dp).clip(CircleShape).background(Cores.Roxo.copy(alpha = .25f)),
                            contentAlignment = Alignment.Center) { Text(emoji, fontSize = 22.sp) }
                        Spacer(Modifier.height(12.dp))
                        Text(nome, color = Cores.Texto, fontSize = 15.sp)
                    }
                }
            }
        }

        Column(
            Modifier.padding(14.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp))
                .background(Cores.Cabecalho).padding(18.dp)
        ) {
            Text("Apoie quem fez o app 💜", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("O SalvaJá é feito pela Monteiro Sincera. Seguir é de graça e ajuda a manter o app sem anúncio chato.",
                color = Color.White.copy(alpha = .85f), fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp, bottom = 14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("YouTube" to Perfis.YOUTUBE, "Instagram" to Perfis.INSTAGRAM, "TikTok" to Perfis.TIKTOK).forEach { (n, u) ->
                    Text(n, color = Cores.RoxoEscuro, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(20.dp)).background(Color.White)
                            .clickable { abrirFora(u) }.padding(vertical = 10.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
        }

        Text(
            "Sem permissões estranhas · nada roda escondido · seus downloads ficam só no seu celular",
            color = Cores.Suave, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
        )
    }
}
