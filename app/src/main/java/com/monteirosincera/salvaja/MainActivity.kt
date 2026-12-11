package com.monteirosincera.salvaja

import android.Manifest
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.monteirosincera.salvaja.ui.Cores
import com.monteirosincera.salvaja.ui.ReproduzirTela
import com.monteirosincera.salvaja.ui.BaixarTela
import com.monteirosincera.salvaja.ui.PesquisaTela
import com.monteirosincera.salvaja.ui.FerramentasTela
import com.monteirosincera.salvaja.ui.NavegadorTela
import com.monteirosincera.salvaja.ui.EstadoNavegador
import com.monteirosincera.salvaja.ui.MiniPlayer
import com.monteirosincera.salvaja.ui.QualidadeSheet
import com.monteirosincera.salvaja.ui.PedidoBaixar
import com.monteirosincera.salvaja.ui.TemaSalvaJa

class MainActivity : ComponentActivity() {

    private var aba by mutableStateOf("baixar")
    private var pesquisando by mutableStateOf(false)
    private var navegadorAberto by mutableStateOf(false)
    private var loginYoutube by mutableStateOf(false)
    private var linkParaBaixar by mutableStateOf<PedidoBaixar?>(null)
    private var linkCopiado by mutableStateOf<String?>(null)
    private var ultimoCopiadoVisto: String? = null
    private val navegador = EstadoNavegador()
    private var ultimoErro by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ultimoCopiadoVisto = getSharedPreferences("app", MODE_PRIVATE).getString("ultimo_copiado", null)
        tratarIntent(intent)
        val arqErro = java.io.File(filesDir, SalvaJaApp.ARQUIVO_ERRO)
        if (arqErro.exists()) { ultimoErro = runCatching { arqErro.readText() }.getOrNull(); arqErro.delete() }

        // retoma downloads que ficaram na fila quando o app fechou
        if (DownloadStore.itens.value.any { it.estado == Estado.FILA }) DownloadService.acordar(this)

