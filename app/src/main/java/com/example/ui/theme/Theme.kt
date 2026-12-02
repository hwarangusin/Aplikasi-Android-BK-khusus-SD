package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

object BkColors {
    val DeepSpace = Color(0xFF060B14)
    val HeaderBg = Color(0xFF08101E)
    val PanelBg = Color(0xFF0B1322)
    val SubPanelBg = Color(0xFF0F192D)
    val ElevatedBg = Color(0xFF14223B)

    val CyanAccent = Color(0xFF22D3EE)
    val CyanMuted = Color(0xFF0891B2)
    val AmberAccent = Color(0xFFF59E0B)
    val AmberLight = Color(0xFFFDE68A)
    val IndigoAccent = Color(0xFF6366F1)
    val IndigoLight = Color(0xFF818CF8)
    val TealAccent = Color(0xFF14B8A6)
    val TealLight = Color(0xFF2DD4BF)
    val SkyAccent = Color(0xFF0EA5E9)
    val SkyLight = Color(0xFF38BDF8)
    val EmeraldAccent = Color(0xFF10B981)
    val EmeraldLight = Color(0xFF6EE7B7)
    val RoseAccent = Color(0xFFFB7185)
    val RoseBg = Color(0xFF3B0D19)
    val CrimsonHelmet = Color(0xFFB91C1C)

    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
    val BorderCyan = Color(0x3D22D3EE)
    val BorderSubtle = Color(0xFF1E293B)
}

val ChakraPetchFont = FontFamily(
    Font(R.font.chakra_petch, FontWeight.SemiBold),
    Font(R.font.chakra_petch, FontWeight.Bold)
)

val DmSansFont = FontFamily(
    Font(R.font.dm_sans, FontWeight.Normal),
    Font(R.font.dm_sans, FontWeight.Medium),
    Font(R.font.dm_sans, FontWeight.SemiBold),
    Font(R.font.dm_sans, FontWeight.Bold)
)

val IbmPlexMonoFont = FontFamily(
    Font(R.font.ibm_plex_mono, FontWeight.Medium),
    Font(R.font.ibm_plex_mono, FontWeight.SemiBold),
    Font(R.font.ibm_plex_mono, FontWeight.Bold)
)

private val BkDarkColorScheme = darkColorScheme(
    primary = BkColors.CyanAccent,
    onPrimary = BkColors.DeepSpace,
    primaryContainer = Color(0xFF0E3A4C),
    onPrimaryContainer = Color(0xFFA5F3FC),
    secondary = BkColors.AmberAccent,
    onSecondary = BkColors.DeepSpace,
    secondaryContainer = Color(0xFF451A03),
    onSecondaryContainer = BkColors.AmberLight,
    tertiary = BkColors.IndigoAccent,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF1E1B4B),
    onTertiaryContainer = Color(0xFFC7D2FE),
    background = BkColors.DeepSpace,
    onBackground = BkColors.TextPrimary,
    surface = BkColors.PanelBg,
    onSurface = BkColors.TextPrimary,
    surfaceVariant = BkColors.SubPanelBg,
    onSurfaceVariant = BkColors.TextSecondary,
    outline = BkColors.BorderSubtle,
    outlineVariant = BkColors.BorderCyan,
    error = BkColors.RoseAccent,
    onError = Color.White,
    errorContainer = BkColors.RoseBg,
    onErrorContainer = Color(0xFFFECDD3)
)

private val BkTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = ChakraPetchFont,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = ChakraPetchFont,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = ChakraPetchFont,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleLarge = TextStyle(
        fontFamily = ChakraPetchFont,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 23.sp
    ),
    titleMedium = TextStyle(
        fontFamily = ChakraPetchFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    titleSmall = TextStyle(
        fontFamily = DmSansFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = DmSansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = DmSansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontFamily = DmSansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = DmSansFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = IbmPlexMonoFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp
    ),
    labelSmall = TextStyle(
        fontFamily = IbmPlexMonoFont,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp
    )
)

private val BkShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp)
)

@Composable
fun BkPintarSdTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BkDarkColorScheme,
        typography = BkTypography,
        shapes = BkShapes,
        content = content
    )
}

@Composable
fun HudPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = BkColors.BorderCyan,
    containerColor: Color = BkColors.PanelBg,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            containerColor,
                            containerColor.copy(alpha = 0.94f)
                        )
                    )
                )
                .padding(padding),
            content = content
        )
    }
}

@Composable
fun HudSubPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = BkColors.BorderSubtle,
    containerColor: Color = BkColors.SubPanelBg,
    padding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(padding),
            content = content
        )
    }
}
