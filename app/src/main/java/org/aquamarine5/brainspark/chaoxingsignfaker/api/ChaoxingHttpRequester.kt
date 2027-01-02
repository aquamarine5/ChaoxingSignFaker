/*
 * Copyright (c) 2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.api

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import okhttp3.Call
import okhttp3.Cookie
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingOtherUserHelper.getSessionPuid
import org.aquamarine5.brainspark.chaoxingsignfaker.components.chaoxingClientInfo
import org.aquamarine5.brainspark.chaoxingsignfaker.datastore.ChaoxingLoginSession
import org.aquamarine5.brainspark.chaoxingsignfaker.datastore.ChaoxingOtherUserSession
import org.aquamarine5.brainspark.chaoxingsignfaker.datastore.ChaoxingSignFakerDataStore
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.chaoxingDataStore
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.sentryReport

open class ChaoxingHttpRequester internal constructor(
    val okHttpClient: OkHttpClient,
    val phoneNumber: String,
    val name: String,
    val puid: Int,
    var deviceCode: String,
    initialConfiguredFid: Int,
    internal val otherUserSession: ChaoxingOtherUserSession? = null,
    internal val sessionDeviceId: String,
    internal val sessionDeviceModel: String,
) {
    val userAgent: String
        get() = chaoxingClientInfo.resolveNativeUserAgent(sessionDeviceId, sessionDeviceModel)

    var configuredFid by Snapshot.withMutableSnapshot { mutableIntStateOf(initialConfiguredFid) }
        protected set

    @Deprecated("Use uploadImageV2 instead")
    var storageCloudToken: String? = null

    private val routedHttpClient: OkHttpClient by lazy {
        if (ChaoxingSignRoute in okHttpClient.interceptors) okHttpClient
        else okHttpClient.newBuilder().addInterceptor(ChaoxingSignRoute).build()
    }

    fun newCall(request: Request): Call = routedHttpClient.newCall(request)

    suspend fun reLogin(context: Context): Boolean {
        val dataStore = context.chaoxingDataStore.data.first()
        return runCatching {
            if (dataStore.loginSession.phoneNumber == phoneNumber) {
                val loginSession = dataStore.loginSession
                if (loginSession.phoneNumber.isNullOrEmpty() ||
                    loginSession.password.isNullOrEmpty()
                ) return false
                ChaoxingHttpClient.login(
                    okHttpClient,
                    loginSession.phoneNumber,
                    loginSession.password,
                    context,
                    isEncryptedPassword = true
                )
            } else {
                val session = dataStore.otherUsersList.firstOrNull {
                    it.phoneNumber == phoneNumber
                } ?: return false
                ChaoxingHttpClient.reLoginFromOtherSession(okHttpClient, context, session)
            }
            true
        }.getOrElse { throwable ->
            if (throwable is CancellationException) throw throwable
            throwable.sentryReport()
            false
        }
    }

    suspend fun toChaoxingHttpClient(
        context: Context,
        isForceRefresh: Boolean = false,
    ): ChaoxingHttpClient {
        if (isForceRefresh) {
            (this as? ChaoxingHttpClient)?.let {
                it.refreshUserEntity(context)
                return it
            }
        } else {
            (this as? ChaoxingHttpClient)?.let { return it }
            ChaoxingHttpRequesterPool.getCachedClient(this)?.let { return it }
        }
        val (userEntity, puid) = ChaoxingHttpClient.getInfoWithIdentity(
            okHttpClient,
            context,
            phoneNumber,
            otherUserSession,
        )
        val effectiveConfiguredFid = configuredFid.takeIf { fid ->
            userEntity.fidList.any { school -> school.first == fid }
        } ?: userEntity.fidList.first().first
        if (otherUserSession != null) {
            if (!otherUserSession.hasConfiguredFid() || otherUserSession.configuredFid != effectiveConfiguredFid) {
                context.chaoxingDataStore.updateData { dataStore ->
                    dataStore.toBuilder().apply {
                        otherUsersList.indexOfFirst { it.phoneNumber == phoneNumber }
                            .takeIf { it >= 0 }?.let { index ->
                                setOtherUsers(
                                    index,
                                    getOtherUsers(index).toBuilder()
                                        .setConfiguredFid(effectiveConfiguredFid)
                                        .build()
                                )
                            }
                    }.build()
                }
            }
        } else {
            context.chaoxingDataStore.updateData { dataStore ->
                dataStore.toBuilder().apply {
                    if (!loginSession.hasConfiguredFid() || loginSession.configuredFid != effectiveConfiguredFid) {
                        setLoginSession(
                            loginSession.toBuilder()
                                .setConfiguredFid(effectiveConfiguredFid)
                                .build()
                        )
                    }
                }.build()
            }
        }
        val createdClient = ChaoxingHttpClient(
            userEntity = userEntity,
            name = userEntity.name,
            puid = puid,
            deviceCode = deviceCode,
            initialConfiguredFid = effectiveConfiguredFid,
            okHttpClient = okHttpClient,
            sessionDeviceId = sessionDeviceId,
            sessionDeviceModel = sessionDeviceModel,
        )
        ChaoxingHttpRequesterPool.cacheClient(
            this,
            createdClient,
            isForceReplace = isForceRefresh
        )
        return if (isForceRefresh) createdClient
        else ChaoxingHttpRequesterPool.getCachedClient(this) ?: createdClient
    }

    companion object {
        private suspend fun ChaoxingOtherUserSession.resolveDeviceCode(context: Context): String =
            deviceCode.takeIf { it.isNotEmpty() } ?: ChaoxingDeviceInfoHelper.randomizedDeviceCode()
                .also { code ->
                    context.chaoxingDataStore.updateData { dataStore ->
                        dataStore.toBuilder().apply {
                            otherUsersList.indexOfFirst { it.phoneNumber == this@resolveDeviceCode.phoneNumber }
                                .takeIf { it >= 0 }?.let { index ->
                                    setOtherUsers(
                                        index,
                                        getOtherUsers(index).toBuilder()
                                            .setDeviceCode(code)
                                            .setIsNotRandomizedDeviceCode(false)
                                            .build()
                                    )
                                }
                        }.build()
                    }
                }

        private suspend fun resolveOtherUserIdentity(
            okHttpClient: OkHttpClient,
            session: ChaoxingOtherUserSession,
            context: Context
        ): Pair<Int, Int> {
            val cachedPuid = session.getSessionPuid(context)
            if (cachedPuid != null && session.hasConfiguredFid()) {
                return cachedPuid to session.configuredFid
            }
            val (userEntity, freshPuid) = ChaoxingHttpClient.getInfoWithIdentity(
                okHttpClient,
                context,
                session.phoneNumber,
                session
            )
            val effectiveFid = session.configuredFid.takeIf { fid ->
                session.hasConfiguredFid() && userEntity.fidList.any { it.first == fid }
            } ?: userEntity.fidList.first().first
            if (!session.hasConfiguredFid() || session.configuredFid != effectiveFid) {
                context.chaoxingDataStore.updateData { dataStore ->
                    dataStore.toBuilder().apply {
                        otherUsersList.indexOfFirst { it.phoneNumber == session.phoneNumber }
                            .takeIf { it >= 0 }?.let { index ->
                                setOtherUsers(
                                    index,
                                    getOtherUsers(index).toBuilder()
                                        .setConfiguredFid(effectiveFid)
                                        .setPuid(freshPuid)
                                        .build()
                                )
                            }
                    }.build()
                }
            }
            return freshPuid to effectiveFid
        }

        private suspend fun resolveLoginIdentity(
            okHttpClient: OkHttpClient,
            session: ChaoxingLoginSession,
            context: Context
        ): Pair<Int, Int> {
            if (session.hasPuid() && session.hasConfiguredFid()) {
                return session.puid to session.configuredFid
            }
            val (userEntity, freshPuid) = ChaoxingHttpClient.getInfoWithIdentity(
                okHttpClient,
                context,
                session.phoneNumber,
                null
            )
            val effectiveFid = session.configuredFid.takeIf { fid ->
                session.hasConfiguredFid() && userEntity.fidList.any { it.first == fid }
            } ?: userEntity.fidList.first().first
            if (!session.hasConfiguredFid() || session.configuredFid != effectiveFid) {
                context.chaoxingDataStore.updateData { dataStore ->
                    dataStore.toBuilder().apply {
                        setLoginSession(
                            loginSession.toBuilder()
                                .setConfiguredFid(effectiveFid)
                                .build()
                        )
                    }.build()
                }
            }
            return freshPuid to effectiveFid
        }

        suspend fun loadFromOtherSession(
            session: ChaoxingOtherUserSession,
            context: Context,
        ): ChaoxingHttpRequester {
            val sessionDeviceId =
                ChaoxingDeviceInfoHelper.getOrRandomDeviceId(context, session.phoneNumber)
            val sessionDeviceModel =
                ChaoxingDeviceInfoHelper.getOrRandomDeviceModel(context, session.phoneNumber)
            val baseClient = ChaoxingHttpClient.instance?.okHttpClient ?: OkHttpClient()
            val okHttpClient = baseClient.newBuilder().cookieJar(ChaoxingHttpCookieJar())
                .addInterceptor { chain ->
                    chain.proceed(
                        chain.request().run {
                            val currentUserAgent = header("User-Agent")
                            if (currentUserAgent == null ||
                                (currentUserAgent.contains("/ChaoxingStudy_", ignoreCase = true) &&
                                    !currentUserAgent.startsWith("Mozilla/5.0")) ||
                                currentUserAgent == ChaoxingHttpClient.instance?.userAgent
                            ) {
                                newBuilder().header(
                                    "User-Agent",
                                    chaoxingClientInfo.resolveNativeUserAgent(
                                        sessionDeviceId,
                                        sessionDeviceModel
                                    )
                                ).build()
                            } else {
                                this
                            }
                        }
                    )
                }.retryOnConnectionFailure(true).build().apply {
                    cookieJar.saveFromResponse(
                        HttpUrl.Builder().scheme("https").host("chaoxing.com")
                            .encodedPath("/fanyalogin").build(),
                        session.cookiesList.map {
                            Cookie.Builder()
                                .value(it.value)
                                .name(it.name)
                                .domain(it.host)
                                .build()
                        }
                    )
                }
            val (resolvedPuid, resolvedFid) = resolveOtherUserIdentity(
                okHttpClient,
                session,
                context
            )
            return ChaoxingHttpRequester(
                okHttpClient,
                session.phoneNumber,
                session.name,
                resolvedPuid,
                session.resolveDeviceCode(context),
                resolvedFid,
                session,
                sessionDeviceId,
                sessionDeviceModel,
            )
        }

        suspend fun loadFromDataStore(
            dataStore: ChaoxingSignFakerDataStore,
            context: Context,
        ): ChaoxingHttpRequester {
            val session = dataStore.loginSession
            val sessionDeviceId = session.phoneNumber.takeIf { it.isNotEmpty() }
                ?.let { ChaoxingDeviceInfoHelper.getOrRandomDeviceId(context, it) }
                .orEmpty()
            val sessionDeviceModel = ChaoxingDeviceInfoHelper.localDeviceModel()
            val okHttpClient = OkHttpClient.Builder().cookieJar(ChaoxingHttpCookieJar())
                .addInterceptor { chain ->
                    chain.proceed(
                        chain.request().run {
                            val currentUserAgent = header("User-Agent")
                            if (currentUserAgent == null ||
                                (currentUserAgent.contains("/ChaoxingStudy_", ignoreCase = true) &&
                                    !currentUserAgent.startsWith("Mozilla/5.0")) ||
                                currentUserAgent == ChaoxingHttpClient.instance?.userAgent
                            ) {
                                newBuilder().header(
                                    "User-Agent",
                                    chaoxingClientInfo.resolveNativeUserAgent(
                                        sessionDeviceId,
                                        sessionDeviceModel
                                    )
                                ).build()
                            } else {
                                this
                            }
                        }
                    )
                }.retryOnConnectionFailure(true).build().apply {
                    cookieJar.saveFromResponse(
                        HttpUrl.Builder().scheme("https").host("chaoxing.com")
                            .encodedPath("/fanyalogin").build(),
                        session.cookiesList.map { cookie ->
                            Cookie.Builder()
                                .name(cookie.name)
                                .value(cookie.value)
                                .domain(cookie.host)
                                .build()
                        }
                    )
                }
            val (resolvedPuid, resolvedFid) = resolveLoginIdentity(okHttpClient, session, context)
            return ChaoxingHttpRequester(
                okHttpClient,
                session.phoneNumber,
                session.name,
                resolvedPuid,
                session.deviceCode.takeIf { it.isNotEmpty() }
                    ?: ChaoxingDeviceInfoHelper.getCachedLocalMachineDeviceCode(context),
                resolvedFid,
                sessionDeviceId = sessionDeviceId,
                sessionDeviceModel = sessionDeviceModel,
            )
        }
    }
}
