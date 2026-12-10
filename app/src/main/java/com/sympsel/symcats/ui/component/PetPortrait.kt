package com.sympsel.symcats.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.sympsel.symcats.ui.presentation.resolveMediaUrl
import com.sympsel.symcats.ui.theme.SymBlue
import com.sympsel.symcats.ui.theme.SymBlueSoft
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymRose
import com.sympsel.symcats.ui.theme.SymRoseSoft
import com.sympsel.symcats.ui.theme.SymWarm
import com.sympsel.symcats.ui.theme.SymWarmSoft
import kotlin.math.min

enum class PetSpecies {
    CAT,
    DOG,
    RABBIT
}

/**
 * 宠物的颜色
 */
enum class PetPalette {
    GOLD,
    ORANGE,
    BLUE,
    ROSE
}

/**
 * 绘制动物肖像
 */
@Composable
fun PetPortrait(
    species: PetSpecies,
    palette: PetPalette,
    modifier: Modifier = Modifier,
    imageUrl: String? = null
) {
    val resolvedUrl = resolveMediaUrl(imageUrl)
    val colors = palette.petColors()
    var showPreview by remember(resolvedUrl) { mutableStateOf(false) }
    if (resolvedUrl == null) {
        PetPortraitDrawing(
            species = species,
            palette = palette,
            modifier = modifier
        )
        return
    }

    SubcomposeAsyncImage(
        model = resolvedUrl,
        contentDescription = "宠物图片，点击全屏预览",
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(colors.background)
            .clickable { showPreview = true },
        contentScale = ContentScale.Crop,
        loading = {
            PetPortraitDrawing(
                species = species,
                palette = palette,
                modifier = Modifier.fillMaxSize()
            )
        },
        error = {
            PetPortraitDrawing(
                species = species,
                palette = palette,
                modifier = Modifier.fillMaxSize()
            )
        }
    )
    if (showPreview) {
        FullScreenImagePreview(
            imageUrl = resolvedUrl,
            contentDescription = "宠物图片全屏预览",
            onDismiss = { showPreview = false },
            fallback = {
                PetPortraitDrawing(
                    species = species,
                    palette = palette,
                    modifier = Modifier.fillMaxSize()
                )
            }
        )
    }
}

@Composable
private fun PetPortraitDrawing(
    species: PetSpecies,
    palette: PetPalette,
    modifier: Modifier = Modifier
) {
    val colors = palette.petColors()
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(colors.background)
    ) {
        val unit = min(size.width, size.height)
        drawOval(
            color = Color.Black.copy(alpha = 0.07f),
            topLeft = Offset(size.width * 0.2f, size.height * 0.82f),
            size = Size(size.width * 0.6f, size.height * 0.08f)
        )
        when (species) {
            PetSpecies.CAT -> drawCat(colors, unit)
            PetSpecies.DOG -> drawDog(colors, unit)
            PetSpecies.RABBIT -> drawRabbit(colors, unit)
        }
    }
}

private data class PetColors(
    val background: Color,
    val fur: Color,
    val accent: Color
)

private fun PetPalette.petColors(): PetColors {
    return when (this) {
        PetPalette.GOLD -> PetColors(Color(0xFFF3F0DF), Color(0xFFF2D46B), SymWarm)
        PetPalette.ORANGE -> PetColors(SymWarmSoft, Color(0xFFC88E62), Color(0xFF7B5744))
        PetPalette.BLUE -> PetColors(SymBlueSoft, Color(0xFFF0EFE8), SymBlue)
        PetPalette.ROSE -> PetColors(SymRoseSoft, Color(0xFFE8B5AA), SymRose)
    }
}

