package com.monteirosincera.salvaja.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monteirosincera.salvaja.Anuncios
import com.monteirosincera.salvaja.EspacoAnuncio
import com.monteirosincera.salvaja.Feed
import com.monteirosincera.salvaja.R
import com.monteirosincera.salvaja.Sites
import com.monteirosincera.salvaja.VideoCard

/** Estado de uma lista carregada (guardada aparece na hora; depois atualiza). */
class ListaEstado(val busca: String) {
    var itens by mutableStateOf<List<VideoCard>>(Feed.guardado(busca) ?: emptyList())
    var carregando by mutableStateOf(itens.isEmpty())
    var falhou by mutableStateOf(false)
    var tentativa by mutableIntStateOf(0)
}

@Composable
fun rememberLista(busca: String, quantidade: Int = 20): ListaEstado {
    val e = remember(busca) { ListaEstado(busca) }
    LaunchedEffect(busca, e.tentativa) {
        e.falhou = false
        if (e.itens.isEmpty()) e.carregando = true
        try {
            val novos = Feed.buscar(busca, quantidade)
            if (novos.isNotEmpty()) e.itens = novos
        } catch (_: Throwable) {
            if (e.itens.isEmpty()) e.falhou = true
        }
        e.carregando = false
    }
    return e
}

/** Aba "Baixar": Pesquisar · YouTube · Música · Mais */
@Composable
fun BaixarTela(aoPesquisar: () -> Unit, aoBaixar: (VideoCard) -> Unit, aoAbrirSite: (String) -> Unit) {
    var aba by rememberSaveable { mutableIntStateOf(0) }
    val abas = listOf("Pesquisar", "YouTube", "Música", "Mais")
    Column(Modifier.fillMaxSize().background(Cores.Fundo)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(top = 10.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            abas.forEachIndexed { i, nome ->
                Column(
                    Modifier.clickable { aba = i }.padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(nome, fontSize = 19.sp, color = if (aba == i) Cores.Texto else Cores.Suave,
                        fontWeight = if (aba == i) FontWeight.Medium else FontWeight.Normal)
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.width(if (aba == i) 40.dp else 0.dp).height(3.dp).clip(RoundedCornerShape(2.dp))
                        .background(Cores.Roxo))
                }
            }
        }
        when (aba) {
            0 -> AbaPesquisar(aoPesquisar)
            1 -> AbaYoutube(aoBaixar)
            2 -> AbaMusica(aoBaixar)
            else -> AbaMais(aoAbrirSite)
        }
    }
}

