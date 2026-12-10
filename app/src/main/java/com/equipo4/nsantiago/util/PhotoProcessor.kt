package com.equipo4.nsantiago.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.ByteArrayOutputStream

object PhotoProcessor {
    private const val MAX_LADO = 1024
    private const val MAX_LADO_ANUNCIO = 1600
    private const val MAX_BYTES = 2 * 1024 * 1024 // límite de la API por foto

    /**
     * Prepara una foto de la cámara para subirla: la reduce, la endereza
     * y baja la calidad hasta que pese menos de 2 MB.
     */
    fun comprimirArchivo(path: String): ByteArray? {
        val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, medidas)

        // Carga una versión más chica para no quedarse sin memoria
        var muestra = 1
        while (maxOf(medidas.outWidth, medidas.outHeight) / (muestra * 2) >= MAX_LADO_ANUNCIO) muestra *= 2
        val original = BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = muestra })
            ?: return null

        val grados = when (
            ExifInterface(path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        ) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        val escala = minOf(1f, MAX_LADO_ANUNCIO.toFloat() / maxOf(original.width, original.height))
        val matriz = Matrix().apply {
            postScale(escala, escala)
            postRotate(grados)
        }
        val bitmap = Bitmap.createBitmap(original, 0, 0, original.width, original.height, matriz, true)

        var calidad = 85
        var bytes: ByteArray
        do {
            bytes = ByteArrayOutputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, calidad, out)
                out.toByteArray()
            }
            calidad -= 10
        } while (bytes.size > MAX_BYTES && calidad >= 35)
        return bytes
    }

    /** Reduce la imagen a un máximo de 1024 px por lado y la regresa como JPEG. */
    fun comprimirAJpeg(context: Context, uri: Uri): ByteArray? {
        val original = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it)
        } ?: return null

        val escala = minOf(1f, MAX_LADO.toFloat() / maxOf(original.width, original.height))
        val bitmap = if (escala < 1f) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * escala).toInt().coerceAtLeast(1),
                (original.height * escala).toInt().coerceAtLeast(1),
                true
            )
        } else {
            original
        }

        return ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            out.toByteArray()
        }
    }
}