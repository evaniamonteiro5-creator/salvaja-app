package com.monteirosincera.salvaja.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monteirosincera.salvaja.Anuncios
import com.monteirosincera.salvaja.EspacoAnuncio
import com.monteirosincera.salvaja.Sites
import com.monteirosincera.salvaja.VideoCard

private val ABAS_PESQUISA = listOf(
    "Tudo" to "",
    "Instagram" to "https://www.instagram.com/explore/search/keyword/?q=",
    "TikTok" to "https://www.tiktok.com/search?q=",
    "Facebook" to "https://m.facebook.com/search/videos/?q=",
    "Kwai" to "https://www.kwai.com/search?keyword=",
    "Google" to "https://www.google.com/search?tbm=vid&q=",
)

/** Tela de pesquisa: barra no topo, abas e lista de resultados com a seta de baixar. */
@Composable
fun PesquisaTela(
    aoVoltar: () -> Unit,
    aoBaixar: (VideoCard) -> Unit,
    aoBaixarLink: (String) -> Unit,
    aoAbrirSite: (String) -> Unit,
) {
    BackHandler(onBack = aoVoltar)
    val foco = LocalFocusManager.current
    val pedirFoco = remember { FocusRequester() }
    var texto by rememberSaveable { mutableStateOf("") }
    var busca by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) { runCatching { pedirFoco.requestFocus() } }

    fun pesquisar() {
        val t = texto.trim()
        if (t.isEmpty()) return
        foco.clearFocus()
        val link = Sites.extrairLink(t)
        if (link != null) { aoBaixarLink(link); return }
        busca = t
    }

    Column(Modifier.fillMaxSize().background(Cores.Fundo)) {
        Row(
            Modifier.statusBarsPadding().padding(16.dp).fillMaxWidth().height(60.dp).clip(RoundedCornerShape(10.dp))
                .background(Cores.Borda).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = aoVoltar) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Cores.Texto) }
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (texto.isEmpty()) Text("Pesquise ou cole um link", color = Cores.Suave, fontSize = 17.sp)
                BasicTextField(
                    value = texto, onValueChange = { texto = it }, singleLine = true,
                    textStyle = TextStyle(color = Cores.Texto, fontSize = 17.sp),
                    cursorBrush = SolidColor(Cores.Roxo),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { pesquisar() }, onDone = { pesquisar() }, onGo = { pesquisar() }),
                    modifier = Modifier.fillMaxWidth().focusRequester(pedirFoco),
                )
            }
            if (texto.isNotEmpty()) IconButton(onClick = { texto = ""; runCatching { pedirFoco.requestFocus() } }) {
                Icon(Icons.Filled.Close, "Limpar", tint = Cores.Suave)
            }
        }

        if (busca.isNotBlank()) {
            // abas: Tudo | Instagram | TikTok | ...
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp)) {
                ABAS_PESQUISA.forEachIndexed { i, (nome, endereco) ->
                    Column(
                        Modifier.clickable { if (i > 0) aoAbrirSite(endereco + Uri.encode(busca)) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(nome, fontSize = 18.sp, color = if (i == 0) Cores.Texto else Cores.Suave,
                            fontWeight = if (i == 0) FontWeight.Medium else FontWeight.Normal)
                        Spacer(Modifier.height(6.dp))
                        Box(Modifier.width(if (i == 0) 40.dp else 0.dp).height(3.dp).clip(RoundedCornerShape(2.dp))
                            .background(Cores.Roxo))
                    }
                }
            }
            val lista = rememberLista(busca, 25)
            when {
                lista.carregando -> Carregando("Pesquisando…")
                lista.falhou -> FalhaCarregar { lista.tentativa++ }
                lista.itens.isEmpty() -> Text("Nada encontrado.", color = Cores.Suave, modifier = Modifier.padding(24.dp))
                else -> LazyColumn(contentPadding = PaddingValues(vertical = 6.dp)) {
                    itemsIndexed(lista.itens, key = { _, v -> v.id }) { i, v ->
                        LinhaVideo(v) { aoBaixar(v) }
                        if ((i + 1) % Anuncios.A_CADA_ITENS == 0) EspacoAnuncio(Anuncios.LISTA_DOWNLOADS)
                    }
                }
            }
        } else {
            Text(
                "Digite o nome de um vídeo, música ou canal.\nOu cole o link de um vídeo do YouTube, TikTok, Instagram, Kwai…",
                color = Cores.Suave, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            )
        }
    }
}
