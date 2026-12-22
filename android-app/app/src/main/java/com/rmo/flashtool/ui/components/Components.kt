package com.rmo.flashtool.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rmo.flashtool.model.CompatibilityStatus
import com.rmo.flashtool.model.EngineState
import com.rmo.flashtool.ui.theme.RmoColors

@Composable
fun GlowingCard(
    modifier: Modifier = Modifier,
    glowColor: Color = RmoColors.EmeraldGlow,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val baseModifier = modifier
        .shadow(
            elevation = 8.dp,
            shape = shape,
            ambientColor = glowColor.copy(alpha = 0.25f),
            spotColor = glowColor.copy(alpha = 0.35f)
        )
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Surface(
        modifier = baseModifier,
        shape = shape,
        color = RmoColors.Surface,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    glowColor.copy(alpha = 0.65f),
                    RmoColors.Turquoise.copy(alpha = 0.25f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            RmoColors.SurfaceElevated.copy(alpha = 0.55f),
                            RmoColors.Surface
                        )
                    )
                )
                .padding(14.dp),
            content = content
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = RmoColors.EmeraldGlow,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = RmoColors.TextPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = RmoColors.TextSecondary
                )
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, valueColor: Color = RmoColors.TextPrimary) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = RmoColors.TextSecondary
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = valueColor
        )
    }
}

@Composable
fun StatusBadge(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun CompatibilityBadge(status: CompatibilityStatus) {
    val (label, color) = when (status) {
        CompatibilityStatus.COMPATIBLE -> "متوافق (Compatible)" to RmoColors.SuccessGreen
        CompatibilityStatus.PARTIAL -> "متوافق جزئياً (Partial)" to RmoColors.WarningAmber
        CompatibilityStatus.INCOMPATIBLE -> "غير متوافق (Incompatible)" to RmoColors.DangerRed
        CompatibilityStatus.UNKNOWN -> "غير معروف (Unknown)" to RmoColors.TextSecondary
    }
    StatusBadge(text = label, color = color)
}

@Composable
fun EngineStateBadge(state: EngineState) {
    val (label, color) = when (state) {
        EngineState.NOT_INSTALLED -> "غير مثبت — مطلوب التثبيت" to RmoColors.WarningAmber
        EngineState.DOWNLOADING -> "جاري التنزيل..." to RmoColors.CyanAccent
        EngineState.INSTALLING -> "قيد التثبيت..." to RmoColors.Turquoise
        EngineState.VERIFICATION_FAILED -> "فشل التحقق" to RmoColors.DangerRed
        EngineState.INCOMPATIBLE -> "غير متوافق" to RmoColors.DangerRed
        EngineState.READY -> "جاهز (Ready)" to RmoColors.SuccessGreen
    }
    StatusBadge(text = label, color = color)
}
