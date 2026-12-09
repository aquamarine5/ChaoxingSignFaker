/*
 * Copyright (c) 2025-2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.screen

import android.graphics.Bitmap
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import org.aquamarine5.brainspark.chaoxingsignfaker.R
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingAccountHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingCloudDriveHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingCourseHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpClient
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpRequesterPool
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingOtherUserHelper.getSessionPuid
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingRecommendHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingSignHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CameraComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CaptchaHandlerDialog
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CaptchaHandlerParams
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CenterCircularProgressIndicator
import org.aquamarine5.brainspark.chaoxingsignfaker.components.NetworkExceptionComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.NotReadyToSignNoticeComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.OldSignVersionWarningTips
import org.aquamarine5.brainspark.chaoxingsignfaker.components.OtherUserSelectorComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.SignOutRedirectTips
import org.aquamarine5.brainspark.chaoxingsignfaker.components.SignPotentialWarningTips
import org.aquamarine5.brainspark.chaoxingsignfaker.components.SnackbarAlertDialog
import org.aquamarine5.brainspark.chaoxingsignfaker.components.SponsorPopupDialog
import org.aquamarine5.brainspark.chaoxingsignfaker.components.cloneSessionGuard
import org.aquamarine5.brainspark.chaoxingsignfaker.components.httpClientGuard
import org.aquamarine5.brainspark.chaoxingsignfaker.datastore.ChaoxingOtherUserSession
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignActivityEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignActivityStatus
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignOutEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignResult
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignStatus
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.SignDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingPhotoSigner
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingSignHandler
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalImageLoader
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalSnackbarHostState
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.UMengHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.chaoxingDataStore
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.decodePhotoBitmap
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.randomizeStylizeImage
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.snackbarReport
import kotlin.math.ceil
import kotlin.math.sqrt

typealias ChaoxingPhotoActivityEntity = PhotoSignDestination

@Immutable
@Serializable
data class PhotoSignDestination(
    override val activeId: Long,
    override val classId: Int,
    override val courseId: Long,
    val extContent: String,
    val startTime: Long?,
    override val endTime: Long?,
    val isLate: Boolean,
    override val isCloneSession: Boolean,
    override val isOldSignVersion: Boolean = false,
    override val chatId: Long? = null
) : SignDestination {
    companion object {
        fun parseFromSignActivityEntity(
            activityEntity: ChaoxingSignActivityEntity,
            isLate: Boolean,
            isCloneSession: Boolean
        ): PhotoSignDestination {
            return PhotoSignDestination(
                activityEntity.id,
                activityEntity.course.classId,
                activityEntity.course.courseId,
                activityEntity.ext,
                activityEntity.startTime,
                activityEntity.endTime,
                isLate,
                isCloneSession
            )
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PhotoSignScreen(
    destination: PhotoSignDestination,
    navBack: () -> Unit,
    navToOtherSign: (SignDestination) -> Unit,
    navToOtherUserDestination: () -> Unit
) {
    if (!cloneSessionGuard(destination.isCloneSession, onCloneInvalid = navBack)) return
    val client = httpClientGuard(onNavigateBack = navBack) ?: return
    val snackbarHost = LocalSnackbarHostState.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val signer = remember(client) {
        ChaoxingPhotoSigner(
            client,
            destination
        )
    }
    var isImage by remember { mutableStateOf<Boolean?>(null) }
    var signActivityStatus by remember { mutableStateOf<ChaoxingSignActivityStatus?>(null) }
    var isSignSuccess by remember { mutableStateOf(false) }
    var isShowPhotoPicker by remember { mutableStateOf(false) }
    var isChaoxingAppUiStyle by remember { mutableStateOf(false) }
    var isForSelf by remember { mutableStateOf(false) }
    var isSponsor by remember { mutableStateOf(false) }
    var signoffEntity by remember { mutableStateOf<ChaoxingSignOutEntity?>(null) }
    if (isSponsor) {
        SponsorPopupDialog()
    }
    var captchaValidateParams by remember {
        mutableStateOf<CaptchaHandlerParams<ChaoxingPhotoSigner>>(null)
    }
    if (captchaValidateParams != null) {
        CaptchaHandlerDialog(
            captchaValidateParams!!.first,
            captchaValidateParams!!.second,
            onDismiss = {
                captchaValidateParams = null
            })
    }
    val hapticFeedback = LocalHapticFeedback.current
    var isFetchedFailure by remember { mutableStateOf<Result<*>?>(null) }
    LaunchedEffect(Unit) {
        isChaoxingAppUiStyle =
            context.chaoxingDataStore.data.first().preferences.isChaoxingAppUiStyle
        isFetchedFailure = runCatching {
            val data = if (destination.isCloneSession) {
                ChaoxingHttpClient.cloneInstance!!.let { client ->
                    ChaoxingPhotoSigner(
                        client,
                        destination
                    ).let {
                        signActivityStatus = it.preSign(context)
                        it.ifPhotoRequiredLogin()
                    }
                }
            } else {
                signActivityStatus = signer.preSign(context)
                signer.ifPhotoRequiredLogin()
            }
            isImage = data.first
            signoffEntity = data.second
        }.onFailure {
            it.snackbarReport(
                snackbarHost,
                coroutineScope,
                "获取签到信息失败", hapticFeedback
            )
        }
    }
    Crossfade(isFetchedFailure) { v ->
        if (v == null) {
            CenterCircularProgressIndicator()
        } else if (v.isFailure) {
            NetworkExceptionComponent(v.exceptionOrNull()!!) {
                coroutineScope.launch {
                    isFetchedFailure = runCatching {
                        val data = if (destination.isCloneSession) {
                            ChaoxingHttpClient.cloneInstance!!.let { client ->
                                ChaoxingPhotoSigner(
                                    client,
                                    destination
                                ).let {
                                    signActivityStatus = it.preSign(context)
                                    it.ifPhotoRequiredLogin()
                                }
                            }
                        } else {
                            signActivityStatus = signer.preSign(context)
                            signer.ifPhotoRequiredLogin()
                        }
                        isImage = data.first
                        signoffEntity = data.second
                    }.onFailure {
                        it.snackbarReport(
                            snackbarHost,
                            coroutineScope,
                            "获取签到信息失败", hapticFeedback
                        )
                    }
                }
            }
        } else {
            Crossfade(signActivityStatus) { c ->
                if (c == ChaoxingSignActivityStatus.READY_TO_SIGN) {
                    Crossfade(isImage) { image ->
                        if (image == false) {
                            Column(
                                modifier = Modifier.padding(8.dp, 4.dp, 8.dp, 0.dp)
                            ) {

                                val isSigning = remember { mutableStateOf(false) }
                                val signStatus =
                                    remember { mutableListOf(ChaoxingSignStatus(hapticFeedback)) }
                                val userSelections =
                                    remember { mutableStateListOf(isForSelf.not()) }
                                val signHandler = remember {
                                    ChaoxingSignHandler<Unit>(
                                        context = context,
                                        onSelfSigning = { _ ->
                                            runCatching {
                                                if (signer.signByClick()) {
                                                    val resolution =
                                                        suspendCancellableCoroutine { continuation ->
                                                            captchaValidateParams =
                                                                signer to { captchaResult ->
                                                                    if (continuation.isActive)
                                                                        continuation.resumeWith(
                                                                            captchaResult
                                                                        )
                                                                }
                                                        }
                                                    signer.signByClick(
                                                        resolution.validate
                                                    )
                                                    return@runCatching ChaoxingSignResult(
                                                        isCaptchaSigning = true,
                                                        isCaptchaResolvedByModel = resolution.resolvedByModel
                                                    )
                                                } else
                                                    return@runCatching ChaoxingSignResult(
                                                        isCaptchaSigning = false,
                                                        isCaptchaResolvedByModel = false
                                                    )
                                            }
                                        },
                                        onOtherUserSigning = { _, session, bypassChecking, _ ->
                                            runCatching {
                                                ChaoxingHttpRequesterPool.getRequester(
                                                    context,
                                                    session.phoneNumber
                                                )
                                                    .let { client ->
                                                        ChaoxingPhotoSigner(
                                                            client,
                                                            if (isAlwaysForceSign || bypassChecking || (destination.isOldSignVersion && destination.courseId > 0L)) destination.copy(
                                                                classId = ChaoxingCourseHelper.getClassIdFromCourseId(
                                                                    client,
                                                                    destination.courseId
                                                                ).getOrNull() ?: destination.classId
                                                            ) else destination,
                                                            signer.getSignInfo()
                                                        ).run {
                                                            if (!(isAlwaysForceSign || bypassChecking)) checkSignStatusThrowException(
                                                                context
                                                            )
                                                            if (signByClick()) {
                                                                val resolution =
                                                                    suspendCancellableCoroutine { continuation ->
                                                                        captchaValidateParams =
                                                                            this to { captchaResult ->
                                                                                if (continuation.isActive) {
                                                                                    continuation.resumeWith(
                                                                                        captchaResult
                                                                                    )
                                                                                }
                                                                            }
                                                                    }
                                                                this.signByClick(
                                                                    resolution.validate
                                                                )
                                                                return@runCatching ChaoxingSignResult(
                                                                    isCaptchaSigning = true,
                                                                    isCaptchaResolvedByModel = resolution.resolvedByModel
                                                                )
                                                            } else return@runCatching ChaoxingSignResult(
                                                                isCaptchaSigning = false,
                                                                isCaptchaResolvedByModel = false
                                                            )
                                                        }
                                                    }
                                            }
                                        },
                                        destination = destination,
                                        onSigningFinished = { _, name, isOtherUser ->
                                            coroutineScope.launch {
                                                UMengHelper.onSignClickEvent(
                                                    context,
                                                    name,
                                                    isOtherUser
                                                )
                                            }
                                        },
                                        onAllSigningFinished = { isSuccessful ->
                                            isSigning.value = false
                                            if (isSuccessful)
                                                coroutineScope.launch {
                                                    delay(ChaoxingSignHelper.TIMEOUT_SHOW_SPONSOR_AFTER_ALL_SIGNED)
                                                    isSponsor = true
                                                }
                                        }, userSelections = userSelections,
                                        signStatus = signStatus
                                    )
                                }
                                OtherUserSelectorComponent(
                                    navToOtherUser = {
                                        navToOtherUserDestination()
                                    },
                                    signStatus,
                                    isCurrentAlreadySigned = isForSelf,
                                    userSelections = userSelections,
                                    isSigning = isSigning,
                                    prefixTipsContent = {
                                        if (destination.isOldSignVersion)
                                            OldSignVersionWarningTips()
                                        if (signoffEntity != null)
                                            SignOutRedirectTips(
                                                signoffEntity!!
                                            ) {
                                                navToOtherSign(it)
                                            }
                                        if (destination.startTime != null)
                                            SignPotentialWarningTips(
                                                destination.startTime,
                                                destination.endTime,
                                                destination.isLate
                                            )
                                    },
                                    isCloneSession = destination.isCloneSession,
                                    onRetrySignAction = { index, session, bypassChecking ->
                                        signHandler.retryOtherUserSigning(
                                            session,
                                            index,
                                            bypassChecking,
                                            hapticFeedback,
                                            coroutineScope,
                                            snackbarHost
                                        )
                                    }
                                ) { isSelf, otherUserSessionList, _ ->
                                    isSigning.value = true
                                    signHandler.startSigning(
                                        Unit,
                                        isSelf,
                                        otherUserSessionList,
                                        hapticFeedback,
                                        coroutineScope,
                                        snackbarHost
                                    )
                                }
                            }
                        } else if (image == true) {
                            var isSignForOther by remember { mutableStateOf<Boolean?>(null) }
                            Crossfade(isSignForOther) { value ->
                                when (value) {
                                    null -> {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(16.dp),
                                            verticalArrangement = Arrangement.Center,
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(painterResource(R.drawable.ic_image_up), null)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text("这是一个图片签到")
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Button(
                                                onClick = {
                                                    hapticFeedback.performHapticFeedback(
                                                        HapticFeedbackType.ContextClick
                                                    )
                                                    isSignForOther = false
                                                },
                                                enabled = isForSelf.not(),
                                                modifier = Modifier.fillMaxWidth()
                                            ) { Text("为自己签到（从图库读取图片）") }
                                            Button(
                                                onClick = {
                                                    hapticFeedback.performHapticFeedback(
                                                        HapticFeedbackType.ContextClick
                                                    )
                                                    isSignForOther = true
                                                }, modifier = Modifier.fillMaxWidth()
                                            ) { Text("为多人签到（拍摄或从图库读取多张图片）") }
                                        }
                                    }

                                    true -> {
                                        val userSelections =
                                            remember { mutableStateListOf(isForSelf.not()) }
                                        val signStatus =
                                            remember {
                                                mutableListOf(
                                                    ChaoxingSignStatus(
                                                        hapticFeedback
                                                    )
                                                )
                                            }
                                        var isCamera by remember { mutableStateOf(false) }
                                        val isSigning = remember { mutableStateOf(false) }
                                        var isSelfForSign by remember { mutableStateOf(false) }
                                        var bitmapList by remember {
                                            mutableStateOf<List<Bitmap>>(
                                                emptyList()
                                            )
                                        }
                                        val otherUserSessionForSignList =
                                            remember {
                                                mutableStateListOf<ChaoxingOtherUserSession?>()
                                            }
                                        var bitmapIndexList by remember {
                                            mutableStateOf<List<Int>>(
                                                emptyList()
                                            )
                                        }
                                        var isShowPhotoConfirmDialog by remember {
                                            mutableStateOf(false)
                                        }
                                        var retakeIndex by remember {
                                            mutableStateOf<Int?>(null)
                                        }
                                        val imageLoader = LocalImageLoader.current
                                        val combinedUserList by remember {
                                            derivedStateOf {
                                                if (isSelfForSign) {
                                                    listOf(
                                                        ChaoxingHttpClient.instance!!.name,
                                                    ) + otherUserSessionForSignList.filterNotNull()
                                                        .map { it.name }
                                                } else {
                                                    otherUserSessionForSignList.filterNotNull()
                                                        .map { it.name }
                                                }
                                            }
                                        }

                                        val signHandler = remember {
                                            ChaoxingSignHandler<List<Bitmap>>(
                                                context = context,
                                                onSelfSigning = { value ->
                                                    runCatching {
                                                        ChaoxingCloudDriveHelper.uploadImage(
                                                            ChaoxingHttpClient.instance!!,
                                                            randomizeStylizeImage(value[0])
                                                        ).let { objectId ->
                                                            if (signer.signByImage(objectId)) {
                                                                val resolution =
                                                                    suspendCancellableCoroutine { continuation ->
                                                                        captchaValidateParams =
                                                                            signer to { captchaResult ->
                                                                                if (continuation.isActive)
                                                                                    continuation.resumeWith(
                                                                                        captchaResult
                                                                                    )
                                                                            }
                                                                    }
                                                                signer.signByImage(
                                                                    objectId,
                                                                    resolution.validate
                                                                )
                                                                return@runCatching ChaoxingSignResult(
                                                                    isCaptchaSigning = true,
                                                                    isCaptchaResolvedByModel = resolution.resolvedByModel
                                                                )
                                                            } else return@runCatching ChaoxingSignResult(
                                                                isCaptchaSigning = false,
                                                                isCaptchaResolvedByModel = false
                                                            )
                                                        }
                                                    }
                                                },
                                                onOtherUserSigning = { value, session, bypassChecking, index ->
                                                    runCatching {
                                                        ChaoxingHttpRequesterPool.getRequester(
                                                            context,
                                                            session.phoneNumber
                                                        ).let { client ->
                                                            ChaoxingPhotoSigner(
                                                                client,
                                                                if (isAlwaysForceSign || bypassChecking || (destination.isOldSignVersion && destination.courseId > 0L)) destination.copy(
                                                                    classId = ChaoxingCourseHelper.getClassIdFromCourseId(
                                                                        client,
                                                                        destination.courseId
                                                                    ).getOrNull()
                                                                        ?: destination.classId
                                                                ) else destination,
                                                                signer.getSignInfo()
                                                            ).run {
                                                                if (!(isAlwaysForceSign || bypassChecking)) checkSignStatusThrowException(
                                                                    context
                                                                )
                                                                val objectId =
                                                                    ChaoxingCloudDriveHelper.uploadImage(
                                                                        client,
                                                                        randomizeStylizeImage(
                                                                            value[bitmapIndexList.indexOf(
                                                                                index + 1
                                                                            )]
                                                                        )
                                                                    )
                                                                if (signByImage(objectId)) {
                                                                    val resolution =
                                                                        suspendCancellableCoroutine { continuation ->
                                                                            captchaValidateParams =
                                                                                this to { captchaResult ->
                                                                                    if (continuation.isActive) {
                                                                                        continuation.resumeWith(
                                                                                            captchaResult
                                                                                        )
                                                                                    }
                                                                                }
                                                                        }
                                                                    this.signByImage(
                                                                        objectId,
                                                                        resolution.validate
                                                                    )
                                                                    return@runCatching ChaoxingSignResult(
                                                                        isCaptchaSigning = true,
                                                                        isCaptchaResolvedByModel = resolution.resolvedByModel
                                                                    )
                                                                } else return@runCatching ChaoxingSignResult(
                                                                    isCaptchaSigning = false,
                                                                    isCaptchaResolvedByModel = false
                                                                )
                                                            }
                                                        }
                                                    }
                                                },
                                                onSigningFinished = { _, name, isOtherUser ->
                                                    coroutineScope.launch {
                                                        UMengHelper.onSignPhotoEvent(
                                                            context,
                                                            name,
                                                            isOtherUser
                                                        )
                                                    }

                                                },
                                                onAllSigningFinished = { isSuccessful ->
                                                    isSigning.value = false
                                                    if (isSuccessful) {
                                                        coroutineScope.launch {
                                                            delay(ChaoxingSignHelper.TIMEOUT_SHOW_SPONSOR_AFTER_ALL_SIGNED)
                                                            isSponsor = true
                                                        }
                                                    }
                                                },
                                                destination = destination,
                                                userSelections = userSelections,
                                                signStatus = signStatus
                                            )
                                        }
                                        BackHandler(isSignForOther == true && !isCamera) {
                                            isSignForOther = null
                                        }
                                        Box(
                                            modifier = Modifier
                                                .zIndex(0f)
                                                .fillMaxSize()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(8.dp, 4.dp, 8.dp, 0.dp)
                                            ) {
                                                OtherUserSelectorComponent(
                                                    navToOtherUser = {
                                                        navToOtherUserDestination()
                                                    },
                                                    signStatus,
                                                    isCloneSession = destination.isCloneSession,
                                                    isCurrentAlreadySigned = isForSelf,
                                                    userSelections = userSelections,
                                                    isSigning = isSigning,
                                                    prefixTipsContent = {
                                                        if (destination.isOldSignVersion)
                                                            OldSignVersionWarningTips()
                                                        if (signoffEntity != null)
                                                            SignOutRedirectTips(
                                                                signoffEntity!!
                                                            ) {
                                                                navToOtherSign(it)
                                                            }
                                                        if (destination.startTime != null)
                                                            SignPotentialWarningTips(
                                                                destination.startTime,
                                                                destination.endTime,
                                                                destination.isLate
                                                            )
                                                    },
                                                    onRetrySignAction = { index, session, bypassChecking ->
                                                        signHandler.retryOtherUserSigning(
                                                            session,
                                                            index,
                                                            bypassChecking,
                                                            hapticFeedback,
                                                            coroutineScope,
                                                            snackbarHost
                                                        )
                                                    },
                                                    userContent = { index ->
                                                        var isShowDialog by remember {
                                                            mutableStateOf(
                                                                false
                                                            )
                                                        }
                                                        val bitmapIndex by remember(index) {
                                                            derivedStateOf {
                                                                bitmapIndexList.indexOf(
                                                                    index
                                                                )
                                                            }
                                                        }
                                                        bitmapIndex.let {
                                                            if (it != -1 && bitmapList.size > it) {
                                                                IconButton(onClick = {
                                                                    hapticFeedback.performHapticFeedback(
                                                                        HapticFeedbackType.ContextClick
                                                                    )
                                                                    isShowDialog = true
                                                                }) {
                                                                    Icon(
                                                                        painterResource(R.drawable.ic_image),
                                                                        null
                                                                    )
                                                                }
                                                                if (isShowDialog) SnackbarAlertDialog(
                                                                    onDismissRequest = {
                                                                        isShowDialog = false
                                                                    },
                                                                    confirmButton = {
                                                                        Button(onClick = {
                                                                            hapticFeedback.performHapticFeedback(
                                                                                HapticFeedbackType.ContextClick
                                                                            )
                                                                            isShowDialog =
                                                                                false
                                                                        }) {
                                                                            Text("关闭")
                                                                        }
                                                                    },
                                                                    text = { _ ->
                                                                        Image(
                                                                            bitmapList[it].asImageBitmap(),
                                                                            null,
                                                                            modifier = Modifier
                                                                                .fillMaxHeight(
                                                                                    0.5f
                                                                                )
                                                                                .padding(
                                                                                    4.dp,
                                                                                    0.dp
                                                                                )
                                                                        )
                                                                    })
                                                            }
                                                        }
                                                    }) { isSelf, otherUserSessionList, indexList ->
                                                    isSelfForSign = isSelf
                                                    isSigning.value = true
                                                    otherUserSessionForSignList.clear()
                                                    otherUserSessionForSignList.addAll(
                                                        otherUserSessionList
                                                    )
                                                    bitmapIndexList = indexList
                                                    isCamera = true
                                                }
                                            }
                                            Column(
                                                modifier = Modifier
                                                    .zIndex(1f)
                                                    .fillMaxSize(),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                AnimatedVisibility(
                                                    isCamera, enter = slideInHorizontally(
                                                        initialOffsetX = { it },
                                                        animationSpec = tween(300)
                                                    ),
                                                    exit = slideOutHorizontally(
                                                        animationSpec = tween(400),
                                                        targetOffsetX = { (it * 1.5).toInt() }
                                                    )
                                                ) {
                                                    BackHandler(isCamera) {
                                                        isSigning.value = false
                                                        isCamera = false
                                                    }
                                                    var imageIndex by remember {
                                                        mutableIntStateOf(
                                                            0
                                                        )
                                                    }
                                                    Column(
                                                        modifier = Modifier
                                                            .zIndex(1f)
                                                            .fillMaxSize(),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center
                                                    ) {
                                                        key(retakeIndex) {
                                                            CameraComponent(
                                                                pictureCount =
                                                                    retakeIndex?.let { 1 }
                                                                        ?: combinedUserList.size,
                                                                isChaoxingAppUiStyle = isChaoxingAppUiStyle,
                                                                onNextPhoto = {
                                                                    imageIndex++
                                                                },
                                                                content = {
                                                                    Row(
                                                                        modifier = Modifier
                                                                            .animateContentSize()
                                                                            .background(
                                                                                Color(0x88888888),
                                                                                RoundedCornerShape(
                                                                                    14.dp
                                                                                )
                                                                            )
                                                                            .border(
                                                                                BorderStroke(
                                                                                    2.dp,
                                                                                    Color(
                                                                                        0xFF444444
                                                                                    )
                                                                                ),
                                                                                RoundedCornerShape(
                                                                                    14.dp
                                                                                )
                                                                            )
                                                                            .padding(10.dp),
                                                                        verticalAlignment = Alignment.CenterVertically,
                                                                        horizontalArrangement = Arrangement.Center
                                                                    ) {
                                                                        Text(
                                                                            retakeIndex?.let {
                                                                                "重新拍摄给 ${
                                                                                    combinedUserList.getOrNull(
                                                                                        it
                                                                                    )
                                                                                } 签到的图片"
                                                                            }
                                                                                ?: "拍摄给 ${
                                                                                    combinedUserList.getOrNull(
                                                                                        imageIndex
                                                                                    )
                                                                                } 签到的图片"
                                                                        )
                                                                    }
                                                                }) { imageList ->
                                                                val currentRetakeIndex = retakeIndex
                                                                if (currentRetakeIndex != null && currentRetakeIndex < bitmapList.size) {
                                                                    bitmapList =
                                                                        bitmapList.toMutableList()
                                                                            .also {
                                                                                it[currentRetakeIndex] =
                                                                                    imageList.first()
                                                                            }
                                                                    retakeIndex = null
                                                                } else {
                                                                    bitmapList = imageList
                                                                }
                                                                isShowPhotoConfirmDialog = true
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        if (isShowPhotoConfirmDialog) {
                                            SnackbarAlertDialog(
                                                onDismissRequest = {},
                                                title = {
                                                    Text("确认签到照片")
                                                },
                                                text = { _ ->
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .heightIn(max = 360.dp)
                                                            .verticalScroll(rememberScrollState())
                                                    ) {
                                                        BoxWithConstraints(
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            val photoCount =
                                                                bitmapList.size.coerceAtLeast(1)
                                                            val columnCount =
                                                                ceil(sqrt(photoCount.toDouble()))
                                                                    .toInt()
                                                                    .coerceAtLeast(1)
                                                            val itemSpacing = 6.dp
                                                            val itemWidth =
                                                                (maxWidth - itemSpacing * (columnCount - 1)) / columnCount
                                                            FlowRow(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.spacedBy(
                                                                    itemSpacing
                                                                ),
                                                                verticalArrangement = Arrangement.spacedBy(
                                                                    itemSpacing
                                                                )
                                                            ) {
                                                                bitmapList.forEachIndexed { index, bitmap ->
                                                                    Row(
                                                                        modifier = Modifier.width(
                                                                            itemWidth
                                                                        ),
                                                                        verticalAlignment = Alignment.CenterVertically
                                                                    ) {
                                                                        Box(
                                                                            modifier = Modifier
                                                                                .weight(1f)
                                                                                .aspectRatio(1f)
                                                                                .clip(
                                                                                    RoundedCornerShape(
                                                                                        6.dp
                                                                                    )
                                                                                )
                                                                                .clickable {
                                                                                    hapticFeedback.performHapticFeedback(
                                                                                        HapticFeedbackType.ContextClick
                                                                                    )
                                                                                    retakeIndex =
                                                                                        index
                                                                                    isShowPhotoConfirmDialog =
                                                                                        false
                                                                                }
                                                                        ) {
                                                                            Image(
                                                                                bitmap.asImageBitmap(),
                                                                                "签到照片",
                                                                                contentScale = ContentScale.Crop,
                                                                                modifier = Modifier.fillMaxSize()
                                                                            )
                                                                            Box(
                                                                                modifier = Modifier
                                                                                    .align(Alignment.TopEnd)
                                                                                    .background(
                                                                                        Brush.verticalGradient(
                                                                                            listOf(
                                                                                                MaterialTheme.colorScheme.surface.copy(
                                                                                                    alpha = 0.85f
                                                                                                ),
                                                                                                Color.Transparent
                                                                                            )
                                                                                        )
                                                                                    )
                                                                                    .padding(4.dp)
                                                                            ) {
                                                                                Icon(
                                                                                    painterResource(
                                                                                        R.drawable.ic_edit
                                                                                    ),
                                                                                    "重新拍摄",
                                                                                    tint = MaterialTheme.colorScheme.onSurface,
                                                                                    modifier = Modifier.size(
                                                                                        14.dp
                                                                                    )
                                                                                )
                                                                            }
                                                                        }
                                                                        VerticalDivider(
                                                                            modifier = Modifier
                                                                                .height(24.dp)
                                                                                .padding(
                                                                                    horizontal = 3.dp
                                                                                )
                                                                        )
                                                                        var avatarModel by remember {
                                                                            mutableStateOf<Any?>(
                                                                                null
                                                                            )
                                                                        }
                                                                        LaunchedEffect(index) {
                                                                            avatarModel =
                                                                                runCatching {
                                                                                    val puid =
                                                                                        if (isSelfForSign && index == 0)
                                                                                            ChaoxingHttpClient.instance!!.puid
                                                                                        else
                                                                                            otherUserSessionForSignList.filterNotNull()
                                                                                                .getOrNull(
                                                                                                    if (isSelfForSign) index - 1 else index
                                                                                                )
                                                                                                ?.getSessionPuid(
                                                                                                    context
                                                                                                )
                                                                                    puid?.let {
                                                                                        ChaoxingAccountHelper.getCachedAvatar(
                                                                                            context,
                                                                                            it.toString(),
                                                                                            ChaoxingAccountHelper.getAvatarUrl(
                                                                                                it
                                                                                            )
                                                                                        )
                                                                                    }
                                                                                }.onFailure {
                                                                                    if (it is CancellationException) throw it
                                                                                }.getOrNull()
                                                                        }
                                                                        AsyncImage(
                                                                            model = avatarModel,
                                                                            imageLoader = imageLoader,
                                                                            contentDescription = "头像",
                                                                            contentScale = ContentScale.Crop,
                                                                            modifier = Modifier
                                                                                .size(18.dp)
                                                                                .clip(
                                                                                    RoundedCornerShape(
                                                                                        3.dp
                                                                                    )
                                                                                )
                                                                        )
                                                                        Text(
                                                                            text = combinedUserList.getOrNull(
                                                                                index
                                                                            ).orEmpty(),
                                                                            fontSize = 10.sp,
                                                                            maxLines = 1,
                                                                            overflow = TextOverflow.Ellipsis,
                                                                            modifier = Modifier
                                                                                .weight(0.45f)
                                                                                .padding(start = 3.dp)
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                },
                                                confirmButton = {
                                                    Button(onClick = {
                                                        hapticFeedback.performHapticFeedback(
                                                            HapticFeedbackType.ContextClick
                                                        )
                                                        isShowPhotoConfirmDialog = false
                                                        isCamera = false
                                                        signHandler.startSigning(
                                                            bitmapList,
                                                            isSelfForSign,
                                                            otherUserSessionForSignList,
                                                            hapticFeedback,
                                                            coroutineScope,
                                                            snackbarHost
                                                        )
                                                    }) {
                                                        Text("签到")
                                                    }
                                                },
                                                dismissButton = {
                                                    Button(onClick = {
                                                        hapticFeedback.performHapticFeedback(
                                                            HapticFeedbackType.ContextClick
                                                        )
                                                        isShowPhotoConfirmDialog = false
                                                        isCamera = false
                                                        isSigning.value = false
                                                        coroutineScope.launch {
                                                            snackbarHost.showSnackbar("已保存照片，暂不签到")
                                                        }
                                                    }) {
                                                        Text("保存但暂不签到")
                                                    }
                                                })
                                        }
                                    }

                                    false -> {
                                        BackHandler(isSignForOther == false) {
                                            isSignForOther = null
                                        }
                                        val isNeedPermission =
                                            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                                        val permissionState = if (isNeedPermission) {
                                            rememberMultiplePermissionsState(listOf(android.Manifest.permission.READ_EXTERNAL_STORAGE))
                                        } else null

                                        if (isNeedPermission && permissionState?.allPermissionsGranted != true) {
                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text("请授予应用读取图片权限")
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Button(
                                                    onClick = {
                                                        hapticFeedback.performHapticFeedback(
                                                            HapticFeedbackType.ContextClick
                                                        )
                                                        permissionState?.launchMultiplePermissionRequest()
                                                    },
                                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                                ) {
                                                    Text("授予")
                                                }
                                            }
                                        } else {
                                            if (isShowPhotoPicker) ChaoxingCloudDriveHelper.GetPhotoFromMediaStore { uri ->
                                                if (uri == null) {
                                                    return@GetPhotoFromMediaStore
                                                }
                                                coroutineScope.launch {
                                                    runCatching {
                                                        val currentHttpClient =
                                                            ChaoxingHttpClient.instance!!
                                                        val bitmap =
                                                            withContext(Dispatchers.IO) {
                                                                context.contentResolver.decodePhotoBitmap(
                                                                    uri
                                                                )
                                                            }
                                                                ?: throw ChaoxingPhotoSigner.ChaoxingPhotoSignException(
                                                                    "无法读取照片"
                                                                )
                                                        randomizeStylizeImage(bitmap).also {
                                                            bitmap.recycle()
                                                        }.let { stylized ->
                                                            ChaoxingCloudDriveHelper.uploadImage(
                                                                currentHttpClient,
                                                                stylized
                                                            ).also { stylized.recycle() }
                                                        }.let { objectId ->
                                                            if (signer.signByImage(objectId)) {
                                                                captchaValidateParams =
                                                                    signer to { captchaResult ->
                                                                        captchaResult.onSuccess { resolution ->
                                                                            signer.signByImage(
                                                                                objectId,
                                                                                resolution.validate
                                                                            )
                                                                            coroutineScope.launch {
                                                                                ChaoxingRecommendHelper.recordRecommendEvent(
                                                                                    context,
                                                                                    destination.classId,
                                                                                    destination.courseId,
                                                                                    ChaoxingHttpClient.instance!!
                                                                                )
                                                                            }
                                                                            isSignSuccess = true
                                                                            hapticFeedback.performHapticFeedback(
                                                                                HapticFeedbackType.Confirm
                                                                            )
                                                                        }.onFailure {
                                                                            it.snackbarReport(
                                                                                snackbarHost,
                                                                                coroutineScope,
                                                                                "验证码校验错误",
                                                                                hapticFeedback
                                                                            )
                                                                        }
                                                                    }
                                                            } else isSignSuccess = true
                                                            UMengHelper.onSignPhotoEvent(
                                                                context,
                                                                ChaoxingHttpClient.instance!!.name
                                                            )
                                                        }
                                                    }.onFailure {
                                                        it.snackbarReport(
                                                            snackbarHost,
                                                            coroutineScope,
                                                            "签到失败", hapticFeedback
                                                        )
                                                    }
                                                    isShowPhotoPicker = false
                                                }
                                            }
                                            Crossfade(isSignSuccess) { v ->
                                                if (v) {
                                                    Column(
                                                        modifier = Modifier.fillMaxSize(),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center
                                                    ) {
                                                        Icon(
                                                            painterResource(R.drawable.ic_check_px80),
                                                            ""
                                                        )
                                                        Text("签到成功")
                                                        Button(onClick = {
                                                            navBack()
                                                        }) { Text("返回") }
                                                    }
                                                } else {
                                                    Column(
                                                        modifier = Modifier.fillMaxSize(),
                                                        verticalArrangement = Arrangement.Center,
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        if (signoffEntity != null)
                                                            SignOutRedirectTips(
                                                                signoffEntity!!
                                                            ) {
                                                                navToOtherSign(it)
                                                            }
                                                        Button(onClick = {
                                                            hapticFeedback.performHapticFeedback(
                                                                HapticFeedbackType.ContextClick
                                                            )
                                                            isShowPhotoPicker = true
                                                        }) {
                                                            Text("选择图片")
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            CenterCircularProgressIndicator()
                        }
                    }
                } else if (c != null) {
                    Box(
                        modifier = Modifier.padding(8.dp, 0.dp, 8.dp, 8.dp)
                    ) {
                        NotReadyToSignNoticeComponent({
                            signActivityStatus = ChaoxingSignActivityStatus.READY_TO_SIGN
                            isForSelf = true
                        }, onDismiss = {
                            signActivityStatus = ChaoxingSignActivityStatus.READY_TO_SIGN
                        }, isExpiredSign = c == ChaoxingSignActivityStatus.EXPIRED) {
                            navBack()
                        }
                        if (destination.startTime != null)
                            SignPotentialWarningTips(
                                destination.startTime,
                                destination.endTime,
                                destination.isLate,
                                isPadding = true
                            )
                    }
                } else {
                    CenterCircularProgressIndicator()
                }
            }
        }
    }
}
