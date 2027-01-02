/*
 * Copyright (c) 2025-2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker

//noinspection UsingMaterialAndMaterial3Libraries
//noinspection UsingMaterialAndMaterial3Libraries
//noinspection UsingMaterialAndMaterial3Libraries
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Debug
import android.os.Process
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.ContentAlpha
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import coil3.ImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import com.baidu.location.LocationClient
import com.baidu.mapapi.SDKInitializer
import com.umeng.analytics.MobclickAgent
import io.sentry.android.core.SentryAndroid
import io.sentry.exception.SentryHttpClientException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingCourseHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingFaceHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpClient
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpRequesterPool
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingSignRoute
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CenterCircularProgressIndicator
import org.aquamarine5.brainspark.chaoxingsignfaker.components.CloneSessionTips
import org.aquamarine5.brainspark.chaoxingsignfaker.components.FavoriteLocationSettingComponent
import org.aquamarine5.brainspark.chaoxingsignfaker.components.FavoriteLocationSettingDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.components.chaoxingClientInfo
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingClientInfo
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingCourseEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingEasemobIMGroup
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignActivityEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.NavigationBarItemData
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.CourseDetailDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.CourseDetailScreen
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.CourseListDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.CourseListScreen
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.GestureSignDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.GestureSignScreen
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.GetLocationDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.GroupDetailDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.GroupDetailScreen
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.GroupListDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.GroupListScreen
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.LocationSignScreen
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.LoginDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.LoginPage
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.OtherUserDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.OtherUserGraphDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.OtherUserScreen
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.PasswordSignDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.PasswordSignScreen
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.PhotoSignDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.PhotoSignScreen
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.QRCodeSignDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.QRCodeSignScreen
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.SettingDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.SettingGraphDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.SettingScreen
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.SignGraphDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.WelcomeDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.WelcomeScreen
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.isAllowExternalQuerySettingTipsRequested
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.isAlwaysForceSign
import org.aquamarine5.brainspark.chaoxingsignfaker.ui.theme.ChaoxingSignFakerTheme
import org.aquamarine5.brainspark.chaoxingsignfaker.ui.theme.Orange
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingAnalyser
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingParseDataException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingPredictableException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingUserSessionOutdatedException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalImageLoader
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalIsBottomBarVisible
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.LocalSnackbarHostState
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.UMengHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.chaoxingDataStore
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.isDevelopedMode
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.requirePredictable
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.getDataErrorMsg
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.installBaiduMapGlCrashGuard
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.sentryReport
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.toastReport
import org.aquamarine5.brainspark.stackbricks.StackbricksPolicy
import org.aquamarine5.brainspark.stackbricks.StackbricksService
import org.aquamarine5.brainspark.stackbricks.providers.cloudflare.CloudflareConfiguration
import org.aquamarine5.brainspark.stackbricks.providers.cloudflare.CloudflareMessageProvider
import org.aquamarine5.brainspark.stackbricks.providers.cloudflare.CloudflarePackageProvider
import org.aquamarine5.brainspark.stackbricks.providers.qiniu.QiniuConfiguration
import org.aquamarine5.brainspark.stackbricks.providers.qiniu.QiniuMessageProvider
import org.aquamarine5.brainspark.stackbricks.rememberStackbricksStatus
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlin.reflect.typeOf
import kotlin.system.exitProcess

class MainActivity : ComponentActivity() {
    companion object {
        const val INTENT_EXTRA_EXIT_FLAG = "intent_extra_exit_flag"
    }

    private var pendingSignRequest by mutableStateOf<ExternalSignRequest?>(null)

    private var isPendingOpenAllowExternalQuerySetting by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingSignRequest = intent.parseExternalSignRequest()
        isPendingOpenAllowExternalQuerySetting =
            intent.isOpenSettingToAllowExternalQueryPermission()
        @Suppress("DEPRECATION")
        val versionData = packageManager.getPackageInfo(
            packageName,
            (PackageManager.GET_META_DATA or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES))
        )
        val verifiedSignature = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            versionData.signingInfo?.apkContentsSigners
        } else {
            @Suppress("DEPRECATION")
            versionData.signatures
        }?.joinToString {
            MessageDigest.getInstance("SHA-256").digest(it.toByteArray())
                .joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }
        }
        SentryAndroid.init(this) { options ->
            if (Debug.isDebuggerConnected()) {
                options.isEnabled = false
            }

            options.setTracePropagationTargets(emptyList<String>())

            val versionName = versionData.versionName!!
            if (versionName.contains("rc"))
                options.environment = "rc"
            else if (versionName.contains("beta"))
                options.environment = "beta"
            else if (versionName.contains("alpha")) {
                options.environment = "alpha"
                options.isAnrEnabled = false
            } else
                options.environment = "stable"
            val ignoreExceptions = listOf(
                "ChaoxingGetUserInfoException",
                "NoAvailableManifestException",
                "NoAvailablePackageException",
                "ForgottenCoroutineScopeException",
                "LeftCompositionCancellationException",
                "SocketTimeoutException",
                "UnknownHostException",
                "ConnectException",
                "SSLHandshakeException",
                "SocketException"
            )
            options.beforeSend = { event, _ ->
                event.setExtra("sign", verifiedSignature)
                val throwable = event.throwable
                val dataErrorMsg = (throwable as? ChaoxingParseDataException)?.getDataErrorMsg()
                val isIgnoredDataErrorMsg = when (throwable) {
                    is ChaoxingUserSessionOutdatedException ->
                        dataErrorMsg == "密码已修改，请重新登录(⊙o⊙)" ||
                            dataErrorMsg == "非法请求,请重新登录(>_<)"

                    is ChaoxingHttpClient.ChaoxingGetUserInfoException ->
                        dataErrorMsg == "非法请求,请重新登录(>_<)"

                    else -> false
                }
                val requestUrl = event.request?.url.orEmpty()
                val isBareSignHttpClientError = throwable is SentryHttpClientException &&
                    (requestUrl.isEmpty() ||
                        requestUrl.contains(ChaoxingSignRoute.HOST_DATA_XXT) ||
                        requestUrl.contains(ChaoxingSignRoute.HOST_ORIGIN))
                if (isIgnoredDataErrorMsg || isBareSignHttpClientError ||
                    ignoreExceptions.contains(throwable?.javaClass?.simpleName)
                ) {
                    null
                } else {
                    (throwable as? ChaoxingParseDataException)?.let {
                        event.setExtra("data", it.data ?: "empty")
                    }
                    event
                }
            }
        }
        installBaiduMapGlCrashGuard()
        UMengHelper.preInit(this)
        enableEdgeToEdge()
        setContent {
            val hapticFeedback = LocalHapticFeedback.current
            val navController = rememberNavController()
            var isNewVersionAvailable by remember {
                mutableStateOf(false)
            }
            var destination by remember { mutableStateOf<Any?>(null) }
            LaunchedEffect(destination) {
                val loginDestination = destination as? LoginDestination ?: return@LaunchedEffect
                if (ChaoxingHttpClient.instance != null) return@LaunchedEffect
                if (navController.currentBackStackEntry?.destination?.hasRoute(LoginDestination::class) == true) return@LaunchedEffect
                runCatching {
                    navController.navigate(loginDestination) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }.onFailure {
                    it.sentryReport()
                }
            }
            val snackbarHostState = remember { SnackbarHostState() }
            val isBottomBarVisible = remember { mutableStateOf(true) }
            ChaoxingSignFakerTheme {
                CompositionLocalProvider(
                    LocalSnackbarHostState provides snackbarHostState,
                    LocalIsBottomBarVisible provides isBottomBarVisible
                ) {
                    Scaffold(
                        snackbarHost = {
                            SnackbarHost(
                                hostState = snackbarHostState,
                                modifier = Modifier.zIndex(9999f)
                            )
                        },
                        bottomBar = {
                            val navBackStackEntry by navController.currentBackStackEntryAsState()
                            val currentDestination = navBackStackEntry?.destination
                            val isNoBottomNavigationBar by remember(currentDestination) {
                                mutableStateOf(
                                    listOf(
                                        WelcomeDestination::class,
                                        LoginDestination::class
                                    ).any { currentDestination?.hasRoute(it) ?: false }.not()
                                )
                            }
                            AnimatedVisibility(
                                isBottomBarVisible.value && isNoBottomNavigationBar,
                                enter = expandVertically(),
                                exit = shrinkVertically()
                            ) {
                                BottomNavigation(
                                    modifier = Modifier
                                        .shadow(14.dp, clip = false)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .navigationBarsPadding(),
                                    backgroundColor = Color.Transparent,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    elevation = 0.dp
                                ) {
                                    remember {
                                        listOf(
                                            NavigationBarItemData(
                                                SignGraphDestination,
                                                "签到",
                                                R.drawable.ic_clipboard_pen_line
                                            ),
                                            NavigationBarItemData(
                                                OtherUserGraphDestination,
                                                "代签",
                                                R.drawable.ic_users_round
                                            ),
                                            NavigationBarItemData(
                                                SettingGraphDestination,
                                                "设置",
                                                R.drawable.ic_settings
                                            )
                                        )
                                    }.forEach { item ->
                                        val isSelected =
                                            currentDestination?.hierarchy?.any { it.hasRoute(item.destination::class) } == true
                                        BottomNavigationItem(
                                            isSelected,
                                            onClick = {
                                                if (destination != null) {
                                                    hapticFeedback.performHapticFeedback(
                                                        HapticFeedbackType.ContextClick
                                                    )
                                                    runCatching {
                                                        if (item.destination == SignGraphDestination) {
                                                            val isCloneSession =
                                                                ChaoxingHttpClient.cloneInstance != null
                                                            navController.navigate(
                                                                CourseListDestination(isCloneSession)
                                                            ) {
                                                                popUpTo<CourseListDestination> {
                                                                    inclusive = true
                                                                }
                                                                launchSingleTop = true
                                                            }
                                                        } else if (isSelected) {
                                                            navController.navigate(item.destination) {
                                                                popUpTo(item.destination) {
                                                                    inclusive = false
                                                                }
                                                                launchSingleTop = true
                                                            }
                                                        } else {
                                                            navController.navigate(item.destination) {
                                                                popUpTo(navController.graph.findStartDestination().id) {
                                                                    saveState = true
                                                                }
                                                                launchSingleTop = true
                                                                restoreState = true
                                                            }
                                                        }
                                                    }.onFailure {
                                                        it.sentryReport()
                                                        it.printStackTrace()
                                                    }
                                                }
                                            },
                                            icon = {
                                                val iconColor by animateColorAsState(
                                                    if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else
                                                        MaterialTheme.colorScheme.onPrimaryContainer.copy(
                                                            alpha = ContentAlpha.medium
                                                        ),
                                                    tween(300)
                                                )

                                                Column {
                                                    Spacer(modifier = Modifier.size(1.5.dp))
                                                    BadgedBox(badge = {
                                                        if (item.name == "设置" && isNewVersionAvailable) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Badge(
                                                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                                    modifier = Modifier
                                                                        .size(16.dp)
                                                                        .zIndex(0f)
                                                                )
                                                                Badge(
                                                                    containerColor = Orange,
                                                                    modifier = Modifier
                                                                        .size(10.dp)
                                                                        .zIndex(10f)
                                                                )
                                                            }
                                                        }
                                                    }) {
                                                        Icon(
                                                            painterResource(item.iconRes),
                                                            contentDescription = item.name,
                                                            modifier = Modifier.size(26.dp),
                                                            tint = iconColor
                                                        )
                                                    }

                                                }
                                            },
                                            label = {
                                                Column {
                                                    Spacer(modifier = Modifier.size(1.5.dp))
                                                    Text(
                                                        item.name,
                                                        fontSize = 12.sp,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                }
                                            },
                                            alwaysShowLabel = false
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        val state = rememberStackbricksStatus()
                        val stackbricksService = remember {
                            val client = OkHttpClient.Builder()
                                .callTimeout(20, TimeUnit.MINUTES)
                                .readTimeout(20, TimeUnit.MINUTES)
                                .writeTimeout(20, TimeUnit.MINUTES)
                                .retryOnConnectionFailure(true)
                                .build()
                            val cloudflareConfiguration = CloudflareConfiguration(
                                possibleConfigurations = listOf(
                                    "cdn2.aquamarine5.fun" to "chaoxingsignfaker_stackbricks_manifest.json",
                                ),
                                defaultBaseUrl = "https://cdn2.aquamarine5.fun",
                                okHttpClient = client
                            )
                            val qiniuConfiguration = QiniuConfiguration(
                                possibleConfigurations = listOf(
                                    "cdn.aquamarine5.fun" to "chaoxingsignfaker_stackbricks_manifest.json",
                                    "cdn.aquamarine5.top" to "chaoxingsignfaker_stackbricks_manifest.json",
                                    "cdn.aquamarine5.vip" to "chaoxingsignfaker_stackbricks_manifest.json",
                                ),
                                referer = "http://cdn.aquamarine5.fun/",
                                okHttpClient = client
                            )
                            StackbricksService(
                                this,
                                possibleMessageProvider = listOf(
                                    QiniuMessageProvider(qiniuConfiguration),
                                    CloudflareMessageProvider(cloudflareConfiguration),
                                ),
                                possiblePackageProvider = listOf(
                                    CloudflarePackageProvider(cloudflareConfiguration),
//                                    QiniuPackageProvider(qiniuConfiguration),
                                ),
                                state = state,
                                stackbricksPolicy = StackbricksPolicy(
                                    versionName = BuildConfig.VERSION_NAME,
                                    isAllowedToDisableCheckUpdateOnLaunch = false,
                                    isForceInstallValueCallback = false,
                                ),
                            )
                        }
                        Column(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.background)
                                .padding(innerPadding)
                                .fillMaxSize()
                        ) {
                            val imageLoader = remember {
                                ImageLoader.Builder(applicationContext).components {
                                    add(
                                        OkHttpNetworkFetcherFactory(
                                            callFactory = {
                                                ChaoxingHttpClient.instance?.okHttpClient
                                                    ?: OkHttpClient()
                                            })
                                    )
                                }.diskCache {
                                    DiskCache.Builder()
                                        .directory(applicationContext.cacheDir.resolve("image_cache"))
                                        .maxSizePercent(0.02)
                                        .build()
                                }.crossfade(true).build()
                            }
                            CompositionLocalProvider(LocalImageLoader provides imageLoader) {
                                LaunchedEffect(Unit) {
                                    withContext(Dispatchers.IO) {
                                        val datastore =
                                            applicationContext.chaoxingDataStore.data.first()
                                        ChaoxingHttpRequesterPool.initialize(datastore.otherUsersList)
                                        ChaoxingFaceHelper.storedFaceRecognitionImages.setValue(
                                            datastore.faceRecognitionConfiguresMap.mapValues { it.value.imagesList }
                                        )
                                        if (datastore.agreeTerms) {
                                            UMengHelper.init(applicationContext)
                                            LocationClient.setAgreePrivacy(true)
                                            SDKInitializer.setAgreePrivacy(applicationContext, true)
                                        }
                                        chaoxingClientInfo = ChaoxingClientInfo.resolve(
                                            datastore.preferences.customizedUserAgent,
                                            datastore.preferences.customizedPackageName
                                        )
                                        isDevelopedMode = datastore.preferences.isDevelopedMode
                                        isAlwaysForceSign = datastore.preferences.alwaysForceSign
                                        destination =
                                            when {
                                                !datastore.agreeTerms -> WelcomeDestination
                                                !datastore.hasLoginSession() -> LoginDestination()
                                                else -> {
                                                    runCatching {
                                                        ChaoxingHttpClient.loadFromDataStore(
                                                            datastore,
                                                            applicationContext
                                                        )
                                                        return@runCatching SignGraphDestination
                                                    }.onSuccess {
                                                        launch {
                                                            runCatching {
                                                                ChaoxingAnalyser.setupStateAnalyser(
                                                                    datastore
                                                                )
                                                                ChaoxingAnalyser.checkAndUploadAnalyserRankData(
                                                                    applicationContext
                                                                )
                                                            }.onFailure {
                                                                it.sentryReport()
                                                            }
                                                        }
                                                        launch {
                                                            if (UMengHelper.md5(
                                                                    packageManager.getApplicationLabel(
                                                                        versionData.applicationInfo!!
                                                                    ).toString()
                                                                ) != "181b23fb3bfa29181fcde41f72757e97" && UMengHelper.md5(
                                                                    packageName
                                                                ) != "717670698be98532464cfc122894908b"
                                                            ) {
                                                                UMengHelper.onIllegalChannelEvent(
                                                                    this@MainActivity,
                                                                    versionData
                                                                )
                                                                MobclickAgent.onKillProcess(this@MainActivity)
                                                                Process.killProcess(Process.myPid())
                                                                exitProcess(0)
                                                                @Suppress("KotlinUnreachableCode")
                                                                throw ChaoxingPredictableException.ApplicationIllegalChannelException()
                                                            }
                                                        }
                                                    }.getOrElse {
                                                        it.printStackTrace()
                                                        withContext(Dispatchers.Main) {
                                                            Toast.makeText(
                                                                applicationContext,
                                                                "初始化客户端失败，可能是网络问题或登录过期。",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                        LoginDestination(
                                                            failureNetworkRedirectPhoneNumber = datastore.loginSession.phoneNumber
                                                        )
                                                    }
                                                }
                                            }

                                    }
                                }
                                if (destination == null) {
                                    CenterCircularProgressIndicator(isDelay = false)
                                } else {
                                    val coroutineScope = rememberCoroutineScope()
                                    val isCloning =
                                        ChaoxingHttpClient.cloneInstance != null
                                    val exitCloneMode = {
                                        hapticFeedback.performHapticFeedback(
                                            HapticFeedbackType.ContextClick
                                        )
                                        ChaoxingHttpClient.exitCloning(
                                            coroutineScope,
                                            snackbarHostState
                                        )
                                        navController.navigate(CourseListDestination(false)) {
                                            popUpTo(navController.graph.id) {
                                                inclusive = true
                                            }
                                        }
                                    }
                                    var showExitCloneDialog by remember { mutableStateOf(false) }
                                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                                    val isInSignGraph =
                                        navBackStackEntry?.destination?.hierarchy?.any {
                                            it.hasRoute(SignGraphDestination::class)
                                        } == true
                                    BackHandler(
                                        enabled = isCloning &&
                                                navBackStackEntry?.destination?.hasRoute(
                                                    OtherUserDestination::class
                                                ) == true &&
                                                navController.previousBackStackEntry == null
                                    ) {
                                        showExitCloneDialog = true
                                    }
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        AnimatedVisibility(
                                            isCloning && isInSignGraph,
                                            enter = slideInVertically(
                                                animationSpec = tween(300), initialOffsetY = { -it }
                                            ) + fadeIn(
                                                animationSpec = tween(300)
                                            ),
                                            exit = slideOutVertically(
                                                animationSpec = tween(300), targetOffsetY = { -it }
                                            ) + fadeOut(
                                                animationSpec = tween(300)
                                            )
                                        ) {
                                            CloneSessionTips(onExitCloning = exitCloneMode)
                                        }
                                        NavHost(
                                            navController,
                                            destination!!,
                                            enterTransition = {
                                                slideInHorizontally(
                                                    initialOffsetX = { it }
                                                )
                                            },
                                            exitTransition = {
                                                slideOutHorizontally(
                                                    targetOffsetX = { -it / 2 }
                                                ) + scaleOut(
                                                    targetScale = 0.7f
                                                ) + fadeOut()
                                            },
                                            popEnterTransition = {
                                                slideInHorizontally(
                                                    initialOffsetX = { -it / 2 }
                                                ) + scaleIn(
                                                    initialScale = 0.7f
                                                ) + fadeIn()
                                            },
                                            popExitTransition = {
                                                slideOutHorizontally(
                                                    targetOffsetX = { it }
                                                )
                                            },
                                            predictivePopEnterTransition = {
                                                slideInHorizontally(
                                                    initialOffsetX = { -it / 2 }
                                                ) + scaleIn(
                                                    initialScale = 0.7f
                                                ) + fadeIn()
                                            },
                                            predictivePopExitTransition = {
                                                slideOutHorizontally(
                                                    targetOffsetX = { it }
                                                )
                                            },
                                        ) {
                                            navigation<SignGraphDestination>(startDestination = CourseListDestination()) {
                                                composable<CourseListDestination> { entry ->
                                                    CourseListScreen(
                                                        entry.toRoute(),
                                                        stackbricksService,
                                                        navToDetailDestination = {
                                                            navController.navigate(it)
                                                        },
                                                        onNewVersionAvailable = {
                                                            isNewVersionAvailable = true
                                                        },
                                                        navToSignActivityDestination = {
                                                            navController.navigate(it)
                                                        },
                                                        navToSettingDestination = {
                                                            navController.navigate(
                                                                SettingDestination
                                                            ) {
                                                                popUpTo<CourseListDestination> {
                                                                    inclusive = true
                                                                    saveState = true
                                                                }
                                                                restoreState = true
                                                            }
                                                        }, navToLoginDestination = {
                                                            navController.navigate(
                                                                LoginDestination(
                                                                    failureNetworkRedirectPhoneNumber = ChaoxingHttpClient.instance?.phoneNumber
                                                                )
                                                            ) {
                                                                popUpTo<CourseListDestination> {
                                                                    inclusive = true
                                                                    saveState = true
                                                                }
                                                                restoreState = true
                                                            }
                                                        }, navToGroupDestination = {
                                                            navController.navigate(
                                                                GroupListDestination(
                                                                    it
                                                                )
                                                            )
                                                        })
                                                }
                                                composable<GroupDetailDestination>(
                                                    typeMap = mapOf(
                                                        typeOf<List<ChaoxingEasemobIMGroup>>() to ChaoxingEasemobIMGroup.ChaoxingEasemobIMGroupListNavType
                                                    )
                                                ) {
                                                    GroupDetailScreen(
                                                        it.toRoute(),
                                                        navToGroupListDestination = {
                                                            navController.navigateUp()
                                                        },
                                                        onSignAction = {
                                                            navController.navigate(it)
                                                        })
                                                }

                                                composable<GroupListDestination> {
                                                    GroupListScreen(
                                                        it.toRoute(),
                                                        navToGroupDetail = { destination ->
                                                            navController.navigate(destination)
                                                        },
                                                        navBack = {
                                                            navController.navigateUp()
                                                        }
                                                    )
                                                }

                                                composable<QRCodeSignDestination> { entry ->
                                                    QRCodeSignScreen(
                                                        entry.toRoute(),
                                                        navToOtherSign = {
                                                            navController.navigate(it)
                                                        },
                                                        navToOtherUser = {
                                                            navController.navigate(
                                                                OtherUserGraphDestination
                                                            )
                                                        }) {
                                                        navController.navigateUp()
                                                    }
                                                }

                                                composable<GetLocationDestination>(
                                                    typeMap = mapOf(
                                                        typeOf<ChaoxingSignActivityEntity>() to ChaoxingSignActivityEntity.SignActivityNavType
                                                    )
                                                ) {
                                                    LocationSignScreen(
                                                        it.toRoute(), navToOtherSign = {
                                                            navController.navigate(it)
                                                        },
                                                        navToCourseDetailDestination = {
                                                            navController.navigateUp()
                                                        }) {
                                                        navController.navigate(
                                                            OtherUserGraphDestination
                                                        )
                                                    }
                                                }

                                                composable<CourseDetailDestination>(
                                                    typeMap = mapOf(
                                                        typeOf<List<ChaoxingCourseEntity>>() to ChaoxingCourseEntity.Companion.ChaoxingCourseEntityListNavType
                                                    )
                                                ) {
                                                    CourseDetailScreen(
                                                        it.toRoute(),
                                                        navToSignerDestination = { destination ->
                                                            navController.navigate(destination)
                                                        },
                                                        navToNonCloningListDestination = {
                                                            navController.navigate(
                                                                CourseListDestination(
                                                                    false
                                                                )
                                                            ) {
                                                                popUpTo<CourseListDestination>()
                                                            }
                                                        },
                                                        navToGroupDetailDestination = {
                                                            navController.navigate(it)
                                                        }) {
                                                        navController.navigateUp()
                                                    }
                                                }

                                                composable<PhotoSignDestination> {
                                                    PhotoSignScreen(it.toRoute(), navToOtherSign = {
                                                        navController.navigate(it)
                                                    }, navBack = {
                                                        navController.navigateUp()
                                                    }) {
                                                        navController.navigate(
                                                            OtherUserGraphDestination
                                                        )
                                                    }
                                                }

                                                composable<GestureSignDestination> { route ->
                                                    GestureSignScreen(
                                                        route.toRoute(), navToOtherSign = {
                                                            navController.navigate(it)
                                                        },
                                                        navToCourseDetailDestination = {
                                                            navController.navigateUp()
                                                        }) {
                                                        navController.navigate(
                                                            OtherUserGraphDestination
                                                        )
                                                    }
                                                }

                                                composable<PasswordSignDestination> { route ->
                                                    PasswordSignScreen(
                                                        route.toRoute(), navToOtherSign = {
                                                            navController.navigate(it)
                                                        },
                                                        navToCourseDetailDestination = {
                                                            navController.navigateUp()
                                                        }) {
                                                        navController.navigate(
                                                            OtherUserGraphDestination
                                                        )
                                                    }
                                                }
                                            }

                                            navigation<OtherUserGraphDestination>(startDestination = OtherUserDestination) {
                                                composable<OtherUserDestination> {
                                                    OtherUserScreen(naviCloneCourseListScreen = {
                                                        navController.navigate(OtherUserDestination) {
                                                            popUpTo(navController.graph.id) {
                                                                inclusive = true
                                                            }
                                                            launchSingleTop = true
                                                        }
                                                        navController.navigate(
                                                            CourseListDestination(
                                                                true
                                                            )
                                                        )
                                                    }) {
                                                        navController.navigateUp()
                                                    }
                                                }
                                            }

                                            navigation<SettingGraphDestination>(startDestination = SettingDestination) {
                                                composable<SettingDestination> {
                                                    SettingScreen(
                                                        stackbricksService,
                                                        naviToLoginScreen = {
                                                            navController.navigate(LoginDestination()) {
                                                                popUpTo<SettingDestination> {
                                                                    inclusive = true
                                                                }
                                                            }
                                                        },
                                                        naviToFavoriteLocationSetting = {
                                                            navController.navigate(
                                                                FavoriteLocationSettingDestination
                                                            )
                                                        }
                                                    )
                                                }
                                                composable<FavoriteLocationSettingDestination>(
                                                    enterTransition = {
                                                        slideInHorizontally(
                                                            initialOffsetX = { it },
                                                            animationSpec = tween(300)
                                                        )
                                                    },
                                                    exitTransition = {
                                                        slideOutHorizontally(
                                                            animationSpec = tween(300),
                                                            targetOffsetX = { -it }
                                                        )
                                                    },
                                                    popEnterTransition = {
                                                        slideInHorizontally(
                                                            initialOffsetX = { -it },
                                                            animationSpec = tween(300)
                                                        )
                                                    },
                                                    popExitTransition = {
                                                        slideOutHorizontally(
                                                            animationSpec = tween(400),
                                                            targetOffsetX = { (it * 1.5).toInt() }
                                                        )
                                                    }
                                                ) {
                                                    FavoriteLocationSettingComponent(
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                            }


                                            composable<WelcomeDestination> {
                                                WelcomeScreen {
                                                    navController.navigate(LoginDestination()) {
                                                        popUpTo<WelcomeDestination> {
                                                            inclusive = true
                                                        }
                                                    }
                                                }
                                            }

                                            composable<LoginDestination> {
                                                LoginPage(it.toRoute(), stackbricksService) {
                                                    navController.navigate(CourseListDestination()) {
                                                        popUpTo<LoginDestination> {
                                                            inclusive = true
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        LaunchedEffect(
                                            isPendingOpenAllowExternalQuerySetting,
                                            destination
                                        ) {
                                            if (!isPendingOpenAllowExternalQuerySetting) return@LaunchedEffect
                                            if (destination == null) return@LaunchedEffect
                                            isPendingOpenAllowExternalQuerySetting = false
                                            if (destination is LoginDestination || destination is WelcomeDestination) {
                                                Toast.makeText(
                                                    applicationContext,
                                                    "请先登录 ChaoxingSignFaker",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                return@LaunchedEffect
                                            }
                                            isAllowExternalQuerySettingTipsRequested = true
                                            runCatching {
                                                navController.navigate(SettingDestination) {
                                                    launchSingleTop = true
                                                }
                                            }.onFailure {
                                                it.sentryReport()
                                                it.printStackTrace()
                                            }
                                        }
                                        LaunchedEffect(pendingSignRequest, destination) {
                                            val request =
                                                pendingSignRequest ?: return@LaunchedEffect
                                            if (destination == null) return@LaunchedEffect
                                            pendingSignRequest = null
                                            if (destination is LoginDestination || destination is WelcomeDestination) {
                                                Toast.makeText(
                                                    applicationContext,
                                                    "请先登录 ChaoxingSignFaker",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                return@LaunchedEffect
                                            }
                                            runCatching {
                                                val client = ChaoxingHttpClient.instance
                                                requirePredictable(client != null) {
                                                    "请先登录 ChaoxingSignFaker"
                                                }
                                                val classId = request.classId
                                                requirePredictable(classId != null && classId > 0) {
                                                    "跳转签到列表必须传递 classId"
                                                }
                                                val courseId = request.courseId
                                                requirePredictable(courseId != null && courseId > 0) {
                                                    "跳转签到列表必须传递 courseId"
                                                }
                                                val fid = request.fid
                                                requirePredictable(fid != null && fid > 0) {
                                                    "跳转签到列表必须传递 fid"
                                                }
                                                val activeId = request.activeId
                                                val signType = request.signType
                                                requirePredictable((activeId == null) == (signType == null)) {
                                                    "跳转签到事件必须同时传递 signType 和 activeId"
                                                }
                                                if (client.configuredFid != fid) {
                                                    client.updateConfiguredFid(
                                                        applicationContext,
                                                        fid
                                                    )
                                                }
                                                if (activeId != null && signType != null) {
                                                    val signDestination =
                                                        ExternalSignEntry.destinationOf(
                                                            activeId, classId, courseId, signType
                                                        )
                                                    requirePredictable(signDestination != null) {
                                                        "不支持的 signType: $signType"
                                                    }
                                                    navController.navigate(signDestination)
                                                } else {
                                                    val courseName = request.courseName
                                                        ?: runCatching {
                                                            ChaoxingCourseHelper.queryClassName(
                                                                client,
                                                                classId
                                                            )
                                                        }.getOrDefault("")
                                                    val course = ChaoxingCourseEntity(
                                                        courseName = courseName,
                                                        teacherName = null,
                                                        courseId = courseId,
                                                        classId = classId,
                                                        className = courseName,
                                                        imageUrl = "",
                                                        schools = null,
                                                        isCloneSession = false
                                                    )
                                                    navController.navigate(
                                                        CourseDetailDestination(listOf(course))
                                                    )
                                                }
                                            }.onFailure {
                                                it.toastReport(applicationContext, "跳转失败")
                                            }
                                        }
                                    }
                                    if (showExitCloneDialog) {
                                        AlertDialog(
                                            onDismissRequest = {
                                                showExitCloneDialog = false
                                            },
                                            icon = {
                                                Icon(
                                                    painterResource(R.drawable.ic_circle_question_mark),
                                                    contentDescription = null
                                                )
                                            },
                                            title = {
                                                Text("是否要退出克隆模式？")
                                            },
                                            confirmButton = {
                                                Column(
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(
                                                            8.dp
                                                        )
                                                    ) {
                                                        OutlinedButton(onClick = {
                                                            hapticFeedback.performHapticFeedback(
                                                                HapticFeedbackType.ContextClick
                                                            )
                                                            showExitCloneDialog = false
                                                        }) {
                                                            Text("否")
                                                        }
                                                        Button(onClick = {
                                                            hapticFeedback.performHapticFeedback(
                                                                HapticFeedbackType.ContextClick
                                                            )
                                                            showExitCloneDialog = false
                                                            exitCloneMode()
                                                        }) {
                                                            Text("是")
                                                        }
                                                    }
                                                    TextButton(
                                                        onClick = {
                                                            hapticFeedback.performHapticFeedback(
                                                                HapticFeedbackType.ContextClick
                                                            )
                                                            showExitCloneDialog = false
                                                            finishAffinity()
                                                        },
                                                        modifier = Modifier.align(Alignment.End)
                                                    ) {
                                                        Text("关闭程序")
                                                    }
                                                }
                                            }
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

    override fun onNewIntent(intent: Intent) {
        if (intent.getBooleanExtra(INTENT_EXTRA_EXIT_FLAG, false)) {
            finish()
        }
        intent.parseExternalSignRequest()?.let { pendingSignRequest = it }
        if (intent.isOpenSettingToAllowExternalQueryPermission()) {
            isPendingOpenAllowExternalQuerySetting = true
        }
        super.onNewIntent(intent)
    }

    override fun onResume() {
        MobclickAgent.onResume(this)
        super.onResume()
    }

    override fun onPause() {
        MobclickAgent.onPause(this)
        super.onPause()
    }

    override fun onStop() {
        MobclickAgent.onKillProcess(this)
        super.onStop()
    }

    override fun onDestroy() {
        MobclickAgent.onKillProcess(this)
        super.onDestroy()
    }
}
