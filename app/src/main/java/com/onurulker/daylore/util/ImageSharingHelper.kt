package com.onurulker.daylore.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ImageSharingHelper {
    fun shareImageAndText(context: Context, bitmap: ImageBitmap, text: String) {
        try {
            val imageFile = File(context.cacheDir, "shared_daylore_image.png")
            val stream = FileOutputStream(imageFile)
            bitmap.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 95, stream)
            stream.flush()
            stream.close()

            val uri: Uri = FileProvider.getUriForFile(
                context,
                context.packageName + ".provider",
                imageFile
            )

            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, text)
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                type = "image/png"
            }

            context.startActivity(Intent.createChooser(shareIntent, "Daylore ile Paylaş"))

        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback (Sadece metin gönder)
            val textIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, text)
                type = "text/plain"
            }
            context.startActivity(Intent.createChooser(textIntent, "Daylore ile Paylaş"))
        }
    }
}
