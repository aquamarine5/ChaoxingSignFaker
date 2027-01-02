/*
 * Copyright (c) 2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.entity

import org.aquamarine5.brainspark.chaoxingsignfaker.api.ChaoxingDeviceInfoHelper

data class ChaoxingClientInfo(
    val identity: String,
    val packageName: String,
    val displayName: String,
    val userAgentTemplate: String,
    val webViewUserAgentTemplate: String,
    private val productId: String,
    val applicationVersion: String,
    private val versionCode: String,
    private val apiVersion: String,
    private val isAzeroth: Boolean = false,
    val isCustom: Boolean = false,
) {
    fun resolveNativeUserAgent(deviceId: String, deviceModel: String): String =
        if (isCustom) {
            ChaoxingDeviceInfoHelper.overrideDeviceModel(userAgentTemplate, deviceModel)
        } else {
            ChaoxingDeviceInfoHelper.buildUserAgent(
                httpAgent = userAgentTemplate.replace("{model}", deviceModel),
                deviceModel = deviceModel,
                packageName = packageName,
                productId = productId,
                versionName = applicationVersion,
                versionCode = versionCode,
                apiVersion = apiVersion,
                deviceId = deviceId,
                isAzeroth = isAzeroth
            )
        }

    fun resolveWebviewUserAgent(deviceId: String, deviceModel: String): String =
        if (isCustom) {
            ChaoxingDeviceInfoHelper.overrideDeviceModel(userAgentTemplate, deviceModel)
        } else {
            ChaoxingDeviceInfoHelper.buildUserAgent(
                httpAgent = webViewUserAgentTemplate.replace("{model}", deviceModel),
                deviceModel = deviceModel,
                packageName = packageName,
                productId = productId,
                versionName = applicationVersion,
                versionCode = versionCode,
                apiVersion = apiVersion,
                deviceId = deviceId,
                isAzeroth = isAzeroth
            )
        }

    companion object {
        const val CUSTOM_IDENTITY = "@@custom"

        val DEFAULT = ChaoxingClientInfo(
            identity = "@@default",
            packageName = "com.chaoxing.mobile",
            displayName = "学习通",
            userAgentTemplate = ChaoxingDeviceInfoHelper.systemHttpAgentTemplate(),
            webViewUserAgentTemplate = ChaoxingDeviceInfoHelper.systemWebViewAgentTemplate(),
            productId = "3",
            applicationVersion = "7.0.7",
            versionCode = "10998",
            apiVersion = "343"
        )

        val XUEZAIXIDIAN = ChaoxingClientInfo(
            identity = "@@xuezaixidian",
            packageName = "com.chaoxing.mobile.xuezaixidian",
            displayName = "学在西电",
            userAgentTemplate = ChaoxingDeviceInfoHelper.systemHttpAgentTemplate(),
            webViewUserAgentTemplate = ChaoxingDeviceInfoHelper.systemWebViewAgentTemplate(),
            productId = "1000149",
            applicationVersion = "6.3.7",
            versionCode = "6005",
            apiVersion = "249"
        )

        val HUALIONLINE = ChaoxingClientInfo(
            identity = "@@hualionline",
            packageName = "com.chaoxing.hualionline",
            displayName = "华理在线",
            userAgentTemplate = "Mozilla/5.0 (Linux; Android 12; {model} Build/V417IR; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/110.0.5481.154 Mobile Safari/537.36",
            webViewUserAgentTemplate = "Mozilla/5.0 (Linux; Android 12; {model} Build/V417IR; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/110.0.5481.154 Mobile Safari/537.36",
            productId = "1000199",
            applicationVersion = "5.2.4",
            versionCode = "854",
            apiVersion = "81"
        )

        val presets: List<ChaoxingClientInfo> = listOf(DEFAULT, XUEZAIXIDIAN, HUALIONLINE)

        fun fromIdentity(identity: String): ChaoxingClientInfo? {
            if (identity == CUSTOM_IDENTITY) return null
            if (identity.isBlank()) return DEFAULT
            return presets.firstOrNull { it.identity == identity }
        }

        fun resolve(userAgent: String, packageName: String): ChaoxingClientInfo =
            if (!ChaoxingDeviceInfoHelper.isValidUserAgent(userAgent)) DEFAULT
            else fromIdentity(userAgent) ?: DEFAULT.copy(
                identity = CUSTOM_IDENTITY,
                packageName = packageName.ifBlank { DEFAULT.packageName },
                displayName = "自定义 USER_AGENT",
                userAgentTemplate = userAgent,
                isCustom = true
            )
    }
}
