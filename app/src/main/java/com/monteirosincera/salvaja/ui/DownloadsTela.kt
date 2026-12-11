package com.monteirosincera.salvaja.ui

import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.res.painterResource
import com.monteirosincera.salvaja.R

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

/** Abas no topo, no mesmo estilo da aba Baixar. */
@Composable
fun AbasTopo(abas: List<String>, atual: Int, aoEscolher: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(top = 10.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        abas.forEachIndexed { i, nome ->
            Column(
                Modifier.clickable { aoEscolher(i) }.padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(nome, fontSize = 19.sp, color = if (atual == i) Cores.Texto else Cores.Suave)
                Spacer(Modifier.height(6.dp))
                Box(Modifier.size(width = if (atual == i) 40.dp else 0.dp, height = 3.dp).clip(RoundedCornerShape(2.dp))
                    .background(Cores.Roxo))
            }
        }
    }
}

/** Aba "Reproduzir" (igual ao SnapTube): "Baixando" em cima e "Baixado" embaixo. */
@Composable
fun ReproduzirTela(aoEntrarYoutube: () -> Unit = {}) {
    val ctx = LocalContext.current
    val itens by DownloadStore.itens.collectAsState()
    var filtro by rememberSaveable { mutableIntStateOf(0) } // 0 todos, 1 vídeos, 2 músicas
    val emAndamento = itens.filter { it.estado == Estado.FILA || it.estado == Estado.BAIXANDO || it.estado == Estado.ERRO }
    val prontos = itens.filter { it.estado == Estado.CONCLUIDO }.filter {
        when (filtro) { 1 -> !it.audio; 2 -> it.audio; else -> true }
    }

    LazyColumn(Modifier.fillMaxSize().background(Cores.Fundo).statusBarsPadding(), contentPadding = PaddingValues(bottom = 16.dp)) {
        if (emAndamento.isNotEmpty()) {
            item { TituloSecao("Baixando (${emAndamento.size})") }
            itemsIndexed(emAndamento, key = { _, i -> "a" + i.id }) { _, i -> LinhaBaixando(i, aoEntrarYoutube) }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { TituloSecao("Baixado") }
                listOf("Todos", "Vídeos", "Músicas").forEachIndexed { k, nome ->
                    Text(nome, fontSize = 14.sp, color = if (filtro == k) Color.White else Cores.Suave,
                        modifier = Modifier.padding(horizontal = 3.dp).clip(RoundedCornerShape(14.dp))
                            .background(if (filtro == k) Cores.Roxo else Cores.Cartao)
                            .clickable { filtro = k }.padding(horizontal = 10.dp, vertical = 5.dp))
                }
            }
        }
        if (prontos.isEmpty()) item {
            Text("Seus downloads aparecem aqui.\nNa aba Baixar, toque na setinha de um vídeo.",
                color = Cores.Suave, modifier = Modifier.padding(20.dp))
        }
        itemsIndexed(prontos, key = { _, i -> "p" + i.id }) { pos, i ->
            LinhaBaixado(i) { Tocador.tocar(ctx, prontos, pos, !i.audio) }
            if ((pos + 1) % Anuncios.A_CADA_ITENS == 0) EspacoAnuncio(Anuncios.LISTA_DOWNLOADS, Modifier.padding(vertical = 6.dp))
        }
    }
}

@Composable
private fun TituloSecao(t: String) =
    Text(t, color = Cores.Texto, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(20.dp, 22.dp, 20.dp, 14.dp))

