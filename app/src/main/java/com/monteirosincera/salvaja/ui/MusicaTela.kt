package com.monteirosincera.salvaja.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monteirosincera.salvaja.DownloadStore
import com.monteirosincera.salvaja.Estado
import com.monteirosincera.salvaja.PlayerActivity
import com.monteirosincera.salvaja.R
import com.monteirosincera.salvaja.Tocador

@Composable
fun MusicaTela() {
    val itens by DownloadStore.itens.collectAsState()
    val musicas = itens.filter { it.estado == Estado.CONCLUIDO && it.audio }
    Column(Modifier.fillMaxSize()) {
        CabecalhoAba("Música")
        ListaConcluidos(musicas, video = false)
    }
}

/** Barrinha do player que fica em cima das abas (toca com a tela desligada). */
@Composable
fun MiniPlayer() {
    if (!Tocador.temMidia) return
    val ctx = LocalContext.current
    Row(
        Modifier.fillMaxWidth().background(Color(0xFF2B1760))
            .clickable { if (Tocador.ehVideo) ctx.startActivity(Intent(ctx, PlayerActivity::class.java)) }
            .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Cores.Roxo), contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.ic_musica), null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(Tocador.titulo.ifBlank { "Tocando" }, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(if (Tocador.tocando) "Tocando" else "Pausado", color = Color(0xFFCFC4F5), fontSize = 11.sp)
        }
        IconButton(onClick = { Tocador.alternar() }) {
            if (Tocador.tocando) Icon(painterResource(R.drawable.ic_pausa), "Pausar", tint = Color.White)
            else Icon(Icons.Filled.PlayArrow, "Tocar", tint = Color.White)
        }
        IconButton(onClick = { Tocador.parar() }) { Icon(Icons.Filled.Close, "Fechar", tint = Color(0xFFCFC4F5)) }
    }
    Spacer(Modifier.height(0.dp))
}
