/*
 * Copyright (c) 2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.api

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import com.alibaba.fastjson2.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.aquamarine5.brainspark.chaoxingsignfaker.entity.ChaoxingUploadedImage
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingPhotoSigner.ChaoxingPhotoSignException
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingPhotoSigner.Companion.URL_CLOUD_UPLOAD
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.checkResponseThrowException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.decodePhotoBitmap
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.requirePredictable
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.util.TreeMap
import java.util.UUID
import java.util.concurrent.TimeUnit

object ChaoxingCloudDriveHelper {
    @Deprecated("Use uploadImageV2 instead")
    val URL_CLOUD_TOKEN = "https://pan-yz.chaoxing.com/api/token/uservalid".toHttpUrl()
    val URL_CLOUD_UPLOAD_V2 = "https://pan-yz.chaoxing.com/upload/v2".toHttpUrl()
    private const val UPLOAD_V2_APP_ID = "B44F2B1D-03D0-47FF-A458-B734A9BF1FD2"
    private const val UPLOAD_V2_SECRET = "E39AB4163EC677E5BF3F80199945B1B4"

    @Composable
    fun GetPhotoFromMediaStore(onResult: (Uri?) -> Unit) {
        val gallery = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia(),
            onResult = { uri ->
                onResult(uri)
            }
        )
        SideEffect(Unit) {
            gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }

    @Suppress("Deprecation")
    @Deprecated("Use uploadImageV2 instead")
    suspend fun getCloudToken(client: ChaoxingHttpRequester): String = withContext(Dispatchers.IO) {
        client.storageCloudToken?.let { return@withContext it }
        client.newCall(Request.Builder().url(URL_CLOUD_TOKEN).build()).execute().use {
            it.checkResponseThrowException()
            return@withContext JSONObject.parseObject(it.body.string()).getString("_token").apply {
                client.storageCloudToken = this
            }
        }
    }

    @Deprecated("Use uploadImageV2 instead")
    private fun uriToFile(context: Context, uri: Uri): RequestBody {
        val bitmap = runCatching {
            context.contentResolver.decodePhotoBitmap(uri)
                ?: throw ChaoxingPhotoSignException("无法读取照片")
        }.getOrElse { throw ChaoxingPhotoSignException("文件转换失败", it) }
        ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, out)
            return out.toByteArray().toRequestBody("image/jpeg".toMediaType())
        }
    }

    @Suppress("Deprecation")
    @Deprecated("Use uploadImageV2 instead", ReplaceWith("uploadImageV2(client, image).objectId"))
    suspend fun uploadImage(client: ChaoxingHttpRequester, image: Bitmap): String =
        uploadImageWithMetadata(client, image).objectId

    @Suppress("Deprecation")
    @Deprecated("Use uploadImageV2 instead", ReplaceWith("uploadImageV2(client, image)"))
    suspend fun uploadImageWithMetadata(
        client: ChaoxingHttpRequester,
        image: Bitmap
    ): ChaoxingUploadedImage =
        withContext(Dispatchers.IO) {
            val filename = "${UUID.randomUUID()}.jpg"
            ByteArrayOutputStream().use { out ->
                image.compress(Bitmap.CompressFormat.JPEG, 50, out)
                val bytes = out.toByteArray()
                client.newCall(
                    Request.Builder().url(URL_CLOUD_UPLOAD + getCloudToken(client)).post(
                        MultipartBody.Builder().setType(MultipartBody.FORM)
                            .addFormDataPart("puid", client.puid.toString())
                            .addFormDataPart(
                                "file",
                                filename,
                                bytes.toRequestBody("image/jpeg".toMediaType())
                            )
                            .build()
                    ).build()
                ).execute().use {
                    it.checkResponseThrowException()
                    ChaoxingUploadedImage(
                        objectId = JSONObject.parseObject(it.body.string()).getString("objectId"),
                        originalImage = image,
                        stylizedImage = image,
                        name = filename,
                        width = image.width,
                        height = image.height,
                        type = "jpg",
                        size = bytes.size.toLong()
                    )
                }
            }
        }

    suspend fun uploadImageV2(
        client: ChaoxingHttpRequester,
        image: Bitmap,
        fileName: String? = null,
        params: Map<String, String> = mapOf("srcAsHd" to "1")
    ): ChaoxingUploadedImage =
        withContext(Dispatchers.IO) {
            val resolvedFileName =
                fileName?.takeIf { it.isNotBlank() } ?: "${UUID.randomUUID()}.jpg"
            ByteArrayOutputStream().use { out ->
                image.compress(Bitmap.CompressFormat.JPEG, 100, out)
                val bytes = out.toByteArray()
                val timestamp = System.currentTimeMillis().toString()
                val nonce = java.util.Random().nextInt().toString()
                val signedParams = TreeMap<String, String>().apply {
                    putAll(params)
                    put("puid", client.puid.toString())
                    put("timestamp", timestamp)
                    put("appid", UPLOAD_V2_APP_ID)
                    put("nonce", nonce)
                }
                val signature = MessageDigest.getInstance("MD5")
                    .digest(
                        (signedParams.entries.joinToString("") { "${it.key}#${it.value}#" } +
                                UPLOAD_V2_SECRET).toByteArray(Charsets.UTF_8)
                    )
                    .joinToString("") { "%02x".format(it) }
                    .uppercase()
                val url = URL_CLOUD_UPLOAD_V2.newBuilder().apply {
                    params.forEach { (key, value) -> addQueryParameter(key, value) }
                    addQueryParameter("timestamp", timestamp)
                    addQueryParameter("appid", UPLOAD_V2_APP_ID)
                    addQueryParameter("nonce", nonce)
                    addQueryParameter("signature", signature)
                }.build()
                val uploadClient = client.okHttpClient.newBuilder().apply {
                    readTimeout(Int.MAX_VALUE.toLong(), TimeUnit.MILLISECONDS)
                    writeTimeout(Int.MAX_VALUE.toLong(), TimeUnit.MILLISECONDS)
                    if (ChaoxingSignRoute !in interceptors()) addInterceptor(ChaoxingSignRoute)
                }.build()
                uploadClient.newCall(
                    Request.Builder().url(url).post(
                        MultipartBody.Builder().setType(MultipartBody.FORM)
                            .addFormDataPart(
                                "file",
                                resolvedFileName,
                                bytes.toRequestBody("image/jpeg".toMediaType())
                            )
                            .addFormDataPart("puid", client.puid.toString())
                            .build()
                    ).build()
                ).execute().use {
                    it.checkResponseThrowException()
                    val root = JSONObject.parseObject(it.body.string())
                    requirePredictable(root.getBoolean("result") != false) {
                        "上传失败: ${root.getString("msg") ?: ""}"
                    }
                    val dataObject = root.getJSONObject("data") ?: root
                    val objectId = dataObject.getString("objectId")
                    requirePredictable(!objectId.isNullOrBlank()) { "上传响应缺少 objectId" }
                    ChaoxingUploadedImage(
                        objectId = objectId,
                        originalImage = image,
                        stylizedImage = image,
                        name = resolvedFileName,
                        width = image.width,
                        height = image.height,
                        type = "jpg",
                        size = bytes.size.toLong(),
                        resid = dataObject.getString("resid"),
                        previewUrl = dataObject.getString("previewUrl")
                    )
                }
            }
        }

    @Suppress("Deprecation")
    @Deprecated("Use uploadImageV2 instead")
    suspend fun uploadImage(
        client: ChaoxingHttpRequester,
        context: Context,
        uri: Uri
    ): String =
        withContext(Dispatchers.IO) {
            val filename = "${UUID.randomUUID()}.jpg"
            client.newCall(
                Request.Builder().url(URL_CLOUD_UPLOAD + getCloudToken(client)).post(
                    MultipartBody.Builder().setType(MultipartBody.FORM)
                        .addFormDataPart("puid", client.puid.toString())
                        .addFormDataPart(
                            "file",
                            filename,
                            uriToFile(
                                context,
                                uri
                            )
                        )
                        .build()
                ).build()
            ).execute().use {
                it.checkResponseThrowException()
                JSONObject.parseObject(it.body.string()).getString("objectId")
            }
        }
}
