package com.monteirosincera.salvaja.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.monteirosincera.salvaja.R
import com.monteirosincera.salvaja.Site
import com.monteirosincera.salvaja.Sites

/** Seus perfis — aparecem no coração (Apoie) do topo. */
object Perfis {
    const val YOUTUBE = "https://www.youtube.com/@monteirosinceraoficial"
    const val INSTAGRAM = "https://www.instagram.com/monteirosinceraoficial"
    const val TIKTOK = "https://www.tiktok.com/@monteirosinceraoficial"
}

/**
 * Tela inicial no estilo SnapTube: barra de pesquisa no topo, atalhos de sites,
 * o YouTube já aberto embaixo e o botão de download sempre visível.
 */
@Composable
fun InicioTela(
    nav: EstadoNavegador,
    linkCopiado: String?,
    aoFecharCopiado: () -> Unit,
    aoBaixarLink: (String) -> Unit,
) {
    val ctx = LocalContext.current
    val foco = LocalFocusManager.current
    var texto by rememberSaveable { mutableStateOf("") }
    var mostrarApoio by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = nav.podeVoltar) { nav.voltar() }

    fun enviar() {
        val t = texto.trim()
        if (t.isEmpty()) return
        foco.clearFocus()
        val link = Sites.extrairLink(t)
        when {
            link != null && Sites.pareceVideo(link) -> aoBaixarLink(link)
            link != null -> nav.abrir(link)
            t.contains('.') && !t.contains(' ') -> nav.abrir("https://$t")
            else -> nav.abrir(Sites.pesquisaYoutube(t))
        }
        texto = ""
    }

    fun botaoBaixar() {
        when {
            Sites.pareceVideo(nav.url) -> aoBaixarLink(nav.url)
            linkCopiado != null -> aoBaixarLink(linkCopiado)
            else -> Toast.makeText(ctx, "Abra um vídeo e toque em Baixar", Toast.LENGTH_SHORT).show()
        }
    }

    Column(Modifier.fillMaxSize()) {
        // ---------------- topo roxo: logo + pesquisa
        Column(Modifier.fillMaxWidth().background(Cores.Cabecalho).statusBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().height(56.dp).padding(start = 6.dp, end = 0.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (nav.podeVoltar) {
                    IconButton(onClick = { nav.voltar() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Color.White)
                    }
                } else {
                    Spacer(Modifier.width(8.dp))
                    Text("Salva", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Text("Já", color = Cores.Lima, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(10.dp))
                }
                // barra de pesquisa
                Row(
                    Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(20.dp)).background(Color.White)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Search, null, tint = Cores.Suave, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (texto.isEmpty()) Text(
                            "Pesquise ou cole um link",
                            color = Cores.Suave, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        BasicTextField(
                            value = texto,
                            onValueChange = { texto = it },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 14.sp, color = Cores.Texto),
                            cursorBrush = SolidColor(Cores.Roxo),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { enviar() }, onGo = { enviar() }, onDone = { enviar() }),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (texto.isNotEmpty()) Icon(
                        Icons.Filled.Close, "Limpar", tint = Cores.Suave,
                        modifier = Modifier.size(20.dp).clickable { texto = "" },
                    )
                }
                IconButton(onClick = { nav.recarregar() }) { Icon(Icons.Filled.Refresh, "Recarregar", tint = Color.White) }
                IconButton(onClick = { mostrarApoio = true }) { Icon(Icons.Filled.Favorite, "Apoie", tint = Cores.Lima) }
            }

            // atalhos de sites
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Sites.lista.forEach { s -> AtalhoSite(s, ativo = Sites.siteDe(nav.url) == s) { nav.abrir(s.endereco) } }
            }
        }
        if (nav.carregando > 0f) {
            LinearProgressIndicator(
                progress = { nav.carregando }, modifier = Modifier.fillMaxWidth().height(2.dp),
                color = Cores.Roxo, trackColor = Color.Transparent,
            )
        }

        // link copiado detectado
        if (linkCopiado != null) {
            Row(
                Modifier.fillMaxWidth().background(Color(0xFFEDE5FF)).padding(start = 12.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Link copiado", fontWeight = FontWeight.Bold, color = Cores.RoxoEscuro, fontSize = 13.sp)
                    Text(linkCopiado, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Cores.Suave, fontSize = 12.sp)
                }
                Button(onClick = { aoBaixarLink(linkCopiado) }, contentPadding = PaddingValues(horizontal = 14.dp)) {
                    Text("Baixar")
                }
                IconButton(onClick = aoFecharCopiado) { Icon(Icons.Filled.Close, "Fechar", tint = Cores.Suave) }
            }
        }

        // ---------------- o site (YouTube já aberto) + botão de baixar
        Box(Modifier.weight(1f).fillMaxWidth().background(Color.White)) {
            AndroidView(factory = { nav.webView(it) }, modifier = Modifier.fillMaxSize())

            val ehVideo = Sites.pareceVideo(nav.url)
            ExtendedFloatingActionButton(
                onClick = { botaoBaixar() },
                containerColor = if (ehVideo) Cores.Roxo else Cores.RoxoEscuro.copy(alpha = .92f),
                contentColor = Color.White,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                icon = { Icon(painterResource(R.drawable.ic_baixar), null, Modifier.size(24.dp)) },
                text = { Text("Baixar", fontWeight = FontWeight.Bold) },
            )
        }
    }

    if (mostrarApoio) DialogoApoio { mostrarApoio = false }
}

@Composable
private fun AtalhoSite(site: Site, ativo: Boolean, aoClicar: () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(18.dp))
            .background(if (ativo) Color.White else Color.White.copy(alpha = .18f))
            .clickable(onClick = aoClicar).padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(24.dp).clip(CircleShape).background(Color(site.cor)), contentAlignment = Alignment.Center) {
            Text(site.nome.take(1), color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
        }
        Spacer(Modifier.width(6.dp))
        Text(
            site.nome, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            color = if (ativo) Cores.RoxoEscuro else Color.White,
        )
    }
}

@Composable
private fun DialogoApoio(aoFechar: () -> Unit) {
    val ctx = LocalContext.current
    fun abrir(url: String) = runCatching {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
    AlertDialog(
        onDismissRequest = aoFechar,
        confirmButton = { TextButton(onClick = aoFechar) { Text("Fechar") } },
        title = { Text("Apoie quem fez o app 💜") },
        text = {
            Column {
                Text(
                    "O SalvaJá é feito pela Monteiro Sincera. Seguir é de graça e ajuda a manter o app sem anúncio chato.",
                    color = Cores.Suave,
                )
                Spacer(Modifier.height(14.dp))
                BotaoRede("YouTube", Color(0xFFE62117)) { abrir(Perfis.YOUTUBE) }
                BotaoRede("Instagram", Color(0xFFDD2A7B)) { abrir(Perfis.INSTAGRAM) }
                BotaoRede("TikTok", Color(0xFF111111)) { abrir(Perfis.TIKTOK) }
            }
        },
    )
}

@Composable
private fun BotaoRede(nome: String, cor: Color, aoClicar: () -> Unit) {
    Button(
        onClick = aoClicar, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        colors = ButtonDefaults.buttonColors(containerColor = cor),
    ) { Text(nome) }
}