@Composable
private fun LinhaBaixando(i: DownloadItem, aoEntrarYoutube: () -> Unit) {
    val ctx = LocalContext.current
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Capa(i, quadrada = true)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(i.titulo, color = Cores.Texto, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(8.dp))
            when (i.estado) {
                Estado.ERRO -> {
                    Text(i.erro ?: "Erro", color = Cores.Erro, fontSize = 13.sp)
                    if (!i.detalhe.isNullOrBlank()) Text("Detalhe: ${i.detalhe}", color = Cores.Suave, fontSize = 11.sp,
                        maxLines = 3, overflow = TextOverflow.Ellipsis)
                    val pediuLogin = (i.detalhe ?: "").contains("bot", true) || (i.detalhe ?: "").contains("sign in", true)
                    if (pediuLogin && !com.monteirosincera.salvaja.ContaYoutube.conectado) {
                        androidx.compose.material3.Button(
                            onClick = aoEntrarYoutube,
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Cores.Roxo),
                            modifier = Modifier.padding(top = 8.dp),
                        ) { Text("Entrar no YouTube") }
                    }
                }
                Estado.FILA -> Text("Na fila · ${i.rotulo}", color = Cores.Suave, fontSize = 13.sp)
                else -> {
                    LinearProgressIndicator(progress = { i.progresso / 100f }, modifier = Modifier.fillMaxWidth().height(3.dp),
                        color = Cores.Roxo, trackColor = Cores.Borda)
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        Text(i.velocidade.ifBlank { "Preparando o vídeo…" }, color = Cores.RoxoClaro, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text(
                            (if (i.eta > 0) "falta ${formatarTempo(i.eta)}  ·  " else "") +
                                "%.1f%%".format(i.progresso).replace('.', ','),
                            color = Cores.Suave, fontSize = 14.sp,
                        )
                    }
                }
            }
        }
        if (i.estado == Estado.ERRO) {
            IconButton(onClick = { DownloadService.tentarDeNovo(ctx, i.id) }) { Icon(Icons.Filled.Refresh, "Tentar de novo", tint = Cores.RoxoClaro) }
            IconButton(onClick = { DownloadStore.remover(i.id) }) { Icon(Icons.Filled.Delete, "Remover", tint = Cores.Suave) }
        } else {
            IconButton(onClick = { DownloadService.cancelar(i.id); DownloadStore.remover(i.id) }) {
                Icon(Icons.Filled.Close, "Cancelar", tint = Cores.Suave)
            }
        }
    }
}

@Composable
private fun LinhaBaixado(i: DownloadItem, aoTocar: () -> Unit) {
    val ctx = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().clickable(onClick = aoTocar).padding(start = 18.dp, end = 4.dp, top = 9.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Capa(i, quadrada = true)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(i.titulo + " (" + i.rotulo + ")", color = Cores.Texto, fontSize = 16.sp, maxLines = 2,
                overflow = TextOverflow.Ellipsis)
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (i.audio) Icon(painterResource(R.drawable.ic_musica), null, tint = Cores.Suave, modifier = Modifier.size(16.dp))
                else Icon(Icons.Filled.PlayArrow, null, tint = Cores.Suave, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(listOf(formatarTempo(i.duracao), formatarTamanho(i.tamanho)).filter { it.isNotBlank() }.joinToString("  |  "),
                    color = Cores.Suave, fontSize = 14.sp)
            }
        }
        Box {
            IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, "Mais", tint = Cores.Suave) }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text("Tocar") }, leadingIcon = { Icon(Icons.Filled.PlayArrow, null) },
                    onClick = { menu = false; aoTocar() })
                DropdownMenuItem(text = { Text("Compartilhar") }, leadingIcon = { Icon(Icons.Filled.Share, null) },
                    onClick = { menu = false; compartilhar(ctx, i) })
                DropdownMenuItem(text = { Text("Apagar") }, leadingIcon = { Icon(Icons.Filled.Delete, null) },
                    onClick = { menu = false; Armazenamento.apagar(ctx, i.uri); DownloadStore.remover(i.id) })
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
                    Text(i.titulo, maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Cores.Texto)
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
private fun Capa(i: DownloadItem, mostrarPlay: Boolean = false, quadrada: Boolean = false) {
    Box(Modifier.size(width = if (quadrada) 84.dp else 112.dp, height = if (quadrada) 84.dp else 63.dp).clip(RoundedCornerShape(8.dp)).background(Cores.Cartao),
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