        setContent { TemaSalvaJa { Tela() } }
    }

    override fun onStart() { super.onStart(); Tocador.conectar(this) }
    override fun onStop() { super.onStop(); if (!isChangingConfigurations) Tocador.desconectar() }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        tratarIntent(intent)
    }

    /** Link recebido pelo "Compartilhar → SalvaJá" ou pela notificação. */
    private fun tratarIntent(i: Intent?) {
        i ?: return
        i.getStringExtra(EXTRA_ABA)?.let { aba = it; navegadorAberto = false; pesquisando = false }
        if (i.action == Intent.ACTION_SEND) {
            val link = Sites.extrairLink(i.getStringExtra(Intent.EXTRA_TEXT))
            if (link != null) linkParaBaixar = PedidoBaixar(link)
            else Toast.makeText(this, "Não achei um link nisso que você compartilhou.", Toast.LENGTH_SHORT).show()
        }
    }

    /** Detecta link copiado (o Android só deixa ler quando o app está na frente). */
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) return
        val cm = getSystemService(ClipboardManager::class.java) ?: return
        val texto = runCatching { cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString() }.getOrNull()
        val link = Sites.extrairLink(texto) ?: return
        if (link == ultimoCopiadoVisto || Sites.siteDe(link) == null) return
        ultimoCopiadoVisto = link
        getSharedPreferences("app", MODE_PRIVATE).edit().putString("ultimo_copiado", link).apply()
        linkCopiado = link
    }

    @Composable
    private fun Tela() {
        val pedirNotificacao = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
        val pedirArmazenamento = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
        LaunchedEffect(Unit) {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) pedirNotificacao.launch(Manifest.permission.POST_NOTIFICATIONS)
            if (Build.VERSION.SDK_INT <= 28 &&
                ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
            ) pedirArmazenamento.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }

        val itens by DownloadStore.itens.collectAsState()
        val baixando = itens.count { it.estado == Estado.FILA || it.estado == Estado.BAIXANDO }

        val abrirSite: (String) -> Unit = { navegador.abrir(it); navegadorAberto = true }
        val baixarCard: (com.monteirosincera.salvaja.VideoCard) -> Unit = { linkParaBaixar = PedidoBaixar(it.url, it.titulo, it.capa, it.duracao) }

        when {
            loginYoutube -> com.monteirosincera.salvaja.ui.LoginYoutubeTela(aoTerminar = { loginYoutube = false })
            navegadorAberto -> NavegadorTela(navegador, aoBaixar = { linkParaBaixar = PedidoBaixar(it) }, aoFechar = { navegadorAberto = false })
            pesquisando -> PesquisaTela(
                aoVoltar = { pesquisando = false },
                aoBaixar = baixarCard,
                aoBaixarLink = { linkParaBaixar = PedidoBaixar(it) },
                aoAbrirSite = abrirSite,
            )
            else -> Scaffold(
                containerColor = Cores.Fundo,
                bottomBar = {
                    Column {
                        linkCopiado?.let { l ->
                            androidx.compose.foundation.layout.Row(
                                Modifier.fillMaxWidth().background(Cores.Cartao).padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text("Link copiado", color = Cores.Texto, fontSize = 14.sp)
                                    Text(l, color = Cores.Suave, fontSize = 12.sp, maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                }
                                androidx.compose.material3.TextButton(onClick = { linkCopiado = null; linkParaBaixar = PedidoBaixar(l) }) {
                                    Text("Baixar", color = Cores.RoxoClaro, fontSize = 15.sp)
                                }
                                androidx.compose.material3.TextButton(onClick = { linkCopiado = null }) {
                                    Text("✕", color = Cores.Suave)
                                }
                            }
                        }
                        MiniPlayer()
                        NavigationBar(containerColor = Cores.Fundo) {
                            val cores = NavigationBarItemDefaults.colors(
                                selectedIconColor = Cores.Texto, selectedTextColor = Cores.Texto,
                                unselectedIconColor = Cores.Suave, unselectedTextColor = Cores.Suave,
                                indicatorColor = Color.Transparent,
                            )
                            NavigationBarItem(aba == "baixar", { aba = "baixar" },
                                icon = { Icon(Icons.Filled.Search, null, Modifier.size(28.dp)) }, label = { Text("Baixar") }, colors = cores)
                            NavigationBarItem(aba == "reproduzir", { aba = "reproduzir" },
                                icon = {
                                    BadgedBox(badge = { if (baixando > 0) Badge(containerColor = Cores.Roxo) { Text("$baixando") } }) {
                                        Icon(Icons.Filled.PlayArrow, null, Modifier.size(28.dp))
                                    }
                                },
                                label = { Text("Reproduzir") }, colors = cores)
                            NavigationBarItem(aba == "ferramentas", { aba = "ferramentas" },
                                icon = { Icon(Icons.Filled.Build, null, Modifier.size(26.dp)) }, label = { Text("Ferramentas") }, colors = cores)
                        }
                    }
                },
            ) { espaco ->
                Box(Modifier.fillMaxSize().padding(bottom = espaco.calculateBottomPadding())) {
                    when (aba) {
                        "reproduzir", "downloads", "musica" -> ReproduzirTela(aoEntrarYoutube = { loginYoutube = true })
                        "ferramentas" -> FerramentasTela(aoBaixarLink = { linkParaBaixar = PedidoBaixar(it) }, aoAbrirSite = abrirSite, aoEntrarYoutube = { loginYoutube = true })
                        else -> BaixarTela(aoPesquisar = { pesquisando = true }, aoBaixar = baixarCard, aoAbrirSite = abrirSite)
                    }
                }
            }
        }

        ultimoErro?.let { erro ->
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { ultimoErro = null },
                title = { Text("O app fechou da última vez") },
                text = {
                    Text("Toque em Copiar e mande para quem faz o app, para corrigir.\n\n" + erro.take(500),
                        fontSize = androidx.compose.ui.unit.TextUnit(11f, androidx.compose.ui.unit.TextUnitType.Sp))
                },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = {
                        val cm = getSystemService(ClipboardManager::class.java)
                        cm?.setPrimaryClip(android.content.ClipData.newPlainText("erro", erro))
                        ultimoCopiadoVisto = null
                        ultimoErro = null
                        Toast.makeText(this@MainActivity, "Copiado ✔", Toast.LENGTH_SHORT).show()
                    }) { Text("Copiar") }
                },
                dismissButton = { androidx.compose.material3.TextButton(onClick = { ultimoErro = null }) { Text("Fechar") } },
            )
        }

        linkParaBaixar?.let { pedido ->
            QualidadeSheet(
                pedido = pedido,
                aoEscolher = { titulo, capa, duracao, opcao ->
                    DownloadService.baixar(
                        this@MainActivity,
                        DownloadItem(url = pedido.url, titulo = titulo, capa = capa, duracao = duracao,
                            qualidade = opcao.id, rotulo = opcao.rotulo),
                    )
                    linkParaBaixar = null
                    Toast.makeText(this@MainActivity, "Download iniciado ✔ Veja em Reproduzir", Toast.LENGTH_SHORT).show()
                },
                aoFechar = { linkParaBaixar = null },
            )
        }
    }

    companion object {
        const val EXTRA_ABA = "aba"
    }
}
