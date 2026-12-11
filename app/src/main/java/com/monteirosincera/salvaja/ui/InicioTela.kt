package com.monteirosincera.salvaja.ui

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monteirosincera.salvaja.Anuncios
import com.monteirosincera.salvaja.EspacoAnuncio
import com.monteirosincera.salvaja.Site
import com.monteirosincera.salvaja.Sites

/** Seus perfis — aparecem no card "Apoie quem fez o app". */
object Perfis {
    const val YOUTUBE = "https://www.youtube.com/@monteirosinceraoficial"
    const val INSTAGRAM = "https://www.instagram.com/monteirosinceraoficial"
    const val TIKTOK = "https://www.tiktok.com/@monteirosinceraoficial"
}

@Composable
fun InicioTela(
    linkCopiado: String?,
    aoFecharCopiado: () -> Unit,
    aoBaixarLink: (String) -> Unit,
    aoAbrirSite: (String) -> Unit,
) {
    val foco = LocalFocusManager.current
    var texto by rememberSaveable { mutableStateOf("") }

    fun enviar() {
        val t = texto.trim()
        if (t.isEmpty()) return
        foco.clearFocus()
        val link = Sites.extrairLink(t)
        when {
            link != null && Sites.pareceVideo(link) -> aoBaixarLink(link)
            link != null -> aoAbrirSite(link)
            t.contains('.') && !t.contains(' ') -> aoAbrirSite("https://$t")
            else -> aoAbrirSite(Sites.pesquisaYoutube(t))
        }
        texto = ""
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // ---------- cabeçalho colorido com a barra de pesquisa
        Column(
            Modifier.fillMaxWidth().background(Cores.Cabecalho).statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Salva", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Text("Já", color = Cores.Lima, fontSize = 24.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.height(14.dp))
            TextField(
                value = texto,
                onValueChange = { texto = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Pesquise ou cole um link") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = {
                    if (texto.isNotEmpty()) IconButton(onClick = { texto = "" }) { Icon(Icons.Filled.Close, "Limpar") }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { enviar() }),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
            )
        }

        // ---------- link copiado detectado
        if (linkCopiado != null) {
            Card(
                Modifier.fillMaxWidth().padding(16.dp, 14.dp, 16.dp, 0.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialThemeCores.cartaoDestaque),
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Link copiado", fontWeight = FontWeight.Bold, color = Cores.RoxoEscuro)
                        Text(linkCopiado, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            color = Cores.Suave, fontSize = 13.sp)
                    }
                    Button(onClick = { aoBaixarLink(linkCopiado) }) { Text("Baixar") }
                    IconButton(onClick = aoFecharCopiado) { Icon(Icons.Filled.Close, "Fechar", tint = Cores.Suave) }
                }
            }
        }

        // ---------- grade de sites
        Text(
            "Sites", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Cores.Texto,
            modifier = Modifier.padding(start = 16.dp, top = 18.dp, bottom = 6.dp),
        )
        Sites.lista.chunked(4).forEach { linha ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                linha.forEach { s -> SiteBotao(s, Modifier.weight(1f)) { aoAbrirSite(s.endereco) } }
                repeat(4 - linha.size) { Spacer(Modifier.weight(1f)) }
            }
        }

        // ---------- como usar
        Card(
            Modifier.fillMaxWidth().padding(16.dp, 18.dp, 16.dp, 0.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Como baixar", fontWeight = FontWeight.Bold)
                Text("1. Abra um site acima e entre no vídeo", color = Cores.Suave, fontSize = 14.sp)
                Text("2. Toque no botão roxo de baixar", color = Cores.Suave, fontSize = 14.sp)
                Text("3. Escolha a qualidade ou MP3", color = Cores.Suave, fontSize = 14.sp)
                Text("Ou no TikTok/YouTube: Compartilhar → SalvaJá", color = Cores.Roxo, fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold)
            }
        }

        CardApoio()

        Spacer(Modifier.height(14.dp))
        EspacoAnuncio(Anuncios.INICIO_RODAPE)
        Spacer(Modifier.height(24.dp))
    }
}

private object MaterialThemeCores { val cartaoDestaque = Color(0xFFEDE5FF) }

@Composable
private fun SiteBotao(site: Site, modifier: Modifier, aoClicar: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = aoClicar).padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(52.dp).clip(CircleShape).background(Color(site.cor)),
            contentAlignment = Alignment.Center,
        ) {
            Text(site.nome.take(1), color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp)
        }
        Spacer(Modifier.height(6.dp))
        Text(site.nome, fontSize = 12.sp, color = Cores.Texto, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun CardApoio() {
    val ctx = LocalContext.current
    fun abrir(url: String) = runCatching {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
    Card(
        Modifier.fillMaxWidth().padding(16.dp, 14.dp, 16.dp, 0.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2B1760)),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text("Gostou? Apoie quem fez o app 💜", color = Color.White, fontWeight = FontWeight.Bold)
            Text("O SalvaJá é feito pela Monteiro Sincera. Seguir é de graça e ajuda a manter o app sem anúncio chato.",
                color = Color(0xFFCFC4F5), fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BotaoRede("YouTube", Color(0xFFE62117), Modifier.weight(1f)) { abrir(Perfis.YOUTUBE) }
                BotaoRede("Instagram", Color(0xFFDD2A7B), Modifier.weight(1f)) { abrir(Perfis.INSTAGRAM) }
                BotaoRede("TikTok", Color(0xFF111111), Modifier.weight(1f)) { abrir(Perfis.TIKTOK) }
            }
        }
    }
}

@Composable
private fun BotaoRede(nome: String, cor: Color, modifier: Modifier, aoClicar: () -> Unit) {
    Button(
        onClick = aoClicar, modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = cor),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 8.dp),
    ) { Text(nome, fontSize = 12.sp, maxLines = 1) }
}

