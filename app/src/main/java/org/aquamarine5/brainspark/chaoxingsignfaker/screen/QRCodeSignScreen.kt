/*
 * Copyright (c) 2025-2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.screen

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RichTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import org.aquamarine5.brainspark.chaoxingsignfaker.R
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingAccountHelper
import android.graphics.BitmapFactory
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingCloudDriveHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingCourseHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingFaceHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpClient
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpRequesterPool
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingOtherUserHelper.getSessionPuid
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingSignHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CaptchaHandlerDialog
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CaptchaHandlerParams
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CenterCircularProgressIndicator
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CommonCardTip
import org.aquamarine5.brainspark.chaoxingsignfaker.components.FaceRecognitionComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.FaceRecognitionNewFeatureTips
import org.aquamarine5.brainspark.chaoxingsignfaker.components.GetLocationComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.NetworkExceptionComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.NewFeatureTipsCard
import org.aquamarine5.brainspark.chaoxingsignfaker.components.NotReadyToSignNoticeComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.OldSignVersionWarningTips
import org.aquamarine5.brainspark.chaoxingsignfaker.components.OtherUserSelectorComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.QRCodeScanComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.SaveFaceImagesDialog
import org.aquamarine5.brainspark.chaoxingsignfaker.components.SignOutRedirectTips
import org.aquamarine5.brainspark.chaoxingsignfaker.components.SignPotentialWarningTips
import org.aquamarine5.brainspark.chaoxingsignfaker.components.SponsorPopupDialog
import org.aquamarine5.brainspark.chaoxingsignfaker.components.SwitchToChaoxingAppUiStyleTipsDialog
import org.aquamarine5.brainspark.chaoxingsignfaker.components.cloneSessionGuard
import org.aquamarine5.brainspark.chaoxingsignfaker.components.httpClientGuard
import org.aquamarine5.brainspark.chaoxingsignfaker.components.toChaoxingLocationSignEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.datastore.ChaoxingOtherUserSession
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingLocationSignEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingQRCodeParseResult
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignActivityEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignActivityStatus
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignOutEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignResult
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignStatus
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.SignDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingQRCodeSigner
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingSignHandler
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingSigner
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingUploadedFaceInformation
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingPredictableException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.FaceRecognitionImageStatus
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalImageLoader
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalSnackbarHostState
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.UMengHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.chaoxingDataStore
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.displaySnackbar
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.isDevelopedMode
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.rememberFaceRecognitionData
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.requirePredictable
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.saveSelectedLocation
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.sentryReport
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.snackbarReport
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.seconds

@Serializable
data class QRCodeSignDestination(
    override val activeId: Long,
    override val classId: Int,
    override val courseId: Long,
    val extContent: String,
    val startTime: Long?,
    override val endTime: Long?,
    val isLate: Boolean,
    override val isCloneSession: Boolean,
    override val isOldSignVersion: Boolean = false,
    override val chatId: Long? = null,
    val staticQRCode: String? = null
) : SignDestination {
    companion object {
        fun parseFromSignActivityEntity(
            activityEntity: ChaoxingSignActivityEntity,
            isLate: Boolean,
            isCloneSession: Boolean
        ): QRCodeSignDestination {
            return QRCodeSignDestination(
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QRCodeSignScreen(
    destination: QRCodeSignDestination,
    navToOtherUser: () -> Unit,
    navToOtherSign: (SignDestination) -> Unit,
    navBack: () -> Unit
) {
    if (!cloneSessionGuard(destination.isCloneSession, onCloneInvalid = navBack)) return
    val client = httpClientGuard(onNavigateBack = navBack) ?: return
    var signActivityStatus by remember { mutableStateOf<ChaoxingSignActivityStatus?>(null) }
    var isCurrentAlreadySigned by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val signer = remember(client) {
        ChaoxingQRCodeSigner(
            client,
            destination
        )
    }
    val context = LocalContext.current
    val currentUserEntity = ChaoxingHttpClient.instance?.userEntity
    val resources = LocalResources.current
    val snackbarHost = LocalSnackbarHostState.current
    val isSigning = remember { mutableStateOf(false) }
    var isMapRequired by remember { mutableStateOf(false) }
    var isChaoxingAppUiStyle by remember { mutableStateOf(false) }
    var isShowSwitchToChaoxingAppUiStyleTips by remember { mutableStateOf(false) }
    var signoffData by remember { mutableStateOf<ChaoxingSignOutEntity?>(null) }
    var captchaValidateParams by remember {
        mutableStateOf<CaptchaHandlerParams<ChaoxingQRCodeSigner>>(
            null
        )
    }
    val faceRecognitionData = rememberFaceRecognitionData()
    val hapticFeedback = LocalHapticFeedback.current
    var isFetchedFailure by remember { mutableStateOf<Result<*>?>(null) }
    val isDisplayFaceRecognitionImageNewFeatureTips = remember { mutableStateOf(false) }
    val isDisplayQRCodeKeepScanningNewFeatureTips = remember { mutableStateOf(false) }
    if (captchaValidateParams != null) {
        CaptchaHandlerDialog(
            captchaValidateParams!!.first,
            captchaValidateParams!!.second,
            onDismiss = {
                captchaValidateParams = null
            })
    }
    var isFaceRequired by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        context.chaoxingDataStore.data.first().let {
            isChaoxingAppUiStyle = it.preferences.isChaoxingAppUiStyle
            isDisplayFaceRecognitionImageNewFeatureTips.value =
                !it.learntTooltips.saveFaceRecognitionImagesToLocal
            isDisplayQRCodeKeepScanningNewFeatureTips.value =
                !it.learntTooltips.qrCodeSupportKeepScanning
            isShowSwitchToChaoxingAppUiStyleTips =
                !it.learntTooltips.showSwitchToChaoxingAppUiStyleTips
        }
        isFetchedFailure = runCatching {
            val data = if (destination.isCloneSession) {
                ChaoxingHttpClient.cloneInstance!!.let { cloneHttpClient ->
                    ChaoxingQRCodeSigner(cloneHttpClient, destination).let {
                        isFaceRequired = it.isFaceRequired()
                        signActivityStatus = it.preSign(context)
                        it.getQRCodeSignInfo()
                    }
                }
            } else {
                isFaceRequired = signer.isFaceRequired()
                signActivityStatus = signer.preSign(context)
                signer.getQRCodeSignInfo()
            }
            isMapRequired = data.first.isPositionRequired
            signoffData = data.second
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
                            ChaoxingHttpClient.cloneInstance!!.let { cloneHttpClient ->
                                ChaoxingQRCodeSigner(cloneHttpClient, destination).let {
                                    isFaceRequired = it.isFaceRequired()
                                    signActivityStatus = it.preSign(context)
                                    it.getQRCodeSignInfo()
                                }
                            }
                        } else {
                            isFaceRequired = signer.isFaceRequired()
                            signActivityStatus = signer.preSign(context)
                            signer.getQRCodeSignInfo()
                        }
                        isMapRequired = data.first.isPositionRequired
                        signoffData = data.second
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
                if (c != null && c != ChaoxingSignActivityStatus.READY_TO_SIGN) {
                    Box(
                        modifier = Modifier.padding(8.dp, 0.dp, 8.dp, 8.dp)
                    ) {
                        NotReadyToSignNoticeComponent(onSignForOtherUser = {
                            signActivityStatus = ChaoxingSignActivityStatus.READY_TO_SIGN
                            isCurrentAlreadySigned = true
                        }, onDismiss = {
                            signActivityStatus = ChaoxingSignActivityStatus.READY_TO_SIGN
                        }, isExpiredSign = c == ChaoxingSignActivityStatus.EXPIRED) { navBack() }

                        if (destination.startTime != null)
                            SignPotentialWarningTips(
                                destination.startTime,
                                destination.endTime,
                                destination.isLate,
                                isPadding = true
                            )
                    }
                } else if (c == ChaoxingSignActivityStatus.READY_TO_SIGN) {
                    var isSelfForSign by remember { mutableStateOf(false) }
                    var isQRCodeScanning by remember { mutableStateOf(false) }
                    val isQRCodeScanPause = remember { mutableStateOf(false) }
                    val isQRCodeParsing = remember { mutableStateOf(false) }
                    var isQRCodeIllegal by remember { mutableStateOf(false) }
                    var isMapGetting by remember { mutableStateOf(false) }
                    var qrcodeIllegalText by remember { mutableStateOf("二维码不合法") }
                    var signUserList by remember {
                        mutableStateOf<List<ChaoxingOtherUserSession?>>(
                            emptyList()
                        )
                    }
                    var isQrContinuousActive by remember { mutableStateOf(false) }
                    var qrCurrentTarget: Int? by remember { mutableStateOf(null) }
                    var qrQueueTargets by remember { mutableStateOf<List<Int>>(emptyList()) }
                    var qrQueueNames by remember { mutableStateOf<List<String>>(emptyList()) }
                    var qrQueueAvatars by remember { mutableStateOf<List<String?>>(emptyList()) }
                    var latestEnc by remember {
                        mutableStateOf<ChaoxingQRCodeParseResult?>(null)
                    }
                    var lastCheckedEnc by remember { mutableStateOf<String?>(null) }
                    var expiredEnc by remember { mutableStateOf<String?>(null) }
                    var encWaiter: CancellableContinuation<ChaoxingQRCodeParseResult>? by remember {
                        mutableStateOf(null)
                    }
                    var continuousJob by remember { mutableStateOf<Job?>(null) }
                    var expiredRefreshJob by remember { mutableStateOf<Job?>(null) }

                    var getQRCodeContinuation: CancellableContinuation<ChaoxingQRCodeParseResult>? by
                    remember {
                        mutableStateOf(
                            null
                        )
                    }
                    var locationData by remember { mutableStateOf<ChaoxingLocationSignEntity?>(null) }
                    LaunchedEffect(Unit) {
                        context.chaoxingDataStore.data.first().let { data ->
                            if (data.containsClassSelectedLocation(destination.classId)) {
                                locationData = data.getClassSelectedLocationOrThrow(
                                    destination.classId
                                ).toChaoxingLocationSignEntity()
                            }
                        }
                    }
                    var job by remember { mutableStateOf<Job?>(null) }
                    val userSelections = remember { mutableStateListOf(true) }
                    val signStatus =
                        remember { mutableStateListOf(ChaoxingSignStatus(hapticFeedback)) }

                    var isSponsor by remember { mutableStateOf(false) }
                    if (isSponsor) {
                        SponsorPopupDialog()
                    }
                    var isFaceImageCaptured by remember { mutableStateOf(false) }
                    var showFaceSaveDialog by remember { mutableStateOf(false) }
                    var sponsorPendingAfterFaceSave by remember { mutableStateOf(false) }
                    if (showFaceSaveDialog) {
                        SaveFaceImagesDialog(
                            faceRecognitionData,
                            signUserList
                        ) {
                            if (sponsorPendingAfterFaceSave) {
                                coroutineScope.launch {
                                    delay(ChaoxingSignHelper.TIMEOUT_SHOW_SPONSOR_AFTER_ALL_SIGNED)
                                    isSponsor = true
                                    sponsorPendingAfterFaceSave = false
                                }
                            }
                            showFaceSaveDialog = false
                        }
                    }
                    val signHandler = remember(isFaceRequired) {
                        ChaoxingSignHandler(
                            context = context,
                            signTimeSpan = ChaoxingSignHandler.SHORT_SIGN_TIME_SPAN,
                            getSignRealtimeParameter = {
                                val staticQRCode = destination.staticQRCode
                                if (staticQRCode != null)
                                    ChaoxingQRCodeParseResult(
                                        destination.activeId,
                                        staticQRCode,
                                        null
                                    )
                                else suspendCancellableCoroutine { continuation ->
                                    getQRCodeContinuation?.cancel()
                                    getQRCodeContinuation = continuation
                                    isQRCodeScanPause.value = false
                                    isQRCodeParsing.value = false
                                    isQRCodeScanning = true
                                }
                            },
                            onSelfSigning = { value ->
                                val selfPhoneNumber =
                                    ChaoxingHttpClient.instance!!.phoneNumber
                                runCatching {
                                    val faceInformation =
                                        if (isFaceRequired) {
                                            faceRecognitionData.faceImageObjectIds.getOrPut(
                                                selfPhoneNumber
                                            ) {
                                                val (originalImage, stylizedImage) =
                                                    faceRecognitionData.capturedBitmaps.remove(
                                                        selfPhoneNumber
                                                    )
                                                        ?: throw ChaoxingPredictableException(
                                                            "未拍摄人脸照片，无法上传"
                                                        )
                                                faceRecognitionData.signUsedFaceBitmaps[selfPhoneNumber] =
                                                    stylizedImage
                                                ChaoxingUploadedFaceInformation(
                                                    ChaoxingCloudDriveHelper.uploadImage(
                                                        ChaoxingHttpClient.instance!!,
                                                        stylizedImage
                                                    ),
                                                    originalImage,
                                                    stylizedImage
                                                )
                                            }
                                        } else null
                                    if (signer.sign(
                                            value,
                                            locationData,
                                            faceInformation,
                                            context
                                        )
                                    ) {
                                        val resolution =
                                            suspendCancellableCoroutine { continuation ->
                                                captchaValidateParams =
                                                    signer to { captchaResult ->
                                                        if (continuation.isActive)
                                                            continuation.resumeWith(captchaResult)
                                                    }
                                            }
                                        signer.sign(
                                            value,
                                            locationData,
                                            faceInformation,
                                            context,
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
                                }.onFailure {
                                    if (it is ChaoxingQRCodeSigner.QRCodeExpiredException)
                                        expiredEnc = value.enc
                                    if (it is ChaoxingSigner.WrongPositionException &&
                                        it.isAlreadyDisabledRandomizedLocation
                                    ) locationData = null
                                }
                            },
                            onSigningFinished = { _, name, isOtherUser ->
                                coroutineScope.launch {
                                    UMengHelper.onSignQRCodeEvent(
                                        context,
                                        name,
                                        isOtherUser
                                    )
                                }
                                locationData?.saveSelectedLocation(
                                    context, destination.classId, coroutineScope
                                ) {
                                    locationData = it
                                }
                            },
                            onOtherUserSigning = { value, session, bypassChecking, _ ->
                                runCatching {
                                    (if (isFaceRequired) ChaoxingHttpRequesterPool.getClient(
                                        context,
                                        session.phoneNumber
                                    ) else ChaoxingHttpRequesterPool.getRequester(
                                        context,
                                        session.phoneNumber
                                    ))
                                        .let { client ->
                                            val faceInformation =
                                                if (isFaceRequired) {
                                                    faceRecognitionData.faceImageObjectIds.getOrPut(
                                                        session.phoneNumber
                                                    ) {
                                                        val (originalImage, stylizedImage) =
                                                            faceRecognitionData.capturedBitmaps.remove(
                                                                session.phoneNumber
                                                            ) ?: throw ChaoxingPredictableException(
                                                                "未拍摄${session.name}的人脸照片，无法上传"
                                                            )
                                                        faceRecognitionData.signUsedFaceBitmaps[session.phoneNumber] =
                                                            stylizedImage
                                                        ChaoxingUploadedFaceInformation(
                                                            ChaoxingCloudDriveHelper.uploadImage(
                                                                client,
                                                                stylizedImage
                                                            ),
                                                            originalImage,
                                                            stylizedImage
                                                        )
                                                    }
                                                } else null
                                            ChaoxingQRCodeSigner(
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
                                                if (sign(
                                                        value,
                                                        locationData,
                                                        faceInformation,
                                                        context
                                                    )
                                                ) {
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
                                                    sign(
                                                        value,
                                                        locationData,
                                                        faceInformation,
                                                        context,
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
                                }.onFailure {
                                    if (it is ChaoxingQRCodeSigner.QRCodeExpiredException)
                                        expiredEnc = value.enc
                                    if (it is ChaoxingSigner.WrongPositionException &&
                                        it.isAlreadyDisabledRandomizedLocation
                                    ) locationData = null
                                }

                            },
                            onAllSigningFinished = { isSuccessful ->
                                isSigning.value = false
                                if (isQrContinuousActive) {
                                    isQrContinuousActive = false
                                    qrCurrentTarget = null
                                    isQRCodeScanning = false
                                    isQRCodeScanPause.value = true
                                    isQRCodeParsing.value = false
                                    encWaiter?.cancel()
                                    encWaiter = null
                                    expiredRefreshJob?.cancel()
                                    expiredRefreshJob = null
                                }
                                if (isSuccessful) {
                                    if (faceRecognitionData.newImagePhones.isNotEmpty()) {
                                        sponsorPendingAfterFaceSave = true
                                        showFaceSaveDialog = true
                                    } else coroutineScope.launch {
                                        delay(ChaoxingSignHelper.TIMEOUT_SHOW_SPONSOR_AFTER_ALL_SIGNED)
                                        isSponsor = true
                                    }
                                }
                            },
                            destination = destination,
                            userSelections = userSelections,
                            signStatus = signStatus,
                            faceRecognitionData = faceRecognitionData.takeIf { isFaceRequired },
                        )
                    }

                    fun reportQRCodeExpiredTips() {
                        isQRCodeIllegal = true
                        qrcodeIllegalText = "二维码已过期"
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
                        job?.cancel()
                        job = coroutineScope.launch {
                            delay(1.seconds)
                            isQRCodeIllegal = false
                        }
                    }

                    fun beginQRContinuousSigning() {
                        val staticParseResult = destination.staticQRCode?.let {
                            ChaoxingQRCodeParseResult(destination.activeId, it, null)
                        }
                        encWaiter?.cancel()
                        encWaiter = null
                        getQRCodeContinuation?.cancel()
                        getQRCodeContinuation = null
                        latestEnc = null
                        lastCheckedEnc = null
                        expiredEnc = null
                        expiredRefreshJob?.cancel()
                        expiredRefreshJob = null
                        val targets = buildList {
                            if (isSelfForSign) add(-1)
                            signUserList.forEachIndexed { index, session ->
                                if (session != null) add(index)
                            }
                        }
                        qrQueueTargets = targets
                        qrQueueNames = targets.map { target ->
                            if (target == -1) ChaoxingHttpClient.instance!!.name
                            else signUserList[target]!!.name
                        }
                        qrQueueAvatars = targets.map { target ->
                            if (target == -1) currentUserEntity?.pic.orEmpty()
                            else null
                        }
                        qrCurrentTarget = targets.firstOrNull()
                        isQrContinuousActive = true
                        isQRCodeScanPause.value = false
                        isQRCodeParsing.value = false
                        isQRCodeIllegal = false
                        isQRCodeScanning = staticParseResult == null
                        coroutineScope.launch(Dispatchers.IO) {
                            runCatching {
                                val avatars = targets.map { target ->
                                    if (target == -1) currentUserEntity?.pic.orEmpty()
                                    else {
                                        val session = signUserList[target]!!
                                        runCatching {
                                            session.getSessionPuid(context)?.let {
                                                ChaoxingAccountHelper.getAvatarUrl(it)
                                            }
                                        }.getOrNull()
                                    }
                                }
                                withContext(Dispatchers.Main) {
                                    qrQueueAvatars = avatars
                                }
                            }
                        }
                        continuousJob?.cancel()
                        if (staticParseResult == null) {
                            expiredRefreshJob = coroutineScope.launch {
                                while (isQrContinuousActive) {
                                    delay(1.5.seconds)
                                    val current = latestEnc ?: continue
                                    val currentEnc = current.enc ?: continue
                                    if (currentEnc != expiredEnc) continue
                                    val isExpired = signer.isQRCodeExpired(current)
                                    if (isExpired == true) expiredEnc = currentEnc
                                    reportQRCodeExpiredTips()
                                }
                            }
                        }
                        continuousJob = signHandler.startContinuousSigning(
                            isSelfForSign,
                            signUserList,
                            hapticFeedback,
                            coroutineScope,
                            snackbarHost,
                            getFreshEnc = {
                                if (staticParseResult != null) staticParseResult
                                else {
                                    var parseResult: ChaoxingQRCodeParseResult
                                    do {
                                        parseResult = latestEnc?.takeIf {
                                            it.enc == null || it.enc != expiredEnc
                                        }
                                            ?: suspendCancellableCoroutine<ChaoxingQRCodeParseResult> { continuation ->
                                                encWaiter?.cancel()
                                                encWaiter = continuation
                                                continuation.invokeOnCancellation {
                                                    if (encWaiter == continuation) encWaiter = null
                                                }
                                            }
                                    } while (parseResult.enc != null && parseResult.enc == expiredEnc)
                                    parseResult
                                }
                            },
                            onCurrentTargetChanged = {
                                qrCurrentTarget = it
                            }
                        )
                    }

                    fun closeQRContinuousSigning() {
                        continuousJob?.cancel()
                        continuousJob = null
                        expiredRefreshJob?.cancel()
                        expiredRefreshJob = null
                        encWaiter?.cancel()
                        encWaiter = null
                        getQRCodeContinuation?.cancel()
                        getQRCodeContinuation = null
                        signStatus.forEach {
                            if (it.isSuccess.value == null) it.isLoading.value = false
                        }
                        isQrContinuousActive = false
                        qrCurrentTarget = null
                        isSigning.value = false
                        isQRCodeScanning = false
                        isQRCodeParsing.value = false
                        isQRCodeScanPause.value = true
                        isQRCodeIllegal = false
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(0f)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(8.dp, 4.dp, 8.dp, 0.dp)
                        ) {
                            OtherUserSelectorComponent(
                                navToOtherUser = {
                                    navToOtherUser()
                                },
                                signStatus = signStatus,
                                isCurrentAlreadySigned = isCurrentAlreadySigned,
                                userSelections = userSelections,
                                faceRecognitionData = faceRecognitionData.takeIf { isFaceRequired },
                                prefixTipsContent = {
                                    if (destination.isOldSignVersion)
                                        OldSignVersionWarningTips()
                                    if (signoffData != null)
                                        SignOutRedirectTips(
                                            signoffData!!
                                        ) {
                                            navToOtherSign(it)
                                        }
                                    CommonCardTip(
                                        R.drawable.ic_info,
                                        Color.DarkGray,
                                        "自己不在课堂现场时，必须需要另一名在场的用户为你代签，随地大小签不支持破解二维码签到。",
                                    )
                                    if (destination.startTime != null)
                                        SignPotentialWarningTips(
                                            destination.startTime,
                                            destination.endTime,
                                            destination.isLate
                                        )
                                    if (isFaceRequired) {
                                        FaceRecognitionNewFeatureTips(
                                            isDisplayFaceRecognitionImageNewFeatureTips
                                        )
                                    }
                                },
                                isSigning = isSigning,
                                onRetrySignAction = { index, session, bypassChecking ->
                                    signHandler.retryOtherUserSigning(
                                        session,
                                        index,
                                        bypassChecking,
                                        hapticFeedback,
                                        coroutineScope,
                                        snackbarHost
                                    ).onFailure {
                                        if (it is ChaoxingSigner.WrongPositionException &&
                                            it.isAlreadyDisabledRandomizedLocation
                                        ) locationData = null
                                    }
                                }, isCloneSession = destination.isCloneSession,
                                hasSignRealtimeParameter = signHandler.hasSignRealtimeParameter,
                                suffixContent = {
                                    val tooltipState = rememberTooltipState(isPersistent = true)
                                    LaunchedEffect(Unit) {
                                        context.chaoxingDataStore.data.first().let {
                                            if (!it.learntTooltips.restoreLocationOfQRCodeSign) {
                                                tooltipState.show()
                                            }
                                        }
                                    }
                                    AnimatedVisibility(
                                        locationData != null,
                                        enter = slideInHorizontally()
                                    ) {
                                        TooltipBox(
                                            onDismissRequest = {},
                                            positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                                                TooltipAnchorPosition.Below,
                                                13.dp
                                            ),
                                            hasAction = true,
                                            tooltip = {
                                                RichTooltip(
                                                    maxWidth = 200.dp,
                                                    caretShape = TooltipDefaults.caretShape(
                                                        DpSize(14.dp, 7.dp)
                                                    )
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center,
                                                        modifier = Modifier.padding(
                                                            2.dp,
                                                            6.dp,
                                                            0.dp,
                                                            6.dp
                                                        )
                                                    ) {
                                                        Text(
                                                            "现在二维码签到的位置会自动保存起来，再次扫码签到时就无需重新获取位置。",
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        IconButton(
                                                            onClick = {
                                                                tooltipState.dismiss()
                                                                coroutineScope.launch(Dispatchers.IO) {
                                                                    context.chaoxingDataStore.updateData {
                                                                        it.toBuilder()
                                                                            .setLearntTooltips(
                                                                                it.learntTooltips.toBuilder()
                                                                                    .setRestoreLocationOfQRCodeSign(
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
                                            }, state = tooltipState
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        "选定的签到位置：",
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(locationData?.address ?: "地址获取中...")
                                                }
                                                Button(onClick = {
                                                    isMapGetting = true
                                                }) {
                                                    Text("重新获取位置")
                                                }
                                            }
                                        }
                                    }
                                    NewFeatureTipsCard(
                                        isDisplayQRCodeKeepScanningNewFeatureTips,
                                        tipsText = "在新版本中，如果需要为很多人进行动态的二维码签到，请手持手机保持在扫描二维码界面，等待为所有用户签到完毕后扫描页面会自动退出，无需担心二维码已过期的问题。"
                                    ) {
                                        context.chaoxingDataStore.updateData {
                                            it.toBuilder().setLearntTooltips(
                                                it.learntTooltips.toBuilder()
                                                    .setQrCodeSupportKeepScanning(true)
                                                    .build()
                                            ).build()
                                        }
                                    }
                                }
                            ) { isSelf, otherUserSessionList, _ ->
                                isSigning.value = true
                                isSelfForSign = isSelf
                                signUserList = otherUserSessionList

                                coroutineScope.launch {
                                    if (isFaceRequired) {
                                        val selectedPhoneNumbers = buildList {
                                            if (isSelf) add(ChaoxingHttpClient.instance!!.phoneNumber)
                                            addAll(
                                                otherUserSessionList.filterNotNull()
                                                    .map { it.phoneNumber })
                                        }
                                        val storedImages =
                                            ChaoxingFaceHelper.storedFaceRecognitionImages.getValue(
                                                context
                                            )
                                        selectedPhoneNumbers.forEach { phoneNumber ->
                                            val images = storedImages[phoneNumber].orEmpty()
                                            val candidate =
                                                if (phoneNumber in faceRecognitionData.failedPhoneNumbers)
                                                    images.filter {
                                                        !it.isFailureBefore && it.useCount > 0
                                                    }.randomOrNull()
                                                else images.randomOrNull()
                                            candidate?.let { image ->
                                                faceRecognitionData.storedFaceImageObjectIds[phoneNumber] =
                                                    image.objectId
                                                BitmapFactory.decodeFile(
                                                    ChaoxingFaceHelper.getFaceImageFile(
                                                        context,
                                                        image.objectId
                                                    ).path
                                                )?.let { storedBitmap ->
                                                    faceRecognitionData.faceImageObjectIds[phoneNumber] =
                                                        ChaoxingUploadedFaceInformation(
                                                            image.objectId,
                                                            storedBitmap,
                                                            storedBitmap
                                                        )
                                                }
                                            }
                                        }
                                    }
                                    if (isFaceRequired && (
                                                (isSelf && ChaoxingHttpClient.instance!!.phoneNumber !in faceRecognitionData.faceImageObjectIds.keys) ||
                                                        otherUserSessionList.any { it != null && it.phoneNumber !in faceRecognitionData.faceImageObjectIds.keys }
                                                )
                                    ) {
                                        isFaceImageCaptured = true
                                    } else if (isMapRequired && locationData == null) {
                                        isMapGetting = true
                                    } else {
                                        beginQRContinuousSigning()
                                    }
                                }
                            }
                        }
                        AnimatedVisibility(
                            isFaceImageCaptured,
                            enter = slideInHorizontally(
                                initialOffsetX = { it },
                                animationSpec = tween(300)
                            ),
                            exit = slideOutHorizontally(
                                animationSpec = tween(400),
                                targetOffsetX = { (it * 1.5).toInt() }
                            ),
                            modifier = Modifier.zIndex(1f)
                        ) {
                            BackHandler {
                                isSigning.value = false
                                isFaceImageCaptured = false
                            }
                            FaceRecognitionComponent(mutableListOf<Pair<String, String>>().apply {
                                if (isSelfForSign && !faceRecognitionData.faceImageObjectIds.containsKey(
                                        ChaoxingHttpClient.instance!!.phoneNumber
                                    )
                                ) add(ChaoxingHttpClient.instance!!.phoneNumber to ChaoxingHttpClient.instance!!.name)
                                signUserList.forEach {
                                    if (it != null && !faceRecognitionData.faceImageObjectIds.containsKey(
                                            it.phoneNumber
                                        )
                                    ) add(it.phoneNumber to it.name)
                                }
                            }, onCancel = {
                                isSigning.value = false
                                isFaceImageCaptured = false
                            }) { bitmaps, isUseProfileImage ->
                                bitmaps.forEach { (string, images) ->
                                    faceRecognitionData.setStatus(
                                        if (isUseProfileImage) FaceRecognitionImageStatus.UseProfileImage
                                        else FaceRecognitionImageStatus.NewImageAdded,
                                        string,
                                        signUserList
                                    )
                                    faceRecognitionData.capturedBitmaps[string] = images
                                    if (!isUseProfileImage) {
                                        faceRecognitionData.newImagePhones.add(string)
                                    }
                                }
                                isFaceImageCaptured = false
                                if (isMapRequired && locationData == null)
                                    isMapGetting = true
                                else {
                                    beginQRContinuousSigning()
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(1f)
                        ) {
                            AnimatedVisibility(
                                isMapGetting,
                                enter =
                                    slideInHorizontally(
                                        initialOffsetX = { it },
                                        animationSpec = tween(300)
                                    ) + fadeIn(
                                        animationSpec = tween(300)
                                    ),
                                exit =
                                    slideOutHorizontally(
                                        animationSpec = tween(300),
                                        targetOffsetX = { it }) +
                                            fadeOut(animationSpec = tween(300)),
                                modifier = Modifier.zIndex(1f)
                            ) {
                                GetLocationComponent(
                                    classId = destination.classId,
                                    confirmButtonText = {
                                        Text("设置")
                                    }) {
                                    locationData = it
                                    isMapGetting = false
                                    beginQRContinuousSigning()
                                }
                                BackHandler(isMapGetting) {
                                    isSigning.value = false
                                    isMapGetting = false
                                }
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
                                BackHandler(isQRCodeScanning) {
                                    if (isQrContinuousActive) closeQRContinuousSigning()
                                    else {
                                        getQRCodeContinuation?.cancel()
                                        getQRCodeContinuation = null
                                        signStatus.forEach {
                                            if (it.isSuccess.value == null) it.isLoading.value =
                                                false
                                        }
                                        isSigning.value = false
                                        isQRCodeScanning = false
                                        isQRCodeParsing.value = false
                                        isQRCodeScanPause.value = false
                                        isQRCodeIllegal = false
                                    }
                                }
                                if (isShowSwitchToChaoxingAppUiStyleTips) {
                                    SwitchToChaoxingAppUiStyleTipsDialog(
                                        onSelect = { selected ->
                                            isChaoxingAppUiStyle = selected
                                            isShowSwitchToChaoxingAppUiStyleTips = false
                                        }
                                    )
                                } else {
                                QRCodeScanComponent(
                                    isQRCodeScanPause,
                                    isQRCodeParsing,
                                    isChaoxingAppUiStyle = isChaoxingAppUiStyle,
                                    onClose = {
                                        if (isQrContinuousActive) closeQRContinuousSigning()
                                        else {
                                            getQRCodeContinuation?.cancel()
                                            getQRCodeContinuation = null
                                            signStatus.forEach {
                                                if (it.isSuccess.value == null) it.isLoading.value =
                                                    false
                                            }
                                            isSigning.value = false
                                            isQRCodeParsing.value = false
                                            isQRCodeScanPause.value = false
                                            isQRCodeIllegal = false
                                            isQRCodeScanning = false
                                        }
                                    },
                                    onScanResult = { result ->
                                        if (isQrContinuousActive) {
                                            runCatching {
                                                ChaoxingQRCodeSigner.parseQRCode(result)
                                            }.onSuccess { parseResult ->
                                                if (expiredEnc == null || parseResult.enc != expiredEnc) {
                                                    isQRCodeIllegal = false
                                                    latestEnc = parseResult
                                                    encWaiter?.let { waiter ->
                                                        if (waiter.isActive) {
                                                            waiter.resume(parseResult)
                                                            encWaiter = null
                                                        }
                                                    }
                                                    if (lastCheckedEnc != parseResult.enc) {
                                                        lastCheckedEnc = parseResult.enc
                                                        coroutineScope.launch {
                                                            if (signer.isQRCodeExpired(parseResult) == true)
                                                                expiredEnc = parseResult.enc
                                                        }
                                                    }
                                                }
                                            }.onFailure {
                                                it.printStackTrace()
                                                (it as? ChaoxingQRCodeSigner.QRCodeParseException)?.let { exception ->
                                                    if (isDevelopedMode)
                                                        snackbarHost.displaySnackbar(
                                                            exception.rawValue,
                                                            coroutineScope
                                                        )
                                                    Log.w(
                                                        "ChaoxingQRCodeSigner",
                                                        exception.rawValue
                                                    )
                                                } ?: it.sentryReport()
                                                isQRCodeIllegal = true
                                                qrcodeIllegalText =
                                                    it.message ?: "二维码解析失败，不是正确码。"
                                                job?.cancel()
                                                job = coroutineScope.launch {
                                                    delay(2.seconds)
                                                    if (latestEnc != null) isQRCodeIllegal = false
                                                }
                                            }
                                            return@QRCodeScanComponent
                                        }
                                        if (getQRCodeContinuation?.isActive == true) {
                                            val continuation = getQRCodeContinuation!!
                                            getQRCodeContinuation = null
                                            isQRCodeScanning = false
                                            coroutineScope.launch {
                                                continuation.resumeWith(runCatching {
                                                    ChaoxingQRCodeSigner.parseQRCode(
                                                        result
                                                    ).also { parseResult ->
                                                        requirePredictable(
                                                            signer.isQRCodeExpired(parseResult) != true
                                                        ) { "二维码已过期" }
                                                    }
                                                })
                                            }
                                            return@QRCodeScanComponent
                                        }
                                        isSigning.value = true
                                        isQRCodeScanPause.value = true
                                        isQRCodeParsing.value = true
                                        runCatching {
                                            ChaoxingQRCodeSigner.parseQRCode(result)
                                        }.onSuccess { parseResult ->
                                            coroutineScope.launch {
                                                if (signer.isQRCodeExpired(parseResult) == true) {
                                                    isQRCodeIllegal = true
                                                    isQRCodeScanPause.value = true
                                                    qrcodeIllegalText = "二维码已过期"
                                                    hapticFeedback.performHapticFeedback(
                                                        HapticFeedbackType.Reject
                                                    )
                                                    job?.cancel()
                                                    job = coroutineScope.launch {
                                                        delay(1.seconds)
                                                        isQRCodeScanPause.value = false
                                                        delay(1.seconds)
                                                        isQRCodeIllegal = false
                                                    }
                                                    return@launch
                                                }
                                                val pendingSelf =
                                                    isSelfForSign && userSelections[0] && signStatus[0].isSuccess.value != true
                                                val pendingOthers =
                                                    signUserList.mapIndexed { index, session ->
                                                        if (session != null && userSelections[index + 1] && signStatus[index + 1].isSuccess.value != true) session
                                                        else null
                                                    }
                                                if (!pendingSelf && pendingOthers.all { session -> session == null }) {
                                                    isSigning.value = false
                                                    isQRCodeScanning = false
                                                    isQRCodeScanPause.value = true
                                                    isQRCodeParsing.value = false
                                                    return@launch
                                                }
                                                isQRCodeScanning = false
                                                signHandler.startSigning(
                                                    parseResult,
                                                    pendingSelf,
                                                    pendingOthers,
                                                    hapticFeedback,
                                                    coroutineScope,
                                                    snackbarHost
                                                )
                                            }
                                        }.onFailure {
                                            it.printStackTrace()
                                            (it as? ChaoxingQRCodeSigner.QRCodeParseException).let { exception ->
                                                if (exception == null)
                                                    it.sentryReport()
                                                else {
                                                    if (isDevelopedMode)
                                                        snackbarHost.displaySnackbar(
                                                            exception.rawValue,
                                                            coroutineScope
                                                        )
                                                    Log.w(
                                                        "ChaoxingQRCodeSigner",
                                                        exception.rawValue
                                                    )
                                                }
                                            }
                                            isQRCodeIllegal = true
                                            isQRCodeScanPause.value = true
                                            qrcodeIllegalText =
                                                it.message ?: "二维码解析失败，不是正确码。"
                                            job?.cancel()
                                            job = coroutineScope.launch {
                                                delay(1.seconds)
                                                isQRCodeScanPause.value = false
                                                delay(1.seconds)
                                                isQRCodeIllegal = false
                                            }
                                        }
                                    }) {
                                    Column(
                                        modifier = Modifier
                                            .offset(y = Dp(resources.displayMetrics.run {
                                                0.66f * heightPixels / density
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
                                                                BorderStroke(
                                                                    2.dp,
                                                                    Color(0xFFF1441D)
                                                                ),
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
                                                                BorderStroke(
                                                                    2.dp,
                                                                    Color(0xFF444444)
                                                                ),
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
                                                        Text("扫描签到二维码")
                                                    }
                                                }
                                            }
                                        }
                                        val currentTarget = qrCurrentTarget
                                        if (isQrContinuousActive && qrQueueTargets.isNotEmpty() && currentTarget != null) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            val outerStatusIndex =
                                                if (currentTarget == -1) 0 else currentTarget + 1
                                            val isOuterSuccess =
                                                signStatus.getOrNull(outerStatusIndex)?.isSuccess?.value == true
                                            val isDarkTheme = isSystemInDarkTheme()
                                            val queueChipBackground =
                                                if (isDarkTheme) Color(0xCC1C1C1C) else Color(
                                                    0xCCFFFFFF
                                                )
                                            val queueChipBorder =
                                                if (isDarkTheme) Color(0xFFBBBBBB) else Color(
                                                    0xFF444444
                                                )
                                            val queueChipContent =
                                                if (isDarkTheme) Color.White else Color.Black
                                            Row(
                                                modifier = Modifier
                                                    .background(
                                                        queueChipBackground,
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .border(
                                                        BorderStroke(2.dp, queueChipBorder),
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Text("为", color = queueChipContent)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Crossfade(targetState = qrCurrentTarget) { target ->
                                                    val currentPos =
                                                        qrQueueTargets.indexOf(target)
                                                            .coerceAtLeast(0)
                                                    val currentName =
                                                        qrQueueNames.getOrNull(currentPos) ?: ""
                                                    val currentAvatar =
                                                        qrQueueAvatars.getOrNull(currentPos)
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center
                                                    ) {
                                                        AsyncImage(
                                                            model = currentAvatar,
                                                            imageLoader = LocalImageLoader.current,
                                                            contentDescription = "头像",
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier
                                                                .size(24.dp)
                                                                .clip(RoundedCornerShape(5.dp))
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(currentName, color = queueChipContent)
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("签到中", color = queueChipContent)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                if (isOuterSuccess) {
                                                    Icon(
                                                        painterResource(R.drawable.ic_check),
                                                        contentDescription = "已签到",
                                                        tint = Color(0xFF4CAF50),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                } else {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(20.dp),
                                                        color = queueChipContent,
                                                        strokeWidth = 2.dp
                                                    )
                                                }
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
        }
    }
}
