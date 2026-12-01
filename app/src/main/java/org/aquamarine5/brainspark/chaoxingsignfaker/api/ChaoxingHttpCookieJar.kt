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

    @Synchronized
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        if (url.host.endsWith("chaoxing.com") && url.encodedPath == "/fanyalogin") {
            val identityCookies = cookies.filter { !it.hostOnly && it.domain == "chaoxing.com" }
            chaoxingCookieSession = identityCookies
            cookies.filter { it !in identityCookies }
                .groupBy { canonicalHost(it.domain) }
                .forEach { (host, hostCookies) ->
                    saveHostCookies(url.newBuilder().host(host).build(), hostCookies)
                }
            debugLog("save login session <- ${cookies.names()}")
            return
        }
        if (url.encodedPath == "/apis/login/userLogin4Uname.do") {
            val identityCookies = cookies.filter { !it.hostOnly && it.domain == "chaoxing.com" }
            val cookiesMap = identityCookies.associateBy { it.name }
            val keepCookies = chaoxingCookieSession.filter { it.name !in cookiesMap }
            chaoxingCookieSession = keepCookies + cookiesMap.values
            cookieStore.entries.forEach { entry ->
                entry.setValue(entry.value.filterNot {
                    !it.hostOnly && it.domain == "chaoxing.com" && it.name in cookiesMap
                })
            }
            saveHostCookies(url, cookies.filter { it !in identityCookies })
            debugLog("save identity session <- ${cookies.names()}")
            return
        }
        saveHostCookies(url, cookies)
        debugLog("save ${url.host}${url.encodedPath} -> ${cookies.names()}")
    }

    private fun saveHostCookies(url: HttpUrl, cookies: List<Cookie>) {
        val host = canonicalHost(url.host)
        val merged = cookieStore[host].orEmpty().associateBy { it.name }.toMutableMap()
        cookies.forEach { cookie ->
            val mappedCookie = if (cookie.domain == ChaoxingSignRoute.HOST_DATA_XXT) {
                cookie.newBuilder().apply {
                    if (cookie.hostOnly) hostOnlyDomain(ChaoxingSignRoute.HOST_ORIGIN)
                    else domain(ChaoxingSignRoute.HOST_ORIGIN)
                }.build()
            } else cookie
            merged[mappedCookie.name] = mappedCookie
        }
        cookieStore[host] = merged.values.toList()
    }

    @Synchronized
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val host = canonicalHost(url.host)
        val cookieUrl = url.newBuilder().host(host).build()
        val now = System.currentTimeMillis()
        val hostCookies = cookieStore[host].orEmpty().filter {
            it.expiresAt > now && it.matches(cookieUrl)
        }
        if (!url.host.endsWith("chaoxing.com") && host != ChaoxingSignRoute.HOST_ORIGIN) {
            return hostCookies
        }
        val merged = chaoxingCookieSession.filter {
            it.expiresAt > now && it.matches(cookieUrl)
        }.associateBy { it.name }.toMutableMap()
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
