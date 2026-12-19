/*
 * Copyright (c) 2026, @aquamarine5 (@海蓝色的咕咕鸽). All Rights Reserved.
 * Author: aquamarine5@163.com (Github: https://github.com/aquamarine5) and Brainspark (previously RenegadeCreation)
 * Repository: https://github.com/aquamarine5/ChaoxingSignFaker
 */

package org.aquamarine5.brainspark.chaoxingsignfaker.entity

import android.graphics.Bitmap

data class ChaoxingUploadedImage(
    val objectId: String,
    val originalImage: Bitmap,
    val stylizedImage: Bitmap,
    val name: String? = null,
    val width: Int = 0,
    val height: Int = 0,
    val type: String? = null,
    val size: Long = 0L,
    val resid: String? = null,
    val previewUrl: String? = null
)
