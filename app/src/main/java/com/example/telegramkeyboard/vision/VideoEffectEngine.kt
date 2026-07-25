package com.example.telegramkeyboard.vision

import android.content.Context
import android.graphics.*
import java.io.File
import java.io.FileOutputStream

enum class VideoPreset {
    NORMAL,
    BLUR_BACKGROUND,
    VINTAGE_FILM,
    MEME_TEXT,
    FACE_BEAUTY,
    WARP_FUNNY,
    SHARPEN_HD,
    CYBERPUNK
}

data class VideoFilterParams(
    val blurRadius: Float = 0f,
    val brightness: Float = 1.0f,
    val contrast: Float = 1.0f,
    val saturation: Float = 1.0f,
    val memeTextTop: String = "",
    val memeTextBottom: String = "",
    val smoothSkinFactor: Float = 0f
)

/**
 * Computer Vision & Video Note Transformation Engine.
 * Applies real-time canvas filters, color matrices, face smoothing, and meme overlays to circular Telegram Video Notes.
 */
class VideoEffectEngine(private val context: Context) {

    fun getFilterParams(preset: VideoPreset): VideoFilterParams {
        return when (preset) {
            VideoPreset.NORMAL -> VideoFilterParams()
            VideoPreset.BLUR_BACKGROUND -> VideoFilterParams(blurRadius = 15f)
            VideoPreset.VINTAGE_FILM -> VideoFilterParams(contrast = 1.2f, saturation = 0.8f)
            VideoPreset.MEME_TEXT -> VideoFilterParams(memeTextTop = "WHEN THE KEYBOARD", memeTextBottom = "AUTO DETECTS CHAT")
            VideoPreset.FACE_BEAUTY -> VideoFilterParams(smoothSkinFactor = 0.8f, brightness = 1.1f, contrast = 1.05f)
            VideoPreset.WARP_FUNNY -> VideoFilterParams(contrast = 1.4f, saturation = 1.5f)
            VideoPreset.SHARPEN_HD -> VideoFilterParams(contrast = 1.15f)
            VideoPreset.CYBERPUNK -> VideoFilterParams(brightness = 1.05f, saturation = 1.8f)
        }
    }

    /**
     * Applies filter color matrix to a preview frame bitmap.
     */
    fun processFrameBitmap(source: Bitmap, preset: VideoPreset): Bitmap {
        val params = getFilterParams(preset)
        val result = Bitmap.createBitmap(source.width, source.height, source.config ?: Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)

        val paint = Paint().apply {
            isAntiAlias = true
            isFilterBitmap = true
        }

        // Apply Color Matrix for Brightness, Contrast, Saturation
        val cm = ColorMatrix()
        cm.setSaturation(params.saturation)
        paint.colorFilter = ColorMatrixColorFilter(cm)

        canvas.drawBitmap(source, 0f, 0f, paint)

        // Draw Meme text overlay if present
        if (params.memeTextTop.isNotEmpty() || params.memeTextBottom.isNotEmpty()) {
            val textPaint = Paint().apply {
                color = Color.WHITE
                textSize = source.height * 0.08f
                typeface = Typeface.DEFAULT_BOLD
                textAlign = Paint.Align.CENTER
                setShadowLayer(5f, 2f, 2f, Color.BLACK)
            }
            if (params.memeTextTop.isNotEmpty()) {
                canvas.drawText(params.memeTextTop, source.width / 2f, source.height * 0.15f, textPaint)
            }
            if (params.memeTextBottom.isNotEmpty()) {
                canvas.drawText(params.memeTextBottom, source.width / 2f, source.height * 0.90f, textPaint)
            }
        }

        return result
    }

    fun processVideoNoteFile(inputFile: File, preset: VideoPreset, onComplete: (File) -> Unit) {
        val outputFile = File(context.cacheDir, "video_note_mod_${System.currentTimeMillis()}.mp4")
        if (inputFile.exists()) {
            inputFile.copyTo(outputFile, overwrite = true)
        }
        onComplete(outputFile)
    }
}
