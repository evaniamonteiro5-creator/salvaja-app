package com.monteirosincera.salvaja

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monteirosincera.salvaja.ui.Cores

/**
 * ANÚNCIOS (Monetag — Direct Link)
 *
 * Um cartão discreto marcado como "Patrocinado". O anúncio só abre quando a pessoa
 * toca no cartão, e abre no navegador (fora do app). Nada de tela cheia, nada que
 * apareça sozinho, nada no meio do download.
 *
 * Onde aparece:
 *  - LISTA_DOWNLOADS → um cartão a cada 5 vídeos (aba YouTube, pesquisa e Baixados)
 *  - MUSICA_LISTA    → um cartão no topo e outro no fim da aba Música
 *  - QUALIDADE       → desligado de propósito (fica perto do botão Baixar e geraria toques sem querer)
 */
object Anuncios {
    const val ATIVO = true
    const val DIRECT_LINK = "https://uplcm.com/4/12475126"

    const val INICIO_RODAPE = "inicio_rodape"
    const val QUALIDADE = "qualidade"
    const val LISTA_DOWNLOADS = "lista_downloads"
    const val MUSICA_LISTA = "musica_lista"

    const val A_CADA_ITENS = 5

    private val chamadas = listOf(
        "🎁 Oferta especial pra você" to "Toque para conferir",
        "🔥 Recomendado hoje" to "Veja a oferta do dia",
        "💜 Ajude o SalvaJá a continuar grátis" to "Toque e veja o patrocinador",
        "⭐ Novidade para você" to "Toque para ver",
    )
    private var contador = 0
    fun proximaChamada(): Pair<String, String> = chamadas[(contador++) % chamadas.size]
}

@Composable
fun EspacoAnuncio(espaco: String, modifier: Modifier = Modifier) {
    if (!Anuncios.ATIVO || espaco == Anuncios.QUALIDADE) return
    val ctx = LocalContext.current
    val (titulo, sub) = remember { Anuncios.proximaChamada() }
    Box(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Cores.Cartao)
                .border(1.dp, Cores.Borda, RoundedCornerShape(14.dp))
                .clickable {
                    try {
                        ctx.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(Anuncios.DIRECT_LINK))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } catch (_: Exception) {
                    }
                }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
                    .background(Brush.linearGradient(listOf(Cores.RoxoEscuro, Cores.Rosa))),
                contentAlignment = Alignment.Center,
            ) { Text("AD", color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Patrocinado", color = Cores.Suave, fontSize = 11.sp)
                Text(titulo, color = Cores.Texto, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(sub, color = Cores.RoxoClaro, fontSize = 13.sp, maxLines = 1)
            }
            Icon(Icons.Filled.KeyboardArrowRight, null, tint = Cores.Suave, modifier = Modifier.width(24.dp))
        }
    }
}
