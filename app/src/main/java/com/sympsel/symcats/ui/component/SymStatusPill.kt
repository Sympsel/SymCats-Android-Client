package com.sympsel.symcats.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.ui.theme.SymBlueSoft
import com.sympsel.symcats.ui.theme.SymError
import com.sympsel.symcats.ui.theme.SymMintSoft
import com.sympsel.symcats.ui.theme.SymPrimaryDark
import com.sympsel.symcats.ui.theme.SymWarmSoft

// 状态等级配色
enum class StatusTone {
    PRIMARY,
    WARM,
    BLUE,
    NEUTRAL, // 中立
    DANGER
}

/**
 * 填充配色，显示成一排小圆点
 */
@Composable
fun SymStatusPill(
    text: String,
    modifier: Modifier = Modifier,
    tone: StatusTone = StatusTone.PRIMARY
) {
    val (background, contentColor) = when (tone) {
        StatusTone.PRIMARY -> SymMintSoft to SymPrimaryDark
        StatusTone.WARM -> SymWarmSoft to Color(0xFF9B4A22)
        StatusTone.BLUE -> SymBlueSoft to Color(0xFF3D638F)
        StatusTone.NEUTRAL -> Color(0xFFEEF2F0) to Color(0xFF5F716A)
        StatusTone.DANGER -> Color(0xFFFDECE9) to SymError
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(5.dp))
            .background(background)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
