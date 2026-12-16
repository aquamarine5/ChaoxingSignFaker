/*
 * Copyright (c) 2025-2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.screen

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.aquamarine5.brainspark.chaoxingsignfaker.R
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingFaceHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpClient
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpRequesterPool
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingOtherUserHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CameraComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CommonCardTip
import org.aquamarine5.brainspark.chaoxingsignfaker.components.FacePhotoControlComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.NewFeatureTipsCard
import org.aquamarine5.brainspark.chaoxingsignfaker.components.QRCodeScanComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.RequireLoginAlertDialog
import org.aquamarine5.brainspark.chaoxingsignfaker.components.SnackbarAlertDialog
import org.aquamarine5.brainspark.chaoxingsignfaker.datastore.ChaoxingFaceRecognitionImage
import org.aquamarine5.brainspark.chaoxingsignfaker.datastore.ChaoxingOtherUserSession
import org.aquamarine5.brainspark.chaoxingsignfaker.datastore.OtherUserTagType
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingImportOtherUserResultStatus
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingOtherUserSharedEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ImportOtherUserResult
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.getResultTips
import org.aquamarine5.brainspark.chaoxingsignfaker.ui.theme.Orange
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingUserSessionOutdatedException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalSnackbarHostState
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.UMengHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.chaoxingDataStore
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.checkPredictable
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.displaySnackbar
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.getThisOrCauseNetworkExceptionMessage
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.isDevelopedMode
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.sentryReport
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.snackbarReport
import sh.calvin.reorderable.DragGestureDetector
import sh.calvin.reorderable.ReorderableColumn
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@Serializable
object OtherUserDestination

@Serializable
object OtherUserGraphDestination

const val TAG_COLOR_UNSPECIFIED = -1L

private suspend fun syncUpdatedOtherUserSession(
    context: Context,
    result: ImportOtherUserResult,
    otherUserSessions: MutableList<ChaoxingOtherUserSession>
) {
    val phoneNumber = result.third.phoneNumber
    val index = otherUserSessions.indexOfFirst { it.phoneNumber == phoneNumber }
    if (index != -1) {
        context.chaoxingDataStore.data.first()
            .otherUsersList.firstOrNull { it.phoneNumber == phoneNumber }
            ?.let { otherUserSessions[index] = it }
    }
}

@Composable
private fun CollapsibleSettingsSection(
    title: String,
    expanded: Boolean,
    enabled: Boolean = true,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "collapsibleSettingsSectionArrow"
    )
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled, role = Role.Button, onClick = onToggle)
                .padding(vertical = 6.dp)
        ) {
            Icon(
                painterResource(R.drawable.ic_arrow_down),
                contentDescription = if (expanded) "收起" else "展开",
                modifier = Modifier
                    .size(18.dp)
                    .rotate(arrowRotation)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
    AnimatedVisibility(
        visible = expanded,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
    ) {
        Column { content() }
    }
}

@Composable
private fun ConsistentDeviceCodeHelpDialog(
    isIgnoreAllConsistentDeviceCodeComponents: Boolean,
    onIgnoreAllConsistentDeviceCodeComponentsChange: (Boolean) -> Unit,
    onDismissRequest: () -> Unit
) {
    val checkIconId = "deviceCodeCheckIcon"
    val crossIconId = "deviceCodeCrossIcon"
    SnackbarAlertDialog(onDismissRequest = onDismissRequest, icon = {
        Icon(
            painterResource(R.drawable.ic_sparkles),
            null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp)
        )
    }, title = {
        Text("设备码说明")
    }, text = {
        Column {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .verticalScroll(rememberScrollState())
                    .zIndex(1f)
            ) {
                Text(
                    buildAnnotatedString {
                        append("▪ 为了给代签用户绑定统一的设备码，请让代签用户更新到随地大小签最新版本，然后此机去重新扫描随地大小签的用户页二维码或重新根据链接导入以绑定设备码。绑定设备码后，无论是在机主的学习通应用上、机主的随地大小签上和已经绑定过设备码的随地大小签进行代签上都会被学习通认为是同一台设备，不会在教师端检测出\"更换了签到设备\"。\n")
                        append("▪ 没有绑定设备码的用户在使用随地大小签代签时，会在之后的所有签到上固定每个用户不同的随机设备码。随机设备码只能保证每次都使用随地大小签时不出现\"更换了签到设备\"，但如果代签用户在自己的学习通应用上、或其他随地大小签用户为此用户签到过一次，则还是会出现\"更换了签到设备\"的异常。\n")
                        append("▪ 已绑定设备码的代签用户会有")
                        appendInlineContent(checkIconId, "[已绑定统一设备码标识]")
                        append("的标识，没有绑定统一设备码而是使用固定的随机设备码的用户会用")
                        appendInlineContent(crossIconId, "[固定随机设备码标识]")
                        append("的标识。")
                    },
                    inlineContent = mapOf(
                        checkIconId to InlineTextContent(
                            Placeholder(
                                width = 16.sp,
                                height = 16.sp,
                                placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                            )
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_tablet_smartphone_check),
                                contentDescription = "已绑定统一设备码",
                                tint = Color(0xFF4CAF50)
                            )
                        },
                        crossIconId to InlineTextContent(
                            Placeholder(
                                width = 16.sp,
                                height = 16.sp,
                                placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                            )
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_tablet_smartphone_x),
                                contentDescription = "固定随机设备码",
                                tint = Color(0xFFFF9800)
                            )
                        }
                    )
                )
                HorizontalDivider(modifier = Modifier.padding(0.dp, 8.dp))
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("学习通检测前后签到设备的机制并不是在所有学校都启用，如果你确定你的学校没有此机制且不想看见代签用户后面的关于设备码的图标，可以点击下方的按钮关闭，你可以随时在设置页修改此选项。")
                        }
                    }
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = isIgnoreAllConsistentDeviceCodeComponents,
                        onCheckedChange = onIgnoreAllConsistentDeviceCodeComponentsChange
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("关闭设备码提示图标")
                }
            }
        }
    }, confirmButton = {
        Button(onClick = onDismissRequest) {
            Text("关闭")
        }
    })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtherUserScreen(
    naviCloneCourseListScreen: () -> Unit,
    naviBack: () -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val snackbarHost = LocalSnackbarHostState.current
    var inputUrl by remember { mutableStateOf("") }
    var selectedUserSettingDialogIndex by remember { mutableStateOf<Int?>(null) }
    var isTagsSettingDialog by remember { mutableStateOf(false) }
    var isFacePhotoDialog by remember { mutableStateOf(false) }
    var isFacePhotoCameraVisible by remember { mutableStateOf(false) }
    var pendingFacePhotoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var facePhotoReturnToUserIndex by remember { mutableStateOf<Int?>(null) }
    var isInputDialog by remember { mutableStateOf(false) }
    var isURLSharedDialog by remember { mutableStateOf(false) }
    val isQRCodeScanPause = remember { mutableStateOf(false) }
    var isQRCodeScanning by remember { mutableStateOf(false) }
    var isQRCodeIllegal by remember { mutableStateOf(false) }
    val isQRCodeParsing = remember { mutableStateOf(false) }
    var importQRCodeOtherUserResult by remember { mutableStateOf<ImportOtherUserResult?>(null) }
    var isLocalSharedEntityReady by remember { mutableStateOf<Boolean?>(null) }
    var qrcodeIllegalText by remember { mutableStateOf("") }
    var importSharedEntity by remember { mutableStateOf<ChaoxingOtherUserSharedEntity?>(null) }
    val facePhotos = remember { mutableStateListOf<ChaoxingFaceRecognitionImage>() }
    val selectedSharedFaceObjectIds = remember { mutableStateListOf<String>() }
    var attachFacePhotos by remember { mutableStateOf(true) }
    var facePhotosExpanded by remember { mutableStateOf(false) }
    var inspectedFacePhotoObjectId by remember { mutableStateOf<String?>(null) }
    val otherUserSessions = remember { mutableStateListOf<ChaoxingOtherUserSession>() }
    var qrCode by remember { mutableStateOf<Bitmap?>(null) }
    val isTooltipShowed = remember { mutableStateOf(false) }
    val isConsistentDeviceCodeTooltipShowed = remember { mutableStateOf(false) }
    var isConsistentDeviceCodeDialogVisible by remember { mutableStateOf(false) }
    var isIgnoreConsistentDeviceCodeComponents by remember { mutableStateOf(false) }
    val tagsEntityList = remember { mutableStateListOf<OtherUserTagType>() }
    val userTagList = remember { mutableStateListOf<MutableState<List<OtherUserTagType>>>() }
    val coroutineScope = rememberCoroutineScope()
    val pageScrollState = rememberScrollState()
    val pageScrollBounds = remember { mutableStateOf(Rect.Zero) }
    var pageAutoScrollJob by remember { mutableStateOf<Job?>(null) }
    var pageAutoScrollDirection by remember { mutableIntStateOf(0) }
    var pageAutoScrollStartedAt by remember { mutableLongStateOf(0L) }
    val pageScrollThreshold = with(LocalDensity.current) { 64.dp.toPx() }
    fun stopPageAutoScroll() {
        pageAutoScrollJob?.cancel()
        pageAutoScrollJob = null
        pageAutoScrollDirection = 0
        pageAutoScrollStartedAt = 0L
    }

    fun scrollPageDuringDrag(pointerY: Float, onScrolled: (Float) -> Unit) {
        val direction = when {
            pointerY < pageScrollBounds.value.top + pageScrollThreshold -> -1
            pointerY > pageScrollBounds.value.bottom - pageScrollThreshold -> 1
            else -> 0
        }
        if (direction == 0) {
            stopPageAutoScroll()
            return
        }
        if (pageAutoScrollDirection == direction && pageAutoScrollJob?.isActive == true) return
        stopPageAutoScroll()
        pageAutoScrollDirection = direction
        pageAutoScrollStartedAt = System.currentTimeMillis()
        pageAutoScrollJob = coroutineScope.launch {
            while (true) {
                val scrollAmount = if (
                    direction < 0 && System.currentTimeMillis() - pageAutoScrollStartedAt >= 1_500
                ) 32f else 16f
                val scrollDelta = pageScrollState.scrollBy(direction * scrollAmount)
                if (scrollDelta == 0f) break
                onScrolled(scrollDelta)
                delay(16.milliseconds)
            }
        }
    }
    LaunchedEffect(Unit) {
        context.chaoxingDataStore.data.first().let { datastore ->
            tagsEntityList.addAll(datastore.tagsLibraryList)
            otherUserSessions.addAll(datastore.otherUsersList.run {
                indexOfFirst { it.phoneNumber == datastore.loginSession.phoneNumber }.let {
                    if (it != -1) drop(it) else this
                }
            })
            userTagList.addAll(buildList {
                otherUserSessions.forEach { session ->
                    add(mutableStateOf(buildList {
                        session.tagsList.forEach { tagId ->
                            tagsEntityList.find { it.id == tagId }?.let { add(it) }
                        }
                    }))
                }
            })
            isTooltipShowed.value = !datastore.learntTooltips.supportCloneOtherUserSession
            isConsistentDeviceCodeTooltipShowed.value =
                !datastore.learntTooltips.supportConsistentDeviceCodeInOtherSession
            isIgnoreConsistentDeviceCodeComponents =
                datastore.preferences.isIgnoreAllConsistentDeviceCodeComponents
            isLocalSharedEntityReady = ChaoxingOtherUserHelper.checkSharedEntity(datastore)
        }
    }
    LaunchedEffect(Unit) {
        context.chaoxingDataStore.data
            .map { datastore ->
                datastore.faceRecognitionConfiguresMap[datastore.loginSession.phoneNumber]
                    ?.imagesList
                    .orEmpty()
                    .take(ChaoxingFaceHelper.MAX_FACE_IMAGES)
            }
            .distinctUntilChanged()
            .collect { images ->
                facePhotos.clear()
                facePhotos.addAll(images)
                selectedSharedFaceObjectIds.removeAll { objectId ->
                    images.none { it.objectId == objectId }
                }
                images.forEach { image ->
                    if (image.objectId !in selectedSharedFaceObjectIds)
                        selectedSharedFaceObjectIds.add(image.objectId)
                }
            }
    }
    var job: Job? = null
    val hapticFeedback = LocalHapticFeedback.current
    BackHandler(isQRCodeScanning) {
        isQRCodeScanning = false
    }
    if (isLocalSharedEntityReady == false) {
        RequireLoginAlertDialog(naviBack) {
            importSharedEntity = it
            isLocalSharedEntityReady = true
        }
    } else if (isLocalSharedEntityReady == true) {
        LaunchedEffect(importSharedEntity, attachFacePhotos, selectedSharedFaceObjectIds.toList()) {
            qrCode = runCatching {
                ChaoxingOtherUserHelper.generateQRCode(
                    context,
                    importSharedEntity,
                    if (attachFacePhotos) selectedSharedFaceObjectIds else emptyList(),
                )
            }.onFailure {
                it.snackbarReport(
                    snackbarHost,
                    coroutineScope,
                    "生成二维码失败",
                    hapticFeedback
                )
            }.getOrNull()
        }
    }

    SideEffect(inspectedFacePhotoObjectId, facePhotos.toList()) {
        if (inspectedFacePhotoObjectId != null &&
            facePhotos.none { it.objectId == inspectedFacePhotoObjectId }
        ) {
            inspectedFacePhotoObjectId = null
        }
    }
    inspectedFacePhotoObjectId?.let { objectId ->
        val photo = facePhotos.firstOrNull { it.objectId == objectId }
        if (photo != null) {
            SnackbarAlertDialog(
                onDismissRequest = { inspectedFacePhotoObjectId = null },
                title = { Text("人脸识别照片") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AsyncImage(
                            model = ChaoxingFaceHelper.getFaceImageFile(context, photo.objectId),
                            contentDescription = "人脸识别照片",
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f),
                        )
                        Text("使用次数: ${photo.useCount}")
                        Text("图片ID: ${photo.objectId}")
                        Text("此前是否人脸识别失败过: ${if (photo.isFailureBefore) "是" else "否"}")
                    }
                },
                confirmButton = {
                    val isPhotoAttached =
                        photo.objectId in selectedSharedFaceObjectIds
                    Button(onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        if (isPhotoAttached)
                            selectedSharedFaceObjectIds.remove(photo.objectId)
                        else
                            selectedSharedFaceObjectIds.add(photo.objectId)
                        inspectedFacePhotoObjectId = null
                    }) {
                        Text(if (isPhotoAttached) "取消附带此张照片" else "附带此张照片")
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        inspectedFacePhotoObjectId = null
                    }) { Text("关闭") }
                },
            )
        }
    }

    if (isInputDialog) {
        SnackbarAlertDialog(onDismissRequest = {
            isInputDialog = false
        }, confirmButton = {
            OutlinedButton(onClick = {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                isInputDialog = false
            }) {
                Text("关闭")
            }
        }, icon = {
            Icon(
                painterResource(R.drawable.ic_text_cursor_input),
                null,
                tint = MaterialTheme.colorScheme.primary
            )
        }, title = {
            Text("通过账号密码的形式添加他人的用户数据")
        }, text = { dialogSnackbarHost ->
            var phoneNumber by remember { mutableStateOf("") }
            val passwordState = rememberTextFieldState()
            Column {
                CommonCardTip(
                    icon = R.drawable.ic_triangle_alert,
                    containerColor = Orange,
                    contentColor = Color.Black,
                    text = "在添加他人账号前请先取得对方同意。"
                )
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("手机号") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                var isPasswordVisible by remember { mutableStateOf(false) }
                OutlinedSecureTextField(
                    state = passwordState,
                    label = { Text("密码") },
                    textObfuscationMode = if (isPasswordVisible) {
                        TextObfuscationMode.Visible
                    } else {
                        TextObfuscationMode.Hidden
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        Row {
                            IconButton(onClick = {
                                val clip =
                                    context.getSystemService(ClipboardManager::class.java)?.primaryClip
                                val result = if (clip != null && clip.itemCount > 0) {
                                    clip.getItemAt(0).text
                                } else {
                                    null
                                }
                                val previousResult = if (clip != null && clip.itemCount > 1) {
                                    clip.getItemAt(1).text
                                } else {
                                    null
                                }
                                if (result.isNullOrEmpty()) {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                                    Toast.makeText(context, "读取剪切板失败", Toast.LENGTH_SHORT)
                                        .show()
                                } else {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                                    val res1 = result.toString()
                                    val res2 = previousResult?.toString()
                                    val phoneRegex = Regex("^\\d{11}$")
                                    val pwdRegex = Regex("^[A-Za-z0-9\\p{Punct}]+$")

                                    if (res2 != null && phoneRegex.matches(res1) && pwdRegex.matches(
                                            res2
                                        )
                                    ) {
                                        phoneNumber = res1
                                        passwordState.setTextAndPlaceCursorAtEnd(res2)
                                    } else if (res2 != null && phoneRegex.matches(res2) && pwdRegex.matches(
                                            res1
                                        )
                                    ) {
                                        phoneNumber = res2
                                        passwordState.setTextAndPlaceCursorAtEnd(res1)
                                    } else {
                                        passwordState.setTextAndPlaceCursorAtEnd(res1)
                                    }
                                    isPasswordVisible = true
                                }
                            }) {
                                Icon(painterResource(R.drawable.ic_clipboard_copy), null)
                            }
                            IconButton(onClick = {
                                isPasswordVisible = !isPasswordVisible
                            }) {
                                Icon(
                                    if (isPasswordVisible) painterResource(R.drawable.ic_eye) else painterResource(
                                        R.drawable.ic_eye_closed
                                    ), null
                                )
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(onClick = {
                    coroutineScope.launch {
                        runCatching {
                            ChaoxingHttpClient.checkSharedEntity(
                                phoneNumber,
                                passwordState.text.toString(),
                                context
                            )
                        }.onFailure {
                            it.snackbarReport(
                                dialogSnackbarHost,
                                coroutineScope,
                                "检查登录失败",
                                hapticFeedback
                            )
                        }.onSuccess { entity ->
                            runCatching {
                                ChaoxingOtherUserHelper.saveOtherUser(
                                    context,
                                    entity
                                )
                            }.onSuccess { result ->
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                                Toast.makeText(context, result.getResultTips(), Toast.LENGTH_SHORT)
                                    .show()
                                when (result.first) {
                                    ChaoxingImportOtherUserResultStatus.SUCCESS -> {
                                        UMengHelper.onAccountOtherUserAddEvent(
                                            context,
                                            result.third
                                        )
                                        otherUserSessions.add(result.third)
                                        userTagList.add(mutableStateOf(emptyList()))
                                    }

                                    ChaoxingImportOtherUserResultStatus.EXISTED_BUT_UPDATE_PASSWORD -> {
                                        val updatedSession = result.third
                                        val index = otherUserSessions.indexOfFirst {
                                            it.phoneNumber == updatedSession.phoneNumber
                                        }
                                        if (index != -1) otherUserSessions[index] = updatedSession
                                    }

                                    ChaoxingImportOtherUserResultStatus.EXISTED_BUT_UPDATE_FACE_IMAGES,
                                    ChaoxingImportOtherUserResultStatus.EXISTED_BUT_UPDATE_DEVICE_INFORMATION -> {
                                        syncUpdatedOtherUserSession(
                                            context,
                                            result,
                                            otherUserSessions
                                        )
                                    }
                                }
                                isInputDialog = false
                            }.onFailure { failure ->
                                failure.snackbarReport(
                                    dialogSnackbarHost,
                                    coroutineScope,
                                    "保存用户失败",
                                    hapticFeedback
                                )
                                isInputDialog = false
                            }
                        }
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("添加") }
            }
        })
    }
    if (isTagsSettingDialog) {
        SnackbarAlertDialog(onDismissRequest = {
            isTagsSettingDialog = false
        }, confirmButton = {
            OutlinedButton(onClick = {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                isTagsSettingDialog = false
            }) { Text("关闭") }
        }, icon = {
            Icon(
                painterResource(R.drawable.ic_tags),
                null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
        }, title = {
            Text("管理标签")
        }, text = { dialogSnackbarHost ->
            val mutex = remember { Mutex() }
            val tagUsageList = remember(isTagsSettingDialog) {
                if (isTagsSettingDialog) {
                    mutableStateListOf<MutableState<List<Int>>>().apply {
                        tagsEntityList.forEach { tag ->
                            add(
                                mutableStateOf(buildList {
                                    otherUserSessions.forEachIndexed { index, session ->
                                        if (session.tagsList.any { tag.id == it })
                                            add(index)
                                    }
                                })
                            )
                        }
                    }
                } else {
                    mutableStateListOf()
                }
            }
            var delectTagIndexForSecondaryConfirm by remember { mutableStateOf<Int?>(null) }
            var modifiedTagIndexForUserSelector by remember { mutableStateOf<Int?>(null) }
            var newTagColor by remember { mutableStateOf<Color?>(null) }
            val newTagNameState = rememberTextFieldState()
            val newTagName by remember { derivedStateOf { newTagNameState.text.toString() } }
            val newTagUserIndexList = remember { mutableListOf<Int>() }
            var isSelectNewTagUserDialog by remember { mutableStateOf(false) }
            var isSelectNewTagColorDialog by remember { mutableStateOf(false) }
            val focusRequester = remember { FocusRequester() }
            val keyboardController = LocalSoftwareKeyboardController.current
            val createTagAction = {
                if (tagsEntityList.any { it.name == newTagName }) {
                    dialogSnackbarHost.displaySnackbar("$newTagName 标签已存在", coroutineScope)
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                } else if (newTagName.isBlank()) {
                    dialogSnackbarHost.displaySnackbar("标签名称不能为空", coroutineScope)
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                } else {
                    val newTagType = OtherUserTagType.newBuilder().apply {
                        setId(Random.nextInt(21_20061215))
                        setColor(newTagColor?.toArgb()?.toLong() ?: TAG_COLOR_UNSPECIFIED)
                        setName(newTagName)
                    }.build()
                    tagsEntityList.add(0, newTagType)
                    tagUsageList.add(0, mutableStateOf(newTagUserIndexList))
                    newTagUserIndexList.forEach {
                        userTagList[it].value = listOf(newTagType) + userTagList[it].value
                    }
                    coroutineScope.launch(Dispatchers.IO) {
                        mutex.withLock {
                            context.chaoxingDataStore.updateData { dataStore ->
                                dataStore.toBuilder().apply {
                                    addTagsLibrary(0, newTagType)
                                    newTagUserIndexList.forEach { index ->
                                        val session = otherUserSessions[index]
                                        val newSession = session.toBuilder().apply {
                                            addTags(newTagType.id)
                                        }.build()
                                        val sessionIndex =
                                            dataStore.otherUsersList.indexOfFirst { it.phoneNumber == session.phoneNumber }
                                        if (sessionIndex != -1) {
                                            setOtherUsers(sessionIndex, newSession)
                                        }
                                    }
                                }.build()
                            }
                            newTagNameState.setTextAndPlaceCursorAtEnd("")
                            newTagColor = null
                            newTagUserIndexList.clear()
                        }
                    }
                }
            }
            if (delectTagIndexForSecondaryConfirm != null) {
                SnackbarAlertDialog(
                    onDismissRequest = {
                        delectTagIndexForSecondaryConfirm = null
                    },
                    confirmButton = {
                        Button(onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            coroutineScope.launch(Dispatchers.IO) {
                                val tagId = tagsEntityList[delectTagIndexForSecondaryConfirm!!].id
                                mutex.withLock {
                                    context.chaoxingDataStore.updateData { dataStore ->
                                        dataStore.toBuilder().apply {
                                            otherUsersList.forEachIndexed { index, session ->
                                                if (session.tagsList.any { it == tagId }) {
                                                    val newTagsList =
                                                        session.tagsList.filter { it != tagId }
                                                    val newSession = session.toBuilder().apply {
                                                        clearTags()
                                                        addAllTags(newTagsList)
                                                    }.build()
                                                    setOtherUsers(index, newSession)
                                                }
                                            }
                                            val tagIndex =
                                                dataStore.tagsLibraryList.indexOfFirst { it.id == tagId }
                                            if (tagIndex != -1) {
                                                removeTagsLibrary(tagIndex)
                                            }
                                        }.build()
                                    }
                                }
                                tagUsageList.removeAt(delectTagIndexForSecondaryConfirm!!)
                                tagsEntityList.removeAt(delectTagIndexForSecondaryConfirm!!)
                                delectTagIndexForSecondaryConfirm = null
                            }
                        }) {
                            Text("删除")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            delectTagIndexForSecondaryConfirm = null
                        }) {
                            Text("取消")
                        }
                    },
                    title = {
                        Text("确认删除标签${tagsEntityList[delectTagIndexForSecondaryConfirm!!].name}？")
                    },
                    text = {
                        Text("删除标签会同样将该标签从所有用户中移除，此操作不可撤销。")
                    },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_delete),
                            null,
                            tint = Color.Red,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                )
            }
            if (modifiedTagIndexForUserSelector != null) {
                val modifiedUserList =
                    remember(modifiedTagIndexForUserSelector) {
                        List(otherUserSessions.size) {
                            mutableStateOf<Boolean?>(
                                null
                            )
                        }
                    }
                var isSavingDatastore by remember { mutableStateOf(false) }
                SnackbarAlertDialog(
                    onDismissRequest = {},
                    properties = DialogProperties(
                        dismissOnBackPress = false
                    ),
                    confirmButton = {
                        Button(onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            coroutineScope.launch(Dispatchers.IO) {
                                isSavingDatastore = true
                                val newTagUsage = mutableListOf<Int>()
                                modifiedUserList.forEachIndexed { index, state ->
                                    if (state.value == null) {
                                        if (tagUsageList[modifiedTagIndexForUserSelector!!].value.any { it == index })
                                            newTagUsage.add(index)
                                        return@forEachIndexed
                                    }
                                    if (state.value == true) {
                                        newTagUsage.add(index)
                                    }
                                    val tagId = tagsEntityList[modifiedTagIndexForUserSelector!!].id
                                    val session = otherUserSessions[index]
                                    val newUserTag = userTagList[index].value.toMutableList()
                                    val newSession = session.toBuilder().apply {
                                        if (state.value!!) {
                                            newUserTag.add(
                                                0,
                                                tagsEntityList[modifiedTagIndexForUserSelector!!]
                                            )
                                            if (session.tagsList.none { it == tagId }) {
                                                addTags(tagsEntityList[modifiedTagIndexForUserSelector!!].id)
                                            }
                                        } else {
                                            newUserTag.remove(tagsEntityList[modifiedTagIndexForUserSelector!!])
                                            val tagIndexInSession =
                                                session.tagsList.indexOfFirst { it == tagId }
                                            if (tagIndexInSession != -1) {
                                                val newTagsList =
                                                    session.tagsList.filter { it != tagId }
                                                clearTags()
                                                addAllTags(newTagsList)
                                            }
                                        }
                                    }.build()
                                    userTagList[index].value = newUserTag
                                    otherUserSessions[index] = newSession
                                    mutex.withLock {
                                        context.chaoxingDataStore.updateData { dataStore ->
                                            val sessionIndex =
                                                dataStore.otherUsersList.indexOfFirst { it.phoneNumber == session.phoneNumber }
                                            dataStore.toBuilder().apply {
                                                if (sessionIndex != -1) {
                                                    setOtherUsers(sessionIndex, newSession)
                                                }
                                            }.build()
                                        }
                                    }
                                }
                                tagUsageList[modifiedTagIndexForUserSelector!!].value = newTagUsage
                                isSavingDatastore = false
                                modifiedTagIndexForUserSelector = null
                            }
                        }, enabled = !isSavingDatastore) {
                            Text(if (isSavingDatastore) "保存中" else "保存")
                        }
                    }, dismissButton = {
                        OutlinedButton(onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            modifiedTagIndexForUserSelector = null
                        }) {
                            Text("不保存退出")
                        }
                    }, title = {
                        if (modifiedTagIndexForUserSelector != null)
                            Text(buildAnnotatedString {
                                append("修改 ")
                                withStyle(SpanStyle(color = tagsEntityList[modifiedTagIndexForUserSelector!!].color.let {
                                    if (it == TAG_COLOR_UNSPECIFIED) LocalContentColor.current
                                    else Color(it)
                                })) {
                                    append(tagsEntityList[modifiedTagIndexForUserSelector!!].name)
                                }
                                append(" 标签的用户")
                            })
                    }, text = {
                        LazyColumn {
                            otherUserSessions.forEachIndexed { index, session ->
                                item {
                                    key(session.phoneNumber) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Checkbox(
                                                modifiedUserList[index].value
                                                    ?: if (modifiedTagIndexForUserSelector != null) tagUsageList[modifiedTagIndexForUserSelector!!].value.any { it == index } else false,
                                                onCheckedChange = {
                                                    modifiedUserList[index].value = it
                                                    hapticFeedback.performHapticFeedback(
                                                        HapticFeedbackType.ContextClick
                                                    )
                                                }
                                            )
                                            Text(
                                                text = buildAnnotatedString {
                                                    append(session.name)
                                                    withStyle(
                                                        SpanStyle(
                                                            color = if (isSystemInDarkTheme()) Color.Gray else Color.DarkGray,
                                                            fontSize = 12.sp
                                                        )
                                                    ) {
                                                        append(" (${session.phoneNumber})")
                                                    }
                                                },
                                                fontSize = 14.sp,
                                                lineHeight = 16.sp,
                                                style = TextStyle.Default.copy(
                                                    lineBreak = LineBreak.Paragraph
                                                ),
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier
                                                    .clickable {
                                                        hapticFeedback.performHapticFeedback(
                                                            HapticFeedbackType.ContextClick
                                                        )
                                                        modifiedUserList[index].value =
                                                            (modifiedUserList[index].value
                                                                ?: tagUsageList[modifiedTagIndexForUserSelector!!].value.any { it == index }).not()
                                                    }
                                                    .fillMaxWidth()
                                                    .padding(0.dp, 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }, icon = {
                        Icon(
                            painterResource(R.drawable.ic_user_round_cog),
                            null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    })
            }
            if (isSelectNewTagColorDialog) {
                var color by remember(newTagColor) { mutableStateOf(newTagColor) }
                SnackbarAlertDialog(onDismissRequest = {
                    isSelectNewTagColorDialog = false
                }, confirmButton = {
                    Button(onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        newTagColor = color
                        isSelectNewTagColorDialog = false
                    }) {
                        Text("保存")
                    }
                }, dismissButton = {
                    OutlinedButton(onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        newTagColor = null
                        isSelectNewTagColorDialog = false
                    }) {
                        Text("恢复默认")
                    }
                }, icon = {
                    Icon(
                        painterResource(R.drawable.ic_palette),
                        null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }, title = {
                    Text("设置标签颜色")
                }, text = {
                    val controller = rememberColorPickerController()
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        HsvColorPicker(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f),
                            controller = controller,
                            onColorChanged = {
                                color = it.color
                            })
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(
                                    color ?: Color.Transparent,
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isSystemInDarkTheme()) Color.White else Color.Black,
                                    RoundedCornerShape(4.dp)
                                )
                        )
                    }

                })
            }
            if (isSelectNewTagUserDialog) {
                SnackbarAlertDialog(onDismissRequest = {
                    isSelectNewTagUserDialog = false
                }, confirmButton = {
                    Button(onClick = {
                        isSelectNewTagUserDialog = false
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                    }) {
                        Text("关闭")
                    }
                }, title = {
                    Text("为新标签选择用户")
                }, icon = {
                    Icon(
                        painterResource(R.drawable.ic_user_round_cog),
                        null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }, text = {
                    LazyColumn(
                        modifier = Modifier.border(
                            1.dp, MaterialTheme.colorScheme.primary,
                            RoundedCornerShape(4.dp)
                        )
                    ) {
                        otherUserSessions.forEachIndexed { index, session ->
                            item {
                                key(session.phoneNumber) {
                                    var isSelected by remember {
                                        mutableStateOf(newTagUserIndexList.contains(index))
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Checkbox(
                                            isSelected, onCheckedChange = {
                                                hapticFeedback.performHapticFeedback(
                                                    HapticFeedbackType.ContextClick
                                                )
                                                isSelected = it
                                                if (it)
                                                    newTagUserIndexList.add(index)
                                                else
                                                    newTagUserIndexList.remove(index)
                                            }
                                        )
                                        Text(
                                            text = buildAnnotatedString {
                                                append(session.name)
                                                withStyle(
                                                    SpanStyle(
                                                        color = Color.Gray,
                                                        fontSize = 12.sp
                                                    )
                                                ) {
                                                    append(" (${session.phoneNumber})")
                                                }
                                            },
                                            fontSize = 14.sp,
                                            lineHeight = 16.sp,
                                            style = TextStyle.Default.copy(
                                                lineBreak = LineBreak.Paragraph
                                            ),
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier
                                                .clickable {
                                                    hapticFeedback.performHapticFeedback(
                                                        HapticFeedbackType.ContextClick
                                                    )
                                                    isSelected = !isSelected
                                                    if (isSelected)
                                                        newTagUserIndexList.add(index)
                                                    else
                                                        newTagUserIndexList.remove(index)
                                                }
                                                .fillMaxWidth()
                                                .padding(0.dp, 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                })
            }
            Column {
                Card(
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        focusRequester.requestFocus()
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column {
                        Text(
                            "创建新标签",
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(10.dp, 6.dp, 10.dp, 0.dp),
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(3.dp, 0.dp)
                        ) {
                            IconButton(onClick = {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                isSelectNewTagColorDialog = true
                            }) {
                                Icon(
                                    painterResource(R.drawable.ic_palette),
                                    null,
                                    tint = if (newTagColor == null) {
                                        if (isSystemInDarkTheme()) Color.LightGray else Color.DarkGray
                                    } else newTagColor!!
                                )
                            }
                            BasicTextField(
                                state = newTagNameState,
                                cursorBrush = SolidColor(if (isSystemInDarkTheme()) Color.White else MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                onKeyboardAction = { createTagAction() },
                                modifier = Modifier
                                    .focusRequester(focusRequester)
                                    .onFocusChanged {
                                        if (it.isFocused) keyboardController?.show()
                                    }
                                    .weight(1f)
                                    .drawBehind {
                                        val strokeWidth = 2.dp.toPx()
                                        val y = size.height + 3.dp.toPx() - strokeWidth / 2
                                        drawLine(
                                            color = Color.Gray,
                                            start = Offset(0f, y),
                                            end = Offset(size.width, y),
                                            strokeWidth = strokeWidth
                                        )
                                    },
                                textStyle = TextStyle(
                                    color = LocalContentColor.current,
                                    lineHeight = 16.sp
                                ),
                                decorator = { innerTextField ->
                                    Box(
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (newTagName.isEmpty()) {
                                            Text(
                                                "新标签名称",
                                                style = LocalTextStyle.current.copy(
                                                    color = LocalContentColor.current.copy(alpha = 0.4f)
                                                )
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                            IconButton(onClick = {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                isSelectNewTagUserDialog = true
                            }) {
                                Icon(painterResource(R.drawable.ic_user_round_cog), null)
                            }
                            IconButton(onClick = {
                                createTagAction()
                            }) {
                                Icon(painterResource(R.drawable.ic_tag_plus_outline), null)
                            }
                        }
                    }
                }
                ReorderableColumn(list = tagsEntityList.toList(), onMove = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                }, onSettle = { from, to ->
                    tagUsageList.add(to, tagUsageList.removeAt(from))
                    tagsEntityList.add(to, tagsEntityList.removeAt(from))
                    coroutineScope.launch(Dispatchers.IO) {
                        mutex.withLock {
                            context.chaoxingDataStore.updateData { datastore ->
                                datastore.toBuilder().apply {
                                    val sortedValue = getTagsLibrary(from)
                                    removeTagsLibrary(from)
                                    addTagsLibrary(to, sortedValue)
                                }.build()
                            }
                        }
                        dialogSnackbarHost.currentSnackbarData?.dismiss()
                        dialogSnackbarHost.showSnackbar("新顺序已保存", withDismissAction = true)
                    }
                }) { index, tagEntity, _ ->
                    key(tagEntity.id) {
                        ReorderableItem {
                            val interactionSource = remember { MutableInteractionSource() }
                            Card(
                                onClick = {},
                                interactionSource = interactionSource,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(0.dp, 4.dp),
                                shape = RoundedCornerShape(8.dp),
                                elevation = CardDefaults.cardElevation(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(3.dp)
                                ) {
                                    Icon(
                                        painterResource(R.drawable.ic_tag_outline),
                                        null,
                                        tint = if (tagEntity.color == TAG_COLOR_UNSPECIFIED) {
                                            if (isSystemInDarkTheme()) Color.LightGray else Color.DarkGray
                                        } else Color(
                                            tagEntity.color
                                        ),
                                        modifier = Modifier.padding(3.dp, 0.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tagEntity.name)
                                        val usageText by remember(index) {
                                            derivedStateOf {
                                                buildAnnotatedString {
                                                    tagUsageList.getOrNull(index)?.value?.let {
                                                        if (it.isEmpty()) withStyle(
                                                            SpanStyle(
                                                                fontStyle = FontStyle.Italic
                                                            )
                                                        ) {
                                                            append("未被使用")
                                                        }
                                                        else
                                                            it.forEachIndexed { index, userIndex ->
                                                                append(otherUserSessions[userIndex].name)
                                                                if (index != it.size - 1) append(", ")
                                                            }
                                                    }
                                                }
                                            }
                                        }
                                        Text(
                                            usageText,
                                            fontSize = 12.sp,
                                            lineHeight = 14.sp,
                                            color = if (isSystemInDarkTheme()) Color.Gray else Color.DarkGray
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            modifiedTagIndexForUserSelector = index
                                        }) {
                                            Icon(
                                                painterResource(R.drawable.ic_user_round_cog),
                                                null
                                            )
                                        }
                                        IconButton(onClick = {
                                            delectTagIndexForSecondaryConfirm = index
                                        }) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_delete),
                                                contentDescription = "Delete",
                                                tint = Color(0xFFF1441D)
                                            )
                                        }
                                        IconButton(
                                            modifier = Modifier.draggableHandle(
                                                interactionSource = interactionSource,
                                                onDragStarted = {
                                                    hapticFeedback.performHapticFeedback(
                                                        HapticFeedbackType.GestureThresholdActivate
                                                    )
                                                }, onDragStopped = {
                                                    hapticFeedback.performHapticFeedback(
                                                        HapticFeedbackType.GestureEnd
                                                    )
                                                }
                                            ), onClick = {}) {
                                            Icon(
                                                painterResource(R.drawable.ic_drag_handle_rounded),
                                                "",
                                                tint = Color.Gray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        })
    }
    var repairSessionIndex by remember { mutableStateOf<Int?>(null) }
    if (repairSessionIndex != null) {
        SnackbarAlertDialog(onDismissRequest = {
            repairSessionIndex = null
        }, title = {
            Text("修复用户 ${otherUserSessions[repairSessionIndex!!].name} 的登录状态")
        }, icon = {
            Icon(
                painterResource(R.drawable.ic_wrench),
                null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
        }, text = { dialogSnackbarHost ->
            Column {
                Text("在最近一次的签到过程中检测到用户 ${otherUserSessions[repairSessionIndex!!].name} 的登录状态异常，重新登录后可修复此问题。")
                val passwordState = rememberTextFieldState()
                OutlinedTextField(
                    value = otherUserSessions[repairSessionIndex!!].phoneNumber,
                    onValueChange = { },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false,
                    label = { Text("手机号") }
                )
                var isPasswordVisible by remember { mutableStateOf(false) }
                var errorMessage by remember { mutableStateOf("") }
                OutlinedSecureTextField(
                    state = passwordState,
                    label = { Text("密码") },
                    textObfuscationMode = if (isPasswordVisible) {
                        TextObfuscationMode.Visible
                    } else {
                        TextObfuscationMode.Hidden
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        Row {
                            IconButton(onClick = {
                                val clip =
                                    context.getSystemService(ClipboardManager::class.java)?.primaryClip
                                val result = if (clip != null && clip.itemCount > 0) {
                                    clip.getItemAt(0).text
                                } else {
                                    null
                                }
                                if (result.isNullOrEmpty()) {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                                    Toast.makeText(context, "读取剪切板失败", Toast.LENGTH_SHORT)
                                        .show()
                                } else {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                                    passwordState.setTextAndPlaceCursorAtEnd(result.toString())
                                    isPasswordVisible = true
                                }
                            }) {
                                Icon(painterResource(R.drawable.ic_clipboard_copy), null)
                            }
                            IconButton(onClick = {
                                isPasswordVisible = !isPasswordVisible
                            }) {
                                Icon(
                                    if (isPasswordVisible) painterResource(R.drawable.ic_eye) else painterResource(
                                        R.drawable.ic_eye_closed
                                    ), null
                                )
                            }
                        }
                    }
                )
                if (errorMessage.isNotBlank())
                    Text(
                        errorMessage,
                        color = Color(0xFFF1441D),
                        modifier = Modifier.padding(0.dp, 4.dp)
                    )
                Button(onClick = {
                    coroutineScope.launch {
                        val sessionIndex = repairSessionIndex ?: return@launch
                        val sessionToRepair = otherUserSessions[sessionIndex]
                        val result = withContext(Dispatchers.IO) {
                            runCatching {
                                ChaoxingOtherUserHelper.repairOtherUserSession(
                                    context,
                                    sessionToRepair,
                                    passwordState.text.toString()
                                )
                            }
                        }
                        result.onSuccess { repairedSession ->
                            otherUserSessions[sessionIndex] = repairedSession
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                            dialogSnackbarHost.displaySnackbar(
                                "用户 ${repairedSession.name} 已成功修复",
                                coroutineScope
                            )
                            repairSessionIndex = null
                        }.onFailure {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                            it.sentryReport()
                            errorMessage = "登录失败：" +
                                    (it.getThisOrCauseNetworkExceptionMessage()
                                        ?: it.message
                                        ?: "未知错误")
                        }
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("重新登录") }
            }
        }, confirmButton = {
            Button(onClick = {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                repairSessionIndex = null
            }) {
                Text("关闭")
            }
        })
    }
    if (selectedUserSettingDialogIndex != null) {
        val settingsPhoneNumber = otherUserSessions[selectedUserSettingDialogIndex!!].phoneNumber
        var settingsClient by remember(settingsPhoneNumber) {
            mutableStateOf<ChaoxingHttpClient?>(
                null
            )
        }
        var selectedFid by remember(settingsPhoneNumber) { mutableStateOf<Int?>(null) }
        var isSchoolSectionExpanded by remember(settingsPhoneNumber) { mutableStateOf(false) }
        var isSchoolExpanded by remember(settingsPhoneNumber) { mutableStateOf(false) }
        var isLoadingSchools by remember(settingsPhoneNumber) { mutableStateOf(false) }
        var schoolLoadAttempt by remember(settingsPhoneNumber) { mutableIntStateOf(0) }
        var isTagsSectionExpanded by remember(settingsPhoneNumber) { mutableStateOf(false) }
        var isFacePhotoSectionExpanded by remember(settingsPhoneNumber) { mutableStateOf(false) }
        var isShareOtherUserExpanded by remember(settingsPhoneNumber) { mutableStateOf(false) }
        var shareOtherUserQrCode by remember(settingsPhoneNumber) { mutableStateOf<Bitmap?>(null) }
        var isSettingsDeviceCodeDialogVisible by remember(settingsPhoneNumber) {
            mutableStateOf(false)
        }
        val settingsLazyListState = rememberLazyListState()
        val modifiedTagIndexList = remember(selectedUserSettingDialogIndex) {
            List(tagsEntityList.size) {
                mutableStateOf(userTagList[selectedUserSettingDialogIndex!!].value.any { tagEntity ->
                    tagEntity.id == tagsEntityList[it].id
                })
            }
        }
        var requestedDeleteUserIndex by remember { mutableStateOf<Int?>(null) }
        if (requestedDeleteUserIndex != null) {
            SnackbarAlertDialog(
                onDismissRequest = {
                    requestedDeleteUserIndex = null
                },
                icon = {
                    Icon(
                        painterResource(R.drawable.ic_delete),
                        null,
                        tint = Color.Red,
                        modifier = Modifier.size(40.dp)
                    )
                },
                title = {
                    Text("删除用户")
                },
                text = {
                    Text("确定要删除此用户吗？此操作不可撤销。")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val index = requestedDeleteUserIndex!!
                            coroutineScope.launch {
                                withContext(Dispatchers.IO) {
                                    context.chaoxingDataStore.updateData { datastore ->
                                        datastore.toBuilder()
                                            .apply {
                                                removeOtherUsers(index)
                                            }
                                            .build()
                                    }
                                }
                            }
                            otherUserSessions.removeAt(index)
                            userTagList.removeAt(index)
                            hapticFeedback.performHapticFeedback(
                                HapticFeedbackType.ContextClick
                            )
                            requestedDeleteUserIndex = null
                            selectedUserSettingDialogIndex = null
                        }
                    ) {
                        Text("删除")
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(
                                HapticFeedbackType.ContextClick
                            )
                            requestedDeleteUserIndex = null
                        }
                    ) {
                        Text("取消")
                    }
                }
            )
        }
        var isSavingDatastore by remember { mutableStateOf(false) }
        SnackbarAlertDialog(
            onDismissRequest = {
                if (!isSavingDatastore) selectedUserSettingDialogIndex = null
            },
            icon = {
                Icon(
                    painterResource(R.drawable.ic_user_round_pen),
                    null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
            }, confirmButton = {
                val dialogSnackbarHost = LocalSnackbarHostState.current
                Button(onClick = {
                    if (isSavingDatastore) return@Button
                    isSavingDatastore = true
                    isSchoolExpanded = false
                    val client = settingsClient
                    val fidToSave = selectedFid
                    val newTagList = modifiedTagIndexList.mapIndexedNotNull { index, state ->
                        tagsEntityList[index].id.takeIf { state.value }
                    }
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                    coroutineScope.launch {
                        val result = runCatching {
                            if (client != null && fidToSave != null && client.configuredFid != fidToSave) {
                                client.updateConfiguredFid(context, fidToSave)
                            }
                            context.chaoxingDataStore.updateData { dataStore ->
                                val index = dataStore.otherUsersList.indexOfFirst {
                                    it.phoneNumber == settingsPhoneNumber
                                }
                                checkPredictable(index >= 0) { "未找到当前账号的登录会话" }
                                dataStore.toBuilder().setOtherUsers(
                                    index,
                                    dataStore.getOtherUsers(index).toBuilder()
                                        .clearTags().addAllTags(newTagList)
                                ).build()
                            }
                        }
                        isSavingDatastore = false
                        result.onSuccess { dataStore ->
                            val index = otherUserSessions.indexOfFirst {
                                it.phoneNumber == settingsPhoneNumber
                            }
                            if (index >= 0) {
                                otherUserSessions[index] = dataStore.otherUsersList.first {
                                    it.phoneNumber == settingsPhoneNumber
                                }
                                userTagList[index].value = newTagList.map { tagId ->
                                    tagsEntityList.first { it.id == tagId }
                                }
                            }
                            selectedUserSettingDialogIndex = null
                        }.onFailure {
                            it.snackbarReport(
                                dialogSnackbarHost,
                                coroutineScope,
                                "保存用户设置失败",
                                hapticFeedback
                            )
                        }
                    }
                }, enabled = !isSavingDatastore) {
                    Text(if (isSavingDatastore) "保存中" else "保存")
                }
            }, dismissButton = {
                Button(
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        requestedDeleteUserIndex = selectedUserSettingDialogIndex
                    },
                    enabled = !isSavingDatastore,
                    colors = ButtonDefaults.buttonColors(Color(0xFFF1441D))
                ) {
                    Text("删除用户", color = Color.White)
                }
            }, title = {
                if (selectedUserSettingDialogIndex != null)
                    Text("设置${otherUserSessions[selectedUserSettingDialogIndex!!].name}用户")
            }, text = { dialogSnackbarHost ->
                LaunchedEffect(settingsPhoneNumber, isSchoolSectionExpanded, schoolLoadAttempt) {
                    if (!isSchoolSectionExpanded || settingsClient != null) return@LaunchedEffect
                    isLoadingSchools = true
                    val result = runCatching {
                        ChaoxingHttpRequesterPool.initialize(context.chaoxingDataStore.data.first().otherUsersList)
                        ChaoxingHttpRequesterPool.getRequester(context, settingsPhoneNumber)
                            .toChaoxingHttpClient(context)
                    }
                    isLoadingSchools = false
                    result.onSuccess {
                        settingsClient = it
                        selectedFid = it.configuredFid
                    }.onFailure {
                        it.snackbarReport(
                            dialogSnackbarHost,
                            coroutineScope,
                            "加载学校单位失败",
                            hapticFeedback
                        )
                    }
                }
                LaunchedEffect(settingsPhoneNumber, isShareOtherUserExpanded) {
                    if (!isShareOtherUserExpanded) return@LaunchedEffect
                    if (shareOtherUserQrCode != null) return@LaunchedEffect
                    val sessionIndex = selectedUserSettingDialogIndex ?: return@LaunchedEffect
                    val session = otherUserSessions.getOrNull(sessionIndex) ?: return@LaunchedEffect
                    shareOtherUserQrCode = runCatching {
                        ChaoxingOtherUserHelper.generateQRCode(
                            context,
                            ChaoxingOtherUserSharedEntity(
                                session.phoneNumber,
                                session.password,
                                session.name
                            ),
                            emptyList()
                        )
                    }.onFailure {
                        it.snackbarReport(
                            dialogSnackbarHost,
                            coroutineScope,
                            "生成二维码失败",
                            hapticFeedback
                        )
                    }.getOrNull()
                }
                Column {
                    LazyColumn(state = settingsLazyListState) {
                        item {
                            val session = otherUserSessions[selectedUserSettingDialogIndex!!]
                            val isDeviceCodeConsistent = session.isNotRandomizedDeviceCode
                            val isDeviceCodeDuplicated = session.isDeviceCodeDuplicatedSignBefore
                            val isDeviceInformationOutdated =
                                session.isNotRandomizedDeviceCode && !session.isEnhancedDeviceInformation
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    painterResource(
                                        if (isDeviceCodeDuplicated) R.drawable.ic_tablet_smartphone_warning
                                        else if (isDeviceInformationOutdated) R.drawable.ic_tablet_smartphone_info
                                        else if (isDeviceCodeConsistent) R.drawable.ic_tablet_smartphone_check
                                        else R.drawable.ic_tablet_smartphone_x
                                    ),
                                    contentDescription = null,
                                    tint = when {
                                        isDeviceCodeDuplicated -> Color(0xFFFF9800)
                                        isDeviceInformationOutdated -> Color(0xFFC08EAF)
                                        isDeviceCodeConsistent -> Color(0xFF4CAF50)
                                        else -> Color(0xFFFF9800)
                                    },
                                    modifier = Modifier
                                        .size(28.dp)
                                        .padding(end = 3.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    when {
                                        isDeviceCodeDuplicated -> "此用户之前设置了设备码，但签到时仍然出现了同一个设备码重复签到的情况，为避免后续签到失败，已回退此用户的设备码为随机设备码。"
                                        isDeviceInformationOutdated -> "在随地大小签版本更新后，支持同步了更多的设备信息，需要重新导入此用户以更新。"
                                        isDeviceCodeConsistent -> "此用户已设置统一的设备码。"
                                        else -> "此用户还没有设置统一的设备码，可能签到时在老师端会显示\"更改了签到设备\"。"
                                    },
                                    fontSize = 13.sp,
                                    lineHeight = 17.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        hapticFeedback.performHapticFeedback(
                                            HapticFeedbackType.ContextClick
                                        )
                                        isSettingsDeviceCodeDialogVisible = true
                                    }, modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        painterResource(R.drawable.ic_circle_question_mark),
                                        contentDescription = "设备码说明",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            HorizontalDivider(modifier = Modifier.padding(top = 6.dp))
                        }
                        item {
                            CollapsibleSettingsSection(
                                title = "修改用户标签",
                                expanded = isTagsSectionExpanded,
                                enabled = !isSavingDatastore,
                                onToggle = {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    isTagsSectionExpanded = !isTagsSectionExpanded
                                }
                            ) {
                                if (tagsEntityList.isEmpty()) {
                                    Text(
                                        "暂无可用标签，设置用户标签前请先创建标签。",
                                        fontStyle = FontStyle.Italic,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(6.dp)
                                    )
                                } else
                                    tagsEntityList.forEachIndexed { index, tagEntity ->
                                        key(tagEntity.id) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(3.dp, 0.dp)
                                            ) {
                                                Checkbox(
                                                    checked = modifiedTagIndexList[index].value,
                                                    onCheckedChange = {
                                                        modifiedTagIndexList[index].value = it
                                                    })
                                                Icon(
                                                    painterResource(R.drawable.ic_tag),
                                                    null,
                                                    tint = if (tagEntity.color == TAG_COLOR_UNSPECIFIED)
                                                        if (isSystemInDarkTheme()) Color.LightGray else Color.DarkGray
                                                    else Color(tagEntity.color),
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .padding(0.dp, 2.dp)
                                                        .clickable {
                                                            modifiedTagIndexList[index].value =
                                                                !modifiedTagIndexList[index].value
                                                        }
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    tagEntity.name, modifier = Modifier
                                                        .clickable {
                                                            modifiedTagIndexList[index].value =
                                                                !modifiedTagIndexList[index].value
                                                        }
                                                        .fillMaxWidth())
                                            }
                                        }
                                    }
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            CollapsibleSettingsSection(
                                title = "设置用户人脸识别照片",
                                expanded = isFacePhotoSectionExpanded,
                                enabled = !isSavingDatastore,
                                onToggle = {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    isFacePhotoSectionExpanded = !isFacePhotoSectionExpanded
                                }
                            ) {
                                FacePhotoControlComponent(
                                    phoneNumber = settingsPhoneNumber,
                                    onStartCamera = {
                                        if (!isSavingDatastore) {
                                            facePhotoReturnToUserIndex =
                                                selectedUserSettingDialogIndex
                                            selectedUserSettingDialogIndex = null
                                            isFacePhotoCameraVisible = true
                                        }
                                    },
                                    pendingCapturedBitmap = pendingFacePhotoBitmap,
                                    onPendingCapturedBitmapHandled = {
                                        pendingFacePhotoBitmap = null
                                    },
                                )
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            CollapsibleSettingsSection(
                                title = "设置用户学校机构",
                                expanded = isSchoolSectionExpanded,
                                enabled = !isSavingDatastore,
                                onToggle = {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    isSchoolSectionExpanded = !isSchoolSectionExpanded
                                    if (!isSchoolSectionExpanded) isSchoolExpanded = false
                                }
                            ) {
                                Text("学校单位", fontWeight = FontWeight.Bold)
                                val schools = settingsClient?.userEntity?.fidList.orEmpty()
                                ExposedDropdownMenuBox(
                                    expanded = isSchoolExpanded,
                                    onExpandedChange = {
                                        if (!isSavingDatastore && schools.isNotEmpty())
                                            isSchoolExpanded = it
                                    }
                                ) {
                                    OutlinedTextField(
                                        value = schools.firstOrNull { it.first == selectedFid }?.second
                                            ?: if (isLoadingSchools) "正在加载学校单位…" else "未能加载学校单位",
                                        onValueChange = {},
                                        readOnly = true,
                                        enabled = !isSavingDatastore && schools.isNotEmpty(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(
                                                ExposedDropdownMenuAnchorType.PrimaryNotEditable
                                            ),
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(
                                                isSchoolExpanded
                                            )
                                        },
                                        supportingText = if (isDevelopedMode && selectedFid != null) {
                                            {
                                                Text(
                                                    "fid=$selectedFid",
                                                    color = Color.Gray,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        } else null
                                    )
                                    ExposedDropdownMenu(
                                        expanded = isSchoolExpanded,
                                        onDismissRequest = { isSchoolExpanded = false }
                                    ) {
                                        schools.forEach { (fid, name) ->
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Text(name)
                                                        if (isDevelopedMode) {
                                                            Text(
                                                                "fid=$fid",
                                                                color = Color.Gray,
                                                                fontSize = 11.sp
                                                            )
                                                        }
                                                    }
                                                },
                                                onClick = {
                                                    selectedFid = fid
                                                    isSchoolExpanded = false
                                                },
                                                enabled = !isSavingDatastore,
                                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                                            )
                                        }
                                    }
                                }
                                if (!isLoadingSchools && settingsClient == null) {
                                    TextButton(
                                        onClick = { schoolLoadAttempt++ },
                                        enabled = !isSavingDatastore
                                    ) {
                                        Text("重新加载学校单位")
                                    }
                                }
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            CollapsibleSettingsSection(
                                title = "分享此代签用户",
                                expanded = isShareOtherUserExpanded,
                                enabled = !isSavingDatastore,
                                onToggle = {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    isShareOtherUserExpanded = !isShareOtherUserExpanded
                                }
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                            .border(
                                                BorderStroke(
                                                    2.dp,
                                                    MaterialTheme.colorScheme.primary
                                                ),
                                                shape = RoundedCornerShape(9.dp)
                                            )
                                            .padding(9.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Crossfade(shareOtherUserQrCode) { v ->
                                            if (v != null) {
                                                Image(
                                                    bitmap = v.asImageBitmap(),
                                                    contentDescription = "QR Code",
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "使用其他设备打开随地大小签扫描二维码以添加该代签用户",
                                        fontSize = 12.sp,
                                        lineHeight = 14.sp,
                                        textAlign = TextAlign.Center,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }
            })
        if (isSettingsDeviceCodeDialogVisible) {
            ConsistentDeviceCodeHelpDialog(
                isIgnoreAllConsistentDeviceCodeComponents = isIgnoreConsistentDeviceCodeComponents,
                onIgnoreAllConsistentDeviceCodeComponentsChange = { checked ->
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                    isIgnoreConsistentDeviceCodeComponents = checked
                    coroutineScope.launch(Dispatchers.IO) {
                        context.chaoxingDataStore.updateData {
                            it.toBuilder()
                                .setPreferences(
                                    it.preferences.toBuilder()
                                        .setIsIgnoreAllConsistentDeviceCodeComponents(checked)
                                        .build()
                                ).build()
                        }
                    }
                },
                onDismissRequest = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                    isSettingsDeviceCodeDialogVisible = false
                }
            )
        }
    }
    if (isURLSharedDialog) {
        SnackbarAlertDialog(onDismissRequest = {
            isURLSharedDialog = false
        }, confirmButton = {
            OutlinedButton(onClick = {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                isURLSharedDialog = false
            }) { Text("关闭") }
        }, title = {
            Text("通过文本链接的形式分享自己的用户数据")
        }, icon = {
            Icon(
                painterResource(R.drawable.ic_link),
                null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
        }, text = { dialogSnackbarHost ->
            Column {
                Text("对方将链接从浏览器打开即可导入你的用户数据（对方需更新到1.5版本及以上），或将链接粘贴到以下输入框中：")
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(inputUrl, onValueChange = {
                    inputUrl = it
                }, label = {
                    Text("链接")
                }, singleLine = true)
                Spacer(modifier = Modifier.height(6.dp))
                Row {
                    IconButton(onClick = {
                        val result =
                            context.getSystemService(ClipboardManager::class.java)?.primaryClip?.getItemAt(
                                0
                            )?.text
                        if (result.isNullOrEmpty()) {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                            Toast.makeText(context, "读取剪切板失败", Toast.LENGTH_SHORT).show()
                        } else {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                            inputUrl = result.toString()
                        }
                    }) {
                        Icon(painterResource(R.drawable.ic_clipboard_copy), null)
                    }
                    FilledTonalButton(onClick = {
                        if (inputUrl.isNotBlank()) {
                            val url =
                                Regex("""https?://[^\s，。、]+""").find(inputUrl)?.value?.toHttpUrlOrNull()
                            if (url == null) {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                                Toast.makeText(context, "链接格式错误", Toast.LENGTH_SHORT).show()
                                return@FilledTonalButton
                            }
                            val phone = url.queryParameter("phone")
                            val pwd = url.queryParameter("pwd")
                            val name = url.queryParameter("name")
                            val faceObjectIds = url.queryParameter("face")
                                ?.split(',')
                                ?.filter { it.isNotBlank() }
                                ?.distinct()
                                .orEmpty()
                            val deviceCode =
                                url.queryParameter("dc")?.takeIf { it.isNotEmpty() }
                            val uniqueId =
                                url.queryParameter("uid")?.takeIf { it.isNotEmpty() }
                            val deviceModel =
                                url.queryParameter("dm")?.takeIf { it.isNotEmpty() }
                            if (phone == null || pwd == null || name == null) {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                                Toast.makeText(context, "链接格式错误", Toast.LENGTH_SHORT).show()
                                return@FilledTonalButton
                            }
                            coroutineScope.launch {
                                runCatching {
                                    ChaoxingOtherUserHelper.saveOtherUser(
                                        context,
                                        ChaoxingOtherUserSharedEntity(
                                            phone,
                                            pwd,
                                            name,
                                            faceObjectIds,
                                            deviceCode,
                                            uniqueId,
                                            deviceModel,
                                        )
                                    )
                                }.onSuccess { result ->
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                                    Toast.makeText(
                                        context,
                                        result.getResultTips(),
                                        Toast.LENGTH_SHORT
                                    )
                                        .show()
                                    when (result.first) {
                                        ChaoxingImportOtherUserResultStatus.SUCCESS -> {
                                            UMengHelper.onAccountOtherUserAddEvent(
                                                context,
                                                result.third
                                            )
                                            otherUserSessions.add(result.third)
                                            userTagList.add(mutableStateOf(emptyList()))
                                        }

                                        ChaoxingImportOtherUserResultStatus.EXISTED_BUT_UPDATE_PASSWORD -> {
                                            val updatedSession = result.third
                                            val index = otherUserSessions.indexOfFirst {
                                                it.phoneNumber == updatedSession.phoneNumber
                                            }
                                            if (index != -1) otherUserSessions[index] =
                                                updatedSession
                                        }

                                        ChaoxingImportOtherUserResultStatus.EXISTED_BUT_UPDATE_FACE_IMAGES,
                                        ChaoxingImportOtherUserResultStatus.EXISTED_BUT_UPDATE_DEVICE_INFORMATION ->
                                            syncUpdatedOtherUserSession(
                                                context,
                                                result,
                                                otherUserSessions
                                            )
                                    }
                                    isURLSharedDialog = false
                                }.onFailure { failure ->
                                    failure.snackbarReport(
                                        dialogSnackbarHost,
                                        coroutineScope,
                                        "导入失败",
                                        hapticFeedback
                                    )
                                    isURLSharedDialog = false
                                }
                            }
                        } else {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                            Toast.makeText(context, "链接不能为空", Toast.LENGTH_SHORT).show()
                        }
                    }, modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_user_round_plus),
                                contentDescription = "Add User"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("从链接导入用户", fontSize = 16.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Button(onClick = {
                    coroutineScope.launch {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        context.startActivity(Intent.createChooser(Intent().apply {
                            action = Intent.ACTION_SEND
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "${ChaoxingHttpClient.instance!!.name} 的用户数据链接：${
                                    ChaoxingOtherUserHelper.getSharedUrl(
                                        context,
                                        importSharedEntity,
                                        if (attachFacePhotos) selectedSharedFaceObjectIds else emptyList(),
                                    )
                                }，点击链接下载随地大小签或复制文本打开软件即可将此账号添加并为他代签。"
                            )
                            putExtra(
                                Intent.EXTRA_TITLE,
                                "${ChaoxingHttpClient.instance!!.name} 的用户数据链接"
                            )
                        }, "分享自己的链接给他人"))
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_share),
                            contentDescription = "Add User"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("分享自己的链接给他人", fontSize = 16.sp)
                    }
                }

            }
        })
    }
    Box(
        modifier = Modifier
            .zIndex(0f)
            .fillMaxSize()
            .onGloballyPositioned { pageScrollBounds.value = it.boundsInRoot() }
    ) {
        Column(
            modifier = Modifier
                .padding(8.dp, 0.dp)
                .verticalScroll(pageScrollState)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val qrcodeSize = remember { ChaoxingOtherUserHelper.getQRCodeDpSize(context) }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .border(
                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(9.dp)
                    )
                    .size(qrcodeSize + 18.dp, qrcodeSize + 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Crossfade(qrCode) { v ->
                    if (v != null) {
                        Image(bitmap = v.asImageBitmap(), contentDescription = "QR Code")
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                buildAnnotatedString {
                    append("使用其他设备打开 ")
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline
                        )
                    ) {
                        append("随地大小签")
                    }
                    append(" 扫描二维码\n以将你的账号添加到其他设备中")
                },
                fontSize = 12.sp,
                lineHeight = 14.sp,
                textAlign = TextAlign.Center,
                color = Color.Gray
            )
            var isFaceLoadImagesTipsDialog by remember { mutableStateOf(false) }
            if (isFaceLoadImagesTipsDialog) {
                AlertDialog(
                    onDismissRequest = { isFaceLoadImagesTipsDialog = false },
                    title = { Text("新版本的功能") },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_sparkles),
                            null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                    },
                    text = {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            Text(buildAnnotatedString {
                                append("▪ 在1.17.0的新版本里，你可以拍摄或上传自己的人脸识别照片，并通过支持的方式（二维码或链接形式均支持，账密方式暂不支持自动添加）把你的账户信息附带着你的人脸识别照片分享给其他使用随地大小签的用户，这样对方就可以在他的设备为你代签有人脸认证的签到了！\n")
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                    append("▪ 注意：如果勾选此选项，则代表你的人脸识别照片会被分享给对方，对方可以看见你分享的所有人脸识别照片，并且无法远程删除。")
                                }
                                append("\n▪ 若你不想分享某张人脸识别照片，点击【展开人脸识别照片】后选择不想分享的照片，在对话框点击【取消附带此张照片】即可。随地大小签推荐用户分享尽可能多的照片以避免被服务器判断为异常请求。")
                                append("\n▪ 如果你没有分享你的人脸识别照片给对方，随地大小签可以选择调取你在学习通服务器设置的第一张人脸识别照片信息作为模板，进行风格化处理后作为你的签到人脸识别照片。对方不会看见你的这张照片。")
                                append("\n▪ 所有的人脸识别照片都会存储到本地，并上传到学习通服务器上以进行签到操作，但随地大小签并不会收集你的照片信息。")
                            })
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            isFaceLoadImagesTipsDialog = false
                        }) {
                            Text("确定")
                        }
                    }
                )
            }

            if (facePhotos.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = attachFacePhotos,
                            onCheckedChange = {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                attachFacePhotos = it
                                if (it) {
                                    selectedSharedFaceObjectIds.clear()
                                    selectedSharedFaceObjectIds.addAll(
                                        facePhotos.map { photo -> photo.objectId }
                                    )
                                }
                            },
                        )
                        Text(
                            buildAnnotatedString {
                                append("同时附带你的人脸识别照片供其他人代签使用，")
                                withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                                    append("对方会收到以下照片")
                                }
                                append("。")
                            },
                            modifier = Modifier
                                .clickable(role = Role.Button) {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    attachFacePhotos = !attachFacePhotos
                                    if (attachFacePhotos) {
                                        selectedSharedFaceObjectIds.clear()
                                        selectedSharedFaceObjectIds.addAll(
                                            facePhotos.map { photo -> photo.objectId }
                                        )
                                    }
                                }
                                .weight(1f),
                            fontSize = 13.sp,
                            lineHeight = 17.sp,
                        )
                        IconButton(onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            isFaceLoadImagesTipsDialog = true
                        }) {
                            Icon(
                                painterResource(R.drawable.ic_circle_question_mark),
                                null,
                                tint = Color.Gray,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    TextButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            facePhotosExpanded = !facePhotosExpanded
                        },
                        modifier = Modifier
                            .padding(start = 36.dp)
                            .height(20.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                    ) {
                        Text(
                            if (facePhotosExpanded) "收起人脸识别照片" else "展开人脸识别照片",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    AnimatedVisibility(visible = facePhotosExpanded) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 48.dp, top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val selectedSharedFaceObjectIdSet by remember {
                                derivedStateOf { selectedSharedFaceObjectIds.toSet() }
                            }
                            facePhotos.forEach { photo ->
                                val isAttached =
                                    attachFacePhotos && photo.objectId in selectedSharedFaceObjectIdSet
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(
                                            BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            RoundedCornerShape(8.dp),
                                        )
                                        .clickable {
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                            inspectedFacePhotoObjectId = photo.objectId
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    val blurRadius by animateDpAsState(
                                        if (!isAttached) 6.dp else 0.dp,
                                        animationSpec = tween(200, easing = LinearOutSlowInEasing)
                                    )
                                    AsyncImage(
                                        model = remember(photo) {
                                            ChaoxingFaceHelper.getFaceImageFile(
                                                context,
                                                photo.objectId
                                            )
                                        },
                                        contentDescription = "人脸识别照片",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .blur(blurRadius),
                                        contentScale = ContentScale.Crop
                                    )
                                    this@Row.AnimatedVisibility(
                                        !isAttached,
                                        enter = scaleIn(
                                            tween(200, easing = LinearOutSlowInEasing),
                                            initialScale = 0.5f
                                        ) + fadeIn(tween(200)),
                                        exit = scaleOut(
                                            tween(200, easing = LinearOutSlowInEasing),
                                            targetScale = 0.5f
                                        ) + fadeOut(tween(200))
                                    ) {
                                        Icon(
                                            painterResource(R.drawable.ic_x),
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
            Spacer(modifier = Modifier.height(8.dp))
            NewFeatureTipsCard(
                isConsistentDeviceCodeTooltipShowed,
                tipsText = "现在支持给代签用户绑定统一的设备码，在绑定后进行代签时教师端不会被学习通检测出\"更换了签到设备\"。",
                modifier = Modifier.padding(6.dp, 0.dp),
                isAnimated = false,
                trailingAction = {
                    IconButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            isConsistentDeviceCodeDialogVisible = true
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_circle_question_mark),
                            contentDescription = "设备码说明",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            ) {
                context.chaoxingDataStore.updateData {
                    it.toBuilder()
                        .setLearntTooltips(
                            it.learntTooltips.toBuilder()
                                .setSupportConsistentDeviceCodeInOtherSession(true)
                                .build()
                        ).build()
                }
            }
            if (isConsistentDeviceCodeDialogVisible) {
                ConsistentDeviceCodeHelpDialog(
                    isIgnoreAllConsistentDeviceCodeComponents = isIgnoreConsistentDeviceCodeComponents,
                    onIgnoreAllConsistentDeviceCodeComponentsChange = { checked ->
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        isIgnoreConsistentDeviceCodeComponents = checked
                        coroutineScope.launch(Dispatchers.IO) {
                            context.chaoxingDataStore.updateData {
                                it.toBuilder()
                                    .setPreferences(
                                        it.preferences.toBuilder()
                                            .setIsIgnoreAllConsistentDeviceCodeComponents(checked)
                                            .build()
                                    ).build()
                            }
                        }
                    },
                    onDismissRequest = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        isConsistentDeviceCodeDialogVisible = false
                    }
                )
            }
            CommonCardTip(
                icon = R.drawable.ic_triangle_alert,
                containerColor = Orange,
                contentColor = Color.Black,
                text = "随意分享此二维码给他人会增加你的学习通账号风险，他人可以通过此二维码来控制你的账号，但这个分享行为只针对于学习通账号，并不会暴露你的实际密码。"
            )
            Spacer(modifier = Modifier.height(3.dp))
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp, 0.dp)
            ) {
                SegmentedButton(
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        isTagsSettingDialog = true
                    },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    selected = false,
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = MaterialTheme.colorScheme.primary,
                        inactiveContainerColor = MaterialTheme.colorScheme.primary,
                        activeContentColor = MaterialTheme.colorScheme.onPrimary,
                        inactiveContentColor = MaterialTheme.colorScheme.onPrimary,
                        activeBorderColor = MaterialTheme.colorScheme.primary,
                        inactiveBorderColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier.shadow(4.dp, SegmentedButtonDefaults.itemShape(0, 2))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_tags),
                            null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "管理用户标签",
                            fontWeight = FontWeight.W500,
                            autoSize = TextAutoSize.StepBased(
                                minFontSize = 8.sp,
                                maxFontSize = 16.sp,
                                stepSize = 0.5.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                }
                SegmentedButton(
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        isFacePhotoDialog = true
                    },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    selected = false,
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = MaterialTheme.colorScheme.primary,
                        inactiveContainerColor = MaterialTheme.colorScheme.primary,
                        activeContentColor = MaterialTheme.colorScheme.onPrimary,
                        inactiveContentColor = MaterialTheme.colorScheme.onPrimary,
                        activeBorderColor = MaterialTheme.colorScheme.primary,
                        inactiveBorderColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier.shadow(4.dp, SegmentedButtonDefaults.itemShape(1, 2))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_scan_face),
                            null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "管理人脸照片",
                            fontWeight = FontWeight.W500,
                            autoSize = TextAutoSize.StepBased(
                                minFontSize = 8.sp,
                                maxFontSize = 16.sp,
                                stepSize = 0.5.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            var isControlFaceImageNewFeatureDialog by remember { mutableStateOf(false) }
            if (isControlFaceImageNewFeatureDialog) {
                AlertDialog(
                    onDismissRequest = {
                        isControlFaceImageNewFeatureDialog = false
                    }, title = { Text("新版本的功能") },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_sparkles),
                            null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                    }, text = {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            Text(buildString {
                                append("▪ 在这里你可以管理自己和任何代签用户的人脸识别照片，每次签到时会随机选择一张存储的人脸识别照片进行签到。每个人最多可以上传${ChaoxingFaceHelper.MAX_FACE_IMAGES}张照片，仅支持竖屏照片。随地大小签推荐每个用户上传尽可能多的人脸识别照片，以避免同一张照片多次复用被服务器判断为异常签到。")
                                append("\n▪ 你可以使用二维码或链接方式把你的人脸识别照片分享给其他使用随地大小签的用户，这样对方就可以在他的设备为你代签有人脸认证的签到。但目前不支持将代签用户的人脸识别照片分享给其他人。")
                                append("\n▪ 如果你没有分享你的人脸识别照片给对方，随地大小签可以选择调取你在学习通服务器设置的第一张人脸识别照片信息作为模板，进行风格化处理后作为你的签到人脸识别照片。对方不会看见你的这张照片。")
                                append("\n▪ 所有的人脸识别照片都会存储到本地，并上传到学习通服务器上以进行签到操作，但随地大小签并不会收集你的照片信息。")
                            })
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            isControlFaceImageNewFeatureDialog = false
                        }) {
                            Text("确定")
                        }
                    }
                )
            }
            if (isFacePhotoDialog) {
                SnackbarAlertDialog(
                    onDismissRequest = { isFacePhotoDialog = false },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("管理人脸照片")
                            IconButton(onClick = {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                isControlFaceImageNewFeatureDialog = true
                            }) {
                                Icon(
                                    painterResource(R.drawable.ic_info),
                                    null,
                                    modifier = Modifier.size(24.dp),
                                    tint = Color.Gray
                                )
                            }
                        }
                    },
                    text = {
                        FacePhotoControlComponent(
                            phoneNumber = ChaoxingHttpClient.instance!!.phoneNumber,
                            onStartCamera = {
                                facePhotoReturnToUserIndex = null
                                isFacePhotoDialog = false
                                isFacePhotoCameraVisible = true
                            },
                            pendingCapturedBitmap = pendingFacePhotoBitmap,
                            onPendingCapturedBitmapHandled = { pendingFacePhotoBitmap = null },
                        )
                    },
                    confirmButton = {
                        OutlinedButton(onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            isFacePhotoDialog = false
                        }) {
                            Text("关闭")
                        }
                    },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_scan_face),
                            null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                )
            }
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp, 2.dp)
            ) {
                SegmentedButton(
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        isQRCodeScanPause.value = false
                        isQRCodeParsing.value = false
                        isQRCodeScanning = true
                    }, shape = SegmentedButtonDefaults.itemShape(
                        index = 0,
                        count = 3
                    ), selected = false, colors = SegmentedButtonDefaults.colors(
                        inactiveContainerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_scan_qr_code),
                            contentDescription = "Add User",
                            modifier = Modifier.size(22.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "扫码添加",
                            autoSize = TextAutoSize.StepBased(
                                minFontSize = 8.sp,
                                maxFontSize = 14.sp,
                                stepSize = 0.5.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                }
                SegmentedButton(
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        isURLSharedDialog = true
                    }, shape = SegmentedButtonDefaults.itemShape(
                        index = 1,
                        count = 3
                    ), selected = false, colors = SegmentedButtonDefaults.colors(
                        inactiveContainerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_share),
                            contentDescription = "Add User",
                            modifier = Modifier.size(22.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "链接添加",
                            autoSize = TextAutoSize.StepBased(
                                minFontSize = 8.sp,
                                maxFontSize = 14.sp,
                                stepSize = 0.5.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                }
                SegmentedButton(
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        isInputDialog = true
                    }, shape = SegmentedButtonDefaults.itemShape(
                        index = 2,
                        count = 3
                    ), selected = false, colors = SegmentedButtonDefaults.colors(
                        inactiveContainerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_text_cursor_input),
                            null,
                            modifier = Modifier.size(22.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "账密添加",
                            autoSize = TextAutoSize.StepBased(
                                minFontSize = 8.sp,
                                maxFontSize = 14.sp,
                                stepSize = 0.5.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp, 5.dp, 8.dp, 8.dp)
                    .border(
                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp)
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(2f),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        "已添加的用户",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(8.dp)
                            .fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
                if (otherUserSessions.isEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "暂无其他用户",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                    val mutex = remember { Mutex() }
                    NewFeatureTipsCard(
                        isTooltipShowed,
                        tipsContent = {
                            val cloneIconId = "clone_icon"
                            Text(
                                buildAnnotatedString {
                                    append("现在可以点击")
                                    appendInlineContent(cloneIconId, "[克隆登录]")
                                    append("克隆登录其他人的账号，来给其他人代签你没有的课程。")
                                },
                                inlineContent = mapOf(
                                    cloneIconId to InlineTextContent(
                                        Placeholder(
                                            width = 16.sp,
                                            height = 16.sp,
                                            placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                                        )
                                    ) {
                                        Icon(
                                            painterResource(R.drawable.ic_user_left_arrow),
                                            contentDescription = "克隆登录"
                                        )
                                    }
                                ),
                                fontSize = 14.sp,
                                lineHeight = 16.sp
                            )
                        },
                        modifier = Modifier.padding(8.dp, 0.dp)
                    ) {
                        context.chaoxingDataStore.updateData {
                            it.toBuilder()
                                .setLearntTooltips(
                                    it.learntTooltips.toBuilder()
                                        .setSupportCloneOtherUserSession(
                                            true
                                        ).build()
                                ).build()
                        }
                    }

                    ReorderableColumn(list = otherUserSessions.toList(), onMove = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                    }, onSettle = { from, to ->
                        snackbarHost.displaySnackbar("正在保存新顺序...", coroutineScope)
                        userTagList.add(to, userTagList.removeAt(from))
                        otherUserSessions.add(to, otherUserSessions.removeAt(from))
                        coroutineScope.launch(Dispatchers.IO) {
                            mutex.withLock {
                                context.chaoxingDataStore.updateData { datastore ->
                                    datastore.toBuilder().apply {
                                        val sortedValue = getOtherUsers(from)
                                        removeOtherUsers(from)
                                        addOtherUsers(to, sortedValue)
                                    }.build()
                                }
                            }
                            snackbarHost.currentSnackbarData?.dismiss()
                            snackbarHost.showSnackbar("新顺序已保存", withDismissAction = true)
                        }
                    }, modifier = Modifier.fillMaxWidth()) { index, user, _ ->
                        key(user.phoneNumber) {
                            ReorderableItem {
                                val interactionSource = remember { MutableInteractionSource() }
                                Card(
                                    onClick = {},
                                    interactionSource = interactionSource,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp, 4.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    elevation = CardDefaults.cardElevation(4.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(17.dp, 2.dp, 6.dp, 2.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(0.dp, 2.dp)
                                            ) {
                                                val isDeviceCodeConsistent =
                                                    user.isNotRandomizedDeviceCode
                                                val isDeviceCodeDuplicated =
                                                    user.isDeviceCodeDuplicatedSignBefore
                                                val isDeviceInformationOutdated =
                                                    user.isNotRandomizedDeviceCode && !user.isEnhancedDeviceInformation
                                                val isDeviceCodeIconVisible =
                                                    !isIgnoreConsistentDeviceCodeComponents
                                                Text(
                                                    text = buildAnnotatedString {
                                                        withStyle(
                                                            SpanStyle(
                                                                color = if (user.isObsoleteSession) Color(
                                                                    0xFFFCC307
                                                                ) else Color.Unspecified
                                                            )
                                                        ) {
                                                            append(user.name)
                                                        }
                                                        withStyle(
                                                            SpanStyle(
                                                                color = if (isSystemInDarkTheme()) Color.Gray else Color.DarkGray,
                                                                fontSize = 12.sp
                                                            )
                                                        ) {
                                                            append(" (${user.phoneNumber})")
                                                        }
                                                        if (isDeviceCodeIconVisible) {
                                                            appendInlineContent(
                                                                "deviceCodeStatus",
                                                                "[设备码标识]"
                                                            )
                                                        }
                                                    },
                                                    inlineContent = if (isDeviceCodeIconVisible) mapOf(
                                                        "deviceCodeStatus" to InlineTextContent(
                                                            Placeholder(
                                                                width = 14.sp,
                                                                height = 14.sp,
                                                                placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                                                            )
                                                        ) {
                                                            Icon(
                                                                painterResource(
                                                                    if (isDeviceCodeDuplicated) R.drawable.ic_tablet_smartphone_warning
                                                                    else if (isDeviceInformationOutdated) R.drawable.ic_tablet_smartphone_info
                                                                    else if (isDeviceCodeConsistent) R.drawable.ic_tablet_smartphone_check
                                                                    else R.drawable.ic_tablet_smartphone_x
                                                                ),
                                                                contentDescription = if (isDeviceCodeDuplicated) "设备码重复签到后已回退为随机设备码"
                                                                else if (isDeviceInformationOutdated) "设备信息未同步，需要重新导入此用户以更新"
                                                                else if (isDeviceCodeConsistent) "已绑定统一设备码"
                                                                else "使用固定随机设备码",
                                                                tint = when {
                                                                    isDeviceCodeDuplicated -> Color(
                                                                        0xFFFF9800
                                                                    )

                                                                    isDeviceInformationOutdated -> Color(
                                                                        0xFFC08EAF
                                                                    )

                                                                    isDeviceCodeConsistent -> Color(
                                                                        0xFF4CAF50
                                                                    )

                                                                    else -> Color(0xFFFF9800)
                                                                },
                                                                modifier = Modifier
                                                                    .padding(start = 2.dp)
                                                                    .size(14.dp)
                                                            )
                                                        }
                                                    ) else emptyMap(),
                                                    fontSize = 14.sp,
                                                    lineHeight = 16.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    modifier = Modifier
                                                        .fillMaxWidth(),
                                                )
                                                if (userTagList.getOrNull(index)?.value?.isNotEmpty() == true) {
                                                    Spacer(
                                                        modifier = Modifier.padding(
                                                            0.dp,
                                                            2.dp,
                                                            0.dp,
                                                            0.dp
                                                        )
                                                    )
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            painterResource(R.drawable.ic_tag),
                                                            null
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        val fontSize10spStyle =
                                                            remember { SpanStyle(fontSize = 10.sp) }
                                                        val isDarkTheme = isSystemInDarkTheme()
                                                        val userTagText by remember(
                                                            index,
                                                            isDarkTheme
                                                        ) {
                                                            derivedStateOf {
                                                                buildAnnotatedString {
                                                                    userTagList[index].value.forEachIndexed { tagIndex, tagEntity ->
                                                                        withStyle(
                                                                            SpanStyle(
                                                                                color = if (tagEntity.color == TAG_COLOR_UNSPECIFIED) {
                                                                                    if (isDarkTheme) Color.LightGray else Color.DarkGray
                                                                                } else Color(
                                                                                    tagEntity.color
                                                                                ), fontSize = 10.sp
                                                                            )
                                                                        ) {
                                                                            append(tagEntity.name)
                                                                        }
                                                                        if (tagIndex != userTagList[index].value.size - 1)
                                                                            withStyle(
                                                                                fontSize10spStyle
                                                                            ) {
                                                                                append(", ")
                                                                            }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        Text(
                                                            userTagText,
                                                            lineHeight = 12.sp,
                                                            style = TextStyle.Default.copy(
                                                                lineBreak = LineBreak.Paragraph
                                                            ),
                                                            modifier = Modifier.padding(
                                                                0.dp,
                                                                1.dp
                                                            )
                                                        )
                                                    }
                                                }
                                            }
                                            Row(
                                                horizontalArrangement = Arrangement.End,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (user.isObsoleteSession)
                                                    IconButton(
                                                        onClick = {
                                                            repairSessionIndex = index
                                                            hapticFeedback.performHapticFeedback(
                                                                HapticFeedbackType.ContextClick
                                                            )
                                                        },
                                                        modifier = Modifier.width(40.dp)
                                                    ) {
                                                        Icon(
                                                            painterResource(R.drawable.ic_triangle_alert),
                                                            null,
                                                            tint = Orange,
                                                            modifier = Modifier.size(24.dp)
                                                        )
                                                    }
                                                else
                                                    IconButton(
                                                        modifier = Modifier.width(40.dp),
                                                        onClick = {
                                                            coroutineScope.launch {
                                                                hapticFeedback.performHapticFeedback(
                                                                    HapticFeedbackType.ContextClick
                                                                )
                                                                val session =
                                                                    otherUserSessions[index]
                                                                runCatching {
                                                                    ChaoxingHttpRequesterPool.getRequester(
                                                                        context,
                                                                        session.phoneNumber
                                                                    ).toChaoxingHttpClient(context)
                                                                }.onSuccess { client ->
                                                                    ChaoxingHttpClient.cloneInstance =
                                                                        client
                                                                    naviCloneCourseListScreen()
                                                                }.onFailure { failure ->
                                                                    (failure as? ChaoxingUserSessionOutdatedException)
                                                                        ?.let {
                                                                            coroutineScope.launch {
                                                                                runCatching {
                                                                                    ChaoxingOtherUserHelper.markSessionObsoleted(
                                                                                        session,
                                                                                        context
                                                                                    )
                                                                                }
                                                                            }
                                                                        }
                                                                    failure.snackbarReport(
                                                                        snackbarHost,
                                                                        coroutineScope,
                                                                        "切换代签用户失败",
                                                                        hapticFeedback
                                                                    )
                                                                }
                                                            }
                                                        }) {
                                                        Icon(
                                                            painterResource(R.drawable.ic_user_left_arrow),
                                                            null
                                                        )
                                                    }
                                                IconButton(
                                                    onClick = {
                                                        selectedUserSettingDialogIndex = index
                                                        hapticFeedback.performHapticFeedback(
                                                            HapticFeedbackType.ContextClick
                                                        )
                                                    },
                                                    modifier = Modifier.width(40.dp)
                                                ) {
                                                    Icon(
                                                        painter = painterResource(R.drawable.ic_user_round_pen),
                                                        contentDescription = null
                                                    )
                                                }

                                                var dragHandlePositionInRoot by remember(user.phoneNumber) {
                                                    mutableStateOf(Offset.Zero)
                                                }
                                                val dragGestureDetector = remember {
                                                    DragGestureDetector { onDragStart, onDragEnd, onDragCancel, onDrag ->
                                                        detectDragGestures(
                                                            onDragStart = { position ->
                                                                stopPageAutoScroll()
                                                                onDragStart(position)
                                                            },
                                                            onDragEnd = {
                                                                stopPageAutoScroll()
                                                                onDragEnd()
                                                            },
                                                            onDragCancel = {
                                                                stopPageAutoScroll()
                                                                onDragCancel()
                                                            },
                                                            onDrag = { change, dragAmount ->
                                                                onDrag(change, dragAmount)
                                                                scrollPageDuringDrag(
                                                                    dragHandlePositionInRoot.y + change.position.y
                                                                ) { scrollDelta ->
                                                                    onDrag(
                                                                        change,
                                                                        Offset(0f, scrollDelta)
                                                                    )
                                                                }
                                                            }
                                                        )
                                                    }
                                                }
                                                IconButton(
                                                    modifier = Modifier
                                                        .width(40.dp)
                                                        .onGloballyPositioned {
                                                            dragHandlePositionInRoot =
                                                                it.positionInRoot()
                                                        }
                                                        .draggableHandle(
                                                            interactionSource = interactionSource,
                                                            onDragStarted = {
                                                                hapticFeedback.performHapticFeedback(
                                                                    HapticFeedbackType.GestureThresholdActivate
                                                                )
                                                            }, onDragStopped = {
                                                                hapticFeedback.performHapticFeedback(
                                                                    HapticFeedbackType.GestureEnd
                                                                )
                                                            },
                                                            dragGestureDetector = dragGestureDetector
                                                        ), onClick = {}) {
                                                    Icon(
                                                        painterResource(R.drawable.ic_drag_handle_rounded),
                                                        "",
                                                        tint = Color.Gray
                                                    )
                                                }
                                            }
                                        }

                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
    if (importQRCodeOtherUserResult != null) {
        SnackbarAlertDialog(
            onDismissRequest = {
                importQRCodeOtherUserResult = null
            },
            title = {
                Text("导入成功")
            },
            text = {
                Text(importQRCodeOtherUserResult!!.getResultTips())
            },
            confirmButton = {
                Button(
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        importQRCodeOtherUserResult = null
                    }
                ) {
                    Text("确定")
                }
            }
        )
    }
    AnimatedVisibility(
        isQRCodeScanning, enter = slideInHorizontally(
            initialOffsetX = { it },
            animationSpec = tween(300)
        ),
        exit = slideOutHorizontally(
            animationSpec = tween(400),
            targetOffsetX = { (it * 1.5).toInt() }
        )
    ) {
        Column(
            modifier = Modifier
                .zIndex(1f)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            QRCodeScanComponent(isQRCodeScanPause, isQRCodeParsing, onClose = {
                isQRCodeScanning = false
            }, onScanResult = { qr ->
                coroutineScope.launch {
                    withContext(Dispatchers.IO) {
                        runCatching {
                            isQRCodeParsing.value = true
                            isQRCodeScanPause.value = true
                            return@runCatching ChaoxingOtherUserSharedEntity.parseFromQRCode(qr)
                        }.onFailure { failure ->
                            failure.sentryReport()
                            isQRCodeIllegal = true
                            isQRCodeParsing.value = false
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                            qrcodeIllegalText = failure.message ?: "二维码解析失败，登录失败。"
                            job?.cancel()
                            job = coroutineScope.launch {
                                delay(1.seconds)
                                isQRCodeScanPause.value = false
                                delay(1.seconds)
                                isQRCodeIllegal = false
                            }
                        }.onSuccess { sharedEntity ->
                            coroutineScope.launch {
                                runCatching {
                                    ChaoxingOtherUserHelper.saveOtherUser(context, sharedEntity)
                                }.onSuccess { result ->
                                    isQRCodeScanning = false
                                    isQRCodeParsing.value = false
                                    importQRCodeOtherUserResult = result
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                                    when (result.first) {
                                        ChaoxingImportOtherUserResultStatus.SUCCESS -> {
                                            UMengHelper.onAccountOtherUserAddEvent(
                                                context,
                                                result.third
                                            )
                                            otherUserSessions.add(result.third)
                                            userTagList.add(mutableStateOf(emptyList()))
                                        }

                                        ChaoxingImportOtherUserResultStatus.EXISTED_BUT_UPDATE_PASSWORD -> {
                                            val updatedSession = result.third
                                            val index = otherUserSessions.indexOfFirst {
                                                it.phoneNumber == updatedSession.phoneNumber
                                            }
                                            if (index != -1) otherUserSessions[index] =
                                                updatedSession
                                        }

                                        ChaoxingImportOtherUserResultStatus.EXISTED_BUT_UPDATE_FACE_IMAGES,
                                        ChaoxingImportOtherUserResultStatus.EXISTED_BUT_UPDATE_DEVICE_INFORMATION -> {
                                            syncUpdatedOtherUserSession(
                                                context,
                                                result,
                                                otherUserSessions
                                            )
                                        }
                                    }
                                }.onFailure { failure ->
                                    failure.sentryReport()
                                    isQRCodeIllegal = true
                                    isQRCodeParsing.value = false
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                                    qrcodeIllegalText =
                                        failure.message ?: "二维码解析失败，登录失败。"
                                    job?.cancel()
                                    job = coroutineScope.launch {
                                        delay(1.seconds)
                                        isQRCodeScanPause.value = false
                                        delay(1.seconds)
                                        isQRCodeIllegal = false
                                    }
                                }
                            }
                        }
                    }
                }
            }) {
                Column(
                    modifier = Modifier
                        .offset(y = Dp(resources.displayMetrics.run {
                            0.75f * heightPixels / density
                        }) - 48.dp)
                        .zIndex(2f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Crossfade(isQRCodeIllegal) {
                        when (it) {
                            true -> {
                                Row(
                                    modifier = Modifier
                                        .background(
                                            Color(0x72F1441D),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .border(
                                            BorderStroke(2.dp, Color(0xFFF1441D)),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        painterResource(R.drawable.ic_octagon_alert),
                                        contentDescription = "Illegal QR Code"
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(qrcodeIllegalText)
                                }
                            }

                            false -> {
                                Row(
                                    modifier = Modifier
                                        .background(
                                            Color(0x88888888),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .border(
                                            BorderStroke(2.dp, Color(0xFF444444)),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        painterResource(R.drawable.ic_scan_qr_code),
                                        contentDescription = "Scan QR Code"
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("扫描其他设备的二维码以添加用户")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    AnimatedVisibility(
        isFacePhotoCameraVisible, enter = slideInHorizontally(
            initialOffsetX = { it },
            animationSpec = tween(300)
        ),
        exit = slideOutHorizontally(
            animationSpec = tween(400),
            targetOffsetX = { (it * 1.5).toInt() }
        )
    ) {
        Column(
            modifier = Modifier
                .zIndex(1f)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            fun closeFacePhotoCamera() {
                isFacePhotoCameraVisible = false

                val returnToUserIndex = facePhotoReturnToUserIndex
                if (returnToUserIndex == null) {
                    isFacePhotoDialog = true
                } else {
                    selectedUserSettingDialogIndex = returnToUserIndex
                }

                facePhotoReturnToUserIndex = null
            }
            BackHandler {
                closeFacePhotoCamera()
            }
            CameraComponent(
                pictureCount = 1,
                isDefaultBackCamera = false,
            ) { pictures ->
                pendingFacePhotoBitmap = pictures.firstOrNull()
                closeFacePhotoCamera()
            }
        }
    }
}
