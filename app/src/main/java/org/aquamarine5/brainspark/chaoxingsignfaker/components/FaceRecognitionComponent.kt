/*
 * Copyright (c) 2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.aquamarine5.brainspark.chaoxingsignfaker.R
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingFaceHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpClient
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpRequesterPool
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingSigner
import org.aquamarine5.brainspark.chaoxingsignfaker.ui.theme.Orange
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingFaceImageException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalSnackbarHostState
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.randomizeStylizeImage
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.snackbarReport
import java.util.concurrent.TimeUnit

@Composable
fun FaceRecognitionComponent(
    signUserName: List<Pair<String, String>>,
    onCancel: () -> Unit,
    onFinish: (Map<String, Pair<Bitmap, Bitmap>>, isUseProfileImage: Boolean) -> Unit
) {
    val context = LocalContext.current
    val snackbarHost = LocalSnackbarHostState.current
    val coroutineScope = rememberCoroutineScope()
    val hapticFeedback = LocalHapticFeedback.current
    var faceImageCapturedIndex by remember { mutableIntStateOf(0) }
    var useProfileImage by remember { mutableStateOf<Boolean?>(null) }
    var isProcessingProfileImage by remember { mutableStateOf(false) }
    var profileImageProgress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    BackHandler {
        onCancel()
    }

    if (useProfileImage != false) {
        AlertDialog(
            onDismissRequest = onCancel,
            title = { Text("使用默认人脸识别照片？") },
            icon = {
                Icon(
                    painterResource(R.drawable.ic_triangle_alert),
                    contentDescription = "警告",
                    tint = Orange,
                    modifier = Modifier.size(40.dp)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(buildAnnotatedString {
                        append("是否使用代签用户的学习通默认人脸识别照片代替拍摄？")
                        withStyle(SpanStyle(color = Color.Red, fontWeight = FontWeight.Bold)) {
                            append("此方式存在风险：使用账号原有照片可能被学习通风控校验识别，导致代签失败甚至影响账号安全。")
                        }
                    })
                    if (isProcessingProfileImage) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator()
                            Text(
                                "正在获取默认人脸识别照片...(" +
                                        "${profileImageProgress?.first ?: 0}/${profileImageProgress?.second ?: signUserName.size})"
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isProcessingProfileImage,
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        useProfileImage = true
                    }
                ) { Text("是") }
            },
            dismissButton = {
                OutlinedButton(
                    enabled = !isProcessingProfileImage,
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        useProfileImage = false
                    }
                ) { Text("否") }
            }
        )
    }

    if (useProfileImage == true) {
        LaunchedEffect(useProfileImage) {
            isProcessingProfileImage = true
            profileImageProgress = 0 to signUserName.size
            runCatching {
                val profileImageHttpClient =
                    ChaoxingHttpClient.instance!!.okHttpClient.newBuilder()
                        .connectTimeout(10, TimeUnit.SECONDS)
                        .readTimeout(15, TimeUnit.SECONDS)
                        .build()
                buildMap {
                    signUserName.forEachIndexed { index, (phoneNumber, _) ->
                        val requester =
                            ChaoxingHttpRequesterPool.getRequester(context, phoneNumber)
                        val url = ChaoxingFaceHelper.getUserProfileFaceImageUrl(requester)
                        val bitmap = withContext(Dispatchers.IO) {
                            val request = with(ChaoxingSigner) {
                                Request.Builder().url(url)
                                    .addWebViewImageHeaders(
                                        chaoxingClientInfo.resolveWebviewUserAgent(
                                            requester.sessionDeviceId,
                                            requester.sessionDeviceModel
                                        ),
                                        chaoxingClientInfo.packageName,
                                        "https://mobilelearn.chaoxing.com/",
                                        "cross-site"
                                    )
                                    .build()
                            }
                            profileImageHttpClient.newCall(request).execute().use { response ->
                                response.body.byteStream().use { stream ->
                                    val bytes = stream.readBytes()
                                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                        ?: throw ChaoxingFaceImageException(
                                            "默认人脸识别照片下载失败, body=${
                                                bytes.toString(
                                                    Charsets.UTF_8
                                                )
                                            }"
                                        )
                                }
                            }
                        }
                        put(
                            phoneNumber,
                            bitmap to randomizeStylizeImage(bitmap)
                        )
                        profileImageProgress = index + 1 to signUserName.size
                    }
                }
            }.onSuccess {
                isProcessingProfileImage = false
                profileImageProgress = null
                onFinish(it, true)
            }.onFailure {
                it.snackbarReport(
                    snackbarHost,
                    coroutineScope,
                    "获取默认人脸识别照片失败",
                    hapticFeedback
                )
                isProcessingProfileImage = false
                profileImageProgress = null
                useProfileImage = null
            }
        }
    } else if (useProfileImage == false) {
        CameraComponent(signUserName.size, isDefaultBackCamera = false, onNextPhoto = {
            faceImageCapturedIndex++
        }, content = {
            Row(
                modifier = Modifier
                    .animateContentSize()
                    .background(
                        Color(0x88888888),
                        RoundedCornerShape(14.dp)
                    )
                    .border(
                        BorderStroke(
                            2.dp, Color(0xFF444444)
                        ), RoundedCornerShape(14.dp)
                    )
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text("拍摄给 ${signUserName.getOrNull(faceImageCapturedIndex)?.second.orEmpty()} 人脸识别的图片")
            }
        }) {
            onFinish(
                it.mapIndexedNotNull { index, bitmap ->
                    signUserName.getOrNull(index)?.let { it.first to (bitmap to bitmap) }
                }.toMap(),
                false
            )
        }
    }
}
