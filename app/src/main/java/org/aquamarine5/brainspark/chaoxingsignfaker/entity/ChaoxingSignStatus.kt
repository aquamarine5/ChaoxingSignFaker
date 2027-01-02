/*
 * Copyright (c) 2025-2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.entity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.aquamarine5.brainspark.chaoxingsignfaker.R
import org.aquamarine5.brainspark.chaoxingsignfaker.signer.ChaoxingSigner
import org.aquamarine5.brainspark.chaoxingsignfaker.ui.theme.Orange
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ChaoxingPredictableException
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.ExceptionMoreDetailDialogInterface

@Stable
data class ChaoxingSignStatus(
    private val hapticFeedback: HapticFeedback,
    val isSuccess: MutableState<Boolean?> = mutableStateOf(null),
    val error: MutableState<String> = mutableStateOf(""),
    val isLoading: MutableState<Boolean> = mutableStateOf(false),
    val isObsoleteSession: MutableState<Boolean> = mutableStateOf(false),
    val isCaptchaResolvedByModel: MutableState<Boolean> = mutableStateOf(false),
    val errorException: MutableState<Throwable?> = mutableStateOf(null)
) {
    fun markCaptchaResolvedByModel() {
        isCaptchaResolvedByModel.value = true
    }

    fun loading() {
        retrying()
    }

    fun retrying() {
        isCaptchaResolvedByModel.value = false
        isSuccess.value = null
        errorException.value = null
        error.value = ""
        isLoading.value = true
    }

    fun success() {
        error.value = ""
        errorException.value = null
        isSuccess.value = true
        isLoading.value = false
        hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
    }

    fun successForLate() {
        isLoading.value = false
        isSuccess.value = true
        errorException.value = null
        error.value = "服务端返回成功，可能迟到"
        hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
    }

    fun failed(e: Throwable) {
        isSuccess.value = false
        isLoading.value = false
        errorException.value = e
        error.value = when (e) {
            is ChaoxingSigner.AlreadySignedException -> "服务端提示已签到"
            is ChaoxingPredictableException -> e.message ?: "签到失败"
            else -> {
                e.message ?: "预期外错误签到失败"
            }
        }
    }

    fun markSessionObsoleted() {
        isObsoleteSession.value = true
    }

    val isBypassCheckingRequired: Boolean
        get() = errorException.value is ChaoxingSigner.SignActivityNoPermissionException ||
                errorException.value is ChaoxingSigner.PredictedAlreadySignedException

    @Composable
    fun ResultCard(onRetry: (() -> Unit)? = null) {
        when (isSuccess.value) {
            true -> {
                Text(error.value.ifEmpty { "服务端返回签到成功" }, color = if (error.value.isEmpty()) LocalContentColor.current else Orange)
            }

            false -> {
                val detailDialogException =
                    errorException.value as? ExceptionMoreDetailDialogInterface
                val isDetailDialogVisible = remember { mutableStateOf(false) }
                if (detailDialogException != null && isDetailDialogVisible.value)
                    detailDialogException.displayDetailDialog {
                        isDetailDialogVisible.value = false
                    }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    if (onRetry != null)
                        IconButton(onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            onRetry()
                        }) {
                            Icon(
                                painterResource(R.drawable.ic_refresh_rounded),
                                null,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    if (detailDialogException != null)
                        IconButton(onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            isDetailDialogVisible.value = true
                        }) {
                            Icon(
                                painterResource(R.drawable.ic_circle_question_mark),
                                "查看详情",
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    if (onRetry != null || detailDialogException != null)
                        Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        error.value, color = when (error.value) {
                            "服务端提示已签到" -> {
                                LocalContentColor.current
                            }

                            else -> {
                                Color(0xFFF43E06)
                            }
                        }, lineHeight = 16.sp,
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = 12.sp,
                            maxFontSize = 16.sp,
                            stepSize = 0.5.sp
                        ),
                        maxLines = 2
                    )
                }
            }

            null -> {
                if (isLoading.value)
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                else if (error.value.isNotEmpty())
                    Text(
                        error.value, color = Orange, lineHeight = 16.sp,
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = 12.sp,
                            maxFontSize = 16.sp,
                            stepSize = 0.5.sp
                        ),
                        maxLines = 2
                    )
            }
        }

    }
}
