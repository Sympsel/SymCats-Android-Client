package com.sympsel.symcats.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.sympsel.symcats.ui.presentation.resolveMediaUrl
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymWarm

/**
 * 统一用户头像组件：优先加载远程图片，否则展示昵称首字。
 */
@Composable
fun UserAvatar(
    avatarUrl: String?,
    nickname: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = SymWarm,
    textColor: Color = SymInk
) {
    val resolvedUrl = resolveMediaUrl(avatarUrl)
    var showPreview by remember(resolvedUrl) { mutableStateOf(false) }
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .then(
                if (resolvedUrl != null) {
                    Modifier.clickable { showPreview = true }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = nickname.firstOrNull()?.toString() ?: "用",
            color = textColor,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        resolvedUrl?.let { imageUrl ->
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = "$nickname 的头像，点击全屏预览",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                loading = {},
                error = {}
            )
        }
    }
    if (showPreview) {
        FullScreenImagePreview(
            imageUrl = resolvedUrl,
            contentDescription = "$nickname 的头像全屏预览",
            onDismiss = { showPreview = false }
        )
    }
}
