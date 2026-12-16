/*
 * Copyright (c) 2025-2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.screen

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.Serializable
import org.aquamarine5.brainspark.chaoxingsignfaker.BuildConfig
import org.aquamarine5.brainspark.chaoxingsignfaker.R
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingCourseHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpClient
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingIMHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingIMListener
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingLessonHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingRecommendHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingSignHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.components.BlockedContent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CenterCircularProgressIndicator
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CourseInfoColumnCard
import org.aquamarine5.brainspark.chaoxingsignfaker.components.NetworkExceptionComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.NewFeatureTipsCard
import org.aquamarine5.brainspark.chaoxingsignfaker.components.QRCodeScanComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.SnackbarAlertDialog
import org.aquamarine5.brainspark.chaoxingsignfaker.components.SponsorAlertDialog
import org.aquamarine5.brainspark.chaoxingsignfaker.datastore.ChaoxingCourseClass
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingCourseEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingGroupSignActivityEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.RecommendActivityEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.SignDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingQRCodeSigner
import org.aquamarine5.brainspark.chaoxingsignfaker.ui.theme.FontGilroy
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingPredictableException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalImageLoader
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalSnackbarHostState
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.chaoxingDataStore
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.disableCode
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.disableComposableCode
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.displaySnackbar
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.isDevelopedMode
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.sentryReport
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.snackbarReport
import org.aquamarine5.brainspark.stackbricks.StackbricksService
import org.aquamarine5.brainspark.stackbricks.StackbricksVersionData
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Serializable
data class CourseListDestination(
    val isCloneSession: Boolean = false
)

@Serializable
object SignGraphDestination

private const val SORT_TOP = 100
private const val SORT_STAR = 10
private const val SORT_UNFAVOURED = 5
private const val SORT_COMMON = 0

private val LESSON_SIGN_ACTIVITIES_POLL_INTERVAL = 5.seconds
private val LESSON_SIGN_ACTIVITIES_POLL_TIMEOUT = 2.minutes

@Composable
fun CourseListScreen(
    destination: CourseListDestination,
    stackbricksService: StackbricksService,
    navToDetailDestination: (CourseDetailDestination) -> Unit,
    onNewVersionAvailable: () -> Unit,
    navToSettingDestination: () -> Unit,
    navToSignActivityDestination: (SignDestination) -> Unit,
    navToLoginDestination: () -> Unit,
    navToGroupDestination: (isCloneSession: Boolean) -> Unit,
) {
    val imageLoader = LocalImageLoader.current
    val activeClient = ChaoxingHttpClient.getClientInstanceOrClone(destination.isCloneSession)
    val courseCacheKey = "${activeClient?.phoneNumber}:${activeClient?.configuredFid}"
    var savedCourseCacheKey by rememberSaveable { mutableStateOf(courseCacheKey) }
    val activitiesData =
        rememberSaveable(saver = ChaoxingCourseEntity.Saver) { mutableStateListOf() }
    val preferredClassIds = rememberSaveable {
        mutableListOf<Int>()
    }
    val hapticFeedback = LocalHapticFeedback.current
    val context = LocalContext.current
    var newestVersionData by rememberSaveable { mutableStateOf<StackbricksVersionData?>(null) }
    var isForceInstall by rememberSaveable { mutableStateOf(false) }
    val snackbarHost = LocalSnackbarHostState.current
    var recommendActivities by remember { mutableStateOf<List<RecommendActivityEntity>?>(null) }
    var lessonSignActivities by remember { mutableStateOf<List<RecommendActivityEntity>?>(null) }
    var imSignReminders by remember { mutableStateOf<List<ChaoxingGroupSignActivityEntity>?>(null) }
    var isFetchedFailure by remember { mutableStateOf<Result<*>?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val activityTimeFormatter = remember {
        DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault())
    }
    val isCaptchaAutoResolveLearntTooltip = rememberSaveable { mutableStateOf(false) }
    var isQRCodeScanning by remember { mutableStateOf(false) }
    var isChaoxingAppUiStyle by remember { mutableStateOf(false) }
    var isShowIsFreeSoftwareDialog by remember { mutableStateOf(false) }
    var isShowSponsorDialog by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        context.chaoxingDataStore.data.first().preferences.let {
            isChaoxingAppUiStyle = it.isChaoxingAppUiStyle
            isShowIsFreeSoftwareDialog = !it.alreadyShowIsFreeSoftwareDialog
        }
    }
    fun markIsFreeSoftwareDialogShown() {
        coroutineScope.launch(Dispatchers.IO) {
            runCatching {
                context.chaoxingDataStore.updateData {
                    it.toBuilder().setPreferences(
                        it.preferences.toBuilder()
                            .setAlreadyShowIsFreeSoftwareDialog(true)
                            .build()
                    ).build()
                }
            }.onFailure { throwable ->
                if (throwable is CancellationException) throw throwable
                throwable.sentryReport()
            }
        }
    }
    if (isShowIsFreeSoftwareDialog) {
        AlertDialog(
            onDismissRequest = {
                markIsFreeSoftwareDialogShown()
                isShowIsFreeSoftwareDialog = false
            },
            icon = {
                Icon(
                    painterResource(R.drawable.ic_lightbulb),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = {
                Text("随地大小签是免费软件")
            },
            text = {
                Text(buildAnnotatedString {
                    append("随地大小签是一个免费软件，获取和使用此软件不会收取任何费用，仅支持对作者进行赞赏，且不会在任何平台进行推广或索要钱财，并在Github上以AGPL-3.0协议进行开源，您可以点击")
                    withLink(LinkAnnotation.Url("https://github.com/aquamarine5/ChaoxingSignFaker")) {
                        withStyle(
                            SpanStyle(
                                color = MaterialTheme.colorScheme.primary,
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            append("https://github.com/aquamarine5/ChaoxingSignFaker")
                        }
                    }
                    append("跳转。")
                })
            },
            confirmButton = {
                Button(onClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                    markIsFreeSoftwareDialogShown()
                    isShowIsFreeSoftwareDialog = false
                    isShowSponsorDialog = true
                }) {
                    Text("去赞赏一笔")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                    markIsFreeSoftwareDialogShown()
                    isShowIsFreeSoftwareDialog = false
                }) {
                    Text("知道了")
                }
            }
        )
    }
    if (isShowSponsorDialog) {
        SponsorAlertDialog {
            isShowSponsorDialog = false
        }
    }
    val isQRCodeScanPause = remember { mutableStateOf(false) }
    val isQRCodeResolving = remember { mutableStateOf(false) }
    val closeQRCodeScanner = {
        isQRCodeScanning = false
        isQRCodeResolving.value = false
        isQRCodeScanPause.value = false
    }
    LaunchedEffect(courseCacheKey) {
        if (savedCourseCacheKey != courseCacheKey) {
            activitiesData.clear()
            preferredClassIds.clear()
            lessonSignActivities = null
            imSignReminders = null
            recommendActivities = null
            isFetchedFailure = null
            savedCourseCacheKey = courseCacheKey
        }
        withContext(Dispatchers.IO) {
            launch {
                runCatching {
                    withTimeout(2.seconds) {
                        if (stackbricksService.internalVersionData == null) {
                            newestVersionData = stackbricksService.isNeedUpdate()
                            newestVersionData?.forceInstallLessVersion?.let {
                                isForceInstall =
                                    (it > BuildConfig.VERSION_CODE)
                            }
                        }
                    }
                }.onFailure {
                    it.snackbarReport(snackbarHost, coroutineScope, "检查更新失败", hapticFeedback)
                }
            }
            disableCode {
                recommendActivities =
                    ChaoxingRecommendHelper.checkRecommendedActivities(context)
            } //TODO: recommend
            launch {
                runCatching {
                    val schedule = context.chaoxingDataStore.data.first().classSchedule
                    if (schedule.lastFetchTimestamp +
                        ChaoxingLessonHelper.LESSONS_CACHE_INTERVAL <
                        System.currentTimeMillis() || schedule.lessonsList.isEmpty()
                    ) {
                        ChaoxingHttpClient.getClientInstanceOrClone(destination.isCloneSession)
                            ?.let { ChaoxingLessonHelper.refreshLessons(it, context) }
                    }
                }.onFailure {
                    it.snackbarReport(snackbarHost, coroutineScope, "刷新课表失败", hapticFeedback)
                }
            }
            if (activitiesData.isEmpty()) {
                isFetchedFailure = runCatching {
                    val datastoreData = context.chaoxingDataStore.data.first()
                    disableCode {
                        datastoreData.apply {
                            if (version <= 0) {
                                ChaoxingHttpClient.instance?.let { httpClient ->
                                    ChaoxingCourseHelper.getAllCourse(
                                        httpClient,
                                        context,
                                        destination.isCloneSession,
                                        navToLoginDestination
                                    ).let { data ->
                                        context.chaoxingDataStore.updateData { dataStore ->
                                            dataStore.toBuilder().apply {
                                                addAllPreferCourseClass(preferClassIdList.map { classId ->
                                                    ChaoxingCourseClass.newBuilder()
                                                        .setClassId(classId)
                                                        .setCourseId(data.first { it.classId == classId }.courseId)
                                                        .build()
                                                })
                                                setVersion(1)
                                            }.build()
                                        }
                                    }
                                }
                            }
                        }
                    } //TODO: Recommend preferred class
                    isCaptchaAutoResolveLearntTooltip.value =
                        !datastoreData.learntTooltips.sliderCaptchaAutoResolveByModel
                    preferredClassIds.addAll(
                        datastoreData.preferClassIdList.reversed()
                    )
                    ChaoxingHttpClient.getClientInstanceOrClone(destination.isCloneSession)
                        ?.let { httpClient ->
                            val fetchedCourses = ChaoxingCourseHelper.getAllCourse(
                                httpClient,
                                context,
                                destination.isCloneSession,
                                navToLoginDestination
                            )
                            activitiesData.addAll(fetchedCourses.filter {
                                preferredClassIds.contains(it.classId)
                            }.map {
                                it.apply {
                                    isPreferred.value = true
                                }
                            } + fetchedCourses.filter {
                                !preferredClassIds.contains(it.classId)
                            })
                            launch {
                                runCatching {
                                    ChaoxingIMHelper.refreshIMGroupClassIds(context, fetchedCourses)
                                }
                            }
                        }
                }.onFailure {
                    it.snackbarReport(
                        snackbarHost,
                        coroutineScope,
                        "获取课程列表失败",
                        hapticFeedback
                    )
                }
            }
            launch {
                runCatching {
                    val deadlineTimestamp = System.currentTimeMillis() +
                            LESSON_SIGN_ACTIVITIES_POLL_TIMEOUT.inWholeMilliseconds
                    while (true) {
                        val httpClient =
                            ChaoxingHttpClient.getClientInstanceOrClone(destination.isCloneSession)
                                ?: break
                        val fetchedActivities =
                            ChaoxingLessonHelper.checkCurrentLessonSignActivities(
                                httpClient, context, activitiesData.toList()
                            )
                        lessonSignActivities = fetchedActivities
                        if (fetchedActivities.isNotEmpty()) break
                        if (System.currentTimeMillis() >= deadlineTimestamp) break
                        delay(LESSON_SIGN_ACTIVITIES_POLL_INTERVAL)
                    }
                }.onFailure {
                    it.snackbarReport(
                        snackbarHost,
                        coroutineScope,
                        "检测课表签到事件失败",
                        hapticFeedback
                    )
                }
            }
            disableCode {
                this@withContext.launch {
                    val httpClient =
                        ChaoxingHttpClient.getClientInstanceOrClone(destination.isCloneSession)
                            ?: return@launch
                    val listenerScope: CoroutineScope = this
                    val imUsername = httpClient.userEntity.uid.toString()
                    val imPassword = ChaoxingIMHelper.resolveImPassword(
                        httpClient.userEntity.imEncryptedPassword
                    )
                    runCatching {
                        ChaoxingIMListener.ensureInit(context)
                        withTimeout(20.seconds) {
                            ChaoxingIMListener.ensureLogin(imUsername, imPassword)
                        }
                        ChaoxingIMListener.signReminderEvents.collect { event ->
                            if (event.imUsername != imUsername) return@collect
                            val entity = ChaoxingIMHelper.buildSignActivityEntity(
                                listenerScope,
                                event.activity,
                                event.receivedTimestamp,
                                event.chatId,
                                destination.isCloneSession
                            )
                            imSignReminders =
                                (imSignReminders.orEmpty() + entity).distinctBy { it.activeId }
                        }
                    }.onFailure {
                        if (it is CancellationException) throw it
                        it.snackbarReport(
                            snackbarHost,
                            coroutineScope,
                            "监听 IM 签到提醒失败",
                            hapticFeedback
                        )
                    }
                }
            }
        }
    }
    var isEmergencyToSkipUpdate by remember { mutableStateOf(false) }
    if (isEmergencyToSkipUpdate) {
        SnackbarAlertDialog(onDismissRequest = {
            isEmergencyToSkipUpdate = false
        }, dismissButton = {
            TextButton(onClick = {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                isEmergencyToSkipUpdate = false
                newestVersionData = null
            }) {
                Text("着急签到一会更新")
            }
        }, confirmButton = {
            Button(onClick = {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                navToSettingDestination()
            }) {
                Text("现在去更新")
            }
        }, icon = {
            Icon(
                painterResource(R.drawable.ic_arrow_big_up_dash),
                null,
                tint = MaterialTheme.colorScheme.primary
            )
        }, text = {
            Text("此版本设置了强制更新，强烈建议进行更新，忽略更新可能导致签到失败或其他意外的BUG。")
        })
    }
    if (newestVersionData != null) {
        SideEffect(newestVersionData) {
            onNewVersionAvailable()
        }
        SnackbarAlertDialog(onDismissRequest = {
            if (isForceInstall) {
                Toast.makeText(context, "必须更新应用", Toast.LENGTH_SHORT).show()
            } else {
                newestVersionData = null
            }
        }, confirmButton = {
            Column(horizontalAlignment = Alignment.End) {
                Button(onClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                    navToSettingDestination()
                }) {
                    Text("去更新", maxLines = 1)
                }
                TextButton(onClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                    if (isForceInstall)
                        isEmergencyToSkipUpdate = true
                    else
                        newestVersionData = null
                }) {
                    Text("我着急签到，来不及更新")
                }
            }
        }, text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(buildAnnotatedString {
                    append("检测到新版本：")
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Bold, fontFamily = FontGilroy
                        )
                    ) {
                        append(
                            newestVersionData?.versionName
                                ?: stackbricksService.internalVersionData?.versionName
                        )
                    }
                    append("\n当前版本：")
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Bold, fontFamily = FontGilroy
                        )
                    ) {
                        append(stackbricksService.getCurrentVersionName())
                    }
                    append("\n更新日志：\n")
                }
                )
                val changelogRaw = (newestVersionData?.changelog
                    ?: stackbricksService.internalVersionData?.changelog ?: "暂无更新日志")
                    .trimStart()
                val changelogGray = MaterialTheme.colorScheme.onSurfaceVariant
                Text(
                    remember(changelogRaw, changelogGray) {
                        parseChangelogToAnnotatedString(changelogRaw, changelogGray)
                    },
                    modifier = Modifier
                        .border(
                            1.dp, MaterialTheme.colorScheme.primary,
                            RoundedCornerShape(4.dp)
                        )
                        .padding(8.dp)
                        .fillMaxWidth(),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }, title = {
            Text("有新版本可用！")
        }, icon = {
            Icon(painterResource(R.drawable.ic_circle_arrow_up), null)
        })
    }
    Box(modifier = Modifier.fillMaxSize()) {
        BlockedContent {
            Column(
                modifier = Modifier
                    .padding(16.dp, 0.dp, 16.dp, 0.dp)
            ) {
                Crossfade(isFetchedFailure) { v ->
                    if (activitiesData.isNotEmpty()) {
                        var pullToRefreshState by remember { mutableStateOf(false) }
                        PullToRefreshBox(
                            isRefreshing = pullToRefreshState,
                            onRefresh = {
                                pullToRefreshState = true
                                coroutineScope.launch(Dispatchers.IO) {
                                    isFetchedFailure = runCatching {
                                        ChaoxingHttpClient.getClientInstanceOrClone(destination.isCloneSession)
                                            ?.let { httpClient ->
                                                ChaoxingCourseHelper.getAllCourse(
                                                    httpClient,
                                                    context,
                                                    destination.isCloneSession,
                                                    navToLoginDestination
                                                )
                                                    .apply {
                                                        val newActivities = this.filter {
                                                            preferredClassIds.contains(it.classId)
                                                        }.map {
                                                            it.apply {
                                                                isPreferred.value = true
                                                            }
                                                        } + this.filter {
                                                            !preferredClassIds.contains(it.classId)
                                                        }
                                                        activitiesData.clear()
                                                        activitiesData.addAll(newActivities)
                                                    }
                                            }
                                        ChaoxingHttpClient.getClientInstanceOrClone(destination.isCloneSession)
                                            ?.let {
                                                lessonSignActivities =
                                                    ChaoxingLessonHelper.checkCurrentLessonSignActivities(
                                                        it, context, activitiesData.toList()
                                                    )
                                            }
                                    }.onFailure {
                                        it.snackbarReport(
                                            snackbarHost,
                                            coroutineScope,
                                            "获取课程列表失败",
                                            hapticFeedback
                                        )
                                    }
                                    delay(500.milliseconds)
                                    pullToRefreshState = false
                                }
                            }
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                disableComposableCode {
                                    AnimatedVisibility(
                                        recommendActivities != null,
                                        enter = fadeIn() + slideInVertically(),
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        recommendActivities?.forEachIndexed { index, item ->
                                            Card(
                                                onClick = {
                                                    hapticFeedback.performHapticFeedback(
                                                        HapticFeedbackType.ContextClick
                                                    )
                                                    coroutineScope.launch {
                                                        runCatching { item.destination.await() }
                                                            .onSuccess {
                                                                navToSignActivityDestination(
                                                                    it
                                                                )
                                                            }
                                                            .onFailure {
                                                                it.snackbarReport(
                                                                    snackbarHost,
                                                                    coroutineScope,
                                                                    "获取签到活动信息失败",
                                                                    hapticFeedback
                                                                )
                                                            }
                                                    }
                                                },
                                                shape = RoundedCornerShape(18.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .padding(24.dp, 8.dp)
                                                        .padding(3.dp)
                                                ) {
                                                    Icon(
                                                        painterResource(R.drawable.ic_brain_circuit),
                                                        null
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Column {
                                                        Text("根据平时的签到习惯推断出可能会点击的签到活动：")
                                                        Text(buildAnnotatedString {
                                                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                                                append(item.className)
                                                            }
                                                            append(" 在 ")
                                                            withStyle(
                                                                SpanStyle(
                                                                    fontFamily = FontGilroy
                                                                )
                                                            ) {
                                                                append(
                                                                    activityTimeFormatter.format(
                                                                        Instant.ofEpochMilli(
                                                                            item.startTime
                                                                        )
                                                                    )
                                                                )
                                                            }
                                                            append(" 的 ")
                                                            append(item.activityName)
                                                        })

                                                    }
                                                }
                                            }
                                            if (index != recommendActivities?.lastIndex) {
                                                Spacer(modifier = Modifier.padding(vertical = 8.dp))
                                            }

                                        }
                                    }
                                } //TODO: Recommend

                                var debouncePreviousTime by remember { mutableLongStateOf(0L) }
                                var searchQuery by rememberSaveable { mutableStateOf("") }
                                val filteredActivities =
                                    if (searchQuery.isBlank()) activitiesData
                                    else activitiesData.filter {
                                        it.courseName.contains(searchQuery, ignoreCase = true) ||
                                                (it.teacherName?.contains(
                                                    searchQuery,
                                                    ignoreCase = true
                                                ) == true) ||
                                                (it.schools?.contains(
                                                    searchQuery,
                                                    ignoreCase = true
                                                ) == true)
                                    }
                                val groupedCourses = remember(filteredActivities.toList()) {
                                    filteredActivities.groupBy { it.courseName to it.courseId }.values.toList()
                                }
                                LazyColumn {
                                    item {
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                    item {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    hapticFeedback.performHapticFeedback(
                                                        HapticFeedbackType.ContextClick
                                                    )
                                                    navToGroupDestination(destination.isCloneSession)
                                                },
                                                shape = RoundedCornerShape(18.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Icon(
                                                        painter = painterResource(R.drawable.ic_users_round),
                                                        contentDescription = null,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        "从群聊列表\n查找签到",
                                                        color = MaterialTheme.colorScheme.primary,
                                                        textAlign = TextAlign.Center,
                                                        autoSize = TextAutoSize.StepBased(
                                                            minFontSize = 10.sp,
                                                            maxFontSize = 14.sp
                                                        ),
                                                        lineHeight = 15.sp
                                                    )
                                                }
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    hapticFeedback.performHapticFeedback(
                                                        HapticFeedbackType.ContextClick
                                                    )
                                                    isQRCodeScanPause.value = false
                                                    isQRCodeResolving.value = false
                                                    isQRCodeScanning = true
                                                },
                                                shape = RoundedCornerShape(18.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Icon(
                                                        painter = painterResource(R.drawable.ic_scan_qr_code),
                                                        contentDescription = null,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        "扫描签到二维码\n快速跳转",
                                                        color = MaterialTheme.colorScheme.primary,
                                                        textAlign = TextAlign.Center,
                                                        autoSize = TextAutoSize.StepBased(
                                                            minFontSize = 10.sp,
                                                            maxFontSize = 14.sp
                                                        ),
                                                        lineHeight = 15.sp
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                    item {
                                        AnimatedVisibility(
                                            imSignReminders?.isNotEmpty() == true,
                                            enter = fadeIn() + slideInVertically(),
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        ) {
                                            SignActivityPromptCard(
                                                title = "根据 IM 实时通知发现的签到提醒：",
                                                items = imSignReminders?.map { item ->
                                                    SignActivityPromptItem(
                                                        item.courseName,
                                                        item.startTimeTitle,
                                                        item.title,
                                                        ChaoxingSignHelper.getPredictedSignIconRes(
                                                            item.activeTypeName
                                                        ),
                                                        item.signDestination
                                                    )
                                                } ?: emptyList(),
                                                onNavigateToSignActivity = navToSignActivityDestination
                                            )
                                        }
                                    }
                                    item {
                                        AnimatedVisibility(
                                            lessonSignActivities?.isNotEmpty() == true,
                                            enter = fadeIn() + slideInVertically(),
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        ) {
                                            SignActivityPromptCard(
                                                title = "根据当前课表推断的签到事件：",
                                                items = lessonSignActivities?.map { item ->
                                                    SignActivityPromptItem(
                                                        item.className,
                                                        activityTimeFormatter.format(
                                                            Instant.ofEpochMilli(item.startTime)
                                                        ),
                                                        item.activityName,
                                                        null,
                                                        item.destination
                                                    )
                                                } ?: emptyList(),
                                                onNavigateToSignActivity = navToSignActivityDestination
                                            )
                                        }
                                    }
                                    item {
                                        NewFeatureTipsCard(
                                            isCaptchaAutoResolveLearntTooltip,
                                            tipsContent = {
                                                val brainIconId = "brain_icon"
                                                Text(
                                                    buildAnnotatedString {
                                                        append("现在验证码会通过内置的识别模型自动滑动完成了，自动完成的验证码会以")
                                                        appendInlineContent(
                                                            brainIconId,
                                                            "[模型自动识别]"
                                                        )
                                                        append("显示，感谢 @0x77786d 提供的模型支持。")
                                                    },
                                                    inlineContent = mapOf(
                                                        brainIconId to InlineTextContent(
                                                            Placeholder(
                                                                width = 16.sp,
                                                                height = 16.sp,
                                                                placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                                                            )
                                                        ) {
                                                            Icon(
                                                                painterResource(R.drawable.ic_brain_circuit),
                                                                contentDescription = "模型自动识别"
                                                            )
                                                        }
                                                    ),
                                                    fontSize = 14.sp,
                                                    lineHeight = 16.sp
                                                )
                                            }
                                        ) {
                                            context.chaoxingDataStore.updateData {
                                                it.toBuilder()
                                                    .setLearntTooltips(
                                                        it.learntTooltips.toBuilder()
                                                            .setSliderCaptchaAutoResolveByModel(
                                                                true
                                                            ).build()
                                                    ).build()
                                            }
                                        }
                                    }
                                    stickyHeader(key = "course_search") {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.background,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                OutlinedTextField(
                                                    value = searchQuery,
                                                    onValueChange = { searchQuery = it },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(top = 4.dp, bottom = 3.dp),
                                                    placeholder = { Text("搜索课程名称 / 老师 / 学校") },
                                                    leadingIcon = {
                                                        Icon(
                                                            painterResource(R.drawable.ic_search),
                                                            contentDescription = "搜索"
                                                        )
                                                    },
                                                    trailingIcon = {
                                                        if (searchQuery.isNotEmpty()) {
                                                            IconButton(onClick = {
                                                                hapticFeedback.performHapticFeedback(
                                                                    HapticFeedbackType.ContextClick
                                                                )
                                                                searchQuery = ""
                                                            }) {
                                                                Icon(
                                                                    painterResource(R.drawable.ic_x),
                                                                    contentDescription = "清除搜索"
                                                                )
                                                            }
                                                        }
                                                    },
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(18.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (searchQuery.isNotBlank() && groupedCourses.isEmpty()) {
                                        item {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(vertical = 24.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    painterResource(R.drawable.ic_circle_question_mark),
                                                    null
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text("没有找到与“$searchQuery”匹配的课程")
                                            }
                                        }
                                    }
                                    item {
                                        Spacer(modifier = Modifier.height(5.dp))
                                    }
                                    items(
                                        groupedCourses,
                                        key = { "${it.first().courseId}_${it.first().courseName}" }) { group ->
                                        val data = group.first()
                                        val groupClassIds =
                                            remember(group) { group.map { it.classId }.toSet() }
                                        Column(
                                            modifier = Modifier.animateItem(
                                                placementSpec = spring(
                                                    stiffness = Spring.StiffnessMediumLow,
                                                    visibilityThreshold = IntOffset.VisibilityThreshold
                                                ),
                                                fadeInSpec = spring(
                                                    stiffness = Spring.StiffnessMedium
                                                ),
                                                fadeOutSpec = spring(
                                                    stiffness = Spring.StiffnessMedium
                                                )
                                            )
                                        ) {
                                            CourseInfoColumnCard(
                                                data,
                                                imageLoader,
                                                mergedCount = group.size,
                                                mergedClassIds = remember(group) { group.map { it.classId } },
                                                onPreferredResort = { isPreferred ->
                                                    hapticFeedback.performHapticFeedback(
                                                        HapticFeedbackType.ContextClick
                                                    )
                                                    if (isPreferred)
                                                        coroutineScope.launch {
                                                            val classIdsToAdd =
                                                                groupClassIds.filterNot {
                                                                    preferredClassIds.contains(it)
                                                                }
                                                            context.chaoxingDataStore.updateData {
                                                                it.toBuilder()
                                                                    .addAllPreferClassId(
                                                                        classIdsToAdd
                                                                    )
                                                                    .build()
                                                            }
                                                            preferredClassIds.addAll(classIdsToAdd)
                                                            group.forEach {
                                                                it.isPreferred.value = true
                                                            }
                                                            activitiesData.sortByDescending {
                                                                if (groupClassIds.contains(it.classId))
                                                                    return@sortByDescending SORT_TOP
                                                                if (preferredClassIds.contains(
                                                                        it.classId
                                                                    )
                                                                ) return@sortByDescending SORT_STAR
                                                                else return@sortByDescending SORT_COMMON
                                                            }
                                                        }
                                                    else {
                                                        coroutineScope.launch {
                                                            context.chaoxingDataStore.updateData { dataStore ->
                                                                dataStore.toBuilder().apply {
                                                                    val newList =
                                                                        preferClassIdList.filterNot {
                                                                            groupClassIds.contains(
                                                                                it
                                                                            )
                                                                        }
                                                                    clearPreferClassId()
                                                                    addAllPreferClassId(newList)
                                                                }.build()
                                                            }
                                                            preferredClassIds.removeAll(
                                                                groupClassIds
                                                            )
                                                            group.forEach {
                                                                it.isPreferred.value = false
                                                            }
                                                            activitiesData.sortByDescending {
                                                                if (groupClassIds.contains(it.classId))
                                                                    return@sortByDescending SORT_UNFAVOURED
                                                                if (preferredClassIds.contains(
                                                                        it.classId
                                                                    )
                                                                ) return@sortByDescending SORT_STAR
                                                                else return@sortByDescending SORT_COMMON
                                                            }
                                                        }
                                                    }
                                                }
                                            ) {
                                                val currentTime = System.currentTimeMillis()
                                                if (currentTime - debouncePreviousTime < 1000)
                                                    return@CourseInfoColumnCard
                                                debouncePreviousTime = currentTime
                                                hapticFeedback.performHapticFeedback(
                                                    HapticFeedbackType.ContextClick
                                                )
                                                navToDetailDestination(CourseDetailDestination(group))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else if (v == null) {
                        CenterCircularProgressIndicator()
                    } else if (v.isFailure) {
                        NetworkExceptionComponent(v.exceptionOrNull()!!) {
                            coroutineScope.launch {
                                isFetchedFailure = runCatching {
                                    ChaoxingHttpClient.getClientInstanceOrClone(destination.isCloneSession)
                                        ?.let { httpClient ->
                                            ChaoxingCourseHelper.getAllCourse(
                                                httpClient,
                                                context,
                                                destination.isCloneSession,
                                                navToLoginDestination
                                            )
                                                .apply {
                                                    activitiesData.addAll(this.filter {
                                                        preferredClassIds.contains(it.classId)
                                                    }.map {
                                                        it.apply {
                                                            isPreferred.value = true
                                                        }
                                                    } + this.filter {
                                                        !preferredClassIds.contains(it.classId)
                                                    })
                                                }
                                        }
                                    ChaoxingHttpClient.getClientInstanceOrClone(destination.isCloneSession)
                                        ?.let {
                                            lessonSignActivities =
                                                ChaoxingLessonHelper.checkCurrentLessonSignActivities(
                                                    it, context, activitiesData.toList()
                                                )
                                        }
                                }.onFailure {
                                    it.snackbarReport(
                                        snackbarHost,
                                        coroutineScope,
                                        "获取课程列表失败",
                                        hapticFeedback
                                    )
                                }
                            }
                            isFetchedFailure = null
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(painterResource(R.drawable.ic_circle_question_mark), null)
                                Text("暂无课程，请检查登录的学习通账号是否正确。")
                            }
                        }
                    }
                }
            }
        }
        AnimatedVisibility(
            isQRCodeScanning,
            enter = slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(300)
            ),
            exit = slideOutHorizontally(
                animationSpec = tween(400),
                targetOffsetX = { (it * 1.5).toInt() }
            )
        ) {
            BackHandler(isQRCodeScanning, closeQRCodeScanner)
            QRCodeScanComponent(
                isPause = isQRCodeScanPause,
                isLoading = isQRCodeResolving,
                isChaoxingAppUiStyle = isChaoxingAppUiStyle,
                onClose = closeQRCodeScanner,
                onScanResult = { barcode ->
                    if (isQRCodeScanPause.value) return@QRCodeScanComponent
                    isQRCodeScanPause.value = true
                    isQRCodeResolving.value = true
                    coroutineScope.launch {
                        runCatching {
                            val parseResult = ChaoxingQRCodeSigner.parseQRCode(barcode)
                            val httpClient = ChaoxingHttpClient.getClientInstanceOrClone(
                                destination.isCloneSession
                            ) ?: throw ChaoxingPredictableException("请先登录后再扫描签到二维码")
                            ChaoxingSignHelper.getScannedQRCodeDestination(
                                httpClient,
                                parseResult,
                                destination.isCloneSession
                            )
                        }.onSuccess { scannedDestination ->
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            isQRCodeResolving.value = false
                            isQRCodeScanning = false
                            navToSignActivityDestination(scannedDestination)
                        }.onFailure { throwable ->
                            (throwable as? ChaoxingQRCodeSigner.QRCodeParseException)?.let {
                                if (isDevelopedMode)
                                    snackbarHost.displaySnackbar(it.rawValue, coroutineScope)
                            } ?: throwable.sentryReport()
                            throwable.snackbarReport(
                                snackbarHost,
                                coroutineScope,
                                "无法识别该签到二维码",
                                hapticFeedback
                            )
                            isQRCodeResolving.value = false
                            delay(1.seconds)
                            isQRCodeScanPause.value = false
                        }
                    }
                }
            ) {}
        }
    }
}

private data class SignActivityPromptItem(
    val className: String,
    val timeText: String,
    val activityName: String,
    val iconRes: Int?,
    val destination: Deferred<SignDestination>
)

@Composable
private fun SignActivityPromptCard(
    title: String,
    items: List<SignActivityPromptItem>,
    onNavigateToSignActivity: (SignDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val hapticFeedback = LocalHapticFeedback.current
    val snackbarHost = LocalSnackbarHostState.current
    val coroutineScope = rememberCoroutineScope()
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            items.forEach { item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp, 8.dp)
                ) {
                    Icon(
                        item.iconRes?.let { painterResource(it) }
                            ?: painterResource(R.drawable.ic_lightbulb),
                        null,
                        modifier = Modifier
                            .size(36.dp)
                            .padding(2.dp)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    ) {
                        Text(
                            title,
                            fontSize = 14.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    append(item.className)
                                }
                                append(" 在 ")
                                withStyle(
                                    SpanStyle(
                                        fontFamily = FontGilroy
                                    )
                                ) {
                                    append(item.timeText)
                                }
                                append(" 的 ")
                                withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                                    append(item.activityName)
                                }
                            },
                            fontSize = 14.sp,
                            lineHeight = 17.sp,
                            style = TextStyle.Default.copy(
                                lineBreak = LineBreak(
                                    strategy = LineBreak.Strategy.HighQuality,
                                    strictness = LineBreak.Strictness.Strict,
                                    wordBreak = LineBreak.WordBreak.Default
                                )
                            )
                        )
                        Button(
                            onClick = {
                                hapticFeedback.performHapticFeedback(
                                    HapticFeedbackType.ContextClick
                                )
                                coroutineScope.launch {
                                    runCatching { item.destination.await() }
                                        .onSuccess {
                                            onNavigateToSignActivity(it)
                                        }
                                        .onFailure {
                                            it.snackbarReport(
                                                snackbarHost,
                                                coroutineScope,
                                                "获取签到活动信息失败",
                                                hapticFeedback
                                            )
                                        }
                                }
                            },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    painter = painterResource(
                                        R.drawable.ic_clipboard_pen_line
                                    ),
                                    null,
                                    modifier = Modifier.size(
                                        18.dp
                                    )
                                )
                                Spacer(
                                    modifier = Modifier.width(
                                        10.dp
                                    )
                                )
                                Text("前往签到")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun parseChangelogToAnnotatedString(
    raw: String,
    gray: Color
): AnnotatedString {
    var boldDepth = 0
    var italicDepth = 0
    var underlineDepth = 0
    var grayDepth = 0
    fun currentStyle() = SpanStyle(
        fontWeight = if (boldDepth > 0) FontWeight.Bold else null,
        fontStyle = if (italicDepth > 0) FontStyle.Italic else null,
        textDecoration = if (underlineDepth > 0) TextDecoration.Underline else null,
        color = if (grayDepth > 0) gray else Color.Unspecified
    )
    return buildAnnotatedString {
        var pos = 0
        Regex("<(/?)([biug])>", RegexOption.IGNORE_CASE).findAll(raw).forEach { match ->
            if (match.range.first > pos) {
                withStyle(currentStyle()) {
                    append(raw.substring(pos, match.range.first))
                }
            }
            val isClosing = match.groupValues[1] == "/"
            val delta = if (isClosing) -1 else 1
            when (match.groupValues[2].lowercase()) {
                "b" -> boldDepth = (boldDepth + delta).coerceAtLeast(0)
                "i" -> italicDepth = (italicDepth + delta).coerceAtLeast(0)
                "u" -> underlineDepth = (underlineDepth + delta).coerceAtLeast(0)
                "g" -> grayDepth = (grayDepth + delta).coerceAtLeast(0)
            }
            pos = match.range.last + 1
        }
        if (pos < raw.length) {
            withStyle(currentStyle()) {
                append(raw.substring(pos))
            }
        }
    }
}
