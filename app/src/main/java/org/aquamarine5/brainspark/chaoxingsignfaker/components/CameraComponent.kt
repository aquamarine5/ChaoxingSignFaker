/*
 * Copyright (c) 2025-2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.components

import android.graphics.Bitmap
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RichTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.aquamarine5.brainspark.chaoxingsignfaker.R
import org.aquamarine5.brainspark.chaoxingsignfaker.ui.theme.FontGilroy
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingPredictableException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalIsBottomBarVisible
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalSnackbarHostState
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.chaoxingDataStore
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.decodeCapturedBitmap
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.decodePhotoBitmap
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.readJpegBytes
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.scaleDownToMaxDimension
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.snackbarReport
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CameraComponent(
    pictureCount: Int = 1,
    content: @Composable (() -> Unit)? = null,
    onNextPhoto: (() -> Unit)? = null,
    isDefaultBackCamera: Boolean = true,
    isChaoxingAppUiStyle: Boolean = false,
    onBack: (() -> Unit)? = null,
    onPictureResult: (List<Bitmap>) -> Unit
) {
    val cameraPermission = rememberPermissionState(android.Manifest.permission.CAMERA)
    val hapticFeedback = LocalHapticFeedback.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isBottomBarVisible = LocalIsBottomBarVisible.current
    DisposableEffect(isChaoxingAppUiStyle, cameraPermission.status) {
        isBottomBarVisible.value =
            !(isChaoxingAppUiStyle && cameraPermission.status == PermissionStatus.Granted)
        onDispose { isBottomBarVisible.value = true }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isChaoxingAppUiStyle) Color.Black else MaterialTheme.colorScheme.background)
    ) {
        val snackbarHost = LocalSnackbarHostState.current
        if (cameraPermission.status == PermissionStatus.Granted) {
            val application = LocalActivity.current!!
            val future = remember { ProcessCameraProvider.getInstance(application) }
            val imageCapture = remember { ImageCapture.Builder().build() }
            val previewView = remember { PreviewView(application) }
            val preview = remember { Preview.Builder().build() }
            var takeImage by remember { mutableStateOf<Bitmap?>(null) }
            val takeProcessedImage by remember(takeImage) {
                derivedStateOf { takeImage?.asImageBitmap() }
            }
            var isBackCamera = remember { isDefaultBackCamera }
            val lifecycleOwner = LocalLifecycleOwner.current
            val photoList = remember { mutableListOf<Bitmap>() }
            var needTakePictureCount by remember { mutableIntStateOf(pictureCount) }
            var isPictureResultDelivered by remember { mutableStateOf(false) }
            var isCapturing by remember { mutableStateOf(false) }
            LaunchedEffect(pictureCount) {
                if (pictureCount != needTakePictureCount) {
                    photoList.clear()
                    needTakePictureCount = pictureCount
                    isPictureResultDelivered = false
                }
            }
            fun bindCamera(cameraProvider: ProcessCameraProvider, selector: CameraSelector) =
                runCatching {
                    cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
                }
            DisposableEffect(lifecycleOwner) {
                var isDisposed = false
                future.addListener({
                    val cameraProvider = future.get()
                    if (isDisposed) {
                        cameraProvider.unbindAll()
                        return@addListener
                    }
                    cameraProvider.unbindAll()
                    preview.surfaceProvider = previewView.surfaceProvider
                    val requestedSelector =
                        if (isBackCamera) CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
                    val fallbackSelector =
                        if (isBackCamera) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
                    bindCamera(cameraProvider, requestedSelector).onFailure { throwable ->
                        if (throwable is CancellationException) throw throwable
                        bindCamera(cameraProvider, fallbackSelector).onFailure { fallbackThrowable ->
                            if (fallbackThrowable is CancellationException) throw fallbackThrowable
                            throwable.snackbarReport(
                                snackbarHost,
                                coroutineScope,
                                "相机初始化失败",
                                hapticFeedback
                            )
                        }
                    }
                }, ContextCompat.getMainExecutor(application))

                onDispose {
                    isDisposed = true
                    runCatching {
                        if (future.isDone) {
                            future.get().unbindAll()
                        }
                    }
                }
            }
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )
            var job: Job? = remember { null }

            fun addCapturedPhoto(bitmap: Bitmap) {
                if (isPictureResultDelivered || photoList.size >= pictureCount) return
                photoList.add(bitmap)
                job?.cancel()
                takeImage = bitmap
                needTakePictureCount = pictureCount - photoList.size
                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                if (needTakePictureCount <= 0) {
                    isPictureResultDelivered = true
                    onPictureResult(photoList.toList())
                } else {
                    onNextPhoto?.invoke()
                }
            }
            Box(modifier = Modifier.align(Alignment.Center)) {
                AnimatedContent(
                    takeProcessedImage,
                    modifier = Modifier.zIndex(2f),
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(220, delayMillis = 90)) +
                                scaleIn(
                                    initialScale = 0.96f,
                                    animationSpec = tween(220, delayMillis = 90)
                                ) +
                                slideInHorizontally(
                                    animationSpec = tween(220, delayMillis = 90),
                                    initialOffsetX = { -it / 4 })
                                )
                            .togetherWith(
                                fadeOut(animationSpec = tween(180)) + slideOutHorizontally(
                                    animationSpec = tween(180),
                                    targetOffsetX = { it / 4 }
                                ))
                    }) {
                    if (it != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize(0.8f)
                                .border(4.dp, Color.White, RectangleShape)
                        ) {
                            Image(
                                it,
                                null
                            )
                        }
                    }
                    LaunchedEffect(it) {
                        job = launch {
                            delay(500.milliseconds)
                            takeImage = null
                        }
                    }
                }
            }
            val gallerySingle = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia(),
                onResult = { uri ->
                    if (uri == null) return@rememberLauncherForActivityResult
                    runCatching {
                        val image = application.contentResolver.decodePhotoBitmap(uri)
                            ?.scaleDownToMaxDimension()
                            ?: error("无法读取图片")
                        addCapturedPhoto(image)
                    }.onFailure {
                        it.snackbarReport(
                            snackbarHost,
                            coroutineScope,
                            "选择图片失败",
                            hapticFeedback
                        )
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                    }
                }
            )
            val galleryMultiple = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickMultipleVisualMedia(),
                onResult = { uris ->
                    if (uris.isEmpty()) return@rememberLauncherForActivityResult
                    runCatching {
                        uris.forEach { uri ->
                            val image = application.contentResolver.decodePhotoBitmap(uri)
                                ?.scaleDownToMaxDimension()
                                ?: throw ChaoxingPredictableException("无法读取图片")
                            addCapturedPhoto(image)
                        }
                    }.onFailure {
                        it.snackbarReport(
                            snackbarHost,
                            coroutineScope,
                            "选择图片失败",
                            hapticFeedback
                        )
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                    }
                }
            )
            val tooltipState = rememberTooltipState(isPersistent = true)
            var tooltipText by remember { mutableStateOf("") }
            LaunchedEffect(Unit) {
                context.chaoxingDataStore.data.first().learntTooltips.let {
                    if (!it.cameraSelectedMultipleImagesFromGallery && pictureCount > 1) {
                        tooltipText = "点击可以从图库选择多张图片，一次就可以上传完毕"
                        tooltipState.show()
                    } else if (!it.cameraSelectedFromGallery) {
                        tooltipText = "点击可以从图库选择现有图片"
                        tooltipState.show()
                    }
                }
            }
            if (!isChaoxingAppUiStyle) Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .zIndex(1f)
                        .padding(22.dp)
                ) {
                    TooltipBox(
                        onDismissRequest = {},
                        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                            TooltipAnchorPosition.Start,
                            13.dp
                        ), modifier = Modifier.zIndex(2f), hasAction = true,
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
                                        tooltipText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            tooltipState.dismiss()
                                            coroutineScope.launch(Dispatchers.IO) {
                                                context.chaoxingDataStore.updateData {
                                                    it.toBuilder().setLearntTooltips(
                                                        it.learntTooltips.toBuilder()
                                                            .setCameraSelectedFromGallery(
                                                                true
                                                            )
                                                            .apply {
                                                                if (pictureCount > 1)
                                                                    setCameraSelectedMultipleImagesFromGallery(
                                                                        true
                                                                    )
                                                            }
                                                            .build()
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
                        },
                        state = tooltipState
                    ) {
                        val isMultipleImageButton = pictureCount > 1 && needTakePictureCount > 1
                        Column {
                            FloatingActionButton(onClick = {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                if (isMultipleImageButton)
                                    galleryMultiple.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly,
                                            isOrderedSelection = true,
                                            maxItems = needTakePictureCount
                                        )
                                    )
                                else
                                    gallerySingle.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                            }) {

                                Crossfade(isMultipleImageButton) {
                                    if (it) {
                                        Icon(
                                            painterResource(R.drawable.ic_images),
                                            null,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    } else {
                                        Icon(
                                            painterResource(R.drawable.ic_image),
                                            null,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }

                            }
                        }
                    }


                }
            }
            val onSwitchCameraClick = {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                val targetSelector =
                    if (isBackCamera) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
                val previousSelector =
                    if (isBackCamera) CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
                future.get().let { cameraProvider ->
                    cameraProvider.unbindAll()
                    bindCamera(cameraProvider, targetSelector).onFailure { throwable ->
                        if (throwable is CancellationException) throw throwable
                        bindCamera(cameraProvider, previousSelector)
                        throwable.snackbarReport(
                            snackbarHost,
                            coroutineScope,
                            "切换相机失败",
                            hapticFeedback
                        )
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                    }.onSuccess {
                        isBackCamera = isBackCamera.not()
                    }
                }
                Unit
            }
            val onShutterClick = {
                if (!isCapturing && !isPictureResultDelivered) {
                    isCapturing = true
                    imageCapture.takePicture(
                        ContextCompat.getMainExecutor(application),
                        object : ImageCapture.OnImageCapturedCallback() {
                            override fun onCaptureSuccess(image: ImageProxy) {
                                val jpegBytes = runCatching {
                                    image.use { it.readJpegBytes() }
                                }.getOrElse {
                                    isCapturing = false
                                    it.snackbarReport(
                                        snackbarHost,
                                        coroutineScope,
                                        "拍照失败",
                                        hapticFeedback
                                    )
                                    return
                                }
                                coroutineScope.launch(Dispatchers.IO) {
                                    val result = runCatching {
                                        jpegBytes.decodeCapturedBitmap().scaleDownToMaxDimension()
                                    }
                                    withContext(Dispatchers.Main) {
                                        isCapturing = false
                                        result.onSuccess { addCapturedPhoto(it) }.onFailure {
                                            if (it is CancellationException) throw it
                                            it.snackbarReport(
                                                snackbarHost,
                                                coroutineScope,
                                                "照片解析失败，请重新拍摄",
                                                hapticFeedback
                                            )
                                        }
                                    }
                                }
                            }

                            override fun onError(exception: ImageCaptureException) {
                                isCapturing = false
                                exception.snackbarReport(
                                    snackbarHost,
                                    coroutineScope,
                                    "拍照失败",
                                    hapticFeedback
                                )
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                                super.onError(exception)
                            }
                        })
                }
            }
            Box(
                modifier = Modifier
                    .padding(
                        top = if (isChaoxingAppUiStyle) WindowInsets.statusBars.asPaddingValues()
                            .calculateTopPadding() + 14.dp else 12.dp,
                        end = if (isChaoxingAppUiStyle) 8.dp else 12.dp
                    )
                    .zIndex(1f)
                    .align(Alignment.TopEnd)
            ) {
                IconButton(
                    onClick = onSwitchCameraClick,
                    modifier = if (isChaoxingAppUiStyle) Modifier.size(48.dp) else Modifier
                ) {
                    Icon(painterResource(R.drawable.ic_switch_camera), null, tint = Color.White)
                }
            }
            if (!isChaoxingAppUiStyle) content?.let {
                Column(
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopStart)
                ) {
                    it()
                }
            }
            if (isChaoxingAppUiStyle) {
                Box(
                    modifier = Modifier
                        .zIndex(1f)
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 64.dp)
                        .size(79.dp)
                        .background(Color(0xFF686868), CircleShape)
                        .clickable(onClick = onShutterClick),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (pictureCount > 1) {
                            Crossfade(needTakePictureCount) {
                                Text(
                                    text = it.toString(),
                                    color = Color.Black, fontSize = 32.sp,
                                    textAlign = TextAlign.Center,
                                    fontFamily = FontGilroy
                                )
                            }
                        }
                    }
                }
                if (onBack != null) {
                    Box(
                        modifier = Modifier
                            .zIndex(1f)
                            .align(Alignment.BottomStart)
                            .padding(start = 50.dp, bottom = 90.dp)
                            .size(27.dp)
                            .clickable {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                onBack()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(width = 26.dp, height = 13.dp)) {
                            val path = Path().apply {
                                moveTo(0f, 0f)
                                lineTo(size.width / 2f, size.height)
                                lineTo(size.width, 0f)
                            }
                            drawPath(
                                path = path,
                                color = Color.White,
                                style = Stroke(
                                    width = 3.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                }
            } else {
                Surface(
                    onClick = onShutterClick, color = Color.White,
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(18.dp, 100.dp)
                        .size(70.dp)
                        .zIndex(1f)
                        .align(Alignment.BottomCenter)
                ) {
                    if (pictureCount > 1)
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Crossfade(needTakePictureCount) {
                                Text(
                                    text = it.toString(),
                                    color = Color.Black, fontSize = 32.sp,
                                    textAlign = TextAlign.Center,
                                    fontFamily = FontGilroy
                                )
                            }
                        }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("请授予应用拍照权限")
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        cameraPermission.launchPermissionRequest()
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("授予")
                }
            }
        }
    }
}