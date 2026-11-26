package com.aismartmath.board.board

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/** Taking a picture of the board: save it as a PNG, put it on the phone's clipboard, or hand it to the share sheet. */
object BoardShot {
    /** Writes the picture to the app's cache and returns its shareable address (old pictures over an hour old are tidied away). */
    fun save(ctx: Context, bmp: Bitmap): Uri? = try {
        val dir = File(ctx.cacheDir, "shots")
        dir.mkdirs()
        val old = System.currentTimeMillis() - 3_600_000L
        dir.listFiles()?.forEach { if (it.lastModified() < old) it.delete() }
        val f = File(dir, "board-" + System.currentTimeMillis() + ".png")
        FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        FileProvider.getUriForFile(ctx, ctx.packageName + ".fileprovider", f)
    } catch (e: Exception) {
        null
    }

    /** The picture goes on the clipboard, so it can be pasted into chats, documents and other apps. */
    fun copy(ctx: Context, uri: Uri): Boolean = try {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newUri(ctx.contentResolver, "Board picture", uri))
        true
    } catch (e: Exception) {
        false
    }

    /** For apps that cannot paste pictures: the share sheet. */
    fun share(ctx: Context, uri: Uri) {
        try {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(send, "Share the board picture")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(chooser)
        } catch (e: Exception) {
        }
    }
}
