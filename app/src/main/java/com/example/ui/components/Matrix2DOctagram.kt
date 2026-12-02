package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DestinyMatrixData
import com.example.model.MatrixNodeKey
import com.example.ui.theme.BkColors
import com.example.ui.theme.ChakraPetchFont
import com.example.ui.theme.IbmPlexMonoFont
import kotlin.math.hypot

private data class OctagramNode(
    val xNorm: Float,
    val yNorm: Float,
    val radiusNorm: Float,
    val fill: Color,
    val stroke: Color,
    val textColor: Color,
    val value: Int,
    val targetKey: MatrixNodeKey
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Matrix2DOctagram(
    matrix: DestinyMatrixData,
    selectedNode: MatrixNodeKey,
    onSelectNode: (MatrixNodeKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    val nodes = listOf(
        OctagramNode(77f / 340f, 77f / 340f, 15f / 340f, BkColors.PanelBg, BkColors.CyanAccent, BkColors.CyanAccent, matrix.sudutTL, MatrixNodeKey.RELASI),
        OctagramNode(263f / 340f, 77f / 340f, 15f / 340f, BkColors.PanelBg, BkColors.CyanAccent, BkColors.CyanAccent, matrix.sudutTR, MatrixNodeKey.RELASI),
        OctagramNode(263f / 340f, 263f / 340f, 15f / 340f, BkColors.PanelBg, BkColors.CyanAccent, BkColors.CyanAccent, matrix.sudutBR, MatrixNodeKey.RELASI),
        OctagramNode(77f / 340f, 263f / 340f, 15f / 340f, BkColors.PanelBg, BkColors.CyanAccent, BkColors.CyanAccent, matrix.sudutBL, MatrixNodeKey.RELASI),
        OctagramNode(104f / 340f, 170f / 340f, 14f / 340f, Color(0xFF052E2B), BkColors.EmeraldAccent, BkColors.EmeraldLight, matrix.dalamKiri, MatrixNodeKey.RELASI),
        OctagramNode(236f / 340f, 170f / 340f, 14f / 340f, Color(0xFF052E2B), BkColors.EmeraldAccent, BkColors.EmeraldLight, matrix.titikRelasi, MatrixNodeKey.RELASI),
        OctagramNode(38f / 340f, 170f / 340f, 21f / 340f, Color(0xFF0D9488), Color(0xFFE2E8F0), Color.White, matrix.titikA, MatrixNodeKey.KEPRIBADIAN),
        OctagramNode(170f / 340f, 38f / 340f, 21f / 340f, Color(0xFF0284C7), Color(0xFFE2E8F0), Color.White, matrix.titikB, MatrixNodeKey.BAKAT),
        OctagramNode(302f / 340f, 170f / 340f, 21f / 340f, Color(0xFF4F46E5), Color(0xFFE2E8F0), Color.White, matrix.titikC, MatrixNodeKey.TUJUAN),
        OctagramNode(170f / 340f, 302f / 340f, 20f / 340f, Color(0xFFD97706), Color(0xFFE2E8F0), Color.White, matrix.titikD, MatrixNodeKey.RELASI),
        OctagramNode(170f / 340f, 170f / 340f, 26f / 340f, BkColors.AmberAccent, Color.White, BkColors.DeepSpace, matrix.titikTengah, MatrixNodeKey.INTI)
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .widthIn(max = 330.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .testTag("matrix_2d_canvas")
                .pointerInput(nodes) {
                    detectTapGestures { offset ->
                        val s = minOf(size.width, size.height).toFloat()
                        val tapped = nodes.lastOrNull { n ->
                            val cx = n.xNorm * s
                            val cy = n.yNorm * s
                            val r = (n.radiusNorm * s).coerceAtLeast(32f)
                            hypot(offset.x - cx, offset.y - cy) <= r * 1.45f
                        }
                        if (tapped != null) onSelectNode(tapped.targetKey)
                    }
                }
        ) {
            val s = minOf(size.width, size.height)
            fun pt(nx: Float, ny: Float) = Offset(nx * s, ny * s)

            // Outer dashed circle
            drawCircle(
                color = Color(0xFF334155),
                radius = (132f / 340f) * s,
                center = pt(0.5f, 0.5f),
                style = Stroke(
                    width = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                )
            )

            // Diamond
            val diamond = Path().apply {
                val p0 = pt(0.5f, 38f / 340f)
                moveTo(p0.x, p0.y)
                lineTo(pt(302f / 340f, 0.5f).x, pt(302f / 340f, 0.5f).y)
                lineTo(pt(0.5f, 302f / 340f).x, pt(0.5f, 302f / 340f).y)
                lineTo(pt(38f / 340f, 0.5f).x, pt(38f / 340f, 0.5f).y)
                close()
            }
            drawPath(
                diamond,
                brush = Brush.linearGradient(
                    listOf(BkColors.IndigoAccent.copy(alpha = 0.22f), BkColors.AmberAccent.copy(alpha = 0.14f))
                )
            )
            drawPath(diamond, color = BkColors.IndigoAccent, style = Stroke(width = 3f))

            // Square
            val square = Path().apply {
                val p0 = pt(77f / 340f, 77f / 340f)
                moveTo(p0.x, p0.y)
                lineTo(pt(263f / 340f, 77f / 340f).x, pt(263f / 340f, 77f / 340f).y)
                lineTo(pt(263f / 340f, 263f / 340f).x, pt(263f / 340f, 263f / 340f).y)
                lineTo(pt(77f / 340f, 263f / 340f).x, pt(77f / 340f, 263f / 340f).y)
                close()
            }
            drawPath(
                square,
                brush = Brush.linearGradient(
                    listOf(BkColors.TealAccent.copy(alpha = 0.20f), BkColors.SkyAccent.copy(alpha = 0.14f))
                )
            )
            drawPath(square, color = BkColors.CyanAccent, style = Stroke(width = 3f))

            // Axes
            drawLine(Color(0xFF475569), pt(38f / 340f, 0.5f), pt(302f / 340f, 0.5f), strokeWidth = 2.2f)
            drawLine(Color(0xFF475569), pt(0.5f, 38f / 340f), pt(0.5f, 302f / 340f), strokeWidth = 2.2f)
            drawLine(Color(0xFF334155), pt(77f / 340f, 77f / 340f), pt(263f / 340f, 263f / 340f), strokeWidth = 1.8f)
            drawLine(Color(0xFF334155), pt(263f / 340f, 77f / 340f), pt(77f / 340f, 263f / 340f), strokeWidth = 1.8f)

            // Axis caption labels
            val topLbl = textMeasurer.measure(
                "B · BAKAT ALAMI",
                TextStyle(fontFamily = IbmPlexMonoFont, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = BkColors.SkyLight)
            )
            drawText(topLbl, topLeft = Offset(s * 0.5f - topLbl.size.width / 2f, 2f))

            val botLbl = textMeasurer.measure(
                "D · FONDASI DIRI",
                TextStyle(fontFamily = IbmPlexMonoFont, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = BkColors.AmberAccent)
            )
            drawText(botLbl, topLeft = Offset(s * 0.5f - botLbl.size.width / 2f, s - botLbl.size.height - 2f))

            // Draw nodes
            nodes.forEach { n ->
                val c = pt(n.xNorm, n.yNorm)
                val r = n.radiusNorm * s
                val isSelected = n.targetKey == selectedNode

                if (isSelected) {
                    drawCircle(
                        color = BkColors.AmberAccent.copy(alpha = 0.25f),
                        radius = r * 1.45f,
                        center = c
                    )
                }
                drawCircle(color = n.fill, radius = r, center = c)
                drawCircle(
                    color = if (isSelected) BkColors.AmberLight else n.stroke,
                    radius = r,
                    center = c,
                    style = Stroke(width = if (isSelected) 4.5f else 2.6f)
                )

                val valLayout = textMeasurer.measure(
                    text = n.value.toString(),
                    style = TextStyle(
                        fontFamily = ChakraPetchFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (n.radiusNorm > 0.06f) 14.sp else 11.sp,
                        color = n.textColor
                    )
                )
                drawText(
                    valLayout,
                    topLeft = Offset(c.x - valLayout.size.width / 2f, c.y - valLayout.size.height / 2f)
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            LegendItem("A", "Pribadi", BkColors.TealLight)
            LegendItem("B", "Bakat", BkColors.SkyLight)
            LegendItem("C", "Tugas Belajar", BkColors.IndigoLight)
            LegendItem("Tengah", "Inti Hati", BkColors.AmberAccent)
            LegendItem("Hijau", "Harmoni Sosial", BkColors.EmeraldLight)
        }
    }
}

@Composable
private fun LegendItem(code: String, label: String, color: Color) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold)) {
                append(code)
            }
            append(" $label")
        },
        style = MaterialTheme.typography.bodySmall,
        color = BkColors.TextSecondary
    )
}
