/*
 * Copyright (c) 2025-2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.utilities

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import org.aquamarine5.brainspark.chaoxingsignfaker.R
import org.aquamarine5.brainspark.chaoxingsignfaker.ui.theme.Orange

open class ChaoxingPredictableException(
    override val message: String?,
    throwable: Throwable? = null
) : Throwable(message, throwable) {
    class ApplicationIllegalChannelException(cause: Throwable? = null) :
        Exception("Illegal channel detected. Please check your app version and channel.", cause)
}

open class ChaoxingParseDataException(
    message: String? = null,
    throwable: Throwable? = null,
    val data: String? = null
) : ChaoxingPredictableException(message, throwable)

fun Throwable.getPredictableMessage(): String {
    return if (this is ChaoxingPredictableException) {
        val message = this.message ?: this.toString()
        val errorMsg = generateSequence(this as Throwable) { it.cause }
            .filterIsInstance<ChaoxingParseDataException>()
            .firstOrNull()
            ?.getDataErrorMsg()
        if (errorMsg.isNullOrBlank() || message.contains(errorMsg)) {
            message
        } else {
            "$message：$errorMsg"
        }
    } else {
        "预期外错误: ${this::class.java.name}: ${this.localizedMessage ?: this.toString()}"
    }
}

class ChaoxingFaceSignException(message: String, throwable: Throwable? = null) :
    ChaoxingParseDataException("人脸验证失败: $message", throwable)

open class ChaoxingFaceImageException(message: String, throwable: Throwable? = null) :
    ChaoxingPredictableException(message, throwable)

class ChaoxingAntiCheatFaceDuplicatedUseException(throwable: Throwable? = null) :
    ChaoxingFaceImageException("同一张人脸照片多次使用被学习通拦截", throwable),
    ExceptionMoreDetailDialogInterface {

    @Composable
    override fun displayDetailDialog(onDismissRequest: () -> Unit) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            icon = {
                Icon(
                    painterResource(R.drawable.ic_circle_question_mark),
                    contentDescription = null,
                    tint = Orange,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = { Text("同一张人脸照片多次使用") },
            text = {
                Text(
                    buildAnnotatedString {
                        append("如果您近期遇到了\n")
                        withStyle(ParagraphStyle(lineHeight = 23.sp)) {
                            withStyle(SpanStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold)) {
                                append("签到环境异常，请重新进入签到页")
                            }
                        }
                        append("\n的情况，是因为学习通加强了对人脸识别照片的检查，简单说就是，如果此次上传的人脸识别照片和之前提交过的照片太为相似，就会返回这个异常。\n因此，建议用户使用代签页的")
                        appendInlineContent("facePhoto", "设置用户人脸识别照片")
                        append("的“设置用户人脸识别照片”功能，加入足够多的人脸识别照片。\n随地大小签也会尝试更新解决此问题。")
                    },
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    inlineContent = mapOf(
                        "facePhoto" to InlineTextContent(
                            Placeholder(
                                width = 1.em,
                                height = 1.em,
                                placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
                            )
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_user_round_pen),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    )
                )
            },
            confirmButton = {
                Button(onClick = onDismissRequest) { Text("知道了") }
            }
        )
    }
}

class ChaoxingCaptchaCancelledException(throwable: Throwable? = null) :
    ChaoxingPredictableException("已取消验证码验证", throwable)

class ChaoxingDeviceCodeDuplicatedSignException(throwable: Throwable? = null) :
    ChaoxingParseDataException("同一设备不允许重复签到", throwable)

class ChaoxingUserSessionOutdatedException(
    message: String = "登录状态已过期，请重新登录",
    throwable: Throwable? = null,
    data: String? = null
) : ChaoxingParseDataException(message, throwable, data)