@Composable
private fun AbaPesquisar(aoPesquisar: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        // ícones dos sites bem apagados no fundo
        Column(Modifier.fillMaxWidth().padding(top = 30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Sites.lista.chunked(4).take(3).forEach { linha ->
                Row(horizontalArrangement = Arrangement.spacedBy(22.dp), modifier = Modifier.padding(bottom = 22.dp)) {
                    linha.forEach { s ->
                        Box(Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)).background(Color(s.cor).copy(alpha = .13f)),
                            contentAlignment = Alignment.Center) {
                            Text(s.nome.take(1), color = Color.White.copy(alpha = .12f), fontSize = 30.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
        Column(Modifier.fillMaxWidth().padding(top = 250.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row {
                Text("Salva", color = Cores.Texto, fontSize = 52.sp, fontWeight = FontWeight.Black)
                Text("Já", color = Cores.Roxo, fontSize = 52.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.height(48.dp))
            BarraPesquisa(aoPesquisar)
        }
    }
}

@Composable
fun BarraPesquisa(aoClicar: () -> Unit) {
    Row(
        Modifier.padding(horizontal = 24.dp).fillMaxWidth().height(60.dp).clip(RoundedCornerShape(30.dp))
            .border(1.dp, Color(0xFF4A4A52), RoundedCornerShape(30.dp)).clickable(onClick = aoClicar)
            .padding(start = 20.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_baixar), null, tint = Cores.Suave, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(14.dp))
        Text("Pesquisar e Baixar", color = Cores.Suave, fontSize = 17.sp, modifier = Modifier.weight(1f))
        Box(Modifier.size(48.dp).clip(CircleShape).background(Cores.Roxo), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Search, "Pesquisar", tint = Color.White, modifier = Modifier.size(26.dp))
        }
    }
}

@Composable
private fun AbaYoutube(aoBaixar: (VideoCard) -> Unit) {
    val lista = rememberLista("em alta hoje brasil")
    when {
        lista.carregando -> Carregando()
        lista.falhou -> FalhaCarregar { lista.tentativa++ }
        else -> LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
            itemsIndexed(lista.itens, key = { _, v -> v.id }) { i, v ->
                CartaoGrande(v) { aoBaixar(v) }
                if ((i + 1) % Anuncios.A_CADA_ITENS == 0) EspacoAnuncio(Anuncios.LISTA_DOWNLOADS)
            }
        }
    }
}

private val SECOES_MUSICA = listOf(
    "Hits de hoje" to "músicas mais tocadas brasil 2026",
    "Sertanejo" to "sertanejo 2026 lançamento",
    "Funk" to "funk 2026 lançamento",
    "Gospel" to "louvores mais tocados 2026",
    "Pagode" to "pagode 2026 lançamento",
)

@Composable
private fun AbaMusica(aoBaixar: (VideoCard) -> Unit) {
    val mixes = rememberLista("mix músicas brasileiras mais ouvidas", 15)
    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
        item(key = "anuncio_topo") { EspacoAnuncio(Anuncios.MUSICA_LISTA, Modifier.padding(top = 8.dp)) }
        SECOES_MUSICA.forEach { (titulo, busca) ->
            item(key = titulo) { SecaoCarrossel(titulo, busca, aoBaixar) }
        }
        item { Titulo("Mixes de músicas") }
        when {
            mixes.carregando -> item { Carregando() }
            mixes.falhou -> item { FalhaCarregar { mixes.tentativa++ } }
            else -> items(mixes.itens, key = { "mix" + it.id }) { v -> LinhaVideo(v, capaPequena = true) { aoBaixar(v) } }
        }
        item { EspacoAnuncio(Anuncios.MUSICA_LISTA, Modifier.padding(vertical = 8.dp)) }
    }
}

@Composable
private fun Titulo(t: String) =
    Text(t, color = Cores.Texto, fontSize = 20.sp, modifier = Modifier.padding(start = 16.dp, top = 18.dp, bottom = 12.dp))

@Composable
private fun SecaoCarrossel(titulo: String, busca: String, aoBaixar: (VideoCard) -> Unit) {
    val lista = rememberLista(busca, 12)
    Column {
        Titulo(titulo)
        when {
            lista.carregando -> Box(Modifier.fillMaxWidth().height(230.dp), contentAlignment = Alignment.Center) { Carregando() }
            lista.falhou -> FalhaCarregar { lista.tentativa++ }
            else -> LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(lista.itens, key = { titulo + it.id }) { v -> CartaoQuadrado(v) { aoBaixar(v) } }
            }
        }
    }
}

// ---------------------------------------------------------------- aba Mais
private data class Plataforma(val nome: String, val endereco: String, val cor: Long, val app: String)

private val PLATAFORMAS = listOf(
    Plataforma("YouTube", "https://m.youtube.com", 0xFFFF0033, "YouTube"),
    Plataforma("TikTok", "https://www.tiktok.com", 0xFF25F4EE, "TikTok"),
    Plataforma("Instagram", "https://www.instagram.com", 0xFFE1306C, "Instagram"),
    Plataforma("Kwai", "https://www.kwai.com", 0xFFFF6A00, "Kwai"),
    Plataforma("Facebook", "https://m.facebook.com/watch", 0xFF1877F2, "Facebook"),
    Plataforma("Twitter/X", "https://x.com", 0xFFDDDDDD, "X"),
    Plataforma("Pinterest", "https://www.pinterest.com", 0xFFE60023, "Pinterest"),
    Plataforma("Threads", "https://www.threads.net", 0xFFDDDDDD, "Threads"),
    Plataforma("Dailymotion", "https://www.dailymotion.com", 0xFFE04D8B, "Dailymotion"),
    Plataforma("SoundCloud", "https://m.soundcloud.com", 0xFFFF5500, "SoundCloud"),
    Plataforma("Vimeo", "https://vimeo.com", 0xFF1AB7EA, "Vimeo"),
    Plataforma("Bluesky", "https://bsky.app", 0xFF1185FE, "Bluesky"),
    Plataforma("OK.ru", "https://m.ok.ru", 0xFFEE8208, "OK"),
)

@Composable
private fun AbaMais(aoAbrirSite: (String) -> Unit) {
    var ajuda by remember { mutableStateOf<Plataforma?>(null) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        items(PLATAFORMAS, key = { it.nome }) { p ->
            Box(
                Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(24.dp))
                    .border(BorderStroke(1.dp, Cores.Borda), RoundedCornerShape(24.dp)).background(Cores.Fundo)
            ) {
                Column(Modifier.padding(start = 26.dp, top = 30.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.ic_baixar), null, tint = Cores.Suave, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(p.nome, color = Cores.Texto, fontSize = 19.sp)
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { ajuda = p },
                        colors = ButtonDefaults.buttonColors(containerColor = Cores.Roxo),
                        contentPadding = PaddingValues(horizontal = 22.dp),
                    ) { Text("Como começar", fontSize = 16.sp) }
                }
                // ícone do site no canto
                Box(
                    Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 14.dp).size(78.dp)
                        .border(6.dp, Color(p.cor).copy(alpha = .85f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(p.nome.take(1), color = Color(p.cor), fontSize = 34.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
    ajuda?.let { p ->
        AlertDialog(
            onDismissRequest = { ajuda = null },
            containerColor = Cores.Cartao,
            title = { Text("Baixar do ${p.nome}", color = Cores.Texto) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Jeito 1 (mais rápido):", color = Cores.Texto, fontWeight = FontWeight.Bold)
                    Text("No app do ${p.app}, abra o vídeo → toque em Compartilhar → escolha SalvaJá.", color = Cores.Suave)
                    Text("Jeito 2:", color = Cores.Texto, fontWeight = FontWeight.Bold)
                    Text("Copie o link do vídeo e abra o SalvaJá. Ele mostra o link copiado com o botão Baixar.", color = Cores.Suave)
                    Text("Jeito 3:", color = Cores.Texto, fontWeight = FontWeight.Bold)
                    Text("Toque em \"Abrir ${p.nome}\", entre no vídeo e toque no botão roxo Baixar.", color = Cores.Suave)
                }
            },
            confirmButton = {
                TextButton(onClick = { ajuda = null; aoAbrirSite(p.endereco) }) {
                    Text("Abrir ${p.nome}", color = Cores.RoxoClaro, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { ajuda = null }) { Text("Fechar", color = Cores.Suave) } },
        )
    }
}
