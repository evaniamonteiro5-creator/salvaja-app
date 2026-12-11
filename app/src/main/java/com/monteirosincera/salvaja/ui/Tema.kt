package com.monteirosincera.salvaja.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object Cores {
    val Roxo = Color(0xFF7C3AED)
    val RoxoEscuro = Color(0xFF5B21B6)
    val Rosa = Color(0xFFDB2777)
    val Lima = Color(0xFFBEF264)
    val Fundo = Color(0xFFF6F4FB)
    val Texto = Color(0xFF1C1530)
    val Suave = Color(0xFF6B6385)
    val Erro = Color(0xFFE11D48)
    val Cabecalho = Brush.horizontalGradient(listOf(Roxo, Rosa))
}

@Composable
fun TemaSalvaJa(conteudo: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Cores.Roxo,
            onPrimary = Color.White,
            secondary = Cores.Rosa,
            tertiary = Cores.Lima,
            background = Cores.Fundo,
            surface = Color.White,
            onSurface = Cores.Texto,
            onSurfaceVariant = Cores.Suave,
            error = Cores.Erro,
            primaryContainer = Color(0xFFEDE5FF),
            onPrimaryContainer = Cores.RoxoEscuro,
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
