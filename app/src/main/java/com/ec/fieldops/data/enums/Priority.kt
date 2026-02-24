package com.ec.fieldops.data.enums

import androidx.compose.ui.graphics.Color
import com.ec.fieldops.ui.theme.high
import com.ec.fieldops.ui.theme.low
import com.ec.fieldops.ui.theme.medium

enum class Priority(val color: Color) {
    L0W(color=low),
    MEDIUM(color=medium),
    HIGH(color=high)

}