private fun DrawScope.drawCat(colors: PetColors, unit: Float) {
    val cx = size.width / 2f
    val cy = size.height * 0.51f
    val radius = unit * 0.24f

    drawOval(
        color = colors.fur,
        topLeft = Offset(cx - radius * 0.95f, cy + radius * 0.42f),
        size = Size(radius * 1.9f, radius * 1.3f)
    )
    drawArc(
        color = colors.accent,
        startAngle = 205f,
        sweepAngle = 235f,
        useCenter = false,
        topLeft = Offset(cx + radius * 0.45f, cy + radius * 0.35f),
        size = Size(radius * 0.9f, radius * 0.9f),
        style = Stroke(width = unit * 0.035f, cap = StrokeCap.Round)
    )

    val leftEar = Path().apply {
        moveTo(cx - radius * 0.72f, cy - radius * 0.28f)
        lineTo(cx - radius * 0.84f, cy - radius * 1.12f)
        lineTo(cx - radius * 0.12f, cy - radius * 0.62f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(cx + radius * 0.72f, cy - radius * 0.28f)
        lineTo(cx + radius * 0.84f, cy - radius * 1.12f)
        lineTo(cx + radius * 0.12f, cy - radius * 0.62f)
        close()
    }
    drawPath(leftEar, colors.fur)
    drawPath(rightEar, colors.fur)
    drawCircle(colors.fur, radius, Offset(cx, cy))
    drawCircle(colors.accent, radius * 0.19f, Offset(cx, cy + radius * 0.48f))
    drawFaceEyesAndMouth(cx, cy, radius, colors)
}

private fun DrawScope.drawDog(colors: PetColors, unit: Float) {
    val cx = size.width / 2f
    val cy = size.height * 0.54f
    val radius = unit * 0.23f

    drawOval(
        color = colors.fur,
        topLeft = Offset(cx - radius, cy * 0.86f),
        size = Size(radius * 2f, radius * 1.4f)
    )
    drawCircle(colors.fur, radius, Offset(cx, cy))
    rotate(-24f, Offset(cx - radius, cy)) {
        drawOval(
            color = colors.accent,
            topLeft = Offset(cx - radius * 1.38f, cy - radius * 0.68f),
            size = Size(radius * 0.72f, radius * 1.15f)
        )
    }
    rotate(24f, Offset(cx + radius, cy)) {
        drawOval(
            color = colors.accent,
            topLeft = Offset(cx + radius * 0.66f, cy - radius * 0.68f),
            size = Size(radius * 0.72f, radius * 1.15f)
        )
    }
    drawCircle(Color(0xFF4B3B32), radius * 0.2f, Offset(cx, cy + radius * 0.42f))
    drawFaceEyesAndMouth(cx, cy, radius, colors)
}

private fun DrawScope.drawRabbit(colors: PetColors, unit: Float) {
    val cx = size.width / 2f
    val cy = size.height * 0.57f
    val radius = unit * 0.22f

    drawOval(
        color = colors.fur,
        topLeft = Offset(cx - radius * 0.7f, cy - radius * 0.3f),
        size = Size(radius * 1.4f, radius * 1.45f)
    )
    drawOval(
        color = colors.fur,
        topLeft = Offset(cx - radius * 0.72f, cy - radius * 1.95f),
        size = Size(radius * 0.52f, radius * 1.6f)
    )
    drawOval(
        color = colors.fur,
        topLeft = Offset(cx + radius * 0.2f, cy - radius * 1.95f),
        size = Size(radius * 0.52f, radius * 1.6f)
    )
    drawOval(
        color = colors.accent.copy(alpha = 0.45f),
        topLeft = Offset(cx - radius * 0.6f, cy - radius * 1.72f),
        size = Size(radius * 0.26f, radius * 1.14f)
    )
    drawOval(
        color = colors.accent.copy(alpha = 0.45f),
        topLeft = Offset(cx + radius * 0.34f, cy - radius * 1.72f),
        size = Size(radius * 0.26f, radius * 1.14f)
    )
    drawCircle(colors.fur, radius, Offset(cx, cy))
    drawCircle(colors.accent, radius * 0.16f, Offset(cx, cy + radius * 0.45f))
    drawFaceEyesAndMouth(cx, cy, radius, colors)
}

private fun DrawScope.drawFaceEyesAndMouth(
    cx: Float,
    cy: Float,
    radius: Float,
    colors: PetColors
) {
    drawCircle(SymInk, radius * 0.07f, Offset(cx - radius * 0.34f, cy - radius * 0.1f))
    drawCircle(SymInk, radius * 0.07f, Offset(cx + radius * 0.34f, cy - radius * 0.1f))
    drawArc(
        color = SymInk,
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(cx - radius * 0.2f, cy + radius * 0.18f),
        size = Size(radius * 0.4f, radius * 0.22f),
        style = Stroke(width = radius * 0.045f, cap = StrokeCap.Round)
    )
    val whiskerColor = colors.accent.copy(alpha = 0.8f)
    val whiskerWidth = radius * 0.035f
    drawLine(
        whiskerColor,
        Offset(cx - radius * 0.1f, cy + radius * 0.4f),
        Offset(cx - radius * 0.86f, cy + radius * 0.3f),
        whiskerWidth,
        StrokeCap.Round
    )
    drawLine(
        whiskerColor,
        Offset(cx + radius * 0.1f, cy + radius * 0.4f),
        Offset(cx + radius * 0.86f, cy + radius * 0.3f),
        whiskerWidth,
        StrokeCap.Round
    )
}
