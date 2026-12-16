package org.aquamarine5.brainspark.chaoxingsignfaker.utilities

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf

val LocalIsBottomBarVisible = staticCompositionLocalOf<MutableState<Boolean>> {
    mutableStateOf(true)
}
