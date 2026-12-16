/*
 * Copyright (c) 2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.utilities

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import androidx.camera.core.ImageProxy
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.core.graphics.scale
import coil3.ImageLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract
import kotlin.coroutines.coroutineContext
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

val LocalImageLoader = staticCompositionLocalOf<ImageLoader> { error("ImageLoader not provided") }

const val MAX_DECODE_DIMENSION = 3072

suspend fun randomizeStylizeImage(bitmap: Bitmap): Bitmap = withContext(Dispatchers.Default) {
    val warped = bitmap.cropRotateWarp()
    val resampled = warped.resampleTwice()
    warped.recycle()
    val stylized = resampled.stylizePixels()
    resampled.recycle()
    val finalScale = 0.88f + Random.nextFloat() * 0.24f
    val scaled = Bitmap.createScaledBitmap(
        stylized,
        (stylized.width * finalScale).toInt().coerceAtLeast(1),
        (stylized.height * finalScale).toInt().coerceAtLeast(1),
        true
    )
    if (scaled !== stylized) stylized.recycle()
    val reencoded = scaled.recaptureWithJpeg(70 + Random.nextInt(18))
    if (reencoded !== scaled) scaled.recycle()
    val recaptured = reencoded.recaptureWithJpeg(60 + Random.nextInt(26))
    if (recaptured !== reencoded) reencoded.recycle()
    recaptured
}

private fun Bitmap.cropRotateWarp(): Bitmap {
    val cropRatio = 0.80f + Random.nextFloat() * 0.15f
    val cropWidth = (width * cropRatio).toInt().coerceIn(1, width)
    val cropHeight = (height * cropRatio).toInt().coerceIn(1, height)
    val left = Random.nextInt(0, (width - cropWidth).coerceAtLeast(1))
    val top = Random.nextInt(0, (height - cropHeight).coerceAtLeast(1))
    val cropped = Bitmap.createBitmap(this, left, top, cropWidth, cropHeight)
    val jitterX = cropWidth * 0.035f
    val jitterY = cropHeight * 0.035f
    val srcPoints = floatArrayOf(
        0f, 0f,
        cropWidth.toFloat(), 0f,
        0f, cropHeight.toFloat(),
        cropWidth.toFloat(), cropHeight.toFloat()
    )
    val dstPoints = floatArrayOf(
        Random.nextFloat() * jitterX, Random.nextFloat() * jitterY,
        cropWidth - Random.nextFloat() * jitterX, Random.nextFloat() * jitterY,
        Random.nextFloat() * jitterX, cropHeight - Random.nextFloat() * jitterY,
        cropWidth - Random.nextFloat() * jitterX, cropHeight - Random.nextFloat() * jitterY
    )
    val matrix = Matrix()
    matrix.setPolyToPoly(srcPoints, 0, dstPoints, 0, 4)
    matrix.postRotate(Random.nextFloat() * 16f - 8f, cropWidth / 2f, cropHeight / 2f)
    val warped = Bitmap.createBitmap(cropped, 0, 0, cropWidth, cropHeight, matrix, true)
    if (warped !== cropped) cropped.recycle()
    val insetLeft = (warped.width * (0.05f + Random.nextFloat() * 0.07f)).toInt()
    val insetRight = (warped.width * (0.05f + Random.nextFloat() * 0.07f)).toInt()
    val insetTop = (warped.height * (0.05f + Random.nextFloat() * 0.07f)).toInt()
    val insetBottom = (warped.height * (0.05f + Random.nextFloat() * 0.07f)).toInt()
    val safeWidth = (warped.width - insetLeft - insetRight).coerceAtLeast(1)
    val safeHeight = (warped.height - insetTop - insetBottom).coerceAtLeast(1)
    val safeLeft = insetLeft.coerceAtMost((warped.width - safeWidth).coerceAtLeast(0))
    val safeTop = insetTop.coerceAtMost((warped.height - safeHeight).coerceAtLeast(0))
    val safe = Bitmap.createBitmap(warped, safeLeft, safeTop, safeWidth, safeHeight)
    if (safe !== warped) warped.recycle()
    return safe
}

private fun Bitmap.resampleTwice(): Bitmap {
    val intermediateScale = 0.48f + Random.nextFloat() * 0.24f
    val intermediate = Bitmap.createScaledBitmap(
        this,
        (width * intermediateScale).toInt().coerceAtLeast(1),
        (height * intermediateScale).toInt().coerceAtLeast(1),
        true
    )
    val backScale = 0.93f + Random.nextFloat() * 0.14f
    val restored = Bitmap.createScaledBitmap(
        intermediate,
        (width * backScale).toInt().coerceAtLeast(1),
        (height * backScale).toInt().coerceAtLeast(1),
        true
    )
    if (restored !== intermediate) intermediate.recycle()
    return restored
}

private fun Bitmap.recaptureWithJpeg(quality: Int): Bitmap {
    val buffer = ByteArrayOutputStream()
    compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(1, 100), buffer)
    val bytes = buffer.toByteArray()
    val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return this
    decoded.density = density
    return decoded
}

private suspend fun Bitmap.stylizePixels(): Bitmap {
    val imageWidth = width
    val imageHeight = height
    val pixels = IntArray(imageWidth * imageHeight)
    getPixels(pixels, 0, imageWidth, 0, 0, imageWidth, imageHeight)
    val stylizedPixels = IntArray(imageWidth * imageHeight)

    val contrast = 0.90f + Random.nextFloat() * 0.24f
    val gamma = 0.90f + Random.nextFloat() * 0.24f
    val brightness = Random.nextInt(-14, 15) / 255f
    val luminanceGain = 0.94f + Random.nextFloat() * 0.12f
    val temperature = (Random.nextFloat() - 0.5f) * 0.20f
    val tint = (Random.nextFloat() - 0.5f) * 0.12f
    val saturation = 0.83f + Random.nextFloat() * 0.39f

    fun buildColorLut(gain: Float): IntArray = IntArray(256) { value ->
        val normalized = ((value / 255f - 0.5f) * contrast + 0.5f + brightness).coerceIn(0f, 1f)
        (normalized.pow(gamma) * gain * 255f).roundToInt().coerceIn(0, 255)
    }

    val redLut =
        buildColorLut((0.96f + Random.nextFloat() * 0.08f) * luminanceGain * (1f + temperature))
    val greenLut =
        buildColorLut((0.96f + Random.nextFloat() * 0.08f) * luminanceGain * (1f + tint))
    val blueLut =
        buildColorLut((0.96f + Random.nextFloat() * 0.08f) * luminanceGain * (1f - temperature))

    val fineBlockSize = 2
    val fineBlockWidth = (imageWidth + fineBlockSize - 1) / fineBlockSize
    val fineBlockHeight = (imageHeight + fineBlockSize - 1) / fineBlockSize
    val fineBlockCount = fineBlockWidth * fineBlockHeight
    val fineLuminanceNoise = IntArray(fineBlockCount) { Random.nextInt(-16, 17) }
    val fineRedChromaNoise = IntArray(fineBlockCount) { Random.nextInt(-7, 8) }
    val fineBlueChromaNoise = IntArray(fineBlockCount) { Random.nextInt(-7, 8) }
    val coarseBlockSize = 5
    val coarseBlockWidth = (imageWidth + coarseBlockSize - 1) / coarseBlockSize
    val coarseBlockHeight = (imageHeight + coarseBlockSize - 1) / coarseBlockSize
    val coarseBlockCount = coarseBlockWidth * coarseBlockHeight
    val coarseLuminanceNoise = IntArray(coarseBlockCount) { Random.nextInt(-10, 11) }
    val coarseRedChromaNoise = IntArray(coarseBlockCount) { Random.nextInt(-5, 6) }
    val coarseBlueChromaNoise = IntArray(coarseBlockCount) { Random.nextInt(-5, 6) }

    val gradientX = (Random.nextFloat() - 0.5f) * 0.76f
    val gradientY = (Random.nextFloat() - 0.5f) * 0.76f
    val radialGain = -0.22f + Random.nextFloat() * 0.27f
    val redTintGain = 1f + (Random.nextFloat() - 0.5f) * 0.12f
    val greenTintGain = 1f + (Random.nextFloat() - 0.5f) * 0.12f
    val blueTintGain = 1f + (Random.nextFloat() - 0.5f) * 0.12f

    val warpAmplitude = imageWidth * (0.005f + Random.nextFloat() * 0.006f)
    val warpPeriod = (imageWidth * (0.25f + Random.nextFloat() * 0.25f)).coerceAtLeast(1f)
    val warpPhaseX = Random.nextFloat() * 6.2831855f
    val warpPhaseY = Random.nextFloat() * 6.2831855f

    val centerX = (imageWidth - 1) / 2f
    val centerY = (imageHeight - 1) / 2f
    val maxDistanceSquared = (centerX * centerX + centerY * centerY).coerceAtLeast(1f)
    val maxColumn = imageWidth - 1
    val maxRow = imageHeight - 1

    for (row in 0 until imageHeight) {
        coroutineContext.ensureActive()
        val rowOffset = row * imageWidth
        val fineBlockRowOffset = (row / fineBlockSize) * fineBlockWidth
        val coarseBlockRowOffset = (row / coarseBlockSize) * coarseBlockWidth
        val rowDistance = row - centerY
        val rowDistanceSquared = rowDistance * rowDistance
        val normalizedRow = if (centerY > 0f) rowDistance / centerY else 0f
        val rowWarpX = warpAmplitude * sin(6.2831855f * row / warpPeriod + warpPhaseX) +
                warpAmplitude * 0.6f *
                sin(6.2831855f * row / (warpPeriod * 1.7f) + warpPhaseY)
        val rowWarpY = warpAmplitude * 0.6f *
                sin(6.2831855f * row / (warpPeriod * 0.9f) + warpPhaseX)
        for (column in 0 until imageWidth) {
            val fineBlockIndex = fineBlockRowOffset + column / fineBlockSize
            val coarseBlockIndex = coarseBlockRowOffset + column / coarseBlockSize
            val columnDistance = column - centerX
            val distanceSquared = rowDistanceSquared + columnDistance * columnDistance
            val warpX = rowWarpX + warpAmplitude * 0.6f *
                    sin(6.2831855f * column / (warpPeriod * 1.7f) + warpPhaseY)
            val warpY = rowWarpY + warpAmplitude *
                    cos(6.2831855f * column / (warpPeriod * 1.3f) + warpPhaseY)
            val sourceX = (column + warpX).coerceIn(0f, maxColumn.toFloat())
            val sourceY = (row + warpY).coerceIn(0f, maxRow.toFloat())
            val leftColumn = sourceX.toInt()
            val topRow = sourceY.toInt()
            val rightColumn = (leftColumn + 1).coerceAtMost(maxColumn)
            val bottomRow = (topRow + 1).coerceAtMost(maxRow)
            val fractionX = sourceX - leftColumn
            val fractionY = sourceY - topRow
            val weight00 = (1f - fractionX) * (1f - fractionY)
            val weight10 = fractionX * (1f - fractionY)
            val weight01 = (1f - fractionX) * fractionY
            val weight11 = fractionX * fractionY
            val pixel00 = pixels[topRow * imageWidth + leftColumn]
            val pixel10 = pixels[topRow * imageWidth + rightColumn]
            val pixel01 = pixels[bottomRow * imageWidth + leftColumn]
            val pixel11 = pixels[bottomRow * imageWidth + rightColumn]
            val sampledRed = ((pixel00 ushr 16 and 0xFF) * weight00 +
                    (pixel10 ushr 16 and 0xFF) * weight10 +
                    (pixel01 ushr 16 and 0xFF) * weight01 +
                    (pixel11 ushr 16 and 0xFF) * weight11).toInt().coerceIn(0, 255)
            val sampledGreen = ((pixel00 ushr 8 and 0xFF) * weight00 +
                    (pixel10 ushr 8 and 0xFF) * weight10 +
                    (pixel01 ushr 8 and 0xFF) * weight01 +
                    (pixel11 ushr 8 and 0xFF) * weight11).toInt().coerceIn(0, 255)
            val sampledBlue = ((pixel00 and 0xFF) * weight00 +
                    (pixel10 and 0xFF) * weight10 +
                    (pixel01 and 0xFF) * weight01 +
                    (pixel11 and 0xFF) * weight11).toInt().coerceIn(0, 255)
            val distanceRatio = distanceSquared / maxDistanceSquared
            val normalizedColumn = if (centerX > 0f) columnDistance / centerX else 0f
            val illumination = (1f + gradientX * normalizedColumn + gradientY * normalizedRow) *
                    (1f + radialGain * distanceRatio)
            val lutRed = redLut[sampledRed].toFloat()
            val lutGreen = greenLut[sampledGreen].toFloat()
            val lutBlue = blueLut[sampledBlue].toFloat()
            val luminance = (lutRed + lutGreen + lutBlue) / 3f
            val saturatedRed = luminance + (lutRed - luminance) * saturation
            val saturatedGreen = luminance + (lutGreen - luminance) * saturation
            val saturatedBlue = luminance + (lutBlue - luminance) * saturation
            val noise = fineLuminanceNoise[fineBlockIndex] + coarseLuminanceNoise[coarseBlockIndex]
            val red = (saturatedRed * illumination * redTintGain + noise +
                    fineRedChromaNoise[fineBlockIndex] +
                    coarseRedChromaNoise[coarseBlockIndex]).roundToInt().coerceIn(0, 255)
            val green = (saturatedGreen * illumination * greenTintGain + noise).roundToInt()
                .coerceIn(0, 255)
            val blue = (saturatedBlue * illumination * blueTintGain + noise +
                    fineBlueChromaNoise[fineBlockIndex] +
                    coarseBlueChromaNoise[coarseBlockIndex]).roundToInt().coerceIn(0, 255)
            stylizedPixels[rowOffset + column] = (pixel00 and 0xFF000000.toInt()) or
                    (red shl 16) or (green shl 8) or blue
        }
    }

    return Bitmap.createBitmap(
        stylizedPixels, imageWidth, imageHeight, Bitmap.Config.ARGB_8888
    ).apply {
        density = this@stylizePixels.density
    }
}

fun Bitmap.scaleDownToMaxDimension(maxDimension: Int = MAX_DECODE_DIMENSION): Bitmap {
    val largest = maxOf(width, height)
    if (largest <= maxDimension || width <= 0 || height <= 0) return this
    val ratio = maxDimension / largest.toFloat()
    val targetWidth = (width * ratio).toInt().coerceAtLeast(1)
    val targetHeight = (height * ratio).toInt().coerceAtLeast(1)
    val scaled = this.scale(targetWidth, targetHeight)
    if (scaled !== this && !isRecycled) recycle()
    return scaled
}

fun ContentResolver.decodePhotoBitmap(uri: Uri): Bitmap? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        runCatching {
            ImageDecoder.decodeBitmap(
                ImageDecoder.createSource(this, uri)
            ) { decoder, info, _ ->
                decoder.isMutableRequired = true
                val largestDimension = maxOf(info.size.width, info.size.height)
                if (largestDimension > MAX_DECODE_DIMENSION) {
                    val sample =
                        ceil(largestDimension / MAX_DECODE_DIMENSION.toDouble()).toInt()
                    decoder.setTargetSize(
                        info.size.width / sample,
                        info.size.height / sample
                    )
                }
            }
        }.getOrNull()?.let { return it }
    }
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
    var sampleSize = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sampleSize > MAX_DECODE_DIMENSION) {
        sampleSize *= 2
    }
    return openInputStream(uri)?.use {
        BitmapFactory.decodeStream(
            it,
            null,
            BitmapFactory.Options().apply { inSampleSize = sampleSize })
    }
}

fun ImageProxy.readJpegBytes(): ByteArray {
    requirePredictable(planes.isNotEmpty()) { "拍摄的照片数据为空" }
    val buffer = planes[0].buffer.duplicate().apply { rewind() }
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    requirePredictable(bytes.size >= 4) { "拍摄的照片数据为空" }
    return bytes
}

fun ByteArray.decodeCapturedBitmap(maxDimension: Int = MAX_DECODE_DIMENSION): Bitmap {
    val jpeg = trimJpegPadding()
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size, bounds)
    var sampleSize = 1
    if (bounds.outWidth > 0 && bounds.outHeight > 0) {
        while (maxOf(bounds.outWidth, bounds.outHeight) / sampleSize > maxDimension) {
            sampleSize *= 2
        }
    }
    BitmapFactory.decodeByteArray(
        jpeg,
        0,
        jpeg.size,
        BitmapFactory.Options().apply { inSampleSize = sampleSize }
    )?.let { return it }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        runCatching {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(ByteBuffer.wrap(jpeg))) { decoder, info, _ ->
                decoder.isMutableRequired = true
                val largestDimension = maxOf(info.size.width, info.size.height)
                if (largestDimension > maxDimension) {
                    val ratio = maxDimension / largestDimension.toFloat()
                    decoder.setTargetSize(
                        (info.size.width * ratio).toInt().coerceAtLeast(1),
                        (info.size.height * ratio).toInt().coerceAtLeast(1)
                    )
                }
            }
        }.getOrNull()?.let { return it }
    }
    throw ChaoxingPredictableException("无法解析拍摄的照片，请重新拍摄")
}

private fun ByteArray.trimJpegPadding(): ByteArray {
    for (index in size - 2 downTo 1) {
        if (this[index] == 0xFF.toByte() && this[index + 1] == 0xD9.toByte()) {
            return if (index + 2 == size) this else copyOf(index + 2)
        }
    }
    return this
}

@OptIn(ExperimentalContracts::class)
fun checkThrowFaceException(value: Boolean, lazyMessage: () -> String) {
    contract {
        returns() implies value
    }
    if (!value) {
        val message = lazyMessage()
        throw ChaoxingFaceImageException(message)
    }
}

@OptIn(ExperimentalContracts::class)
inline fun <R> Bitmap.use(block: (Bitmap) -> R): R {
    contract {
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    try {
        return block(this)
    } finally {
        if (!isRecycled) recycle()
    }
}