/*
 * Copyright (c) 2025-2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.components

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RichTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.aquamarine5.brainspark.chaoxingsignfaker.R
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalIsBottomBarVisible
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalSnackbarHostState
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.chaoxingDataStore
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.displaySnackbar
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.snackbarReport
import androidx.compose.ui.graphics.Color as ComposeColor

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun QRCodeScanComponent(
    isPause: MutableState<Boolean>,
    isLoading: MutableState<Boolean>,
    isChaoxingAppUiStyle: Boolean = false,
    onClose: () -> Unit,
    onScanResult: (Barcode) -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val cameraPermission = rememberPermissionState(android.Manifest.permission.CAMERA)
    val hapticFeedback = LocalHapticFeedback.current
    val snackbarHostState = LocalSnackbarHostState.current
    val isBottomBarVisible = LocalIsBottomBarVisible.current
    DisposableEffect(isChaoxingAppUiStyle, cameraPermission.status) {
        isBottomBarVisible.value =
            !(isChaoxingAppUiStyle && cameraPermission.status == PermissionStatus.Granted)
        onDispose { isBottomBarVisible.value = true }
    }
    if (cameraPermission.status == PermissionStatus.Granted) {
        val context = LocalContext.current
        val lifecycleOwner = LocalLifecycleOwner.current
        val cameraExecutor = remember(context) { ContextCompat.getMainExecutor(context) }
        val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
        context.let { context ->
            val previewView = remember { PreviewView(context) }
            val controller = remember {
                LifecycleCameraController(context).apply {
                    previewView.controller = this
                    isTapToFocusEnabled = true
                    isPinchToZoomEnabled = true
                    setEnabledUseCases(LifecycleCameraController.IMAGE_ANALYSIS)
                    ResolutionSelector.Builder()
                        .setResolutionStrategy(ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY)
                        .build().let {
                            previewResolutionSelector = it
                            imageAnalysisResolutionSelector = it
                        }
                    cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                }
            }
            val barcodeScanner = remember {
                BarcodeScanning.getClient(
                    BarcodeScannerOptions.Builder().setBarcodeFormats(
                        Barcode.FORMAT_QR_CODE
                    )
//                        .setZoomSuggestionOptions(ZoomSuggestionOptions.Builder { ratio ->
//                        controller.setZoomRatio(ratio)
//                        return@Builder true
//                    }
//                        .build())
                        .build()
                )
            }
            val qrCodeDrawable = remember { QRCodeDrawable() }
            val isQrCodeOverlayAdded = remember { mutableStateOf(false) }
            val lastScannedValue = remember { mutableStateOf<String?>(null) }
            val photoPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri: Uri? ->
                if (uri != null) {
                    runCatching {
                        barcodeScanner.process(InputImage.fromFilePath(context, uri))
                            .addOnSuccessListener { barcodes ->
                                if (barcodes.isNotEmpty()) {
                                    onScanResult(barcodes[0])
                                } else {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                                    snackbarHostState.displaySnackbar(
                                        "未能识别出二维码",
                                        coroutineScope
                                    )
                                }
                            }
                            .addOnFailureListener {
                                it.snackbarReport(
                                    snackbarHostState,
                                    coroutineScope,
                                    "无法处理选中的图片",
                                    hapticFeedback
                                )
                            }
                    }.onFailure {
                        it.snackbarReport(
                            snackbarHostState,
                            coroutineScope,
                            "无法处理选中的图片",
                            hapticFeedback
                        )
                    }
                }
            }
            DisposableEffect(lifecycleOwner) {
                var isDisposed = false
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    if (isDisposed) {
                        cameraProvider.unbindAll()
                        return@addListener
                    }
                    cameraProvider.unbindAll()

                    controller.setImageAnalysisAnalyzer(
                        cameraExecutor, MlKitAnalyzer(
                            listOf(barcodeScanner),
                            ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED,
                            cameraExecutor,
                        ) {
                            it?.let { result ->
                                val barcodeResult = result.getValue(barcodeScanner)
                                if (barcodeResult.isNullOrEmpty()) {
                                    if (isQrCodeOverlayAdded.value) {
                                        previewView.overlay.clear()
                                        isQrCodeOverlayAdded.value = false
                                    }
                                    return@MlKitAnalyzer
                                }
                                val barcode = barcodeResult[0]
                                if (!isChaoxingAppUiStyle) {
                                    qrCodeDrawable.updateBoundingBox(barcode.boundingBox)
                                    if (!isQrCodeOverlayAdded.value) {
                                        previewView.overlay.add(qrCodeDrawable)
                                        isQrCodeOverlayAdded.value = true
                                    }
                                }
                                if (!isPause.value) {
                                    val rawValue = barcode.rawValue
                                    if (rawValue != null && rawValue != lastScannedValue.value) {
                                        lastScannedValue.value = rawValue
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    }
                                    onScanResult(barcode)
                                }
                            }
                        })

                    runCatching {
                        controller.bindToLifecycle(lifecycleOwner)
                    }.onFailure { throwable ->
                        throwable.snackbarReport(
                            snackbarHostState,
                            coroutineScope,
                            "二维码扫描初始化失败",
                            hapticFeedback
                        )
                    }
                }, cameraExecutor)
                onDispose {
                    isDisposed = true
                    barcodeScanner.close()
                    controller.clearImageAnalysisAnalyzer()
                    controller.unbind()
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (isChaoxingAppUiStyle) ComposeColor.Black else MaterialTheme.colorScheme.background)
            ) {
                if (isLoading.value) {
                    CenterCircularProgressIndicator()
                }
                if (isChaoxingAppUiStyle) {
                    ChaoxingScanLine(modifier = Modifier.zIndex(1f))
                }
                if (!isChaoxingAppUiStyle) Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .zIndex(1f)
                        .padding(22.dp)
                ) {
                    val qrcodeSupportScanFromGalleryTooltipState =
                        rememberTooltipState(isPersistent = true)
                    LaunchedEffect(Unit) {
                        context.chaoxingDataStore.data.first().let {
                            if (it.learntTooltips.qrcodeSupportScanFromGallery.not()) {
                                qrcodeSupportScanFromGalleryTooltipState.show()
                            }
                        }
                    }
                    TooltipBox(
                        onDismissRequest = {},
                        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                            TooltipAnchorPosition.Start,
                            spacingBetweenTooltipAndAnchor = 12.dp
                        ),
                        hasAction = true,
                        tooltip = {
                            RichTooltip(
                                maxWidth = 200.dp, caretShape = TooltipDefaults.caretShape(
                                    DpSize(14.dp, 7.dp)
                                )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(2.dp, 6.dp, 0.dp, 6.dp)
                                ) {
                                    Text(
                                        "现在可以从相册扫描二维码了。",
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                            qrcodeSupportScanFromGalleryTooltipState.dismiss()
                                            coroutineScope.launch(Dispatchers.IO) {
                                                context.chaoxingDataStore.updateData {
                                                    it.toBuilder().setLearntTooltips(
                                                        it.learntTooltips.toBuilder()
                                                            .setQrcodeSupportScanFromGallery(
                                                                true
                                                            ).build()
                                                    ).build()
                                                }
                                            }
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            painterResource(R.drawable.ic_x),
                                            contentDescription = "关闭提示"
                                        )
                                    }
                                }
                            }
                        }, state = qrcodeSupportScanFromGalleryTooltipState
                    ) {
                        FloatingActionButton(
                            onClick = {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_images),
                                contentDescription = "Scan from Gallery"
                            )
                        }
                    }
                }
                AndroidView(
                    factory = { previewView },
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(0f)
                )
                if (isChaoxingAppUiStyle) {
                    ChaoxingScannerTopBar(
                        onClose = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            onClose()
                        },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .zIndex(1f)
                    )
                } else {
                    Button(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            onClose()
                        },
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .offset(y = 20.dp)
                    ) {
                        Icon(painterResource(R.drawable.ic_arrow_left), "返回")
                    }
                }

                if (!isChaoxingAppUiStyle) content()
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val text = if (cameraPermission.status.shouldShowRationale) {
                "相机权限已拒绝，点击按钮再次请求"
            } else {
                "相机权限已被禁止"
            }
            Text(text = text)
            Button(onClick = {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                cameraPermission.launchPermissionRequest()
            }) {
                Text("点击获取权限")
            }
        }
    }
}

private val chaoxingScanLinePeakAlpha = 0.85f

@Composable
private fun ChaoxingScanLine(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition()
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )
    var bandSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val scanLineBitmap = remember(bandSize) {
        if (bandSize == IntSize.Zero) null
        else createChaoxingScanLineBitmap(
            width = bandSize.width,
            height = with(density) { 70.dp.roundToPx() },
            sigmaXPx = bandSize.width * 0.238f,
            sigmaYPx = with(density) { 24.dp.toPx() }
        )
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { bandSize = it }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bitmap = scanLineBitmap ?: return@Canvas
            val bottomY = size.height * (0.16f + 0.58f * progress)
            drawImage(
                image = bitmap,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(bitmap.width, bitmap.height),
                dstOffset = IntOffset(0, (bottomY - bitmap.height).roundToInt()),
                dstSize = IntSize(bitmap.width, bitmap.height),
                filterQuality = FilterQuality.Low
            )
        }
    }
}

private fun createChaoxingScanLineBitmap(
    width: Int,
    height: Int,
    sigmaXPx: Float,
    sigmaYPx: Float
): ImageBitmap {
    val alphaByX = FloatArray(width)
    val centerX = width / 2f
    val inverseTwoSigmaXSquared = 1f / (2f * sigmaXPx * sigmaXPx)
    for (x in 0 until width) {
        val offsetX = x - centerX
        alphaByX[x] = exp(-offsetX * offsetX * inverseTwoSigmaXSquared)
    }
    val pixels = IntArray(width * height)
    val inverseTwoSigmaYSquared = 1f / (2f * sigmaYPx * sigmaYPx)
    var index = 0
    for (y in 0 until height) {
        val offsetY = height - y
        val rowAlpha = exp(-offsetY * offsetY * inverseTwoSigmaYSquared)
        for (x in 0 until width) {
            val alpha = (rowAlpha * alphaByX[x] * chaoxingScanLinePeakAlpha * 255f)
                .toInt().coerceIn(0, 255)
            pixels[index++] =
                (alpha shl 24) or (0x4C shl 16) or (0xA0 shl 8) or 0xFA
        }
    }
    return android.graphics.Bitmap.createBitmap(
        pixels,
        width,
        height,
        android.graphics.Bitmap.Config.ARGB_8888
    ).asImageBitmap()
}

@Composable
private fun ChaoxingScannerTopBar(onClose: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Spacer(
            modifier = Modifier.height(
                WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(56.dp)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(width = 9.dp, height = 18.dp)) {
                    val path = Path().apply {
                        moveTo(size.width, 0f)
                        lineTo(0f, size.height / 2f)
                        lineTo(size.width, size.height)
                    }
                    drawPath(
                        path = path,
                        color = ComposeColor.White,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
            Text(
                text = "扫一扫",
                color = ComposeColor.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

class QRCodeDrawable : Drawable() {
    private val paint = Paint().apply {
        color = Color.RED
        style = Paint.Style.STROKE
        strokeWidth = 8f
    }

    private var boundingBox: Rect? = null

    fun updateBoundingBox(boundingBox: Rect?) {
        this.boundingBox = boundingBox
        invalidateSelf()
    }

    override fun draw(canvas: Canvas) {
        boundingBox?.let {
            val rectF = RectF(it)
            canvas.drawRoundRect(rectF, 16F, 16F, paint)
        }
    }

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter
    }

    @Deprecated(
        "Deprecated in Java",
        ReplaceWith("PixelFormat.TRANSLUCENT", "android.graphics.PixelFormat")
    )
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}