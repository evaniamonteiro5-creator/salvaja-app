package com.monteirosincera.salvaja.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Tema escuro igual ao SnapTube, mas com roxo no lugar do amarelo. */
object Cores {
    val Roxo = Color(0xFF8B5CF6)        // cor de destaque (botões, sublinhado das abas)
    val RoxoClaro = Color(0xFFA78BFA)
    val RoxoEscuro = Color(0xFF6D28D9)
    val Rosa = Color(0xFFDB2777)
    val Lima = Color(0xFFBEF264)
    val Fundo = Color(0xFF161618)
    val Cartao = Color(0xFF1F1F23)
    val Borda = Color(0xFF2C2C31)
    val Texto = Color(0xFFF2F2F2)
    val Suave = Color(0xFF9A9AA2)
    val Erro = Color(0xFFFF5A7A)
    val Cabecalho = Brush.horizontalGradient(listOf(RoxoEscuro, Rosa))
}

@Composable
fun TemaSalvaJa(conteudo: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Cores.Roxo,
            onPrimary = Color.White,
            secondary = Cores.Rosa,
            tertiary = Cores.Lima,
            background = Cores.Fundo,
            surface = Cores.Fundo,
            surfaceContainer = Cores.Cartao,
            surfaceContainerLow = Cores.Cartao,
            surfaceContainerHigh = Cores.Cartao,
            onSurface = Cores.Texto,
            onSurfaceVariant = Cores.Suave,
            error = Cores.Erro,
            primaryContainer = Color(0xFF2E1F5C),
            onPrimaryContainer = Cores.RoxoClaro,
        ),
        content = conteudo,
    )
}

fun formatarTempo(seg: Long): String {
    if (seg <= 0) return ""
    val h = seg / 3600; val m = (seg % 3600) / 60; val s = seg % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

fun formatarTamanho(bytes: Long): String = when {
    bytes <= 0 -> ""
    bytes >= 1L shl 30 -> "%.1f GB".format(bytes / (1L shl 30).toDouble())
    bytes >= 1L shl 20 -> "%.1f MB".format(bytes / (1L shl 20).toDouble())
    else -> "${bytes / 1024} KB"
}

fun formatarViews(v: Long): String = when {
    v <= 0 -> ""
    v >= 1_000_000_000 -> "%.1f bi de visualizações".format(v / 1e9).replace('.', ',')
    v >= 1_000_000 -> "%.1f mi de visualizações".format(v / 1e6).replace('.', ',')
    v >= 1_000 -> "${v / 1000}K visualizações"
    else -> "$v visualizações"
}
