/*
 * Copyright (c) 2025-2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.signer

import android.content.Context
import com.alibaba.fastjson2.JSONArray
import com.alibaba.fastjson2.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.HttpUrl
import okhttp3.Request
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingActivityHelper.NO_SIGN_OFF_EVENT
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpRequester
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignOutEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingUploadedImage
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.ChaoxingPhotoActivityEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingParseDataException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.checkResponseThrowException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.requirePredictable


class ChaoxingPhotoSigner(
    client: ChaoxingHttpRequester,
    private val photoActivityEntity: ChaoxingPhotoActivityEntity,
    baseSignInfo: JSONObject? = null
) : ChaoxingSigner(
    client,
    photoActivityEntity.activeId,
    photoActivityEntity.classId,
    photoActivityEntity.courseId,
    photoActivityEntity.extContent,
    baseSignInfo,
    photoActivityEntity.isOldSignVersion,
    photoActivityEntity.chatId
) {
    class ChaoxingPhotoSignException(message: String, throwable: Throwable? = null) :
        ChaoxingParseDataException(message, throwable)

    class ChaoxingIncorrectSignTypeException(throwable: Throwable? = null) :
        ChaoxingParseDataException("签到类型不匹配，应是图片签到", throwable)

    companion object {
        @Deprecated("Use uploadImageV2 instead")
        const val URL_CLOUD_UPLOAD = "https://pan-yz.chaoxing.com/upload?_from=mobilelearn&_token="
    }

    suspend fun getSignoffEntity(jsonResult: JSONObject): ChaoxingSignOutEntity =
        withContext(Dispatchers.IO) {
            ChaoxingSignOutEntity(
                jsonResult.getLong("signInId"),
                jsonResult.getLong("signOutId"),
                jsonResult.getLong("signOutPublishTimeStamp").let { time ->
                    if (time == NO_SIGN_OFF_EVENT) null else time
                },
                photoActivityEntity.classId,
                photoActivityEntity.courseId
            )
        }

    private suspend fun HttpUrl.Builder.addPhotoSignParameter(
        uploadedImage: ChaoxingUploadedImage?,
        captchaValidate: String?,
        context: Context? = null
    ): HttpUrl.Builder {
        addQueryParameter("activeId", photoActivityEntity.activeId.toString())
        addCourseIdParameter()
        addQueryParameter("uid", client.puid.toString())
        addQueryParameter("clientip", "")
        addQueryParameter("useragent", "")
        addQueryParameter("latitude", "-1")
        addQueryParameter("longitude", "-1")
        addQueryParameter("appType", "15")
        addQueryParameter("fid", client.configuredFid.toString())
        if (uploadedImage != null) addQueryParameter("objectId", uploadedImage.objectId)
        addQueryParameter("name", client.name)
        addValidateQueryParameter(captchaValidate)
        addQueryParameter("deviceCode", client.deviceCode)
        if (uploadedImage != null) {
            requirePredictable(context != null) { "拍照签名缺少上下文" }
            addQueryParameter(
                "photoResult",
                buildPhotoResult(uploadedImage, context)
            )
        }
        return this
    }

    private suspend fun buildPhotoResult(
        uploadedImage: ChaoxingUploadedImage,
        context: Context
    ): String {
        val credentials = getSigningCredentials(context)
        val name = uploadedImage.name
        requirePredictable(name != null) { "拍照文件缺少文件名" }
        val type = uploadedImage.type
        requirePredictable(type != null) { "拍照文件缺少类型" }
        requirePredictable(uploadedImage.width > 0 && uploadedImage.height > 0 && uploadedImage.size > 0L) {
            "拍照文件元数据不完整"
        }
        val file = JSONObject()
            .fluentPut("name", name)
            .fluentPut("objectid", uploadedImage.objectId)
            .fluentPut("width", uploadedImage.width)
            .fluentPut("height", uploadedImage.height)
            .fluentPut("resid", uploadedImage.resid.orEmpty())
            .fluentPut("type", type)
            .fluentPut("size", uploadedImage.size)
            .fluentPut("isMirror", 0)
        uploadedImage.previewUrl?.let { file.fluentPut("imageUrl", it) }
        val files = JSONArray(listOf(file))
        return JSONObject()
            .fluentPut("camera", 5)
            .fluentPut("files", files.toJSONString())
            .fluentPut("result", 1)
            .fluentPut(
                "signConfig",
                buildSignConfig(credentials, uploadedImage.objectId, true)
            )
            .toString()
    }

    suspend fun signByClick(captchaValidate: String? = null): Boolean =
        withContext(Dispatchers.IO) {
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
                    return@use it.checkSignResult()
                }
            }
            val request = Request.Builder().url(
                URL_SIGN_NO_PARAMETER.newBuilder()
                    .addPhotoSignParameter(null, captchaValidate)
                    .build()
            ).header(
                "Referer", getOriginPreSignUrl().toString()
            ).postSignForm().build()
            executeSignRequest(request, captchaValidate, null, null)
        }

    suspend fun signByImage(
        uploadedImage: ChaoxingUploadedImage,
        captchaValidate: String? = null,
        context: Context
    ): Boolean =
        withContext(Dispatchers.IO) {
            if (isOldSignVersion) {
                return@withContext client.newCall(
                    Request.Builder().url(URL_SIGN_OLD)
                        .header("Referer", getOriginPreSignUrl().toString())
                        .header("Origin", "https://mobilelearn.chaoxing.com")
                        .addWebViewXhrHeaders("*/*")
                        .post(
                            FormBody.Builder()
                                .add("activeId", activeId.toString())
                                .add("uid", client.puid.toString())
                                .add("clientip", getSignInfo().getString("clientip").orEmpty())
                                .add("useragent", "")
                                .add("latitude", "-1")
                                .add("longitude", "-1")
                                .add("fid", client.configuredFid.toString())
                                .add("objectId", uploadedImage.objectId)
                                .add("photoResult", buildPhotoResult(uploadedImage, context))
                                .build()
                        ).build()
                ).execute().use {
                    it.checkResponseThrowException()
                    return@use it.checkSignResult()
                }
            }
            val request = Request.Builder().url(
                URL_SIGN_NO_PARAMETER.newBuilder()
                    .addPhotoSignParameter(uploadedImage, captchaValidate, context)
                    .build()
            ).header(
                "Referer", getOriginPreSignUrl().toString()
            ).postSignForm().build()
            executeSignRequest(request, captchaValidate, null, null)
        }

    @Deprecated("Use signByClick instead", ReplaceWith("signByClick(captchaValidate)"))
    suspend fun signByClickWithCaptcha(validateValue: String) = signByClick(validateValue)

    @Deprecated(
        "Use signByImage instead",
        ReplaceWith("signByImage(uploadedImage, validateValue, context)")
    )
    suspend fun signByImageWithCaptcha(
        uploadedImage: ChaoxingUploadedImage,
        validateValue: String,
        context: Context
    ) =
        signByImage(uploadedImage, validateValue, context)


    suspend fun ifPhotoRequiredLogin(): Pair<Boolean, ChaoxingSignOutEntity> {
        val json = getSignInfo()
        return Pair(json.getInteger("ifphoto") == 1, getSignoffEntity(json))
    }

    override val notSignedPageMarkers: List<String> =
        listOf("请先拍照", "zactives-btn")
}
