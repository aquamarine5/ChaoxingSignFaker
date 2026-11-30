/*
 * Copyright (c) 2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.api

import android.util.Log
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import org.aquamarine5.brainspark.chaoxingsignfaker.BuildConfig

class ChaoxingHttpCookieJar : CookieJar {
    private val cookieStore: MutableMap<String, List<Cookie>> = mutableMapOf()
    private var chaoxingCookieSession: List<Cookie> = listOf()

    private fun canonicalHost(host: String): String =
        if (host == ChaoxingSignRoute.HOST_DATA_XXT) ChaoxingSignRoute.HOST_ORIGIN else host

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        if (url.host.endsWith("chaoxing.com") && url.encodedPath == "/fanyalogin") {
            chaoxingCookieSession = cookies.toMutableList()
            debugLog("save login session <- ${cookies.names()}")
            return
        }
        if (url.encodedPath == "/apis/login/userLogin4Uname.do") {
            val cookiesMap = cookies.associateBy { it.name }
            val keepCookies = chaoxingCookieSession.filter { !cookiesMap.containsKey(it.name) }
            chaoxingCookieSession = keepCookies + cookiesMap.values
            debugLog("save identity session <- ${cookies.names()}")
            return
        }
        val host = canonicalHost(url.host)
        val merged = cookieStore[host].orEmpty().associateBy { it.name }.toMutableMap()
        cookies.forEach { merged[it.name] = it }
        cookieStore[host] = merged.values.toList()
        debugLog("save ${url.host}${url.encodedPath} -> ${cookies.names()}")
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val host = canonicalHost(url.host)
        val hostCookies = cookieStore[host].orEmpty()
        if (!url.host.endsWith("chaoxing.com") && host != ChaoxingSignRoute.HOST_ORIGIN) {
            return hostCookies
        }
        val merged = chaoxingCookieSession.associateBy { it.name }.toMutableMap()
        hostCookies.forEach { merged[it.name] = it }
        val result = merged.values.toList()
        if (isSignPath(url.encodedPath)) {
            debugLog("load ${url.host}${url.encodedPath} <- ${result.names()}")
        }
        return result
    }

    private fun isSignPath(path: String): Boolean =
        path.startsWith("/newsign/") || path.startsWith("/pptSign/")

    private fun List<Cookie>.names(): String = joinToString(prefix = "[", postfix = "]") { it.name }

    private fun debugLog(message: String) {
        if (BuildConfig.DEBUG) Log.d(TAG, message)
    }

    private companion object {
        const val TAG = "ChaoxingHttpCookieJar"
    }
}
