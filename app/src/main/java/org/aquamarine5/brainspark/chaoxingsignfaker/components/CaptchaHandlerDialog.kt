/*
 * Copyright (c) 2025-2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingCaptchaPredictor
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingCaptchaPredictor.CaptchaResolution
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingCaptchaDataEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingSigner
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingCaptchaCancelledException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalSnackbarHostState
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.checkResponseThrowException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.snackbarReport
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Duration.Companion.seconds

typealias CaptchaHandlerParams<T> = Pair<T, suspend (Result<CaptchaResolution>) -> Unit>?

@Composable
fun CaptchaHandlerDialog(
    signer: ChaoxingSigner,
    onResult: suspend (Result<CaptchaResolution>) -> Unit,
    onDismiss: () -> Unit,
) {
    var data by remember { mutableStateOf<ChaoxingCaptchaDataEntity?>(null) }
    var shadeImageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var cutoutImageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val dragCoordinatePoints = remember(data) { mutableStateListOf<Float>() }
    var lastAcceptedSliderValue by remember(data) { mutableFloatStateOf(0f) }
    var containerWidth by remember { mutableFloatStateOf(320f) }
    val snackbar = LocalSnackbarHostState.current
    val context = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val density by remember(containerWidth) { mutableFloatStateOf(containerWidth / 320) }
    val sliderMaxValue = remember(containerWidth) { containerWidth - 56f * density }
    val sliderState = remember(data, sliderMaxValue) {
        SliderState(value = 0f, trackRange = 0f..sliderMaxValue)
    }

    suspend fun loadBitmap(url: String): Bitmap? =
        withContext(Dispatchers.IO) {
            val request = with(ChaoxingSigner) {
                Request.Builder().get().url(url)
                    .addWebViewImageHeaders(
                        chaoxingClientInfo.resolveWebviewUserAgent(
                            signer.client.sessionDeviceId,
                            signer.client.sessionDeviceModel
                        ),
                        chaoxingClientInfo.packageName,
                        signer.getOriginPreSignUrl().toString(),
                        "same-site"
                    )
                    .build()
            }
            signer.client.okHttpClient.newCall(request).execute().use { response ->
                response.checkResponseThrowException()
                BitmapFactory.decodeStream(response.body.byteStream())
            }
        }

    suspend fun refreshCaptcha(): Bitmap? {
        val captchaData = signer.getCaptchaImageV2()
        shadeImageBitmap = loadBitmap(captchaData.shadeImageUrl)
        cutoutImageBitmap = loadBitmap(captchaData.cutoutImageUrl)
        data = captchaData
        return shadeImageBitmap
    }

    suspend fun check(
        normalizedPosition: Float,
        isCheckingCaptcha: AtomicBoolean?,
        isAutoCheck: Boolean = false
    ): Boolean {
        signer.checkCaptchaResult(
            normalizedPosition,
            data!!,
            if (isAutoCheck || dragCoordinatePoints.isEmpty()) {
                ChaoxingCaptchaPredictor.simulateDragPoints(normalizedPosition)
            } else {
                dragCoordinatePoints
            }
        )
            .let { result ->
                if (result == null) {
                    if (isAutoCheck) {
                        refreshCaptcha()
                        isCheckingCaptcha?.set(false)
                        return false
                    }
                    hapticFeedback.performHapticFeedback(
                        HapticFeedbackType.Reject
                    )
                    sliderState.value = 0f
                    lastAcceptedSliderValue = 0f
                    Toast.makeText(
                        context,
                        "验证失败，请重试",
                        Toast.LENGTH_SHORT
                    ).show()
                    refreshCaptcha()
                    isCheckingCaptcha?.set(false)
                    return false
                } else {
                    onResult(Result.success(CaptchaResolution(result, isAutoCheck)))
                    onDismiss()
                    isCheckingCaptcha?.set(false)
                    return true
                }
            }
    }

    var isDisplayCaptchaDialog by remember { mutableStateOf(false) }

    fun dismissWithCancel() {
        coroutineScope.launch {
            onResult(Result.failure(ChaoxingCaptchaCancelledException()))
        }
        onDismiss()
    }

    LaunchedEffect(signer) {
        runCatching {
            val shadeBitmap = refreshCaptcha()
            val predictedOffset = withContext(Dispatchers.IO) {
                runCatching {
                    ChaoxingCaptchaPredictor.initialize(context)
                    shadeBitmap?.let { ChaoxingCaptchaPredictor.predictSliderXOffset(it) }
                }.onFailure {
                    it.printStackTrace()
                    it.snackbarReport(snackbar, coroutineScope, "验证码预测失败", hapticFeedback)
                }.getOrNull()
            }
            val isAutoCheckPassed = predictedOffset?.let { offset ->
                runCatching {
                    check(offset.toFloat(), null, isAutoCheck = true)
                }.getOrElse { e ->
                    if (e !is ChaoxingSigner.CaptchaCheckException) throw e
                    refreshCaptcha()
                    false
                }
            } == true
            if (!isAutoCheckPassed) isDisplayCaptchaDialog = true
        }.onFailure {
            it.snackbarReport(
                snackbar,
                coroutineScope,
                "获取验证码信息失败",
                hapticFeedback
            )
            onResult(Result.failure(it))
            onDismiss()
        }
    }

    if (isDisplayCaptchaDialog)
        SnackbarAlertDialog(
            onDismissRequest = {
                dismissWithCancel()
            },
            title = { Text("请完成滑动验证") },
            text = { dialogSnackbarHost ->
                if (data != null) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(2f)
                                .onSizeChanged {
                                    containerWidth = it.width.toFloat()
                                }
                                .background(Color.Gray)
                        ) {
                            shadeImageBitmap?.let { shadeBitmap ->
                                Image(
                                    bitmap = shadeBitmap.asImageBitmap(),
                                    contentDescription = "背景图",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .zIndex(0f)
                                )
                            }

                            cutoutImageBitmap?.let { cutoutBitmap ->
                                Image(
                                    bitmap = cutoutBitmap.asImageBitmap(),
                                    contentDescription = "滑块",
                                    modifier = Modifier
                                        .offset { IntOffset(sliderState.value.toInt(), 0) }
                                        .aspectRatio(56f / 160f)
                                        .fillMaxHeight()
                                        .zIndex(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        val isCheckingCaptcha = remember { AtomicBoolean(false) }
                        Slider(
                            state = sliderState,
                            onValueChange = { newValue ->
                                if (isCheckingCaptcha.get()) {
                                    sliderState.value = lastAcceptedSliderValue
                                } else {
                                    lastAcceptedSliderValue = newValue
                                    val point =
                                        ((newValue / sliderMaxValue) * 280f - 8)
                                            .coerceIn(0f, 280f)
                                    if (dragCoordinatePoints.lastOrNull()?.toInt() != point.toInt()) {
                                        dragCoordinatePoints.add(point)
                                    }
                                }
                            },
                            onValueChangeFinished = {
                                if (isCheckingCaptcha.get()) {
                                    return@Slider
                                }
                                coroutineScope.launch {
                                    runCatching {
                                        isCheckingCaptcha.set(true)
                                        // (-8 ~ 272) + 28
                                        // 0 ~280
                                        val normalizedPosition =
                                            (sliderState.value / sliderMaxValue) * 280f - 8

                                        check(normalizedPosition, isCheckingCaptcha)
                                    }.onFailure {
                                        it.snackbarReport(
                                            dialogSnackbarHost,
                                            coroutineScope,
                                            "验证码校验失败",
                                            hapticFeedback
                                        )
                                        onResult(Result.failure(it))
                                        onDismiss()
                                        isCheckingCaptcha.set(false)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()

                        var shouldRetry by remember(data) { mutableStateOf(false) }
                        LaunchedEffect(data) {
                            delay(5.seconds)
                            shouldRetry = true
                        }
                        AnimatedVisibility(shouldRetry, enter = fadeIn() + slideInVertically()) {
                            Button(onClick = {
                                coroutineScope.launch {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    runCatching {
                                        refreshCaptcha()
                                    }.onFailure {
                                        it.snackbarReport(
                                            dialogSnackbarHost,
                                            coroutineScope,
                                            "获取验证码信息失败",
                                            hapticFeedback
                                        )
                                    }
                                }
                            }) {
                                Text("重试")
                            }
                        }
                    }
                }
            },
            dismissButton = {
                Button(onClick = {
                    coroutineScope.launch {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        refreshCaptcha()
                    }
                }) {
                    Text("刷新验证码")
                }
            },
            confirmButton = {
                OutlinedButton(
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        dismissWithCancel()
                    }
                ) {
                    Text("取消")
                }
            }
        )
}
