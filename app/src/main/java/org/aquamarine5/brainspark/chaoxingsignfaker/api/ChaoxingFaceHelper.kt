/*
 * Copyright (c) 2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.api

import android.content.Context
import android.graphics.Bitmap
import com.alibaba.fastjson2.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.aquamarine5.brainspark.chaoxingsignfaker.components.chaoxingClientInfo
import org.aquamarine5.brainspark.chaoxingsignfaker.datastore.ChaoxingFaceRecognitionConfigure
import org.aquamarine5.brainspark.chaoxingsignfaker.datastore.ChaoxingFaceRecognitionImage
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingFaceImageException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingFaceSignException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingParseDataException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.StoredData
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.chaoxingDataStore
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.checkResponseThrowException
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingSigner
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.checkThrowFaceException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.storedData
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

object ChaoxingFaceHelper {
    private val faceImageMutex = Mutex()
    val storedFaceRecognitionImages: StoredData<Context, Map<String, List<ChaoxingFaceRecognitionImage>>> =
        storedData { context ->
            context.chaoxingDataStore.data.first().faceRecognitionConfiguresMap
                .mapValues { it.value.imagesList }
        }

    const val URL_SHARED_IMAGE = "https://p.cldisk.com/star4/%s/origin.jpg"
    private val URL_GET_PROFILE_FACE_IMAGE =
        "https://mobilelearn.chaoxing.com/v2/apis/sign/collectionfilephotoEnc?DB_STRATEGY=DEFAULT".toHttpUrl()
    private val URL_CHECK_FACE_RESULT =
        "https://mobilelearn.chaoxing.com/pptSign/check-face-result?DB_STRATEGY=PRIMARY_KEY&STRATEGY_PARA=activeId".toHttpUrl()

    const val MAX_FACE_IMAGES = 15

    suspend fun checkFaceResultAndGetEnc(
        client: ChaoxingHttpClient,
        objectId: String,
        activeId: Long,
        referer: String
    ): Pair<String, String?> =
        withContext(Dispatchers.IO) {
            val clientId = client.userEntity.clientId?.takeIf { it.isNotBlank() }
                ?: throw ChaoxingFaceSignException("未取得登录时的人脸签到凭据，请刷新账号信息后重试")
            val request = with(ChaoxingSigner) {
                Request.Builder().url(
                    URL_CHECK_FACE_RESULT.newBuilder()
                        .addQueryParameter("activeId", activeId.toString())
                        .addQueryParameter(
                            "faceResult",
                            buildFaceResult(clientId, objectId).toJSONString()
                        )
                        .build()
                ).header("Referer", referer)
                    .addWebViewXhrHeaders(
                        chaoxingClientInfo.resolveWebviewUserAgent(
                            client.sessionDeviceId,
                            client.sessionDeviceModel
                        ),
                        "application/json, text/javascript, */*; q=0.01"
                    )
                    .get().build()
            }
            client.newCall(request).execute().use { response ->
                response.checkResponseThrowException()
                val jsonObject = JSONObject.parseObject(response.body.string())
                val code = jsonObject.getString("code")
                if (code == "CFR002") {
                    throw ChaoxingFaceSignException("人脸签到环境校验失败（CFR002），请更新学习通并刷新账号信息")
                }
                val enc = jsonObject.getString("enc")
                    ?.takeIf { jsonObject.getIntValue("status") == 1 && it.isNotBlank() }
                    ?: throw ChaoxingFaceSignException(
                        "人脸结果校验未生成凭据（${code ?: "未知错误"}），请重新进入签到页后重试"
                    )
                return@withContext enc to code
            }
        }

    suspend fun getUserProfileFaceImageUrl(client: ChaoxingHttpRequester): String =
        withContext(Dispatchers.IO) {
            client.newCall(Request.Builder().url(URL_GET_PROFILE_FACE_IMAGE).get().build())
                .execute().use { response ->
                    response.checkResponseThrowException()
                    val jsonObject = JSONObject.parseObject(response.body.string())
                    return@use URL_SHARED_IMAGE.format(
                        jsonObject.getJSONObject("data").getString("oldObjectId")
                            .takeIf { it.isNotEmpty() }
                            ?: throw ChaoxingParseDataException(
                                "获取人脸照片ID失败，可能用户没有设置过人脸识别照片",
                                data = jsonObject.toJSONString()
                            )
                    )
                }
        }

    private fun buildFaceResult(clientId: String, objectId: String): JSONObject {
        val fields = mapOf(
            "currentFaceId" to objectId,
            "LiveDetectionStatus" to "1",
            "collectStatus" to "1"
        )
        val cxtime = System.currentTimeMillis().toString()
        return JSONObject()
            .fluentPut("currentFaceId", objectId)
            .fluentPut("LiveDetectionStatus", 1)
            .fluentPut("collectStatus", 1)
            .apply { addSignToken(clientId, fields, cxtime) }
    }

    private fun JSONObject.addSignToken(
        clientId: String,
        fields: Map<String, String>,
        cxtime: String
    ) {
        val deviceInfo = ChaoxingDeviceInfoHelper.decryptClientId(clientId)
            ?: throw ChaoxingFaceSignException("无法解析人脸签到环境凭据，请刷新账号信息后重试")
        val cxcid = deviceInfo.getString("cid")?.takeIf { it.isNotBlank() }
            ?: throw ChaoxingFaceSignException("人脸签到环境凭据缺少 cid，请刷新账号信息后重试")
        val sc = deviceInfo.getString("sc")?.takeIf { it.isNotBlank() }
            ?: throw ChaoxingFaceSignException("人脸签到环境凭据缺少 sc，请刷新账号信息后重试")
        fluentPut("cxcid", cxcid)
        fluentPut("cxtime", cxtime)
        fluentPut(
            "signToken",
            ChaoxingDeviceInfoHelper.buildSignToken(cxcid, sc, cxtime, fields)
        )
    }


    fun getFaceImageFile(context: Context, objectId: String): File {
        checkThrowFaceException(objectId.isNotBlank()) { "人脸照片 ID 不能为空" }
        return File(context.filesDir, "face_images").apply { mkdirs() }
            .resolve("$objectId.jpg")
    }

    private fun isUsableFaceImageFile(file: File): Boolean =
        file.isFile && file.length() > 0L

    private fun createTemporaryFaceImageFile(destinationFile: File): File =
        runCatching {
            File.createTempFile("face-photo-", ".tmp", destinationFile.parentFile)
        }.getOrElse {
            throw ChaoxingFaceImageException("保存人脸照片失败", it)
        }

    private fun moveFaceImageFile(sourceFile: File, destinationFile: File) {
        val atomicMoveResult = runCatching {
            Files.move(
                sourceFile.toPath(),
                destinationFile.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE,
            )
        }
        if (atomicMoveResult.isSuccess) return
        Files.move(
            sourceFile.toPath(),
            destinationFile.toPath(),
            StandardCopyOption.REPLACE_EXISTING,
        )
    }

    private suspend fun commitFaceImageLocked(
        context: Context,
        phoneNumber: String,
        objectId: String,
        image: ChaoxingFaceRecognitionImage,
        temporaryFile: File?,
        isDuplicateAllowed: Boolean,
    ): ChaoxingFaceRecognitionImage {
        val destinationFile = getFaceImageFile(context, objectId)
        var isDestinationInstalled = false
        if (temporaryFile != null && !isUsableFaceImageFile(destinationFile)) {
            runCatching {
                moveFaceImageFile(temporaryFile, destinationFile)
            }.getOrElse {
                throw ChaoxingFaceImageException("保存人脸照片失败", it)
            }
            isDestinationInstalled = true
        }
        val updateResult = runCatching {
            context.chaoxingDataStore.updateData { dataStore ->
                val configure = dataStore.faceRecognitionConfiguresMap[phoneNumber]
                    ?: ChaoxingFaceRecognitionConfigure.getDefaultInstance()
                if (isDuplicateAllowed && configure.imagesList.any { it.objectId == objectId }) {
                    return@updateData dataStore
                }
                checkThrowFaceException(configure.imagesCount < MAX_FACE_IMAGES) {
                    "最多只能保存$MAX_FACE_IMAGES 张人脸照片"
                }
                checkThrowFaceException(configure.imagesList.none { it.objectId == objectId }) {
                    "该人脸照片已保存"
                }
                dataStore.toBuilder()
                    .putFaceRecognitionConfigures(
                        phoneNumber,
                        configure.toBuilder().addImages(image).build(),
                    )
                    .build()
            }
        }
        if (updateResult.isFailure && isDestinationInstalled) {
            destinationFile.delete()
        }
        val updatedDataStore = updateResult.getOrThrow()
        val savedImage = updatedDataStore.faceRecognitionConfiguresMap[phoneNumber]
            ?.imagesList?.firstOrNull { it.objectId == objectId } ?: image
        storedFaceRecognitionImages.updateCachedValue { imagesByPhoneNumber ->
            imagesByPhoneNumber?.toMutableMap()?.apply {
                put(
                    phoneNumber,
                    this[phoneNumber].orEmpty()
                        .filterNot { it.objectId == objectId } + savedImage,
                )
            }
        }
        return savedImage
    }

    suspend fun saveFaceImage(
        okHttpClient: OkHttpClient,
        phoneNumber: String,
        context: Context,
        objectId: String,
    ): ChaoxingFaceRecognitionImage = withContext(Dispatchers.IO) {
        checkThrowFaceException(objectId.isNotBlank()) { "人脸照片 ID 不能为空" }
        checkThrowFaceException(phoneNumber.isNotBlank()) { "无法确定人脸照片所属用户" }
        val image = ChaoxingFaceRecognitionImage.newBuilder()
            .setObjectId(objectId)
            .setUseCount(0)
            .setIsFailureBefore(false)
            .build()
        val destinationFile = getFaceImageFile(context, objectId)
        val existingImage = withContext(NonCancellable) {
            faceImageMutex.withLock {
                if (isUsableFaceImageFile(destinationFile)) {
                    commitFaceImageLocked(
                        context = context,
                        phoneNumber = phoneNumber,
                        objectId = objectId,
                        image = image,
                        temporaryFile = null,
                        isDuplicateAllowed = true,
                    )
                } else null
            }
        }
        if (existingImage != null) return@withContext existingImage
        val temporaryFile = createTemporaryFaceImageFile(destinationFile)

        runCatching {
            val request = with(ChaoxingSigner) {
                Request.Builder().get().url(URL_SHARED_IMAGE.format(objectId))
                    .addWebViewImageHeaders(
                        chaoxingClientInfo.resolveWebviewUserAgent(
                            ChaoxingDeviceInfoHelper.getOrRandomDeviceId(
                                context,
                                phoneNumber
                            ),
                            ChaoxingDeviceInfoHelper.getOrRandomDeviceModel(
                                context,
                                phoneNumber
                            )
                        ),
                        chaoxingClientInfo.packageName,
                        "https://mobilelearn.chaoxing.com/",
                        "cross-site"
                    )
                    .build()
            }
            okHttpClient.newCall(request)
                .execute().use { response ->
                    response.checkResponseThrowException()
                    response.body.byteStream().use { input ->
                        temporaryFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                }
            checkThrowFaceException(isUsableFaceImageFile(temporaryFile)) { "下载的人脸照片为空" }

            withContext(NonCancellable) {
                faceImageMutex.withLock {
                    commitFaceImageLocked(
                        context = context,
                        phoneNumber = phoneNumber,
                        objectId = objectId,
                        image = image,
                        temporaryFile = temporaryFile,
                        isDuplicateAllowed = true,
                    )
                }
            }
        }.also {
            temporaryFile.delete()
        }.getOrThrow()
    }

    suspend fun saveFaceImage(
        client: ChaoxingHttpRequester,
        context: Context,
        bitmap: Bitmap,
        phoneNumber: String = client.phoneNumber,
    ): ChaoxingFaceRecognitionImage = withContext(Dispatchers.IO) {
        checkThrowFaceException(phoneNumber.isNotBlank()) { "无法确定人脸照片所属用户" }
        checkThrowFaceException(
            (storedFaceRecognitionImages.getValue(context)[phoneNumber]?.size ?: 0) <
                    MAX_FACE_IMAGES
        ) { "最多只能保存$MAX_FACE_IMAGES 张人脸照片" }
        val objectId = ChaoxingCloudDriveHelper.uploadImageV2(client, bitmap).objectId
        val image = ChaoxingFaceRecognitionImage.newBuilder()
            .setObjectId(objectId)
            .setUseCount(0)
            .setIsFailureBefore(false)
            .build()
        val destinationFile = getFaceImageFile(context, objectId)
        val temporaryFile = createTemporaryFaceImageFile(destinationFile)

        runCatching {
            temporaryFile.outputStream().use { output ->
                checkThrowFaceException(
                    bitmap.compress(
                        Bitmap.CompressFormat.JPEG,
                        90,
                        output
                    )
                ) { "保存人脸照片失败" }
            }
            checkThrowFaceException(isUsableFaceImageFile(temporaryFile)) { "保存人脸照片失败" }
            withContext(NonCancellable) {
                faceImageMutex.withLock {
                    commitFaceImageLocked(
                        context = context,
                        phoneNumber = phoneNumber,
                        objectId = objectId,
                        image = image,
                        temporaryFile = temporaryFile,
                        isDuplicateAllowed = false,
                    )
                }
            }
        }.also {
            temporaryFile.delete()
        }.getOrThrow()
    }

    suspend fun deleteFaceImage(
        context: Context,
        phoneNumber: String,
        objectId: String,
    ) = withContext(NonCancellable) {
        faceImageMutex.withLock {
            val updatedDataStore = context.chaoxingDataStore.updateData { dataStore ->
                val configure = dataStore.faceRecognitionConfiguresMap[phoneNumber]
                    ?: return@updateData dataStore
                dataStore.toBuilder()
                    .putFaceRecognitionConfigures(
                        phoneNumber,
                        configure.toBuilder()
                            .clearImages()
                            .addAllImages(configure.imagesList.filterNot { it.objectId == objectId })
                            .build(),
                    )
                    .build()
            }
            val isImageStillReferenced = updatedDataStore.faceRecognitionConfiguresMap.values.any { config ->
                config.imagesList.any { it.objectId == objectId }
            }
            if (!isImageStillReferenced && objectId.isNotBlank()) {
                getFaceImageFile(context, objectId).delete()
            }
            storedFaceRecognitionImages.updateCachedValue { imagesByPhoneNumber ->
                imagesByPhoneNumber?.toMutableMap()?.apply {
                    this[phoneNumber] = this[phoneNumber].orEmpty()
                        .filterNot { it.objectId == objectId }
                }
            }
        }
    }

    suspend fun afterUsingFaceImage(
        context: Context,
        phoneNumber: String,
        objectId: String,
        isFailureBefore: Boolean,
    ) {
        context.chaoxingDataStore.updateData { dataStore ->
            val configure = dataStore.faceRecognitionConfiguresMap[phoneNumber]
                ?: return@updateData dataStore
            val images = configure.imagesList.map { image ->
                if (image.objectId == objectId) {
                    image.toBuilder()
                        .setUseCount(image.useCount + 1)
                        .setIsFailureBefore(image.isFailureBefore || isFailureBefore)
                        .build()
                } else image
            }
            dataStore.toBuilder()
                .putFaceRecognitionConfigures(
                    phoneNumber,
                    configure.toBuilder().clearImages().addAllImages(images).build(),
                )
                .build()
        }
        storedFaceRecognitionImages.updateCachedValue { imagesByPhoneNumber ->
            imagesByPhoneNumber?.toMutableMap()?.apply {
                this[phoneNumber] = this[phoneNumber].orEmpty().map { image ->
                    if (image.objectId == objectId) {
                        image.toBuilder()
                            .setUseCount(image.useCount + 1)
                            .setIsFailureBefore(image.isFailureBefore || isFailureBefore)
                            .build()
                    } else image
                }
            }
        }
    }
}
