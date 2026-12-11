package com.monteirosincera.salvaja.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.monteirosincera.salvaja.Anuncios
import com.monteirosincera.salvaja.Armazenamento
import com.monteirosincera.salvaja.DownloadItem
import com.monteirosincera.salvaja.DownloadService
import com.monteirosincera.salvaja.DownloadStore
import com.monteirosincera.salvaja.EspacoAnuncio
import com.monteirosincera.salvaja.Estado
import com.monteirosincera.salvaja.Tocador

@Composable
fun CabecalhoAba(titulo: String) {
    Box(Modifier.fillMaxWidth().background(Cores.Cabecalho).statusBarsPadding().height(56.dp).padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart) {
        Text(titulo, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun DownloadsTela() {
    val itens by DownloadStore.itens.collectAsState()
    var aba by rememberSaveable { mutableIntStateOf(0) }
    val emAndamento = itens.filter { it.estado == Estado.FILA || it.estado == Estado.BAIXANDO || it.estado == Estado.ERRO }
    val videos = itens.filter { it.estado == Estado.CONCLUIDO && !it.audio }

    Column(Modifier.fillMaxSize()) {
        CabecalhoAba("Downloads")
        TabRow(
            selectedTabIndex = aba, containerColor = Color.White, contentColor = Cores.Roxo,
            indicator = { pos -> TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(pos[aba]), color = Cores.Roxo) },
        ) {
            Tab(aba == 0, { aba = 0 }, text = { Text("Baixando (${emAndamento.size})") })
            Tab(aba == 1, { aba = 1 }, text = { Text("Vídeos (${videos.size})") })
        }
        if (aba == 0) ListaAndamento(emAndamento) else ListaConcluidos(videos, video = true)
    }
}

@Composable
private fun ListaAndamento(itens: List<DownloadItem>) {
    val ctx = LocalContext.current
    if (itens.isEmpty()) return Vazio("Nenhum download agora.\nAbra um site no Início e toque no botão roxo.")
    LazyColumn(contentPadding = PaddingValues(vertical = 6.dp)) {
        itemsIndexed(itens, key = { _, i -> i.id }) { _, i ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Capa(i)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(i.titulo, maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(6.dp))
                    when (i.estado) {
                        Estado.ERRO -> Text(i.erro ?: "Erro", color = Cores.Erro, fontSize = 12.sp)
                        Estado.FILA -> Text("Na fila · ${i.rotulo}", color = Cores.Suave, fontSize = 12.sp)
                        else -> {
                            LinearProgressIndicator(progress = { i.progresso / 100f }, modifier = Modifier.fillMaxWidth(),
                                color = Cores.Roxo, trackColor = Color(0xFFE9E3FB))
                            Text(
                                "${i.progresso.toInt()}% · ${i.rotulo}" + (if (i.eta > 0) " · falta ${formatarTempo(i.eta)}" else ""),
                                color = Cores.Suave, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp),
                            )
                        }
                    }
                }
                if (i.estado == Estado.ERRO) {
                    IconButton(onClick = { DownloadService.tentarDeNovo(ctx, i.id) }) { Icon(Icons.Filled.Refresh, "Tentar de novo", tint = Cores.Roxo) }
                    IconButton(onClick = { DownloadStore.remover(i.id) }) { Icon(Icons.Filled.Delete, "Remover", tint = Cores.Suave) }
                } else {
                    IconButton(onClick = { DownloadService.cancelar(i.id); DownloadStore.remover(i.id) }) {
                        Icon(Icons.Filled.Close, "Cancelar", tint = Cores.Suave)
                    }
                }
            }
        }
    }
}

/** Lista de vídeos ou músicas prontos. Usada também na aba Música. */
@Composable
fun ListaConcluidos(itens: List<DownloadItem>, video: Boolean) {
    val ctx = LocalContext.current
    if (itens.isEmpty()) return Vazio(if (video) "Seus vídeos baixados aparecem aqui." else "Suas músicas baixadas aparecem aqui.\nEscolha \"MP3\" ao baixar.")
    LazyColumn(contentPadding = PaddingValues(vertical = 6.dp, horizontal = 0.dp)) {
        itemsIndexed(itens, key = { _, i -> i.id }) { pos, i ->
            var menu by remember { mutableStateOf(false) }
            Row(
                Modifier.fillMaxWidth().clickable { Tocador.tocar(ctx, itens, pos, video) }
                    .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Capa(i, mostrarPlay = true)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(i.titulo, maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text(listOf(i.rotulo, formatarTamanho(i.tamanho)).filter { it.isNotBlank() }.joinToString(" · "),
                        color = Cores.Suave, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, "Mais", tint = Cores.Suave) }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(text = { Text("Tocar") }, leadingIcon = { Icon(Icons.Filled.PlayArrow, null) },
                            onClick = { menu = false; Tocador.tocar(ctx, itens, pos, video) })
                        DropdownMenuItem(text = { Text("Compartilhar") }, leadingIcon = { Icon(Icons.Filled.Share, null) },
                            onClick = { menu = false; compartilhar(ctx, i) })
                        DropdownMenuItem(text = { Text("Apagar") }, leadingIcon = { Icon(Icons.Filled.Delete, null) },
                            onClick = { menu = false; Armazenamento.apagar(ctx, i.uri); DownloadStore.remover(i.id) })
                    }
                }
            }
            if ((pos + 1) % Anuncios.A_CADA_ITENS == 0) {
                EspacoAnuncio(if (video) Anuncios.LISTA_DOWNLOADS else Anuncios.MUSICA_LISTA, Modifier.padding(vertical = 6.dp))
            }
        }
    }
}

@Composable
private fun Capa(i: DownloadItem, mostrarPlay: Boolean = false) {
    Box(Modifier.size(width = 112.dp, height = 63.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF2B1760)),
        contentAlignment = Alignment.Center) {
        AsyncImage(model = i.capa, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        if (mostrarPlay) Box(Modifier.size(28.dp).clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = .5f)),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun Vazio(texto: String) {
    Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(texto, color = Cores.Suave, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

private fun compartilhar(ctx: Context, i: DownloadItem) {
    val uri = i.uri ?: return
    val envio = Intent(Intent.ACTION_SEND).apply {
        type = if (i.audio) "audio/*" else "video/*"
        putExtra(Intent.EXTRA_STREAM, Uri.parse(uri))
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching { ctx.startActivity(Intent.createChooser(envio, "Compartilhar")) }
}
