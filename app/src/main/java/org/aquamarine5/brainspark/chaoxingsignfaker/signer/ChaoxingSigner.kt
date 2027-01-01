/*
 * Copyright (c) 2025-2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.signer

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.alibaba.fastjson2.JSONObject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import okhttp3.Response
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingCloudDriveHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingCourseHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingDeviceInfoHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingFaceHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpClient
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpRequester
import org.aquamarine5.brainspark.chaoxingsignfaker.api.toOriginSignHost
import org.aquamarine5.brainspark.chaoxingsignfaker.components.chaoxingClientInfo
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingCaptchaDataEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingLocationSignEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignActivityStatus
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingUploadedImage
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingQRCodeSigner.QRCodeExpiredException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingAntiCheatFaceDuplicatedUseException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingDeviceCodeDuplicatedSignException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingFaceSignException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingParseDataException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingUserSessionOutdatedException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.UMengHelper
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.checkResponseThrowException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.randomizeStylizeImage
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.requirePredictable
import java.util.UUID
import kotlin.time.Duration.Companion.seconds


abstract class ChaoxingSigner(
    val client: ChaoxingHttpRequester,
    val activeId: Long,
    val classId: Int,
    val courseId: Long,
    val extContent: String,
    baseSignInfo: JSONObject? = null,
    val isOldSignVersion: Boolean = false,
    val chatId: Long? = null
) {
    companion object {
        val URL_PERSIGN =
            "https://data-xxt.aichaoxing.com/newsign/preSign".toHttpUrl()
        val URL_SIGN_INFO =
            "https://mobilelearn.chaoxing.com/v2/apis/active/getPPTActiveInfo".toHttpUrl()
        @Deprecated("analysis is no longer used in the preSign page")
        val URL_ANALYSIS =
            "https://mobilelearn.chaoxing.com/pptSign/analysis?vs=1&DB_STRATEGY=RANDOM".toHttpUrl()
        @Deprecated("analysis is no longer used in the preSign page")
        val URL_AFTER_ANALYSIS2 =
            "https://mobilelearn.chaoxing.com/pptSign/analysis2?DB_STRATEGY=RANDOM".toHttpUrl()
        val URL_PRESIGN_OLD =
            "https://mobilelearn.chaoxing.com/sign/preStuSign".toHttpUrl()
        val URL_SIGN_OLD =
            "https://mobilelearn.chaoxing.com/sign/stuSignajax".toHttpUrl()
        val URL_CAPTCHA_CONF =
            "https://captcha.chaoxing.com/captcha/get/conf?callback=cx_captcha_function".toHttpUrl()
        val URL_CAPTCHA_RESULT =
            "https://captcha.chaoxing.com/captcha/check/verification/result?callback=cx_captcha_function".toHttpUrl()
        val URL_CAPTCHA_IMAGE =
            "https://captcha.chaoxing.com/captcha/get/verification/image".toHttpUrl()
        val URL_SIGN_DETAIL =
            "https://mobilelearn.chaoxing.com/newsign/signDetail".toHttpUrl()
        @Deprecated("Use URL_SIGN_NO_PARAMETER instead")
        val URL_SIGN =
            "https://mobilelearn.chaoxing.com/pptSign/stuSignajax?&clientip=&appType=15&ifTiJiao=1&vpProbability=&vpStrategy=".toHttpUrl()
        val URL_SIGN_NO_PARAMETER =
            "https://mobilelearn.chaoxing.com/pptSign/stuSignajax".toHttpUrl()
        private val SIGNED_STATUSES = setOf(1, 2, 3, 9)
        private const val HTTP_CODE_FORBIDDEN = 403
        private val PRIMARY_ATTEND_STATUS_PATTERN =
            """"primaryAttend"\s*:\s*\{[^{}]*?"status"\s*:\s*(\d+)""".toRegex()
        private val SIGN_STATUS_PATTERN = """signstatus\s*=\s*(\d+)""".toRegex()
        private val LEGACY_INPUT_PATTERN = """<input\b[^>]*>""".toRegex(RegexOption.IGNORE_CASE)
        private val LEGACY_INPUT_ID_PATTERN = """\bid\s*=\s*["']([^"']+)["']""".toRegex(RegexOption.IGNORE_CASE)
        private val LEGACY_INPUT_VALUE_PATTERN =
            """\bvalue\s*=\s*["']([^"']*)["']""".toRegex(RegexOption.IGNORE_CASE)
        private val LEGACY_CLIENT_IP_PATTERN =
            """\bvar\s+ip\s*=\s*["']([^"']*)["']""".toRegex()

        fun buildOldPreSignUrl(
            activeId: Long,
            chatId: Long?,
            puid: Int,
            classId: Int = 0,
            courseId: Long = 0L
        ): HttpUrl =
            URL_PRESIGN_OLD.newBuilder()
                .addQueryParameter("activeId", activeId.toString())
                .addQueryParameter("code", "")
                .addQueryParameter("uid", puid.toString())
                .addQueryParameter("courseId", courseId.toString())
                .addQueryParameter("classId", classId.toString())
                .addQueryParameter("general", "0")
                .addQueryParameter("chatId", (chatId ?: 0L).toString())
                .addQueryParameter("appType", "0")
                .addQueryParameter("tid", "null")
                .addQueryParameter("atype", "null")
                .addQueryParameter("sys", "0")
                .build()

        internal fun Request.Builder.addWebViewDocumentHeaders(
            userAgent: String,
            packageName: String
        ): Request.Builder =
            header("User-Agent", userAgent)
                .header(
                    "Accept",
                    "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7"
                )
                .header("Accept-Language", "zh-CN,zh;q=0.9,en-US;q=0.8,en;q=0.7")
                .header("Cache-Control", "max-age=0")
                .header("X-Requested-With", packageName)
                .header("sec-ch-ua", "\"Android WebView\";v=\"153\", \"Not_A Brand\";v=\"8\", \"Chromium\";v=\"153\"")
                .header("sec-ch-ua-mobile", "?1")
                .header("sec-ch-ua-platform", "\"Android\"")
                .header("Sec-Fetch-Site", "none")
                .header("Sec-Fetch-Mode", "navigate")
                .header("Sec-Fetch-User", "?1")
                .header("Sec-Fetch-Dest", "document")
                .header("Upgrade-Insecure-Requests", "1")

        internal fun Request.Builder.addWebViewXhrHeaders(
            userAgent: String,
            accept: String
        ): Request.Builder =
            header("User-Agent", userAgent)
                .header("Accept", accept)
                .header("Accept-Language", "zh-CN,zh;q=0.9,en-US;q=0.8,en;q=0.7")
                .header("X-Requested-With", "XMLHttpRequest")
                .header("sec-ch-ua", "\"Android WebView\";v=\"153\", \"Not_A Brand\";v=\"8\", \"Chromium\";v=\"153\"")
                .header("sec-ch-ua-mobile", "?1")
                .header("sec-ch-ua-platform", "\"Android\"")
                .header("Sec-Fetch-Site", "same-origin")
                .header("Sec-Fetch-Mode", "cors")
                .header("Sec-Fetch-Dest", "empty")

        internal fun Request.Builder.addWebViewScriptHeaders(
            userAgent: String,
            packageName: String,
            referer: String
        ): Request.Builder =
            header("User-Agent", userAgent)
                .header("Accept", "*/*")
                .header("Accept-Language", "zh-CN,zh;q=0.9,en-US;q=0.8,en;q=0.7")
                .header("Referer", referer)
                .header("X-Requested-With", packageName)
                .header("sec-ch-ua", "\"Android WebView\";v=\"153\", \"Not_A Brand\";v=\"8\", \"Chromium\";v=\"153\"")
                .header("sec-ch-ua-mobile", "?1")
                .header("sec-ch-ua-platform", "\"Android\"")
                .header("Sec-Fetch-Site", "same-site")
                .header("Sec-Fetch-Mode", "no-cors")
                .header("Sec-Fetch-Dest", "script")

        internal fun Request.Builder.addWebViewImageHeaders(
            userAgent: String,
            packageName: String,
            referer: String,
            site: String
        ): Request.Builder =
            header("User-Agent", userAgent)
                .header("Accept", "image/avif,image/webp,image/apng,image/svg+xml,image/*;*/*;q=0.8")
                .header("Accept-Language", "zh-CN,zh;q=0.9,en-US;q=0.8,en;q=0.7")
                .header("Referer", referer)
                .header("X-Requested-With", packageName)
                .header("sec-ch-ua", "\"Android WebView\";v=\"153\", \"Not_A Brand\";v=\"8\", \"Chromium\";v=\"153\"")
                .header("sec-ch-ua-mobile", "?1")
                .header("sec-ch-ua-platform", "\"Android\"")
                .header("Sec-Fetch-Site", site)
                .header("Sec-Fetch-Mode", "no-cors")
                .header("Sec-Fetch-Dest", "image")
    }

    private var storageSignInfo: JSONObject? = baseSignInfo

    protected fun Request.Builder.postSignForm(): Request.Builder {
        val url = build().url
        val formBuilder = FormBody.Builder()
        url.queryParameterNames.forEach { name ->
            url.queryParameterValues(name).forEach { value ->
                formBuilder.add(name, value ?: "")
            }
        }
        return url(url.newBuilder().query(null).build())
            .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
            .header("Origin", "https://mobilelearn.chaoxing.com")
            .addWebViewXhrHeaders("*/*")
            .post(formBuilder.build())
    }

    protected open suspend fun tryResendWhenSignFailed(
        request: Request,
        captchaValidate: String?,
        faceInformation: ChaoxingUploadedImage?,
        context: Context?,
        position: ChaoxingLocationSignEntity?
    ): Boolean? {
        tryResendWithValidate(request, captchaValidate, position)?.let { return it }
        return tryResendWithRestylizeFaceImage(request, faceInformation, context, position)
    }

    protected open fun tryResendWithValidate(
        request: Request,
        captchaValidate: String?,
        position: ChaoxingLocationSignEntity? = null
    ): Boolean? {
        if (captchaValidate == null) return null
        if (captchaValidate.isBlank()) throw CaptchaCheckException("验证码凭据为空，请重新验证")
        val originalBody = request.body as? FormBody ?: return null
        val isAlreadySubmitted = (0 until originalBody.size).any {
            originalBody.name(it) == "validate" && originalBody.value(it) == captchaValidate
        }
        if (isAlreadySubmitted) return null
        val bodyBuilder = FormBody.Builder()
        for (index in 0 until originalBody.size) {
            val name = originalBody.name(index)
            if (name != "validate") {
                bodyBuilder.add(name, originalBody.value(index))
            }
        }
        bodyBuilder.add("validate", captchaValidate)
        return resendWithForm(request, bodyBuilder.build(), position)
    }

    protected open suspend fun tryResendWithRestylizeFaceImage(
        request: Request,
        faceInformation: ChaoxingUploadedImage?,
        context: Context?,
        position: ChaoxingLocationSignEntity?
    ): Boolean? {
        if (faceInformation == null || context == null) return null
        val originalBody = request.body as? FormBody ?: return null
        val rebuiltBody = runCatching {
            val sourceImage = resolveRestyleSourceImage(faceInformation, context)
            val restylizedImage = randomizeStylizeImage(sourceImage)
            if (sourceImage !== faceInformation.originalImage && !sourceImage.isRecycled) {
                sourceImage.recycle()
            }
            val newObjectId =
                ChaoxingCloudDriveHelper.uploadImageV2(client, restylizedImage).objectId
            restylizedImage.recycle()
            val (newFaceEnc, newFaceCode) = getFaceEncAndCode(newObjectId, context)
            val bodyBuilder = FormBody.Builder()
            var isCurrentFaceIdReplaced = false
            var isFaceEncReplaced = false
            var isFaceCodeReplaced = false
            var isFaceFailConfirmedReplaced = false
            for (index in 0 until originalBody.size) {
                val name = originalBody.name(index)
                when (name) {
                    "currentFaceId" -> {
                        bodyBuilder.add(name, newObjectId)
                        isCurrentFaceIdReplaced = true
                    }

                    "faceEnc" -> {
                        bodyBuilder.add(name, newFaceEnc)
                        isFaceEncReplaced = true
                    }

                    "faceCode" -> {
                        isFaceCodeReplaced = true
                        if (!newFaceCode.isNullOrBlank()) bodyBuilder.add(name, newFaceCode)
                    }

                    "faceFailConfirmed" -> {
                        bodyBuilder.add(name, "0")
                        isFaceFailConfirmedReplaced = true
                    }

                    "faceFailCode" -> Unit
                    else -> bodyBuilder.add(name, originalBody.value(index))
                }
            }
            if (!isCurrentFaceIdReplaced) bodyBuilder.add("currentFaceId", newObjectId)
            if (!isFaceEncReplaced) bodyBuilder.add("faceEnc", newFaceEnc)
            if (!isFaceCodeReplaced && !newFaceCode.isNullOrBlank()) {
                bodyBuilder.add("faceCode", newFaceCode)
            }
            if (!isFaceFailConfirmedReplaced) bodyBuilder.add("faceFailConfirmed", "0")
            bodyBuilder.build()
        }.getOrElse {
            if (it is CancellationException) throw it
            return null
        }
        return resendWithForm(request, rebuiltBody, position)
    }

    protected suspend fun resolveRestyleSourceImage(
        faceInformation: ChaoxingUploadedImage,
        context: Context
    ): Bitmap {
        val storedImages = ChaoxingFaceHelper.storedFaceRecognitionImages.getValue(context)[
            client.phoneNumber
        ].orEmpty()
        val alternateImages = storedImages.filter { it.objectId != faceInformation.objectId }
        val alternate = alternateImages.filter { !it.isFailureBefore }
            .minByOrNull { it.useCount }
            ?: alternateImages.minByOrNull { it.useCount }
            ?: return faceInformation.originalImage
        val alternateFile = ChaoxingFaceHelper.getFaceImageFile(context, alternate.objectId)
        return BitmapFactory.decodeFile(alternateFile.path) ?: faceInformation.originalImage
    }

    protected fun resendWithForm(
        request: Request,
        body: FormBody,
        position: ChaoxingLocationSignEntity?
    ): Boolean = client.newCall(
        request.newBuilder()
            .removeHeader("Cookie")
            .removeHeader("Content-Length")
            .post(body)
            .build()
    ).execute().use {
        it.checkResponseThrowException()
        it.checkSignResult(position)
    }

    protected suspend fun executeSignRequest(
        request: Request,
        captchaValidate: String?,
        faceInformation: ChaoxingUploadedImage?,
        context: Context?,
        position: ChaoxingLocationSignEntity? = null
    ): Boolean = runCatching {
        client.newCall(request).execute().use {
            it.checkResponseThrowException()
            it.checkSignResult(position)
        }
    }.getOrElse { throwable ->
        if (throwable is CancellationException) throw throwable
        if (throwable !is ChaoxingAntiCheatFaceDuplicatedUseException) throw throwable
        tryResendWhenSignFailed(request, captchaValidate, faceInformation, context, position)
            ?: throw throwable
    }

    protected val webViewUserAgent: String
        get() = chaoxingClientInfo.resolveWebviewUserAgent(
            client.sessionDeviceId,
            client.sessionDeviceModel
        )

    protected fun Request.Builder.addWebViewDocumentHeaders(): Request.Builder =
        addWebViewDocumentHeaders(webViewUserAgent, chaoxingClientInfo.packageName)

    protected fun Request.Builder.addWebViewXhrHeaders(accept: String): Request.Builder =
        addWebViewXhrHeaders(webViewUserAgent, accept)

    protected fun Request.Builder.addWebViewScriptHeaders(referer: String): Request.Builder =
        addWebViewScriptHeaders(
            webViewUserAgent,
            chaoxingClientInfo.packageName,
            referer
        )

    protected fun Request.Builder.addWebViewImageHeaders(
        referer: String,
        site: String
    ): Request.Builder =
        addWebViewImageHeaders(
            webViewUserAgent,
            chaoxingClientInfo.packageName,
            referer,
            site
        )

    protected fun getPreSignUrl(): HttpUrl = buildPreSignUrl()

    internal fun getOriginPreSignUrl(): HttpUrl =
        if (isOldSignVersion) {
            buildOldPreSignUrl(activeId, chatId, client.puid, classId, courseId).toOriginSignHost()
        } else buildPreSignUrl().toOriginSignHost()

    private fun buildPreSignUrl(): HttpUrl = URL_PERSIGN.newBuilder()
        .addQueryParameter("courseId", courseId.toString())
        .addQueryParameter("classId", classId.toString())
        .addQueryParameter("activePrimaryId", activeId.toString())
        .addQueryParameter("general", "1")
        .addQueryParameter("sys", "1")
        .addQueryParameter("ls", "1")
        .addQueryParameter("appType", "15")
        .addQueryParameter("uid", client.puid.toString())
        .addQueryParameter("isTeacherViewOpen", "0")
        .addQueryParameter("ut", "s")
        .build()

    protected fun buildOldSignUrlBuilder(): HttpUrl.Builder = URL_SIGN_OLD.newBuilder()
        .addQueryParameter("activeId", activeId.toString())
        .addQueryParameter("uid", client.puid.toString())
        .addQueryParameter("clientip", "")
        .apply {
            if (courseId > 0L) addQueryParameter("courseId", courseId.toString())
            if (classId > 0) addQueryParameter("classId", classId.toString())
        }

    private var cachedSigningClient: ChaoxingHttpClient? = client as? ChaoxingHttpClient
    private var isSigningClientNeedsRefresh: Boolean = false

    class SignExpiredException(throwable: Throwable? = null) :
        ChaoxingParseDataException("签到已截止", throwable)

    class SignAlreadyEndedException(throwable: Throwable? = null) :
        ChaoxingParseDataException("迟到或签到已结束", throwable)

    class SignActivityNoPermissionException(throwable: Throwable? = null) :
        ChaoxingParseDataException("此用户不在班级", throwable)

    class AlreadySignedException(throwable: Throwable? = null) :
        ChaoxingParseDataException("已经签到过了", throwable)

    class PredictedAlreadySignedException(throwable: Throwable? = null) :
        ChaoxingParseDataException("重复签到", throwable)

    @Deprecated("Use getCaptchaImageV2 instead")
    class CaptchaTimeoutException(throwable: Throwable? = null) :
        ChaoxingParseDataException("获取验证码信息超时", throwable)

    class CaptchaException(throwable: Throwable? = null) :
        ChaoxingParseDataException("验证码获取失败", throwable)

    class CaptchaCheckException(message: String, throwable: Throwable? = null) :
        ChaoxingParseDataException("$message, 验证码校验失败", throwable)

    class WrongPositionException(
        distance: Float? = null,
        throwable: Throwable? = null,
        val isAlreadyDisabledRandomizedLocation: Boolean = false
    ) :
        ChaoxingParseDataException(
            "位置不在设置范围内${if (distance != null) "，距离签到点${distance}米" else ""}",
            throwable
        )

    protected open val notSignedPageMarkers: List<String> = emptyList()

    private fun parseLegacySignInfo(response: String): JSONObject {
        val result = JSONObject()
        LEGACY_INPUT_PATTERN.findAll(response).forEach { input ->
            val element = input.value
            val id = LEGACY_INPUT_ID_PATTERN.find(element)?.groupValues?.getOrNull(1)
            if (!id.isNullOrBlank()) {
                val value = LEGACY_INPUT_VALUE_PATTERN.find(element)?.groupValues?.getOrNull(1)
                    .orEmpty()
                result[id] = value
            }
        }
        result["ifphoto"] = if (response.contains("CLIENT_CHOOSE_IMAGE")) 1 else 0
        result["ifopenAddress"] = when {
            result.containsKey("ifopenAddress") -> result.getIntValue("ifopenAddress")
            response.contains("CLIENT_USER_LOCATION") && response.contains("paramAddress") -> 1
            else -> 0
        }
        result["clientip"] = LEGACY_CLIENT_IP_PATTERN.find(response)?.groupValues?.getOrNull(1)
            .orEmpty()
        return result
    }

    private fun extractIntStatus(response: String, pattern: Regex): Int? =
        pattern.find(response)?.groupValues?.getOrNull(1)?.toIntOrNull()

    open suspend fun checkAlreadySign(response: String): Boolean {
        val primaryStatus = extractIntStatus(response, PRIMARY_ATTEND_STATUS_PATTERN)
            ?: extractIntStatus(response, SIGN_STATUS_PATTERN)
        if (primaryStatus != null) {
            Log.d("ChaoxingSigner", "Primary sign status: $primaryStatus")
            return primaryStatus in SIGNED_STATUSES
        }
        if (notSignedPageMarkers.any { response.contains(it) }) {
            Log.d("ChaoxingSigner", "Matched not signed page marker")
        } else {
            Log.d("ChaoxingSigner", "No sign status found, treat as not signed")
        }
        return false
    }

    open suspend fun checkExpiredSign(response: String): Boolean {
        return response.contains("下次早点哦")
    }

    open suspend fun checkSignStatusThrowException(context: Context) {
        when (preSign(context)) {
            ChaoxingSignActivityStatus.EXPIRED -> throw SignExpiredException()
            ChaoxingSignActivityStatus.ALREADY_SIGNED -> throw PredictedAlreadySignedException()
            else -> {
                if (!isOldSignVersion && ChaoxingCourseHelper.checkClassValid(
                        client,
                        classId
                    ) == false
                )
                    throw SignActivityNoPermissionException()
            }
        }
    }

    open suspend fun getSignInfo(): JSONObject = withContext(Dispatchers.IO) {
        storageSignInfo?.let { return@withContext it }
        if (isOldSignVersion) {
            return@withContext JSONObject().apply { storageSignInfo = this }
        }
        client.newCall(
            Request.Builder().get().url(
                URL_SIGN_INFO.newBuilder()
                    .addQueryParameter("activeId", activeId.toString())
                    .build()
            ).build()
        ).execute().use {
            it.checkResponseThrowException()
            return@withContext JSONObject.parseObject(it.body.string()).getJSONObject("data")
                .apply {
                    storageSignInfo = this
                }
        }
    }

    open suspend fun isCaptchaRequired(): Boolean {
        return getSignInfo().getInteger("ifNeedVCode") == 1
    }

    open suspend fun isFaceRequired(): Boolean {
        return getSignInfo().getInteger("openCheckFaceFlag") == 1
    }

    open suspend fun isPositionRequired(): Boolean {
        return getSignInfo().getInteger("ifopenAddress") == 1
    }

    open suspend fun preSign(context: Context): ChaoxingSignActivityStatus =
        withContext(Dispatchers.IO) {
            val response = requestPreSign()
            if (response.code == HTTP_CODE_FORBIDDEN) {
                response.close()
                if (!client.reLogin(context)) throw ChaoxingUserSessionOutdatedException()
                cachedSigningClient = null
                isSigningClientNeedsRefresh = true
                val retried = requestPreSign()
                if (retried.code == HTTP_CODE_FORBIDDEN) {
                    retried.close()
                    throw ChaoxingUserSessionOutdatedException()
                }
                handlePreSignResponse(retried)
            } else handlePreSignResponse(response)
        }

    private fun requestPreSign(): Response =
        if (isOldSignVersion)
            client.newCall(
                Request.Builder().get().url(
                    buildOldPreSignUrl(activeId, chatId, client.puid, classId, courseId)
                )
                    .addWebViewDocumentHeaders()
                    .build()
            ).execute()
        else
            client.newCall(
                Request.Builder().post(
                    FormBody.Builder().addEncoded("ext", extContent).build()
                ).url(
                    getPreSignUrl()
                )
                    .addWebViewDocumentHeaders()
                    .header("Origin", "null")
                    .build()
            ).execute()

    private suspend fun handlePreSignResponse(
        response: Response
    ): ChaoxingSignActivityStatus = response.use {
        it.checkResponseThrowException()
        val body = it.body.string()
        if (isOldSignVersion) storageSignInfo = parseLegacySignInfo(body)
        if (it.code == 302 || body.contains("校验失败，未查询到活动数据")) {
            throw SignActivityNoPermissionException()
        }
        // if (!isOldSignVersion) postAnalysis()
        return@use if (checkExpiredSign(body)) {
            ChaoxingSignActivityStatus.EXPIRED
        } else if (checkAlreadySign(body)) {
            ChaoxingSignActivityStatus.ALREADY_SIGNED
        } else {
            ChaoxingSignActivityStatus.READY_TO_SIGN
        }
    }

    @Deprecated("analysis and analysis2 are no longer used in the preSign page.")
    @Suppress("DEPRECATION")
    open suspend fun postAnalysis() = withContext(Dispatchers.IO) {
        client.newCall(
            Request.Builder().get().url(
                URL_ANALYSIS.newBuilder()
                    .addQueryParameter("aid", activeId.toString()).build()
            ).build()
        ).execute().use {
            it.checkResponseThrowException()
            val body = it.body.string()
            val code = """code='\+'([a-f0-9]+)'""".toRegex()
                .find(body)?.groupValues?.get(1)
            requirePredictable(code != null) { "无法解析签到分析数据" }
            postAfterAnalysis(code)
        }
    }

    @Deprecated("analysis and analysis2 are no longer used in the preSign page.")
    @Suppress("DEPRECATION")
    open suspend fun postAfterAnalysis(code: String) = withContext(Dispatchers.IO) {
        client.newCall(
            Request.Builder().get().url(
                URL_AFTER_ANALYSIS2.newBuilder()
                    .addQueryParameter("code", code)
                    .build()
            ).build()
        ).execute().close()
    }


    protected fun ChaoxingLocationSignEntity.toRequestLocation(): ChaoxingLocationSignEntity =
        copy(
            latitude = randomizedLatitude,
            longitude = randomizedLongitude
        )

    private fun HttpUrl.Builder.addLocationDataParameter(
        position: ChaoxingLocationSignEntity,
        parameterName: String,
        isMockData: Boolean
    ): HttpUrl.Builder {
        addQueryParameter(
            parameterName, JSONObject()
                .fluentPut("result", 1)
                .fluentPut("address", position.address)
                .fluentPut(
                    "longitude",
                    position.longitude
                )
                .fluentPut(
                    "latitude",
                    position.latitude
                )
                .apply {
                    if (isMockData) {
                        fluentPut(
                            "mockData",
                            JSONObject()
                                .fluentPut("strategy", 0)
                                .fluentPut("probability", 0)
                        )
                    }
                }
                .toString()
        )
        return this
    }

    protected open fun HttpUrl.Builder.addLocationParameter(
        position: ChaoxingLocationSignEntity?,
        isMockData: Boolean
    ): HttpUrl.Builder {
        return addLocationDataParameter(position ?: return this, "location", isMockData)
    }

    protected suspend fun buildLocationResult(
        position: ChaoxingLocationSignEntity,
        context: Context
    ): String {
        val credentials = getSigningCredentials(context)
        val cxtime = System.currentTimeMillis().toString()
        val encryptedFields = mapOf(
            "latitude" to position.latitude.toString(),
            "longitude" to position.longitude.toString(),
            "probability" to "0"
        )
        val signToken = ChaoxingDeviceInfoHelper.buildSignToken(
            credentials.first,
            credentials.second,
            cxtime,
            encryptedFields
        )
        val encryptedDataMap = JSONObject()
            .fluentPut("latitude", encryptedFields.getValue("latitude"))
            .fluentPut("longitude", encryptedFields.getValue("longitude"))
            .fluentPut("probability", encryptedFields.getValue("probability"))
            .fluentPut("cxtime", cxtime)
            .fluentPut("cxcid", credentials.first)
        val signData = JSONObject()
            .fluentPut("latitude", position.latitude)
            .fluentPut("longitude", position.longitude)
            .fluentPut("address", position.address)
            .toString()
        return JSONObject()
            .fluentPut("result", 1)
            .fluentPut("latitude", position.latitude)
            .fluentPut("longitude", position.longitude)
            .fluentPut(
                "mockData",
                JSONObject()
                    .fluentPut("strategy", 0)
                    .fluentPut("probability", 0)
            )
            .fluentPut("locType", 161)
            .fluentPut("address", position.address)
            .fluentPut("cxcid", credentials.first)
            .fluentPut("cxtime", cxtime)
            .fluentPut("signToken", signToken)
            .fluentPut("encryptedDataMap", encryptedDataMap)
            .fluentPut("signConfig", buildSignConfig(credentials, signData, false))
            .toString()
    }

    protected open suspend fun HttpUrl.Builder.addLocationResultParameter(
        position: ChaoxingLocationSignEntity?,
        context: Context
    ): HttpUrl.Builder {
        addQueryParameter(
            "locationResult",
            buildLocationResult(position ?: return this, context)
        )
        return this
    }

    protected open fun HttpUrl.Builder.addCourseIdParameter(): HttpUrl.Builder {
        addQueryParameter("courseId", courseId.toString())
        return this
    }

    protected open fun HttpUrl.Builder.addValidateQueryParameter(
        captchaValidate: String?
    ): HttpUrl.Builder {
        addQueryParameter("validate", captchaValidate.orEmpty())
        return this
    }

    private suspend fun getSigningClient(context: Context): ChaoxingHttpClient {
        val signingClient = if (isSigningClientNeedsRefresh) {
            client.toChaoxingHttpClient(context, isForceRefresh = true).also {
                cachedSigningClient = it
                isSigningClientNeedsRefresh = false
            }
        } else cachedSigningClient ?: client.toChaoxingHttpClient(context).also {
            cachedSigningClient = it
        }
        requirePredictable(signingClient.puid == client.puid) {
            "签到凭据所属账号不一致，请刷新账号信息"
        }
        return signingClient
    }

    protected suspend fun getSigningCredentials(context: Context): Pair<String, String> {
        val clientId = getSigningClient(context).userEntity.clientId
            ?.takeIf { it.isNotBlank() }
        requirePredictable(clientId != null) { "未取得签到环境凭据，请刷新账号信息后重试" }
        val deviceInfo = ChaoxingDeviceInfoHelper.decryptClientId(clientId)
        requirePredictable(deviceInfo != null) { "无法解析签到环境凭据，请刷新账号信息后重试" }
        val cxcid = deviceInfo.getString("cid")?.takeIf { it.isNotBlank() }
        requirePredictable(cxcid != null) { "签到环境凭据缺少 cid，请刷新账号信息后重试" }
        val sc = deviceInfo.getString("sc")?.takeIf { it.isNotBlank() }
        requirePredictable(sc != null) { "签到环境凭据缺少 sc，请刷新账号信息后重试" }
        return cxcid to sc
    }

    protected fun buildSignConfig(
        credentials: Pair<String, String>,
        signedData: String,
        isIncludeData: Boolean
    ): JSONObject {
        val cxtime = System.currentTimeMillis().toString()
        val signToken = ChaoxingDeviceInfoHelper.buildSignToken(
            credentials.first,
            credentials.second,
            cxtime,
            mapOf("data" to signedData)
        )
        return JSONObject().apply {
            fluentPut("signToken", signToken)
            if (isIncludeData) fluentPut("data", signedData)
            fluentPut("cxcid", credentials.first)
            fluentPut("cxtime", cxtime)
        }
    }

    private suspend fun getFaceEncAndCode(
        faceObjectId: String,
        context: Context
    ): Pair<String, String?> = ChaoxingFaceHelper.checkFaceResultAndGetEnc(
        getSigningClient(context),
        faceObjectId,
        activeId,
        getOriginPreSignUrl().toString()
    )

    protected open suspend fun HttpUrl.Builder.addFaceRecognitionParameter(
        faceInformation: ChaoxingUploadedImage?,
        context: Context,
        isCourseIdParameterAdded: Boolean = false,
        isIncludeFaceFailConfirmed: Boolean = true
    ): HttpUrl.Builder {
        if (faceInformation == null) {
            addQueryParameter("currentFaceId", "")
            addQueryParameter("ifCFP", "0")
            if (!isCourseIdParameterAdded) addCourseIdParameter()
            addQueryParameter("faceEnc", "")
            addQueryParameter("faceCode", "")
            if (isIncludeFaceFailConfirmed) addQueryParameter("faceFailConfirmed", "0")
            return this
        }
        addQueryParameter("currentFaceId", faceInformation.objectId)
        addQueryParameter("ifCFP", "0")
        if (!isCourseIdParameterAdded) addCourseIdParameter()
        val (faceEnc, faceCode) = getFaceEncAndCode(faceInformation.objectId, context)
        addQueryParameter("faceEnc", faceEnc)
        addQueryParameter("faceCode", faceCode.orEmpty())
        if (isIncludeFaceFailConfirmed) addQueryParameter("faceFailConfirmed", "0")
        return this
    }

    protected open fun Response.checkSignResult(position: ChaoxingLocationSignEntity? = null): Boolean {
        val result = body.string()
        if (result.trim() == "签到环境异常，请重新进入签到页")
            throw ChaoxingAntiCheatFaceDuplicatedUseException()
        if (result.startsWith("[face]"))
            throw ChaoxingFaceSignException(result.removePrefix("[face]"))
        if (result == "success2")
            throw SignAlreadyEndedException()
        if (result == "fail-need-qrcode")
            throw ChaoxingParseDataException(
                "签到失败：服务端要求提交二维码参数（enc），请重新扫描老师展示的二维码",
                data = result
            )
        if (result == "签到失败，请重新扫描。")
            throw QRCodeExpiredException()
        if (result.startsWith("checkFace_")) {
            throw ChaoxingParseDataException(result, data = result)
        }
        if (result.startsWith("errorLocation")) {
            val isAlreadyDisabled = position?.isRandomizationTightened == true
            position?.disableRandomizedLocation()
            throw WrongPositionException(
                result.split("_").getOrNull(1)?.toFloatOrNull(),
                isAlreadyDisabledRandomizedLocation = isAlreadyDisabled
            )
        }
        if (result == "您已签到过了") {
            throw AlreadySignedException()
        }
        if (result.contains("同一设备不允许重复签到")) {
            throw ChaoxingDeviceCodeDuplicatedSignException()
        }
        if (result == "validate" || result.startsWith("validate_")) {
            val form = request.body as? FormBody
            val isCaptchaSubmitted = form != null && (0 until form.size).any {
                form.name(it) == "validate" && form.value(it).isNotBlank()
            }
            if (isCaptchaSubmitted) {
                throw CaptchaCheckException("验证码凭据未被接受，请重新验证")
            }
            return true
        }
        if (result.startsWith("faceFail_")) {
            val failCode = result.removePrefix("faceFail_").toIntOrNull()
                ?: throw ChaoxingFaceSignException(getFaceFailReason(null))
            return retrySignWithFaceFailConfirmed(request, failCode, position)
        }
        if (result != "success") {
            throw ChaoxingParseDataException(result, data = result)
        } else {
            return false
        }
    }

    private fun retrySignWithFaceFailConfirmed(
        originalRequest: Request,
        failCode: Int,
        position: ChaoxingLocationSignEntity?
    ): Boolean {
        val original = originalRequest.body as? FormBody
            ?: throw ChaoxingFaceSignException(getFaceFailReason(failCode))
        var isRetried = false
        val bodyBuilder = FormBody.Builder()
        for (index in 0 until original.size) {
            val name = original.name(index)
            if (name == "faceFailCode") isRetried = true
            if (name != "faceFailCode" && name != "faceFailConfirmed") {
                bodyBuilder.add(name, original.value(index))
            }
        }
        if (isRetried) throw ChaoxingFaceSignException(getFaceFailReason(failCode))
        bodyBuilder.add("faceFailCode", failCode.toString())
        bodyBuilder.add("faceFailConfirmed", "1")
        return resendWithForm(originalRequest, bodyBuilder.build(), position)
    }

    private fun getFaceFailReason(code: Int?): String = when (code) {
        2 -> "活体检测失败"
        else -> "未通过人脸校验"
    }

    open fun getCaptchaId(): String = "Qt9FIw9o4pwRjOyqM6yizZBh682qN2TU"

    open suspend fun checkCaptchaResult(
        xPosition: Float,
        dataEntity: ChaoxingCaptchaDataEntity
    ): String? = withContext(Dispatchers.IO) {
        val targetX = xPosition.toInt().coerceAtLeast(0)
        client.newCall(
            Request.Builder().get().url(
                URL_CAPTCHA_RESULT.newBuilder()
                    .addQueryParameter("captchaId", dataEntity.captchaId)
                    .addQueryParameter("type", dataEntity.type)
                    .addQueryParameter("token", dataEntity.token)
                    .addQueryParameter("textClickArr", "[{\"x\":$targetX}]")
                    .addQueryParameter("coordinate", "[]")
                    .addQueryParameter("runEnv", "10")
                    .addQueryParameter("version", dataEntity.version)
                    .addQueryParameter("t", "a")
                    .addQueryParameter("iv", dataEntity.iv)
                    .build()
            ).addWebViewScriptHeaders(getOriginPreSignUrl().toString()).build()
        ).execute().use {
            it.checkResponseThrowException()
            val jsonResult = JSONObject.parseObject(
                it.body.string().replace("cx_captcha_function(", "").replace(")", "")
            )
            if (jsonResult.getInteger("error") == 1) {
                throw CaptchaCheckException(jsonResult.getString("msg"))
            }
            if (jsonResult.getBoolean("result")) {
                return@use JSONObject.parseObject(
                    jsonResult.getString("extraData").replace("\\\"", "\"")
                ).getString("validate")
            } else {
                return@use null
            }
        }
    }

    open suspend fun getCaptchaConf(): Long = withContext(Dispatchers.IO) {
        client.newCall(
            Request.Builder().get().url(
                URL_CAPTCHA_CONF.newBuilder()
                    .addQueryParameter("captchaId", getCaptchaId())
                    .addQueryParameter("_", System.currentTimeMillis().toString()).build()
            ).addWebViewScriptHeaders(getOriginPreSignUrl().toString()).build()
        ).execute().use {
            it.checkResponseThrowException()
            return@use JSONObject.parseObject(
                it.body.string().replace("cx_captcha_function(", "").replace(")", "")
            ).getLong("t")
        }
    }

    @Suppress("Deprecation")
    @Deprecated("Use getCaptchaImageV2 instead", ReplaceWith("getCaptchaImageV2()"))
    open suspend fun getCaptchaImage(
        context: Context,
        onSuccess: (ChaoxingCaptchaDataEntity) -> Unit
    ) {
        getCaptchaData(context) {
            client.newCall(
                Request.Builder().get().url(it)
                    .addWebViewScriptHeaders(getOriginPreSignUrl().toString())
                    .build()
            ).execute().use { response ->
                val jsonResult = JSONObject.parseObject(
                    response.body.string().replace("cx_captcha_function(", "").replace(")", "")
                )
                val params = it.toHttpUrl()
                onSuccess(
                    ChaoxingCaptchaDataEntity(
                        params.queryParameter("captchaId") ?: getCaptchaId(),
                        "slide",
                        "1.1.20",
                        jsonResult.getString("token"),
                        params.queryParameter("captchaKey") ?: throw CaptchaException(),
                        params.queryParameter("iv") ?: throw CaptchaException(),
                        jsonResult.getJSONObject("imageVerificationVo").getString("shadeImage")
                            ?: throw CaptchaException(),
                        jsonResult.getJSONObject("imageVerificationVo").getString("cutoutImage")
                            ?: throw CaptchaException()
                    )
                )
            }
        }
    }

    @Suppress("Deprecation")
    @Deprecated("Use getCaptchaImageV2 instead", ReplaceWith("getCaptchaImageV2()"))
    @SuppressLint("SetJavaScriptEnabled")
    open suspend fun getCaptchaData(
        context: Context,
        onSuccess: (String) -> Unit
    ) {
        getCaptchaConf()
        var webview: WebView? = WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.userAgentString = webViewUserAgent
        }
        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            removeAllCookies(null)
            client.okHttpClient.cookieJar.loadForRequest("https://chaoxing.com/get_cookies".toHttpUrl())
                .forEach {
                    setCookie(
                        "chaoxing.com",
                        "${it.name}=${it.value}; Path=/; Domain=chaoxing.com;"
                    )
                }
            flush()
        }

        coroutineScope {
            val job =
                launch {
                    webview?.webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): WebResourceResponse? {
                            if (request?.url?.toString()
                                    ?.contains("captcha.chaoxing.com/captcha/get/verification/image") == true
                            ) {
                                Log.d("ChaoxingSigner", "Captcha URL: ${request.url}")
                                onSuccess(request.url?.toString()!!)
                                cancel()
                                return null
                            }
                            return super.shouldInterceptRequest(view, request)
                        }
                    }
                    webview?.loadUrl(getOriginPreSignUrl().toString())
                }
            job.invokeOnCompletion {
                if (job.isCancelled)
                    webview?.destroy()
                webview = null
            }
            delay(10.seconds)
            if (job.isActive) {
                job.cancel()
                webview?.destroy()
                webview = null
                throw CaptchaTimeoutException()
            }
        }
    }

    open suspend fun getCaptchaImageV2(): ChaoxingCaptchaDataEntity = withContext(Dispatchers.IO) {
        val t = getCaptchaConf()
        val type = "slide"
        val captchaKey = UMengHelper.md5("$t${UUID.randomUUID()}")
        val iv =
            UMengHelper.md5("${getCaptchaId()}$type${System.currentTimeMillis()}${UUID.randomUUID()}")
        val token = UMengHelper.md5("$t${getCaptchaId()}$type$captchaKey") + ":${t + 300000L}"
        client.newCall(
            Request.Builder().get().url(
                URL_CAPTCHA_IMAGE.newBuilder()
                    .addQueryParameter("callback", "cx_captcha_function")
                    .addQueryParameter("captchaId", getCaptchaId())
                    .addQueryParameter("type", "slide")
                    .addQueryParameter("version", "1.1.20")
                    .addQueryParameter("captchaKey", captchaKey)
                    .addQueryParameter("token", token)
                    .addQueryParameter(
                        "referer", getOriginPreSignUrl().toString()
                    )
                    .addQueryParameter("iv", iv)
                    .addQueryParameter("_", System.currentTimeMillis().toString())
                    .build()
            ).addWebViewScriptHeaders(getOriginPreSignUrl().toString()).build()
        ).execute().use {
            it.checkResponseThrowException()
            val jsonResult = JSONObject.parseObject(
                it.body.string().replace("cx_captcha_function(", "").replace(")", "")
            )

            return@use ChaoxingCaptchaDataEntity(
                getCaptchaId(),
                "slide",
                "1.1.20",
                jsonResult.getString("token"),
                captchaKey,
                iv,
                jsonResult.getJSONObject("imageVerificationVo").getString("shadeImage")
                    ?: throw CaptchaException(),
                jsonResult.getJSONObject("imageVerificationVo").getString("cutoutImage")
                    ?: throw CaptchaException()
            )
        }
    }
}
