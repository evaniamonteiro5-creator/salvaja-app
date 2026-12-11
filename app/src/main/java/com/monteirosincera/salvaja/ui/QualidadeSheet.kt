package com.monteirosincera.salvaja.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monteirosincera.salvaja.Anuncios
import com.monteirosincera.salvaja.EspacoAnuncio
import com.monteirosincera.salvaja.InfoVideo
import com.monteirosincera.salvaja.Motor
import com.monteirosincera.salvaja.Opcao
import com.monteirosincera.salvaja.Opcoes
import com.monteirosincera.salvaja.R

/** O que foi pedido para baixar (título e capa já vêm da lista, quando tem). */
data class PedidoBaixar(val url: String, val titulo: String? = null, val capa: String? = null, val duracao: Long = 0)

/**
 * Janela "Baixar vídeo como" (igual ao SnapTube): abre na hora, sem tela de "buscando".
 * Os tamanhos em MB aparecem sozinhos quando ficam prontos.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QualidadeSheet(
    pedido: PedidoBaixar,
    aoEscolher: (titulo: String, capa: String?, duracao: Long, opcao: Opcao) -> Unit,
    aoFechar: () -> Unit,
) {
    val folha = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var info by remember(pedido.url) { mutableStateOf<InfoVideo?>(null) }
    var escolhida by remember(pedido.url) { mutableStateOf<Opcao?>(null) }
    var maisAberto by remember(pedido.url) { mutableStateOf(false) }

    LaunchedEffect(pedido.url) {
        runCatching { info = Motor.info(pedido.url) }
            .onFailure { android.util.Log.w("SalvaJa", "info falhou (segue sem tamanhos)", it) }
    }

    val titulo = info?.titulo ?: pedido.titulo
    val alturaMax = info?.alturaMax ?: 0
    fun tamanho(o: Opcao): String = info?.tamanhos?.get(o.id)?.let { formatarTamanho(it) } ?: ""
    fun disponivel(o: Opcao): Boolean {
        val h = o.id.toIntOrNull() ?: return true
        return alturaMax == 0 || h <= alturaMax || h <= 360
    }

    ModalBottomSheet(onDismissRequest = aoFechar, sheetState = folha, containerColor = Cores.Cartao) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 12.dp)) {
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                Text("Baixar vídeo como", color = Cores.Texto, fontSize = 22.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 22.dp))
                if (!titulo.isNullOrBlank()) Text(titulo, color = Cores.Suave, fontSize = 13.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 4.dp))

                Secao("Música")
                Opcoes.MUSICA.forEach { o ->
                    LinhaOpcao(o, tamanho(o), escolhida == o, musica = true) { escolhida = o }
                }
                Secao("Vídeo")
                Opcoes.VIDEO.forEach { o ->
                    LinhaOpcao(o, tamanho(o), escolhida == o, musica = false) { escolhida = o }
                }
                if (maisAberto) {
                    Opcoes.MAIS.filter { disponivel(it) }.forEach { o ->
                        LinhaOpcao(o, tamanho(o), escolhida == o, musica = false) { escolhida = o }
                    }
                }

                Box(Modifier.padding(horizontal = 22.dp, vertical = 6.dp).fillMaxWidth().height(1.dp).background(Cores.Borda))
                Row(
                    Modifier.fillMaxWidth().clickable { maisAberto = !maisAberto }.padding(horizontal = 22.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Mais formatos", color = Cores.Texto, fontSize = 18.sp, modifier = Modifier.weight(1f))
                    Text("Todos", color = Cores.Suave, fontSize = 15.sp)
                    Icon(
                        if (maisAberto) Icons.Filled.KeyboardArrowDown else Icons.Filled.KeyboardArrowRight,
                        null, tint = Cores.Suave,
                    )
                }
                EspacoAnuncio(Anuncios.QUALIDADE)
            }

            Button(
                onClick = {
                    val o = escolhida ?: return@Button
                    aoEscolher(titulo ?: "Vídeo", info?.capa ?: pedido.capa, info?.duracao ?: pedido.duracao, o)
                },
                enabled = escolhida != null,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp).fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Cores.Roxo, disabledContainerColor = Cores.Borda,
                    contentColor = Color.White, disabledContentColor = Cores.Suave,
                ),
            ) { Text("Baixar", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun Secao(nome: String) =
    Text(nome, color = Cores.Suave, fontSize = 17.sp, modifier = Modifier.padding(start = 22.dp, top = 22.dp, bottom = 4.dp))

@Composable
private fun LinhaOpcao(o: Opcao, tamanho: String, marcada: Boolean, musica: Boolean, aoClicar: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = aoClicar).padding(horizontal = 22.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (musica) Icon(painterResource(R.drawable.ic_musica), null, tint = Cores.Suave, modifier = Modifier.size(24.dp))
        else Box(Modifier.size(22.dp).border(2.dp, Cores.Suave, RoundedCornerShape(3.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.PlayArrow, null, tint = Cores.Suave, modifier = Modifier.size(14.dp))
        }
        Spacer(Modifier.width(20.dp))
        Text(o.rotulo, color = Cores.Texto, fontSize = 18.sp, modifier = Modifier.weight(1f))
        if (tamanho.isNotBlank()) Text(tamanho, color = Cores.Suave, fontSize = 15.sp, modifier = Modifier.padding(end = 14.dp))
        Box(
            Modifier.size(26.dp).clip(CircleShape)
                .then(if (marcada) Modifier.background(Cores.Roxo) else Modifier.border(1.5.dp, Cores.Suave, CircleShape)),
            contentAlignment = Alignment.Center,
        ) {
            if (marcada) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
    }
}
