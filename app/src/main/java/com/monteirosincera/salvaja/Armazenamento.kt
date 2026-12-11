package com.monteirosincera.salvaja

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import java.io.File

/**
 * Salva o arquivo pronto na galeria/música do celular:
 *  vídeos → Filmes/SalvaJa   músicas → Música/SalvaJa
 * Não precisa de permissão de arquivos no Android 10 ou mais novo.
 */
object Armazenamento {

    fun salvar(ctx: Context, arquivo: File, audio: Boolean): Uri {
        val ext = arquivo.extension.lowercase()
        val mime = if (audio) when (ext) {
            "mp3" -> "audio/mpeg"
            "m4a", "aac", "mp4" -> "audio/mp4"
            "opus", "ogg" -> "audio/ogg"
            "webm", "mka" -> "audio/webm"
            "flac" -> "audio/flac"
            "wav" -> "audio/wav"
            else -> "audio/mpeg"
        } else MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)?.takeIf { it.startsWith("video/") } ?: "video/mp4"
        val pastaPublica = if (audio) Environment.DIRECTORY_MUSIC else Environment.DIRECTORY_MOVIES

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = ctx.contentResolver
            val colecao = if (audio)
                MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            else MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            val valores = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, arquivo.name)
                put(MediaStore.MediaColumns.MIME_TYPE, mime)
                put(MediaStore.MediaColumns.RELATIVE_PATH, "$pastaPublica/SalvaJa")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val uri = resolver.insert(colecao, valores) ?: error("Não consegui criar o arquivo")
            try {
                resolver.openOutputStream(uri)!!.use { saida -> arquivo.inputStream().use { it.copyTo(saida) } }
            } catch (e: Exception) {
                resolver.delete(uri, null, null); throw e
            }
            valores.clear()
            valores.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, valores, null, null)
            return uri
        }

        @Suppress("DEPRECATION")
        val pasta = File(Environment.getExternalStoragePublicDirectory(pastaPublica), "SalvaJa").apply { mkdirs() }
        val destino = File(pasta, arquivo.name)
        arquivo.copyTo(destino, overwrite = true)
        MediaScannerConnection.scanFile(ctx, arrayOf(destino.absolutePath), arrayOf(mime), null)
        return Uri.fromFile(destino)
    }

    fun apagar(ctx: Context, uri: String?) {
        if (uri.isNullOrBlank()) return
        runCatching {
            val u = Uri.parse(uri)
            if (u.scheme == "file") File(u.path!!).delete() else ctx.contentResolver.delete(u, null, null)
        }
    }

    fun existe(ctx: Context, uri: String?): Boolean {
        if (uri.isNullOrBlank()) return false
        return runCatching {
            val u = Uri.parse(uri)
            if (u.scheme == "file") File(u.path!!).exists()
            else ctx.contentResolver.openFileDescriptor(u, "r")?.use { true } ?: false
        }.getOrDefault(false)
    }
}
