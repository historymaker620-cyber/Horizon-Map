package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentMutedBlue
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.LocalHorizonPalette
import com.example.ui.theme.StatusPositive
import com.example.ui.theme.SurfaceSecondary
import com.example.ui.theme.TextSecondaryMutedSlate
import kotlin.math.abs

@Immutable
data class PlatformBrandStyle(
    val accent: Color,
    val containerBg: Color,
    val borderColor: Color
)

object CoursePlatformPalette {
    private val fallbackPalette = listOf(
        PlatformBrandStyle(Color(0xFF2563EB), Color(0xFFEFF6FF), Color(0xFFBFDBFE)),
        PlatformBrandStyle(Color(0xFF0D9488), Color(0xFFF0FDFA), Color(0xFF99F6E4)),
        PlatformBrandStyle(Color(0xFF7C3AED), Color(0xFFF5F3FF), Color(0xFFDDD6FE)),
        PlatformBrandStyle(Color(0xFFD97706), Color(0xFFFFFBEB), Color(0xFFFDE68A)),
        PlatformBrandStyle(Color(0xFF059669), Color(0xFFECFDF5), Color(0xFFA7F3D0)),
        PlatformBrandStyle(Color(0xFFDB2777), Color(0xFFFDF2F8), Color(0xFFFBCFE8))
    )

    private val darkFallbackAccents = listOf(
        Color(0xFF60A5FA),
        Color(0xFF2DD4BF),
        Color(0xFFA78BFA),
        Color(0xFFFBBF24),
        Color(0xFF34D399),
        Color(0xFFF472B6)
    )

    @Composable
    fun themedStyleFor(platform: String): PlatformBrandStyle {
        val palette = LocalHorizonPalette.current
        return styleFor(
            platform = platform,
            isDark = palette.isDark,
            defaultAccent = palette.accentMutedBlue
        )
    }

