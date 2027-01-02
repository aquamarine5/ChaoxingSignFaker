/*
 * Copyright (c) 2025-2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.Serializable
import org.aquamarine5.brainspark.chaoxingsignfaker.R
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingCourseHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpClient
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpRequesterPool
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingSignHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CaptchaHandlerDialog
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CaptchaHandlerParams
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CenterCircularProgressIndicator
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CommonCardTip
import org.aquamarine5.brainspark.chaoxingsignfaker.components.GetLocationComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.NetworkExceptionComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.NotReadyToSignNoticeComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.OldSignVersionWarningTips
import org.aquamarine5.brainspark.chaoxingsignfaker.components.OtherUserSelectorComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.SignOutRedirectTips
import org.aquamarine5.brainspark.chaoxingsignfaker.components.SignPotentialWarningTips
import org.aquamarine5.brainspark.chaoxingsignfaker.components.SponsorPopupDialog
import org.aquamarine5.brainspark.chaoxingsignfaker.components.cloneSessionGuard
import org.aquamarine5.brainspark.chaoxingsignfaker.components.httpClientGuard
import org.aquamarine5.brainspark.chaoxingsignfaker.components.toChaoxingLocationSignEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingLocationSignEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignActivityEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignActivityStatus
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignOutEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignResult
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignStatus
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.SignDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingPasswordSigner
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingSignHandler
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingSigner
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalSnackbarHostState
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.UMengHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.chaoxingDataStore
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.saveSelectedLocation
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.snackbarReport
import kotlin.time.Duration.Companion.seconds


@Serializable
data class PasswordSignDestination(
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
        ): PasswordSignDestination {
            return PasswordSignDestination(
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

private enum class PasswordCodeStatus {
    ENTERED, INPUTTING, PENDING, INCORRECT, CORRECT
}

@Composable
fun PasswordSignScreen(
    destination: PasswordSignDestination,
    navToCourseDetailDestination: () -> Unit,
    navToOtherSign: (SignDestination) -> Unit,
    navToOtherUserDestination: () -> Unit
) {
    if (!cloneSessionGuard(
            destination.isCloneSession,
            onCloneInvalid = navToCourseDetailDestination
        )
    ) return
    val client = httpClientGuard(onNavigateBack = navToCourseDetailDestination) ?: return
    var signActivityStatus by remember { mutableStateOf<ChaoxingSignActivityStatus?>(null) }
    var isSignForOther by remember { mutableStateOf(false) }
    val signer = remember(client) {
        ChaoxingPasswordSigner(
            client,
            destination
        )
    }
    var isSponsor by remember { mutableStateOf(false) }
    var numberCount by remember { mutableIntStateOf(-1) }
    if (isSponsor) {
        SponsorPopupDialog()
    }
    var captchaValidateParams by remember {
        mutableStateOf<CaptchaHandlerParams<ChaoxingPasswordSigner>>(
            null
        )
    }
    if (captchaValidateParams != null) {
        CaptchaHandlerDialog(
            captchaValidateParams!!.first,
            captchaValidateParams!!.second,
            onDismiss = {
                captchaValidateParams = null
            })
    }
    var isCheckingSuccess by remember { mutableStateOf<Boolean?>(null) }
    var signoffData by remember { mutableStateOf<ChaoxingSignOutEntity?>(null) }
    var isMapRequired by remember { mutableStateOf(false) }
    val snackbarHost = LocalSnackbarHostState.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val hapticFeedback = LocalHapticFeedback.current
    var isFetchedFailure by remember { mutableStateOf<Result<*>?>(null) }
    LaunchedEffect(Unit) {
        isFetchedFailure = runCatching {
            (if (destination.isCloneSession) {
                ChaoxingHttpClient.cloneInstance!!.let { client ->
                    ChaoxingPasswordSigner(
                        client,
                        destination
                    ).let {
                        signActivityStatus = it.preSign(context)
                        isMapRequired = it.isPositionRequired()
                        it.getPasswordInfo()
                    }
                }
            } else {
                signActivityStatus = signer.preSign(context)
                isMapRequired = signer.isPositionRequired()
                signer.getPasswordInfo()
            }).apply {
                numberCount = first
                signoffData = second
            }
        }.onFailure {
            it.snackbarReport(
                snackbarHost,
                coroutineScope,
                "获取签到信息失败",
                hapticFeedback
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
                        (if (destination.isCloneSession) {
                            ChaoxingHttpClient.cloneInstance!!.let { client ->
                                ChaoxingPasswordSigner(
                                    client,
                                    destination
                                ).let {
                                    signActivityStatus = it.preSign(context)
                                    isMapRequired = it.isPositionRequired()
                                    it.getPasswordInfo()
                                }
                            }
                        } else {
                            signActivityStatus = signer.preSign(context)
                            isMapRequired = signer.isPositionRequired()
                            signer.getPasswordInfo()
                        }).apply {
                            numberCount = first
                            signoffData = second
                        }
                    }.onFailure {
                        it.snackbarReport(
                            snackbarHost,
                            coroutineScope,
                            "获取签到信息失败",
                            hapticFeedback
                        )
                    }
                }
            }
        } else {
            Crossfade(signActivityStatus) { c ->
                if (c != null && c != ChaoxingSignActivityStatus.READY_TO_SIGN) {
                    Box(modifier = Modifier.padding(8.dp, 0.dp, 8.dp, 8.dp)) {
                        NotReadyToSignNoticeComponent(
                            onSignForOtherUser = {
                                signActivityStatus = ChaoxingSignActivityStatus.READY_TO_SIGN
                                isSignForOther = true
                            }, onDismiss = {
                                signActivityStatus = ChaoxingSignActivityStatus.READY_TO_SIGN
                            }, isExpiredSign = c == ChaoxingSignActivityStatus.EXPIRED
                        ) { navToCourseDetailDestination() }

                        if (destination.startTime != null)
                            SignPotentialWarningTips(
                                destination.startTime,
                                destination.endTime,
                                destination.isLate,
                                isPadding = true
                            )
                    }
                } else if (c == ChaoxingSignActivityStatus.READY_TO_SIGN) {
                    val isSigning = remember { mutableStateOf(false) }
                    val textState = rememberTextFieldState()
                    val text by remember { derivedStateOf { textState.text.toString() } }
                    var locationData by remember { mutableStateOf<ChaoxingLocationSignEntity?>(null) }
                    val isBypassSign = remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        context.chaoxingDataStore.data.first().let { data ->
                            if (data.containsClassSelectedLocation(destination.classId)) {
                                locationData = data.getClassSelectedLocationOrThrow(
                                    destination.classId
                                ).toChaoxingLocationSignEntity()
                            }
                        }
                    }
                    var isMapGetting by remember { mutableStateOf(false) }
                    var pendingAutoSignAction by remember { mutableStateOf<(() -> Unit)?>(null) }
                    val focusManager = LocalFocusManager.current
                    val focusRequester = remember { FocusRequester() }
                    val keyboardController = LocalSoftwareKeyboardController.current
                    val signStatus = remember { mutableListOf(ChaoxingSignStatus(hapticFeedback)) }
                    val userSelections = remember { mutableStateListOf(isSignForOther.not()) }
                    val signHandler = remember {
                        ChaoxingSignHandler<String>(
                            userSelections = userSelections,
                            signStatus = signStatus,
                            context = context,
                            destination = destination,
                            onSelfSigning = { value ->
                                runCatching {
                                    if (signer.sign(value, locationData, context = context)) {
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
                                            resolution.validate,
                                            context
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
                                    if (it is ChaoxingSigner.WrongPositionException &&
                                        it.isAlreadyDisabledRandomizedLocation
                                    ) locationData = null
                                }
                            },
                            onOtherUserSigning = { value, session, bypassChecking, _ ->
                                runCatching {
                                    ChaoxingHttpRequesterPool.getRequester(
                                        context,
                                        session.phoneNumber
                                    )
                                        .let { client ->
                                            ChaoxingPasswordSigner(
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
                                                if (sign(value, locationData, context = context)) {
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
                                                    this.sign(
                                                        value,
                                                        locationData,
                                                        resolution.validate,
                                                        context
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
                                    if (it is ChaoxingSigner.WrongPositionException &&
                                        it.isAlreadyDisabledRandomizedLocation
                                    ) locationData = null
                                }
                            },
                            onSigningFinished = { _, name, isOtherUser ->
                                coroutineScope.launch {
                                    UMengHelper.onSignCodeEvent(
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
                            onAllSigningFinished = { isSuccessful ->
                                isSigning.value = false
                                if (isSuccessful) {
                                    coroutineScope.launch {
                                        delay(ChaoxingSignHelper.TIMEOUT_SHOW_SPONSOR_AFTER_ALL_SIGNED)
                                        isSponsor = true
                                    }
                                }
                            })
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(0f)
                    ) {
                        Column(modifier = Modifier.padding(8.dp, 4.dp, 8.dp, 0.dp)) {
                            OtherUserSelectorComponent(
                                navToOtherUser = { navToOtherUserDestination() },
                                signStatus = signStatus,
                                isCurrentAlreadySigned = isSignForOther,
                                userSelections = userSelections,
                                isSigning = isSigning,
                                prefixTipsContent = {
                                    if (destination.isOldSignVersion)
                                        OldSignVersionWarningTips()
                                    if (signoffData != null)
                                        SignOutRedirectTips(
                                            signoffData!!
                                        ) {
                                            navToOtherSign(it)
                                        }
                                    if (destination.startTime != null)
                                        SignPotentialWarningTips(
                                            destination.startTime,
                                            destination.endTime,
                                            destination.isLate
                                        )
                                }, onRetrySignAction = { index, session, bypassChecking ->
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
                                suffixContent = {
                                    if (isMapRequired) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(0.dp, 6.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    "签到位置：",
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(locationData?.address ?: "尚未选择位置")
                                            }
                                            Button(onClick = {
                                                isMapGetting = true
                                            }) {
                                                Text(if (locationData == null) "选择位置" else "重新获取位置")
                                            }
                                        }
                                    }
                                    var isCheckingStatus by remember { mutableStateOf<Boolean?>(null) }
                                    LaunchedEffect(isCheckingStatus) {
                                        delay(1.seconds)
                                        if (isCheckingStatus == false) {
                                            isCheckingStatus = null
                                            textState.setTextAndPlaceCursorAtEnd("")
                                        }
                                    }
                                    Column {
                                        CommonCardTip(
                                            icon = if (destination.isOldSignVersion) R.drawable.ic_face_slightly_smiling else R.drawable.ic_face_slightly_frowning,
                                            containerColor = Color.DarkGray,
                                            text = {
                                                if (destination.isOldSignVersion) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            buildAnnotatedString {
                                                                append("对于学习通的部分老版本签到，可以不输入签到码，点击")
                                                                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                                                    append("绕过")
                                                                }
                                                                append("按钮以直接进行签到")
                                                            },
                                                            color = Color.White,
                                                            fontSize = 13.sp,
                                                            lineHeight = 18.sp,
                                                            fontWeight = FontWeight.W500,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Switch(
                                                            checked = isBypassSign.value,
                                                            onCheckedChange = {
                                                                isBypassSign.value = it
                                                                textState.setTextAndPlaceCursorAtEnd("")
                                                                isCheckingSuccess =
                                                                    if (it) true else null
                                                            }
                                                        )
                                                    }
                                                } else {
                                                    Text(
                                                        "由于随地大小签是一个完整在本机发送网络请求的软件，无法做到暴力大量发送网络请求破解签到码，目前只有在知道签到码的情况下才可以进行签到。",
                                                        color = Color.White,
                                                        fontSize = 13.sp,
                                                        lineHeight = 18.sp,
                                                        fontWeight = FontWeight.W500,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }
                                        )
                                        AnimatedVisibility(visible = isBypassSign.value.not()) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.Center,
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    "请输入数字签到码：",
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(0.dp, 6.dp)
                                                )
                                                LaunchedEffect(text) {
                                                    if (text.length == numberCount) {
                                                        runCatching {
                                                            signer.checkSignCode(text)
                                                                .let {
                                                                    isCheckingSuccess =
                                                                        it
                                                                    if (it) {
                                                                        isCheckingStatus =
                                                                            true
                                                                        hapticFeedback.performHapticFeedback(
                                                                            HapticFeedbackType.Confirm
                                                                        )
                                                                        focusManager.clearFocus()
                                                                    } else {
                                                                        isCheckingStatus =
                                                                            false
                                                                        hapticFeedback.performHapticFeedback(
                                                                            HapticFeedbackType.Reject
                                                                        )
                                                                    }
                                                                }
                                                        }.onFailure { throwable ->
                                                            if (throwable is CancellationException) throw throwable
                                                            isCheckingStatus = false
                                                            throwable.snackbarReport(
                                                                snackbarHost,
                                                                coroutineScope,
                                                                "签到码校验失败",
                                                                hapticFeedback
                                                            )
                                                        }
                                                    }
                                                }
                                                BasicTextField(
                                                    state = textState,
                                                    lineLimits = TextFieldLineLimits.SingleLine,
                                                    inputTransformation = InputTransformation {
                                                        val newText = asCharSequence()
                                                        if (newText.length > numberCount || newText.any { !it.isDigit() }) {
                                                            replace(0, length, originalText)
                                                        }
                                                    },
                                                    keyboardOptions = KeyboardOptions(
                                                        keyboardType = KeyboardType.Number
                                                    ),
                                                    modifier = Modifier
                                                        .align(Alignment.CenterHorizontally)
                                                        .fillMaxWidth()
                                                        .focusRequester(focusRequester)
                                                        .onFocusChanged {
                                                            if (it.isFocused)
                                                                keyboardController?.show()
                                                        }
                                                        .wrapContentHeight(),
                                                    readOnly = isCheckingSuccess == true,
                                                    decorator = {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .background(Color.Transparent),
                                                            horizontalArrangement = Arrangement.SpaceAround
                                                        ) {
                                                            for (i in 0 until numberCount) {
                                                                key(i) {
                                                                    val codeState by remember(
                                                                        isCheckingStatus,
                                                                        i,
                                                                        text
                                                                    ) {
                                                                        mutableStateOf(
                                                                            when {
                                                                                isCheckingStatus == true -> PasswordCodeStatus.CORRECT
                                                                                isCheckingStatus == false -> PasswordCodeStatus.INCORRECT
                                                                                i < text.length -> PasswordCodeStatus.ENTERED
                                                                                i == text.length -> PasswordCodeStatus.INPUTTING
                                                                                else -> PasswordCodeStatus.PENDING
                                                                            }
                                                                        )
                                                                    }
                                                                    val animatedContainerColor by animateColorAsState(
                                                                        when (codeState) {
                                                                            PasswordCodeStatus.ENTERED -> Color(
                                                                                0xFF2196F3
                                                                            )

                                                                            PasswordCodeStatus.CORRECT -> Color(
                                                                                0xFF43B244
                                                                            )

                                                                            PasswordCodeStatus.INCORRECT -> Color(
                                                                                0xFFF43E06
                                                                            )

                                                                            PasswordCodeStatus.INPUTTING -> Color.White
                                                                            PasswordCodeStatus.PENDING -> Color(
                                                                                0xFF9E9E9E
                                                                            )
                                                                        }
                                                                    )
                                                                    val animatedElevation by remember(
                                                                        codeState
                                                                    ) {
                                                                        mutableStateOf(
                                                                            when (codeState) {
                                                                                PasswordCodeStatus.INPUTTING -> 15.dp
                                                                                PasswordCodeStatus.PENDING -> 0.dp
                                                                                else -> 7.dp
                                                                            }
                                                                        )
                                                                    }
                                                                    val animatedTextColor by animateColorAsState(
                                                                        when (codeState) {
                                                                            PasswordCodeStatus.ENTERED, PasswordCodeStatus.CORRECT, PasswordCodeStatus.INCORRECT -> Color.White
                                                                            else -> Color.Gray
                                                                        }
                                                                    )
                                                                    val cardElevation =
                                                                        CardDefaults.cardElevation(
                                                                            defaultElevation = animatedElevation
                                                                        )
                                                                    val cardColors =
                                                                        CardDefaults.cardColors(
                                                                            containerColor = animatedContainerColor
                                                                        )
                                                                    Card(
                                                                        modifier = Modifier.size((276 / numberCount).dp),
                                                                        colors = cardColors,
                                                                        elevation = cardElevation
                                                                    ) {
                                                                        Box(
                                                                            modifier = Modifier.fillMaxSize(),
                                                                            contentAlignment = Alignment.Center
                                                                        ) {
                                                                            if (codeState != PasswordCodeStatus.PENDING) {
                                                                                Text(
                                                                                    text.getOrElse(i) { '_' }
                                                                                        .toString(),
                                                                                    style = TextStyle(
                                                                                        fontSize = (144 / numberCount).sp,
                                                                                        color = animatedTextColor,
                                                                                        textAlign = TextAlign.Center
                                                                                    )
                                                                                )
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            ) { isSelf, otherUserSessionList, _ ->
                                if (isCheckingSuccess != true) {
                                    coroutineScope.launch {
                                        snackbarHost.currentSnackbarData?.dismiss()
                                        snackbarHost.showSnackbar(
                                            "请先输入正确的数字签到码",
                                            withDismissAction = true
                                        )
                                    }
                                    return@OtherUserSelectorComponent
                                }
                                if (isMapRequired && locationData == null) {
                                    pendingAutoSignAction = {
                                        isSigning.value = true
                                        signHandler.startSigning(
                                            text,
                                            isSelf,
                                            otherUserSessionList,
                                            hapticFeedback,
                                            coroutineScope,
                                            snackbarHost
                                        )
                                    }
                                    isMapGetting = true
                                    return@OtherUserSelectorComponent
                                }
                                isSigning.value = true
                                signHandler.startSigning(
                                    text,
                                    isSelf,
                                    otherUserSessionList,
                                    hapticFeedback,
                                    coroutineScope,
                                    snackbarHost
                                )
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
                                    isMapGetting = false
                                    locationData = it
                                    pendingAutoSignAction?.invoke()
                                    pendingAutoSignAction = null
                                }
                                BackHandler(isMapGetting) {
                                    pendingAutoSignAction = null
                                    isSigning.value = false
                                    isMapGetting = false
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
