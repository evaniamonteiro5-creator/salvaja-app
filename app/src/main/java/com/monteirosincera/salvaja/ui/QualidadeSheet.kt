package com.monteirosincera.salvaja.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.monteirosincera.salvaja.Anuncios
import com.monteirosincera.salvaja.EspacoAnuncio
import com.monteirosincera.salvaja.InfoVideo
import com.monteirosincera.salvaja.Motor
import com.monteirosincera.salvaja.Opcao
import com.monteirosincera.salvaja.R

/** Janela que sobe de baixo para escolher a qualidade (igual ao SnapTube). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QualidadeSheet(link: String, aoEscolher: (InfoVideo, Opcao) -> Unit, aoFechar: () -> Unit) {
    val folha = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var info by remember(link) { mutableStateOf<InfoVideo?>(null) }
    var erro by remember(link) { mutableStateOf<String?>(null) }
    var detalhe by remember(link) { mutableStateOf("") }
    var tentativa by remember(link) { mutableIntStateOf(0) }

    LaunchedEffect(link, tentativa) {
        erro = null
        try { info = Motor.info(link) } catch (e: Throwable) {
            android.util.Log.e("SalvaJa", "falha ao buscar $link", e)
            erro = Motor.mensagemAmigavel(e)
            detalhe = (e.message ?: e.toString()).lines().lastOrNull { it.isNotBlank() }?.take(300) ?: ""
        }
    }

    ModalBottomSheet(onDismissRequest = aoFechar, sheetState = folha, containerColor = Cores.Cartao) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp).navigationBarsPadding().padding(bottom = 16.dp)) {
            val i = info
            when {
                erro != null -> {
                    Text("Ops!", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Cores.Texto)
                    Text(erro!!, color = Cores.Suave, modifier = Modifier.padding(vertical = 8.dp))
                    if (detalhe.isNotBlank()) Text("Detalhe: $detalhe", color = Cores.Suave, fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 8.dp))
                    Button(onClick = { tentativa++ }, modifier = Modifier.fillMaxWidth()) { Text("Tentar de novo") }
                }
                i == null -> Row(Modifier.padding(vertical = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(28.dp), color = Cores.Roxo, strokeWidth = 3.dp)
                    Spacer(Modifier.width(14.dp))
                    Text("Procurando o vídeo…", color = Cores.Suave)
                }
                else -> {
                    Row(verticalAlignment = Alignment.Top) {
                        Box(Modifier.width(130.dp).aspectRatio(16 / 9f).clip(RoundedCornerShape(10.dp)).background(Color.Black)) {
                            AsyncImage(model = i.capa, contentDescription = null, contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSizeCompat())
                            if (i.duracao > 0) Text(
                                formatarTempo(i.duracao.toLong()), color = Color.White, fontSize = 11.sp,
                                modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp)
                                    .background(Color.Black.copy(alpha = .7f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(i.titulo, color = Cores.Texto, fontWeight = FontWeight.SemiBold, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            if (i.autor.isNotBlank()) Text(i.autor, color = Cores.Suave, fontSize = 13.sp, maxLines = 1)
                        }
                    }

                    Text("Vídeo (MP4)", color = Cores.Texto, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))
                    i.opcoes.filter { !it.audio }.chunked(3).forEach { linha ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                            linha.forEach { o ->
                                OutlinedButton(
                                    onClick = { aoEscolher(i, o) },
                                    modifier = Modifier.weight(1f).height(52.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Cores.Borda),
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(o.rotulo, fontWeight = FontWeight.Bold, color = Cores.Texto)
                                        Text("MP4", fontSize = 10.sp, color = Cores.Suave)
                                    }
                                }
                            }
                            repeat(3 - linha.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }

                    Text("Música (MP3)", color = Cores.Texto, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 8.dp))
                    i.opcoes.filter { it.audio }.forEach { o ->
                        Button(
                            onClick = { aoEscolher(i, o) },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(painterResource(R.drawable.ic_musica), null, Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Baixar MP3", fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("Baixe só vídeos seus ou que você tem permissão para usar.",
                        fontSize = 11.sp, color = Cores.Suave, modifier = Modifier.padding(top = 10.dp))
                    Spacer(Modifier.height(8.dp))
                    EspacoAnuncio(Anuncios.QUALIDADE)
                }
            }
        }
    }
}

private fun Modifier.matchParentSizeCompat() = this.then(Modifier.fillMaxWidth().aspectRatio(16 / 9f))
