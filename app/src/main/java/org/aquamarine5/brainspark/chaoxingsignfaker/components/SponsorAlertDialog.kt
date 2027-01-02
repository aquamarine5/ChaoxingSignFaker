/*
 * Copyright (c) 2025-2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.components

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.alibaba.fastjson2.JSONObject
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.aquamarine5.brainspark.chaoxingsignfaker.R
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpClient
import org.aquamarine5.brainspark.chaoxingsignfaker.ui.theme.FontGilroy
import org.aquamarine5.brainspark.chaoxingsignfaker.ui.theme.getBronzeColor
import org.aquamarine5.brainspark.chaoxingsignfaker.ui.theme.getGoldColor
import org.aquamarine5.brainspark.chaoxingsignfaker.ui.theme.getSilverColor
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalSnackbarHostState
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.UMengHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.displaySnackbar
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.sentryReport
import java.io.File


private const val SPONSOR_IMAGE_FILENAME_BASE = "ChaoxingSignFaker_sponsor"

@Suppress("DEPRECATION")
@OptIn(ExperimentalPermissionsApi::class)
@SuppressLint("WrongConstant")
@Composable
fun SponsorAlertDialog(onDismissRequest: () -> Unit) {
    val context = LocalActivity.current!!.applicationContext
    var sponsorList by remember { mutableStateOf<List<Pair<String, String>>?>(null) }
    var updateDate by remember { mutableStateOf("2006/12/15") }
    val coroutineScope = rememberCoroutineScope()
    val hapticFeedback = LocalHapticFeedback.current
    val permissionCheck =
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) rememberPermissionState(
            android.Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) else null

    SnackbarAlertDialog(onDismissRequest = {
        onDismissRequest()
    }, confirmButton = {
        val dialogSnackbarHost = LocalSnackbarHostState.current
        Row {
            OutlinedButton(onClick = {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                onDismissRequest()
            }) {
                Text("下次一定")
            }
            Spacer(modifier = Modifier.width(4.dp))
            Button(onClick = {
                if (permissionCheck?.status?.isGranted == false) {
                    permissionCheck.launchPermissionRequest()
                } else
                    coroutineScope.launch {
                        withContext(Dispatchers.IO) {
                            val imageValues = ContentValues().apply {
                                put(MediaStore.Images.Media.MIME_TYPE, "image/jpg")
                                val date = System.currentTimeMillis() / 1000
                                put(MediaStore.Images.Media.DATE_ADDED, date)
                                put(MediaStore.Images.Media.DATE_MODIFIED, date)
                            }
                            val filename =
                                "${SPONSOR_IMAGE_FILENAME_BASE}_${System.currentTimeMillis()}.jpg"

                            var file: File? = null
                            val collection =
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    imageValues.apply {
                                        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                                        put(
                                            MediaStore.Images.Media.RELATIVE_PATH,
                                            Environment.DIRECTORY_PICTURES
                                        )
                                        put(MediaStore.Images.Media.IS_PENDING, 1)
                                    }
                                    MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                                } else {
                                    val dir =
                                        Environment.getExternalStoragePublicDirectory(
                                            Environment.DIRECTORY_PICTURES
                                        )
                                    if (!dir.exists() && !dir.mkdirs()) {
                                        return@withContext
                                    }
                                    file = File(dir, filename)
                                    imageValues.apply {
                                        put(MediaStore.Images.Media.DATA, file.absolutePath)
                                        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                                    }
                                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                                }
                            val resultUri =
                                context.contentResolver.insert(collection, imageValues)
                            if (resultUri == null) {
                                Toast.makeText(context, "保存失败", Toast.LENGTH_SHORT).show()
                            } else {
                                context.contentResolver.openOutputStream(resultUri)
                                    ?.use { outputStream ->
                                        context.resources.openRawResource(R.raw.img_sponsor)
                                            .use { inputStream ->
                                                inputStream.copyTo(outputStream)
                                            }
                                    }
                                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                                    file?.let {
                                        imageValues.put(
                                            MediaStore.Images.Media.SIZE,
                                            it.length()
                                        )
                                    }
                                    context.contentResolver.update(
                                        resultUri,
                                        imageValues,
                                        null,
                                        null
                                    )
                                    context.sendBroadcast(
                                        Intent(
                                            Intent.ACTION_MEDIA_SCANNER_SCAN_FILE,
                                            resultUri
                                        )
                                    )
                                } else {
                                    imageValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                                    context.contentResolver.update(
                                        resultUri,
                                        imageValues,
                                        null,
                                        null
                                    )
                                }
                            }
                        }
                        Toast.makeText(context, "付款码已保存到相册", Toast.LENGTH_LONG).show()
                    }.invokeOnCompletion {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                        runCatching {
                            context.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    "weixin://".toUri()
                                ).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                })
                        }.onFailure {
                            it.sentryReport()
                            dialogSnackbarHost.displaySnackbar(
                                "无法打开微信，请确保已安装微信",
                                coroutineScope
                            )
                        }
                        UMengHelper.onGotoSponsorWechatEvent(
                            context,
                            ChaoxingHttpClient.instance!!.name
                        )
                    }
            }) {
                Text("现在就去")
            }
        }
    }, text = { dialogSnackbarHost ->
        LaunchedEffect(Unit) {
            withContext(Dispatchers.IO) {
                runCatching {
                    ChaoxingHttpClient.instance?.okHttpClient?.newCall(
                        Request.Builder()
                            .get()
                            .url("http://cdn.aquamarine5.fun/chaoxingsignfaker_sponsor.json")
                            .build()
                    )?.execute().use {
                        val json = JSONObject.parseObject(it?.body?.string())
                        val list = json.getJSONArray("sponsorList")
                        updateDate = json.getString("updateTime")
                        if (list.isNotEmpty()) {
                            sponsorList = buildList {
                                for (i in list.indices) {
                                    val item = list.getJSONArray(i)
                                    if (item.size == 2) {
                                        add(item.getString(0) to item.getString(1))
                                    }
                                }
                            }
                        }
                    }
                }.onFailure {
                    it.sentryReport()
                    dialogSnackbarHost.displaySnackbar("加载捐赠列表失败", coroutineScope)
                }
            }
        }
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState())
        ) {
            val imageBitmap = remember {
                runCatching {
                    context.resources.openRawResource(R.raw.img_sponsor).use {
                        BitmapFactory.decodeStream(it)
                    }?.asImageBitmap()
                }.getOrNull()
            }
            if (imageBitmap != null) {
                Image(bitmap = imageBitmap, contentDescription = "sponsor")
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "如需在列表内显示自定义名称，请添加备注。捐赠列表并非实时更新，上次更新时间：$updateDate",
                color = Color.Gray,
                lineHeight = 12.sp,
                fontSize = 11.sp
            )
            Text(
                "捐赠列表：",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (sponsorList == null)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                }
            else {
                val topThreeColors = listOf(
                    getGoldColor(),
                    getSilverColor(),
                    getBronzeColor()
                )
                Text(
                    buildAnnotatedString {
                        sponsorList!!.forEachIndexed { index, it ->
                            withStyle(
                                SpanStyle(
                                    fontWeight = FontWeight.Bold,
                                    color = topThreeColors.getOrNull(index) ?: Color.Unspecified
                                )
                            ) {
                                append(it.first)
                            }
                            append(" 赞赏了 ")
                            withStyle(
                                SpanStyle(
                                    fontWeight = FontWeight.Bold, fontFamily = FontGilroy
                                )
                            ) {
                                append(it.second)
                            }
                            append(" 元")
                            if (index != sponsorList!!.size - 1)
                                append("\n")
                        }
                    },
                    softWrap = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp, MaterialTheme.colorScheme.primary,
                            RoundedCornerShape(4.dp)
                        )
                        .padding(8.dp)
                        .horizontalScroll(rememberScrollState())
                )
            }
        }
    })
}
