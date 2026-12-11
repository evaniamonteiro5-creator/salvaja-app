package com.monteirosincera.salvaja

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * ESPAÇOS DE ANÚNCIO
 *
 * Ficam em lugares que não atrapalham:
 *  - INICIO_RODAPE   → fim da tela inicial, abaixo dos sites
 *  - QUALIDADE       → embaixo das opções de qualidade (depois dos botões)
 *  - LISTA_DOWNLOADS → um banner entre os vídeos baixados (a cada 8 itens)
 *  - MUSICA_LISTA    → um banner entre as músicas (a cada 8 itens)
 *
 * Nada de anúncio em tela cheia ao abrir o app, nem no meio do download,
 * nem por cima do vídeo.
 *
 * Para ativar: mude ATIVO para true e coloque o banner da sua rede de anúncios
 * dentro de EspacoAnuncio (o README explica o passo a passo).
 */
object Anuncios {
    const val ATIVO = false

    const val INICIO_RODAPE = "inicio_rodape"
    const val QUALIDADE = "qualidade"
    const val LISTA_DOWNLOADS = "lista_downloads"
    const val MUSICA_LISTA = "musica_lista"

    const val A_CADA_ITENS = 8
}

@Composable
fun EspacoAnuncio(espaco: String, modifier: Modifier = Modifier) {
    if (!Anuncios.ATIVO) return
    // Banner padrão 320x50. Troque o Box pelo banner da rede de anúncios.
    Box(modifier.fillMaxWidth().height(50.dp).padding(horizontal = 16.dp))
}