    fun styleFor(
        platform: String,
        isDark: Boolean = false,
        defaultAccent: Color = Color(0xFF4F46E5)
    ): PlatformBrandStyle {
        val p = platform.trim().lowercase()
        if (isDark) {
            val darkAccent = when {
                p.contains("youtube") -> Color(0xFFF87171)
                p.contains("coursera") -> Color(0xFF60A5FA)
                p.contains("udemy") -> Color(0xFFC084FC)
                p.contains("deeplearning") -> Color(0xFFFB7185)
                p.contains("nvidia") -> Color(0xFFA3E635)
                p.contains("google") || p.contains("android") || p.contains("cloud.google") -> Color(0xFF60A5FA)
                p.contains("huggingface") -> Color(0xFFFBBF24)
                p.contains("mongodb") -> Color(0xFF34D399)
                p.contains("docker") -> Color(0xFF38BDF8)
                p.contains("kubernetes") || p.contains("killercoda") || p.contains("opentelemetry") ||
                    p.contains("kafka") || p.contains("iceberg") -> Color(0xFF60A5FA)
                p.contains("pytorch") || p.contains("dbt") -> Color(0xFFFB923C)
                p.contains("python") || p.contains("postgresql") || p.contains("sqlbolt") || p.contains("typescript") -> Color(0xFF93C5FD)
                p.contains("fastapi") || p.contains("node") -> Color(0xFF4ADE80)
                p.contains("react") || p.contains("go.dev") -> Color(0xFF22D3EE)
                p.contains("git-scm") || p.contains("learngitbranching") -> Color(0xFFFB923C)
                p.contains("github") -> Color(0xFFE2E8F0)
                p.contains("rust") -> Color(0xFFFBBF24)
                p.contains("hashicorp") -> Color(0xFFA78BFA)
                p.contains("fast.ai") || p.contains("datatalks") || p.contains("scikit") -> Color(0xFF2DD4BF)
                p.contains("mozilla") || p.contains("freecodecamp") -> Color(0xFFCBD5E1)
                p.contains("linux") -> Color(0xFFCBD5E1)
                p.contains("isc2") -> Color(0xFF38BDF8)
                p.contains("edx") -> Color(0xFFF87171)
                p.contains("udacity") -> Color(0xFF38BDF8)
                p.contains("pluralsight") -> Color(0xFFF472B6)
                p.contains("linkedin") -> Color(0xFF60A5FA)
                p.isBlank() -> defaultAccent
                else -> darkFallbackAccents[abs(p.hashCode()) % darkFallbackAccents.size]
            }
            return PlatformBrandStyle(
                accent = darkAccent,
                containerBg = darkAccent.copy(alpha = 0.16f),
                borderColor = darkAccent.copy(alpha = 0.45f)
            )
        }

        return when {
            p.contains("youtube") ->
                PlatformBrandStyle(Color(0xFFDC2626), Color(0xFFFEF2F2), Color(0xFFFECACA))
            p.contains("coursera") ->
                PlatformBrandStyle(Color(0xFF0056D2), Color(0xFFEFF6FF), Color(0xFFBFDBFE))
            p.contains("udemy") ->
                PlatformBrandStyle(Color(0xFF9333EA), Color(0xFFFAF5FF), Color(0xFFE9D5FF))
            p.contains("deeplearning") ->
                PlatformBrandStyle(Color(0xFFE11D48), Color(0xFFFFF1F2), Color(0xFFFECDD3))
            p.contains("nvidia") ->
                PlatformBrandStyle(Color(0xFF4D7C0F), Color(0xFFF7FEE7), Color(0xFFD9F99D))
            p.contains("google") || p.contains("android") || p.contains("cloud.google") ->
                PlatformBrandStyle(Color(0xFF1A73E8), Color(0xFFEFF6FF), Color(0xFFBFDBFE))
            p.contains("huggingface") ->
                PlatformBrandStyle(Color(0xFFB45309), Color(0xFFFFFBEB), Color(0xFFFDE68A))
            p.contains("mongodb") ->
                PlatformBrandStyle(Color(0xFF059669), Color(0xFFECFDF5), Color(0xFFA7F3D0))
            p.contains("docker") ->
                PlatformBrandStyle(Color(0xFF0284C7), Color(0xFFF0F9FF), Color(0xFFBAE6FD))
            p.contains("kubernetes") || p.contains("killercoda") || p.contains("opentelemetry") ||
                p.contains("kafka") || p.contains("iceberg") ->
                PlatformBrandStyle(Color(0xFF2563EB), Color(0xFFEFF6FF), Color(0xFFBFDBFE))
            p.contains("pytorch") || p.contains("dbt") ->
                PlatformBrandStyle(Color(0xFFEA580C), Color(0xFFFFF7ED), Color(0xFFFED7AA))
            p.contains("python") || p.contains("postgresql") || p.contains("sqlbolt") || p.contains("typescript") ->
                PlatformBrandStyle(Color(0xFF1D4ED8), Color(0xFFEFF6FF), Color(0xFFBFDBFE))
            p.contains("fastapi") || p.contains("node") ->
                PlatformBrandStyle(Color(0xFF15803D), Color(0xFFF0FDF4), Color(0xFFBBF7D0))
            p.contains("react") || p.contains("go.dev") ->
                PlatformBrandStyle(Color(0xFF0891B2), Color(0xFFECFEFF), Color(0xFFA5F3FC))
            p.contains("git-scm") || p.contains("learngitbranching") ->
                PlatformBrandStyle(Color(0xFFC2410C), Color(0xFFFFF7ED), Color(0xFFFED7AA))
            p.contains("github") ->
                PlatformBrandStyle(Color(0xFF1F2937), Color(0xFFF3F4F6), Color(0xFFD1D5DB))
            p.contains("rust") ->
                PlatformBrandStyle(Color(0xFFB45309), Color(0xFFFFF7ED), Color(0xFFFED7AA))
            p.contains("hashicorp") ->
                PlatformBrandStyle(Color(0xFF7C3AED), Color(0xFFF5F3FF), Color(0xFFDDD6FE))
            p.contains("fast.ai") || p.contains("datatalks") || p.contains("scikit") ->
                PlatformBrandStyle(Color(0xFF0F766E), Color(0xFFF0FDFA), Color(0xFF99F6E4))
            p.contains("mozilla") || p.contains("freecodecamp") ->
                PlatformBrandStyle(Color(0xFF1E293B), Color(0xFFF1F5F9), Color(0xFFCBD5E1))
            p.contains("linux") ->
                PlatformBrandStyle(Color(0xFF334155), Color(0xFFF8FAFC), Color(0xFFCBD5E1))
            p.contains("isc2") ->
                PlatformBrandStyle(Color(0xFF0369A1), Color(0xFFF0F9FF), Color(0xFFBAE6FD))
            p.contains("edx") ->
                PlatformBrandStyle(Color(0xFFB91C1C), Color(0xFFFEF2F2), Color(0xFFFECACA))
            p.contains("udacity") ->
                PlatformBrandStyle(Color(0xFF0284C7), Color(0xFFF0F9FF), Color(0xFFBAE6FD))
            p.contains("pluralsight") ->
                PlatformBrandStyle(Color(0xFFDB2777), Color(0xFFFDF2F8), Color(0xFFFBCFE8))
            p.contains("linkedin") ->
                PlatformBrandStyle(Color(0xFF0A66C2), Color(0xFFEFF6FF), Color(0xFFBFDBFE))
            p.isBlank() ->
                PlatformBrandStyle(defaultAccent, Color(0xFFE0E7FF), Color(0xFFC7D2FE))
            else -> fallbackPalette[abs(p.hashCode()) % fallbackPalette.size]
        }
    }
}

@Composable
fun CoursePlatformBadge(
    platform: String,
    modifier: Modifier = Modifier
) {
    val cleanName = platform.trim().ifBlank { "Course" }
    val palette = LocalHorizonPalette.current
    val style = remember(cleanName, palette.isDark, palette.accentMutedBlue) {
        CoursePlatformPalette.styleFor(cleanName, palette.isDark, palette.accentMutedBlue)
    }

    Row(
        modifier = modifier.widthIn(max = 190.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(style.accent)
        )
        Text(
            text = cleanName.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.2.sp
            ),
            color = style.accent,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ResourceTypeBadge(
    resourceType: String,
    modifier: Modifier = Modifier
) {
    val cleanType = resourceType.trim().ifBlank { "Course" }
    val textColor = when {
        cleanType.contains("Doc", ignoreCase = true) -> StatusPositive
        cleanType.contains("Lab", ignoreCase = true) -> AccentMutedBlue
        else -> TextSecondaryMutedSlate
    }

    Text(
        text = "• ${cleanType.uppercase()}",
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.2.sp
        ),
        color = textColor,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}
