/*
 * Copyright (c) 2025-2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.signer

import com.alibaba.fastjson2.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingActivityHelper.NO_SIGN_OFF_EVENT
import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingHttpRequester
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingLocationSignEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingSignOutEntity
import org.aquamarine5.brainspark.chaoxingsignfaker.screen.PasswordSignDestination
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.checkResponseThrowException

class ChaoxingPasswordSigner(
    client: ChaoxingHttpRequester,
    private val destination: PasswordSignDestination,
    baseSignInfo: JSONObject? = null
) : ChaoxingSigner(
    client,
    destination.activeId,
    destination.classId,
    destination.courseId,
    destination.extContent,
    baseSignInfo,
    destination.isOldSignVersion,
    destination.chatId
) {
    companion object {
        private val URL_CHECK_SIGN_CODE =
            "https://mobilelearn.chaoxing.com/widget/sign/pcStuSignController/checkSignCode".toHttpUrl()
    }

    suspend fun getPasswordInfo(): Pair<Int, ChaoxingSignOutEntity> = withContext(Dispatchers.IO) {
        getSignInfo().let { jsonResult ->
            jsonResult.getInteger("numberCount") to ChaoxingSignOutEntity(
                jsonResult.getLong("signInId"),
                jsonResult.getLong("signOutId"),
                jsonResult.getLong("signOutPublishTimeStamp").let { time ->
                    if (time == NO_SIGN_OFF_EVENT) null else time
                },
                destination.classId,
                destination.courseId
            )
        }
    }

    suspend fun checkSignCode(signCode: String): Boolean = withContext(Dispatchers.IO) {
        client.newCall(
            Request.Builder().url(
                URL_CHECK_SIGN_CODE.newBuilder()
                    .addQueryParameter("activeId", activeId.toString())
                    .addQueryParameter("signCode", signCode)
                    .build()
            ).build()
        ).execute().use {
            it.checkResponseThrowException()
            val body = JSONObject.parseObject(it.body.string())
            return@withContext body.getInteger("result") == 1
        }
    }

    suspend fun sign(
        signCode: String,
        position: ChaoxingLocationSignEntity? = null,
        captchaValidate: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        if (isOldSignVersion) {
            return@withContext client.newCall(
                Request.Builder().url(
                    buildOldSignUrlBuilder().build()
                ).build()
            ).execute().use {
                it.checkResponseThrowException()
                return@use it.checkSignResult()
            }
        }
        tryResendSignWithValidate(captchaValidate, position)?.let { return@withContext it }
        val requestLocation = position?.toRequestLocation()
        client.newCall(
            Request.Builder().url(
                URL_SIGN_NO_PARAMETER.newBuilder()
                    .addQueryParameter("activeId", destination.activeId.toString())
                    .addCourseIdParameter()
                    .addQueryParameter("uid", client.puid.toString())
                    .addQueryParameter("clientip", "")
                    .addQueryParameter(
                        "latitude",
                        requestLocation?.latitude?.toString() ?: "-1"
                    )
                    .addQueryParameter(
                        "longitude",
                        requestLocation?.longitude?.toString() ?: "-1"
                    )
                    .addQueryParameter("appType", "15")
                    .addQueryParameter("fid", client.configuredFid.toString())
                    .addQueryParameter("name", client.name)
                    .addQueryParameter("signCode", signCode)
                    .addQueryParameter("deviceCode", client.deviceCode)
                    .addLocationParameter(requestLocation, false)
                    .addLocationResultParameter(requestLocation)
                    .addEnc2Parameter(signEnc2)
                    .addValidateQueryParameter(captchaValidate)
                    .build()
            ).header(
                "Referer", getOriginPreSignUrl().toString()
            ).postSignForm().build()
        ).execute().use {
            it.checkResponseThrowException()
            return@use it.checkSignResult(position)
        }
    }

    @Deprecated("Use sign instead", ReplaceWith("sign(signCode, position, captchaValidate)"))
    suspend fun signWithCaptcha(
        signCode: String,
        validateValue: String,
        position: ChaoxingLocationSignEntity? = null
    ) = sign(signCode, position, validateValue)

    override val notSignedPageMarkers: List<String> = listOf("输入发起者设置的签到码完成签到")
}
