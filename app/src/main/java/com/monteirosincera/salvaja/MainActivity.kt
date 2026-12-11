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
import androidx.compose.material.icons.filled.Home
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
import com.monteirosincera.salvaja.ui.DownloadsTela
import com.monteirosincera.salvaja.ui.EstadoNavegador
import com.monteirosincera.salvaja.ui.InicioTela
import com.monteirosincera.salvaja.ui.MiniPlayer
import com.monteirosincera.salvaja.ui.MusicaTela
import com.monteirosincera.salvaja.ui.QualidadeSheet
import com.monteirosincera.salvaja.ui.TemaSalvaJa

class MainActivity : ComponentActivity() {

    private var aba by mutableStateOf("inicio")
    private var linkParaBaixar by mutableStateOf<String?>(null)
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
        i.getStringExtra(EXTRA_ABA)?.let { aba = it }
        i.getStringExtra("salvaja_pesquisa")?.let { aba = "inicio"; navegador.abrir(Sites.pesquisaYoutube(it)) }
        if (i.action == Intent.ACTION_SEND) {
            val link = Sites.extrairLink(i.getStringExtra(Intent.EXTRA_TEXT))
            if (link != null) { aba = "inicio"; linkParaBaixar = link }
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

        Scaffold(
            containerColor = Cores.Fundo,
            bottomBar = {
                Column {
                    MiniPlayer()
                    NavigationBar(containerColor = Color.White) {
                        val cores = NavigationBarItemDefaults.colors(
                            selectedIconColor = Cores.Roxo, selectedTextColor = Cores.Roxo,
                            indicatorColor = Color(0xFFEDE5FF),
                        )
                        NavigationBarItem(aba == "inicio", { aba = "inicio" },
                            icon = { Icon(Icons.Filled.Home, null) }, label = { Text("Início") }, colors = cores)
                        NavigationBarItem(aba == "musica", { aba = "musica" },
                            icon = { Icon(painterResource(R.drawable.ic_musica), null, Modifier.size(24.dp)) },
                            label = { Text("Música") }, colors = cores)
                        NavigationBarItem(aba == "downloads", { aba = "downloads" },
                            icon = {
                                BadgedBox(badge = { if (baixando > 0) Badge { Text("$baixando") } }) {
                                    Icon(painterResource(R.drawable.ic_baixar), null, Modifier.size(24.dp))
                                }
                            },
                            label = { Text("Downloads") }, colors = cores)
                    }
                }
            },
        ) { espaco ->
            Box(Modifier.fillMaxSize().padding(bottom = espaco.calculateBottomPadding())) {
                when (aba) {
                    "musica" -> MusicaTela()
                    "downloads" -> DownloadsTela()
                    else -> InicioTela(
                        nav = navegador,
                        linkCopiado = linkCopiado,
                        aoFecharCopiado = { linkCopiado = null },
                        aoBaixarLink = { linkCopiado = null; linkParaBaixar = it },
                    )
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

        linkParaBaixar?.let { link ->
            QualidadeSheet(
                link = link,
                aoEscolher = { info, opcao ->
                    DownloadService.baixar(
                        this@MainActivity,
                        DownloadItem(url = info.url, titulo = info.titulo, capa = info.capa,
                            qualidade = opcao.id, rotulo = opcao.rotulo),
                    )
                    linkParaBaixar = null
                    Toast.makeText(this@MainActivity, "Download iniciado ✔", Toast.LENGTH_SHORT).show()
                },
                aoFechar = { linkParaBaixar = null },
            )
        }
    }

    companion object {
        const val EXTRA_ABA = "aba"
    }
}
