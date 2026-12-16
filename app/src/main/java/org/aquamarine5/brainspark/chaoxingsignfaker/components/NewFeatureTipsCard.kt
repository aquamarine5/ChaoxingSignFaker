/*
 * Copyright (c) 2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.aquamarine5.brainspark.chaoxingsignfaker.R
import org.aquamarine5.brainspark.chaoxingsignfaker.utilities.chaoxingDataStore

@Composable
fun NewFeatureTipsCard(
    isDisplay: MutableState<Boolean>,
    tipsText: String,
    modifier: Modifier = Modifier,
    trailingAction: (@Composable () -> Unit)? = null,
    isAnimated: Boolean = true,
    onDismiss: suspend () -> Unit
) {
    NewFeatureTipsCard(
        isDisplay = isDisplay,
        tipsContent = {
            Text(
                tipsText,
                fontSize = 14.sp,
                lineHeight = 16.sp
            )
        },
        modifier = modifier,
        trailingAction = trailingAction,
        isAnimated = isAnimated,
        onDismiss = onDismiss
    )
}

@Composable
fun NewFeatureTipsCard(
    isDisplay: MutableState<Boolean>,
    tipsContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    trailingAction: (@Composable () -> Unit)? = null,
    isAnimated: Boolean = true,
    onDismiss: suspend () -> Unit
) {
    val hapticFeedback = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    AnimatedVisibility(
        isDisplay.value,
        enter = if (isAnimated) slideInVertically() + fadeIn() else EnterTransition.None,
        exit = slideOutVertically() + fadeOut()
    ) {
        Column {
            Card(
                modifier = modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(
                        16.dp, 8.dp
                    )
                ) {
                    Icon(
                        painterResource(R.drawable.ic_sparkles),
                        null,
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        tipsContent()
                    }
                    if (trailingAction != null) {
                        trailingAction()
                    }
                    IconButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            coroutineScope.launch(Dispatchers.IO) {
                                onDismiss()
                            }
                            isDisplay.value = false
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_x),
                            contentDescription = "关闭提示"
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun SwitchToChaoxingAppUiStyleTipsDialog(
    onSelect: (Boolean) -> Unit,
    isSelectionMode: Boolean = true,
    onDismiss: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val hapticFeedback = LocalHapticFeedback.current
    fun select(isChaoxingAppUiStyle: Boolean) {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
        onSelect(isChaoxingAppUiStyle)
        coroutineScope.launch(Dispatchers.IO) {
            context.chaoxingDataStore.updateData {
                it.toBuilder()
                    .setPreferences(
                        it.preferences.toBuilder()
                            .setIsChaoxingAppUiStyle(isChaoxingAppUiStyle)
                            .build()
                    )
                    .setLearntTooltips(
                        it.learntTooltips.toBuilder()
                            .setShowSwitchToChaoxingAppUiStyleTips(true)
                            .build()
                    )
                    .build()
            }
        }
    }
    SnackbarAlertDialog(
        onDismissRequest = {
            if (!isSelectionMode) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("默认界面", fontWeight = FontWeight.Bold)
                        Image(
                            painterResource(R.drawable.img_default_ui_style_preview),
                            contentDescription = "默认界面",
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(9f / 19f)
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(16.dp)
                                ),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("类学习通界面", fontWeight = FontWeight.Bold)
                        Image(
                            painterResource(R.drawable.img_chaoxing_app_ui_style_preview),
                            contentDescription = "类学习通界面",
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(9f / 19f)
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(16.dp)
                                ),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                HorizontalDivider()
                Text(
                    "你可以随时在设置页修改此选项。",
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                if (isSelectionMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { select(false) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("默认界面")
                        }
                        Button(
                            onClick = { select(true) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("类学习通界面")
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (!isSelectionMode) {
                Button(onClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onDismiss()
                }) {
                    Text("知道了")
                }
            }
        }
    )
}