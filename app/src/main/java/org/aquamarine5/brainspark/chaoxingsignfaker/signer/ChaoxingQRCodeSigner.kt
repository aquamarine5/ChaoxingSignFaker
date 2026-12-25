/*
 * Copyright (c) 2025-2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.signer

import android.content.Context
import android.util.Log
import com.alibaba.fastjson2.JSONObject
import com.google.mlkit.vision.barcode.common.Barcode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Request
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingActivityHelper.NO_SIGN_OFF_EVENT
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpRequester
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingLocationSignEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingQRCodeDetailEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingQRCodeParseResult
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignOutEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingUploadedImage
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.QRCodeSignDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingParseDataException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.checkResponseThrowException

class ChaoxingQRCodeSigner(
    client: ChaoxingHttpRequester,
    qrCodeActivityEntity: QRCodeSignDestination,
    baseSignInfo: JSONObject? = null
) : ChaoxingSigner(
    client,
    qrCodeActivityEntity.activeId,
    qrCodeActivityEntity.classId,
    qrCodeActivityEntity.courseId,
    qrCodeActivityEntity.extContent,
    baseSignInfo,
    qrCodeActivityEntity.isOldSignVersion,
    qrCodeActivityEntity.chatId
) {
    companion object {
        private const val SIGNIN_PREFIX = "SIGNIN:"
        private val URL_LEGACY_SIGN_DETAIL =
            "https://mobilelearn.chaoxing.com/sign/getSignDetail".toHttpUrl()

        private fun String.toLegacyQRCodeValue(): String {
            val value = trim().substringBefore("-")
            return if (value.contains(':')) value.substringAfterLast('=')
            else value.substringBefore('|')
        }

        private fun String.toSignParameterMap(): Map<String, String> =
            removePrefix(SIGNIN_PREFIX).substringBefore("-")
                .split("&")
                .mapNotNull { parameter ->
                    val name = parameter.substringBefore("=", "").trim()
                    val value = parameter.substringAfter("=", "").trim()
                    if (name.isBlank() || value.isBlank()) null else name.lowercase() to value
                }
                .toMap()

        fun parseQRCode(qrcode: Barcode): ChaoxingQRCodeParseResult {
            val rawValue = qrcode.rawValue ?: qrcode.url?.url
            ?: throw QRCodeParseException(qrcode.rawValue ?: "null")
            if (rawValue.startsWith(SIGNIN_PREFIX)) {
                val parameters = rawValue.toSignParameterMap()
                val enc = parameters["enc"]?.takeIf { it.isNotBlank() }
                val code = (parameters["code"] ?: parameters["c"])?.takeIf { it.isNotBlank() }
                if (enc == null && code == null) throw QRCodeParseException(rawValue)
                return ChaoxingQRCodeParseResult(
                    parameters["aid"]?.toLongOrNull() ?: parameters["id"]?.toLongOrNull(),
                    code,
                    enc
                )
            }
            val url = rawValue.toHttpUrlOrNull()
            if (url != null) {
                val ewnCode = url.queryParameter("ewnCode")?.takeIf { it.isNotBlank() }
                val ewnActiveId = url.queryParameter("activeId")?.toLongOrNull()
                if (ewnCode != null && ewnActiveId != null) {
                    return ChaoxingQRCodeParseResult(ewnActiveId, ewnCode, ewnCode)
                }
                val enc = url.queryParameter("enc")?.takeIf { it.isNotBlank() }
                val code = (url.queryParameter("c") ?: url.queryParameter("code")
                    ?: url.queryParameter("id"))?.takeIf { it.isNotBlank() }
                if (enc == null && code == null) throw QRCodeParseException(rawValue)
                return ChaoxingQRCodeParseResult(
                    url.queryParameter("id")?.toLongOrNull()
                        ?: url.queryParameter("aid")?.toLongOrNull()
                        ?: url.queryParameter("activeId")?.toLongOrNull(),
                    code,
                    enc
                )
            }
            val code = rawValue.toLegacyQRCodeValue()
            if (code.isBlank()) throw QRCodeParseException(rawValue)
            val aid = if (rawValue.contains('-')) null else code.toLongOrNull()
            return ChaoxingQRCodeParseResult(aid, code, null)
        }
    }

    class QRCodeParseException(val rawValue: String, throwable: Throwable? = null) :
        ChaoxingParseDataException("二维码解析失败", throwable, rawValue)

    class QRCodeExpiredException(throwable: Throwable? = null) :
        ChaoxingParseDataException("二维码已过期", throwable)

    suspend fun isQRCodeExpired(parseResult: ChaoxingQRCodeParseResult): Boolean? {
        val code = if (isOldSignVersion) parseResult.code ?: parseResult.enc
        else parseResult.code
        if (code == null) return null
        val activePrimaryId = parseResult.aid ?: activeId
        return withContext(Dispatchers.IO) {
            runCatching {
                if (isOldSignVersion) {
                    if (parseResult.aid != null && parseResult.aid != activeId) return@runCatching true
                    if (code == activeId.toString()) return@runCatching false
                    return@runCatching client.newCall(
                        Request.Builder().get().url(
                            URL_LEGACY_SIGN_DETAIL.newBuilder()
                                .addQueryParameter("id", activeId.toString())
                                .build()
                        ).header("Referer", getOriginPreSignUrl().toString())
                            .addWebViewXhrHeaders("application/json, text/javascript, */*; q=0.01")
                            .build()
                    ).execute().use {
                        it.checkResponseThrowException()
                        JSONObject.parseObject(it.body.string()).getString("signCode") != code
                    }
                }
                client.newCall(
                    Request.Builder().get().url(
                        URL_SIGN_DETAIL.newBuilder()
                            .addQueryParameter("activePrimaryId", activePrimaryId.toString())
                            .addQueryParameter("type", "1")
                            .addQueryParameter("msg", code)
                            .build()
                    ).build()
                ).execute().use {
                    it.checkResponseThrowException()
                    val body = it.body.string()
                    Log.d("ChaoxingQRCodeSigner", "signDetail: $body")
                    val result = JSONObject.parseObject(body)
                    result.getIntValue("isOver") == 1 || result.getString("signCode") != code
                }
            }.getOrNull()
        }
    }

    suspend fun getQRCodeSignInfo(): Pair<ChaoxingQRCodeDetailEntity, ChaoxingSignOutEntity> {
        return getSignInfo().run {
            ChaoxingQRCodeDetailEntity(
                getInteger("ifopenAddress") == 1,
                getInteger("ifrefreshewm") == 1
            ) to ChaoxingSignOutEntity(
                getLong("signInId"),
                getLong("signOutId"),
                getLong("signOutPublishTimeStamp").let { time ->
                    if (time == NO_SIGN_OFF_EVENT) null else time
                },
                classId,
                courseId
            )
        }
    }

    suspend fun sign(
        parseResult: ChaoxingQRCodeParseResult,
        position: ChaoxingLocationSignEntity?,
        faceInformation: ChaoxingUploadedImage? = null,
        context: Context,
        captchaValidate: String? = null
    ): Boolean =
        withContext(Dispatchers.IO) {
            val enc = parseResult.enc
            if (isOldSignVersion) {
                return@withContext client.newCall(
                    Request.Builder().url(
                        URL_SIGN_OLD.newBuilder()
                            .addQueryParameter("activeId", activeId.toString())
                            .addQueryParameter("uid", client.puid.toString())
                            .addQueryParameter(
                                "clientip",
                                getSignInfo().getString("clientip").orEmpty()
                            )
                            .addQueryParameter("useragent", webViewUserAgent)
                            .addQueryParameter("latitude", "-1")
                            .addQueryParameter("longitude", "-1")
                            .addQueryParameter("fid", client.configuredFid.toString())
                            .build()
                    ).header(
                        "Referer", getOriginPreSignUrl().toString()
                    ).addWebViewXhrHeaders("*/*").get().build()
                ).execute().use {
                    it.checkResponseThrowException()
                    return@use it.checkSignResult(position)
                }
            }
            val requestLocation = position?.toRequestLocation()
            val urlBuilder = URL_SIGN_NO_PARAMETER.newBuilder()
            if (enc != null) urlBuilder.addQueryParameter("enc", enc)
            val request = Request.Builder().url(
                urlBuilder
                        .addQueryParameter("name", client.name)
                        .addQueryParameter(
                            "activeId", (parseResult.aid ?: activeId).toString()
                        )
                        .addQueryParameter("uid", client.puid.toString())
                        .addQueryParameter("clientip", "")
                        .addQueryParameter(
                            "location",
                            requestLocation?.let { location ->
                                JSONObject()
                                    .fluentPut("result", 1)
                                    .fluentPut("address", location.address)
                                    .fluentPut("longitude", location.longitude)
                                    .fluentPut("latitude", location.latitude)
                                    .toString()
                            } ?: ""
                        )
                        .addQueryParameter("latitude", "-1")
                        .addQueryParameter("longitude", "-1")
                        .addQueryParameter("fid", client.configuredFid.toString())
                        .addQueryParameter("appType", "15")
                        .addQueryParameter("deviceCode", client.deviceCode)
                        .addQueryParameter("vpProbability", "")
                        .addQueryParameter("vpStrategy", "")
                        .addCourseIdParameter()
                        .addValidateQueryParameter(captchaValidate)
                        .addFaceRecognitionParameter(
                            faceInformation,
                            context,
                            isCourseIdParameterAdded = true,
                            isIncludeFaceFailConfirmed = false
                        )
                        .addQueryParameter("faceEncAid", "")
                        .apply {
                            if (requestLocation == null) {
                                addQueryParameter("locationResult", "")
                            } else {
                                addLocationResultParameter(requestLocation, context)
                            }
                        }
                        .addQueryParameter("faceFailConfirmed", "0")
                        .build()
            ).header(
                "Referer", getOriginPreSignUrl().toString()
            ).postSignForm().build()
            executeSignRequest(request, captchaValidate, faceInformation, context, position)
        }

    @Deprecated(
        "Use sign instead",
        ReplaceWith("sign(parseResult, position, faceInformation, context, captchaValidate)")
    )
    suspend fun signWithCaptcha(
        parseResult: ChaoxingQRCodeParseResult,
        position: ChaoxingLocationSignEntity?,
        captchaValidate: String,
        faceInformation: ChaoxingUploadedImage? = null,
        context: Context
    ) = sign(parseResult, position, faceInformation, context, captchaValidate)

    override val notSignedPageMarkers: List<String> = listOf("扫一扫")
}
