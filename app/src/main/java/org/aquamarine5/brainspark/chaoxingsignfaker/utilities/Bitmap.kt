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
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

val LocalImageLoader = staticCompositionLocalOf<ImageLoader> { error("ImageLoader not provided") }

const val MAX_DECODE_DIMENSION = 3072

suspend fun randomizeStylizeImage(bitmap: Bitmap): Bitmap = withContext(Dispatchers.Default) {
    val warped = bitmap.cropRotateWarp()
    val resampled = warped.resampleTwice()
    warped.recycle()
    val stylized = resampled.stylizePixels()
    resampled.recycle()
    val reencoded = stylized.recaptureWithJpeg()
    if (reencoded !== stylized) stylized.recycle()
    reencoded
}

private fun Bitmap.cropRotateWarp(): Bitmap {
    val cropRatio = 0.95f + Random.nextFloat() * 0.04f
    val cropWidth = (width * cropRatio).toInt().coerceIn(1, width)
    val cropHeight = (height * cropRatio).toInt().coerceIn(1, height)
    val left = Random.nextInt(0, (width - cropWidth).coerceAtLeast(1))
    val top = Random.nextInt(0, (height - cropHeight).coerceAtLeast(1))
    val cropped = Bitmap.createBitmap(this, left, top, cropWidth, cropHeight)
    val jitterX = cropWidth * 0.006f
    val jitterY = cropHeight * 0.006f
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
    matrix.postRotate(Random.nextFloat() * 4f - 2f, cropWidth / 2f, cropHeight / 2f)
    val warped = Bitmap.createBitmap(cropped, 0, 0, cropWidth, cropHeight, matrix, true)
    if (warped !== cropped) cropped.recycle()
    val insetX = (warped.width * 0.04f).toInt().coerceAtLeast(1)
    val insetY = (warped.height * 0.04f).toInt().coerceAtLeast(1)
    val safeWidth = (warped.width - insetX * 2).coerceAtLeast(1)
    val safeHeight = (warped.height - insetY * 2).coerceAtLeast(1)
    val safe = Bitmap.createBitmap(warped, insetX, insetY, safeWidth, safeHeight)
    if (safe !== warped) warped.recycle()
    return safe
}

private fun Bitmap.resampleTwice(): Bitmap {
    val intermediateScale = 0.72f + Random.nextFloat() * 0.18f
    val intermediate = Bitmap.createScaledBitmap(
        this,
        (width * intermediateScale).toInt().coerceAtLeast(1),
        (height * intermediateScale).toInt().coerceAtLeast(1),
        true
    )
    val zoom = 1f + Random.nextFloat() * 0.08f
    val zoomedWidth = (intermediate.width / zoom).toInt().coerceAtLeast(1)
    val zoomedHeight = (intermediate.height / zoom).toInt().coerceAtLeast(1)
    val zoomed = Bitmap.createBitmap(
        intermediate,
        (intermediate.width - zoomedWidth) / 2,
        (intermediate.height - zoomedHeight) / 2,
        zoomedWidth,
        zoomedHeight
    )
    if (zoomed !== intermediate) intermediate.recycle()
    val finalScale = 0.96f + Random.nextFloat() * 0.08f
    val restored = Bitmap.createScaledBitmap(
        zoomed,
        (zoomedWidth * finalScale).toInt().coerceAtLeast(1),
        (zoomedHeight * finalScale).toInt().coerceAtLeast(1),
        true
    )
    if (restored !== zoomed) zoomed.recycle()
    return restored
}

private fun Bitmap.recaptureWithJpeg(): Bitmap {
    val quality = 72 + Random.nextInt(15)
    val buffer = ByteArrayOutputStream()
    compress(Bitmap.CompressFormat.JPEG, quality, buffer)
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

    val contrast = 0.93f + Random.nextFloat() * 0.14f
    val gamma = 0.93f + Random.nextFloat() * 0.14f
    val brightness = Random.nextInt(-10, 11) / 255f
    val luminanceGain = 0.95f + Random.nextFloat() * 0.1f
    val temperature = (Random.nextFloat() - 0.5f) * 0.12f
    val tint = (Random.nextFloat() - 0.5f) * 0.06f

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

    val blockSize = 2
    val blockWidth = (imageWidth + blockSize - 1) / blockSize
    val blockHeight = (imageHeight + blockSize - 1) / blockSize
    val blockCount = blockWidth * blockHeight
    val luminanceNoise = IntArray(blockCount) { Random.nextInt(-20, 21) }
    val redChromaNoise = IntArray(blockCount) { Random.nextInt(-8, 9) }
    val blueChromaNoise = IntArray(blockCount) { Random.nextInt(-8, 9) }
    val bayerMatrix = intArrayOf(
        0, 8, 2, 10,
        12, 4, 14, 6,
        3, 11, 1, 9,
        15, 7, 13, 5
    )

    val centerX = (imageWidth - 1) / 2f
    val centerY = (imageHeight - 1) / 2f
    val maxDistanceSquared = (centerX * centerX + centerY * centerY).coerceAtLeast(1f)
    val vignetteStrength = 0.02f + Random.nextFloat() * 0.04f
    val radialDistortion = (Random.nextFloat() - 0.5f) * 0.06f
    val radialCoefficient = radialDistortion / maxDistanceSquared
    val maxColumn = imageWidth - 1
    val maxRow = imageHeight - 1

    for (row in 0 until imageHeight) {
        coroutineContext.ensureActive()
        val rowOffset = row * imageWidth
        val blockRowOffset = (row / blockSize) * blockWidth
        val bayerRowOffset = (row and 3) shl 2
        val rowDistance = row - centerY
        val rowDistanceSquared = rowDistance * rowDistance
        for (column in 0 until imageWidth) {
            val blockIndex = blockRowOffset + column / blockSize
            val columnDistance = column - centerX
            val distanceSquared = rowDistanceSquared + columnDistance * columnDistance
            val distortion = 1f + radialCoefficient * distanceSquared
            val sourceX =
                (centerX + columnDistance * distortion).coerceIn(0f, maxColumn.toFloat())
            val sourceY = (centerY + rowDistance * distortion).coerceIn(0f, maxRow.toFloat())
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
            val vignette = (256f - distanceRatio * vignetteStrength * 256f).toInt()
                .coerceIn(216, 256)
            val noise =
                luminanceNoise[blockIndex] + bayerMatrix[bayerRowOffset + (column and 3)] - 8
            val red = ((redLut[sampledRed] * vignette shr 8) +
                    noise + redChromaNoise[blockIndex]).coerceIn(0, 255)
            val green = ((greenLut[sampledGreen] * vignette shr 8) + noise).coerceIn(0, 255)
            val blue = ((blueLut[sampledBlue] * vignette shr 8) +
                    noise + blueChromaNoise[blockIndex]).coerceIn(0, 255)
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