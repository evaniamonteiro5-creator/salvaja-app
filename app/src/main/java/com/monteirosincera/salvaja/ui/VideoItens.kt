package com.monteirosincera.salvaja.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.monteirosincera.salvaja.R
import com.monteirosincera.salvaja.VideoCard

@Composable
fun BotaoSeta(aoClicar: () -> Unit) {
    IconButton(onClick = aoClicar) {
        Icon(painterResource(R.drawable.ic_baixar), "Baixar", tint = Cores.Texto, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun SeloDuracao(seg: Long, modifier: Modifier) {
    if (seg <= 0) return
    Text(
        formatarTempo(seg), color = Color.White, fontSize = 11.sp,
        modifier = modifier.padding(6.dp).background(Color.Black.copy(alpha = .75f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 1.dp),
    )
}

/** Capa grande (aba YouTube). */
@Composable
fun CartaoGrande(v: VideoCard, aoBaixar: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = aoBaixar).padding(horizontal = 16.dp, vertical = 10.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(16 / 9f).clip(RoundedCornerShape(6.dp)).background(Cores.Cartao)) {
            AsyncImage(v.capa, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            SeloDuracao(v.duracao, Modifier.align(Alignment.BottomEnd))
        }
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(start = 4.dp)) {
                Text(v.titulo, color = Cores.Texto, fontSize = 17.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    listOf(v.canal, formatarViews(v.views)).filter { it.isNotBlank() }.joinToString(" · "),
                    color = Cores.Suave, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            BotaoSeta(aoBaixar)
        }
    }
}

/** Linha com capa à esquerda (resultado da pesquisa e "Mixes de músicas"). */
@Composable
fun LinhaVideo(v: VideoCard, capaPequena: Boolean = false, aoBaixar: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = aoBaixar).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier.width(if (capaPequena) 64.dp else 160.dp).aspectRatio(if (capaPequena) 1f else 16 / 9f)
                .clip(RoundedCornerShape(6.dp)).background(Cores.Cartao)
        ) {
            AsyncImage(v.capa, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(v.titulo, color = Cores.Texto, fontSize = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (v.canal.isNotBlank()) Text(v.canal, color = Cores.Suave, fontSize = 13.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    listOf(formatarTempo(v.duracao), formatarViews(v.views)).filter { it.isNotBlank() }.joinToString(" · "),
                    color = Cores.Suave, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                BotaoSeta(aoBaixar)
            }
        }
    }
}

/** Capa quadrada dos carrosséis (aba Música). */
@Composable
fun CartaoQuadrado(v: VideoCard, aoBaixar: () -> Unit) {
    Column(Modifier.width(160.dp).clickable(onClick = aoBaixar)) {
        Box(Modifier.size(160.dp).clip(RoundedCornerShape(8.dp)).background(Cores.Cartao)) {
            AsyncImage(v.capa, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            SeloDuracao(v.duracao, Modifier.align(Alignment.BottomEnd))
        }
        Text(v.titulo, color = Cores.Texto, fontSize = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp).height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(v.canal, color = Cores.Suave, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f))
            BotaoSeta(aoBaixar)
        }
    }
}

@Composable
fun Carregando(texto: String = "Carregando…") {
    Column(Modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator(color = Cores.Roxo, modifier = Modifier.size(32.dp), strokeWidth = 3.dp)
        Text(texto, color = Cores.Suave, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
fun FalhaCarregar(aoTentar: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Não consegui carregar.\nVerifique a internet.", color = Cores.Suave, textAlign = TextAlign.Center)
        TextButton(onClick = aoTentar) { Text("Tentar de novo", color = Cores.RoxoClaro, fontWeight = FontWeight.Bold) }
    }
}
