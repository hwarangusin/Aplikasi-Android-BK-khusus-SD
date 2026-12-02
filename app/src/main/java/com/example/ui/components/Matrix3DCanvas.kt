package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DestinyMatrixData
import com.example.model.MatrixNodeKey
import com.example.ui.theme.BkColors
import com.example.ui.theme.ChakraPetchFont
import com.example.ui.theme.IbmPlexMonoFont
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private enum class LayerGroup { CORE, DIAMOND, SQUARE, INNER }

private data class MatrixNode3D(
    val id: String,
    val targetKey: MatrixNodeKey,
    val shortCode: String,
    val x: Float,
    val y: Float,
    val z: Float,
    val layerGroup: LayerGroup,
    val radiusScale: Float,
    val color: Color,
    val badgeBg: Color,
    val value: Int
)

private data class ProjectedNode(
    val node: MatrixNode3D,
    val screenX: Float,
    val screenY: Float,
    val depthZ: Float,
    val scale: Float,
    val radiusPx: Float
)

private data class Vec3(val x: Float, val y: Float, val z: Float)

private fun rotate3D(p: Vec3, yaw: Float, pitch: Float): Vec3 {
    val cy = cos(yaw)
    val sy = sin(yaw)
    val x1 = p.x * cy - p.z * sy
    val z1 = p.x * sy + p.z * cy

    val cp = cos(pitch)
    val sp = sin(pitch)
    val y2 = p.y * cp - z1 * sp
    val z2 = p.y * sp + z1 * cp
    return Vec3(x1, y2, z2)
}

private fun project3D(
    p: Vec3,
    centerX: Float,
    centerY: Float,
    unitPx: Float,
    cameraDist: Float = 6.2f
): Pair<Offset, Float> {
    val denom = (cameraDist - p.z).coerceAtLeast(1.2f)
    val persp = cameraDist / denom
    val sx = centerX + p.x * unitPx * persp
    val sy = centerY - p.y * unitPx * persp
    return Offset(sx, sy) to persp
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Matrix3DCanvas(
    matrix: DestinyMatrixData,
    selectedNode: MatrixNodeKey,
    onSelectNode: (MatrixNodeKey) -> Unit,
    onSwitchTo2D: () -> Unit,
    modifier: Modifier = Modifier
) {
    var autoRotate by remember { mutableStateOf(true) }
    var exploded by remember { mutableStateOf(false) }
    var userYaw by remember { mutableFloatStateOf(0.28f) }
    var userPitch by remember { mutableFloatStateOf(-0.22f) }
    var hitTargets by remember { mutableStateOf<List<ProjectedNode>>(emptyList()) }

    val explodedProgress by animateFloatAsState(
        targetValue = if (exploded) 1f else 0f,
        animationSpec = tween(durationMillis = 420),
        label = "exploded_z"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "holo_orbit")
    val autoOrbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing)
        ),
        label = "auto_yaw"
    )
    val floatPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing)
        ),
        label = "float_pulse"
    )

    val effectiveYaw = userYaw + if (autoRotate) autoOrbitAngle else 0f
    val textMeasurer = rememberTextMeasurer()

    val nodes = remember(matrix) {
        listOf(
            MatrixNode3D("inti", MatrixNodeKey.INTI, "INTI", 0f, 0f, 0f, LayerGroup.CORE, 1.38f, BkColors.AmberAccent, Color(0xFF451A03), matrix.titikTengah),
            MatrixNode3D("titikA", MatrixNodeKey.KEPRIBADIAN, "A · PRIBADI", -2.15f, 0f, 0f, LayerGroup.DIAMOND, 1.05f, BkColors.TealAccent, Color(0xFF042F2E), matrix.titikA),
            MatrixNode3D("titikB", MatrixNodeKey.BAKAT, "B · BAKAT", 0f, 2.15f, 0f, LayerGroup.DIAMOND, 1.05f, BkColors.SkyAccent, Color(0xFF082F49), matrix.titikB),
            MatrixNode3D("titikC", MatrixNodeKey.TUJUAN, "C · TUGAS", 2.15f, 0f, 0f, LayerGroup.DIAMOND, 1.05f, BkColors.IndigoAccent, Color(0xFF1E1B4B), matrix.titikC),
            MatrixNode3D("titikD", MatrixNodeKey.RELASI, "D · FONDASI", 0f, -2.15f, 0f, LayerGroup.DIAMOND, 1.0f, Color(0xFFD97706), Color(0xFF451A03), matrix.titikD),
            MatrixNode3D("titikRelasi", MatrixNodeKey.RELASI, "RELASI", 1.08f, 0f, 0.22f, LayerGroup.INNER, 0.80f, BkColors.EmeraldAccent, Color(0xFF022C22), matrix.titikRelasi),
            MatrixNode3D("dalamKiri", MatrixNodeKey.RELASI, "HARMONI", -1.08f, 0f, 0.22f, LayerGroup.INNER, 0.78f, BkColors.EmeraldAccent, Color(0xFF022C22), matrix.dalamKiri),
            MatrixNode3D("sudutTL", MatrixNodeKey.RELASI, "TL", -1.52f, 1.52f, 0f, LayerGroup.SQUARE, 0.72f, BkColors.CyanAccent, Color(0xFF083344), matrix.sudutTL),
            MatrixNode3D("sudutTR", MatrixNodeKey.RELASI, "TR", 1.52f, 1.52f, 0f, LayerGroup.SQUARE, 0.72f, BkColors.CyanAccent, Color(0xFF083344), matrix.sudutTR),
            MatrixNode3D("sudutBR", MatrixNodeKey.RELASI, "BR", 1.52f, -1.52f, 0f, LayerGroup.SQUARE, 0.72f, BkColors.CyanAccent, Color(0xFF083344), matrix.sudutBR),
            MatrixNode3D("sudutBL", MatrixNodeKey.RELASI, "BL", -1.52f, -1.52f, 0f, LayerGroup.SQUARE, 0.72f, BkColors.CyanAccent, Color(0xFF083344), matrix.sudutBL)
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(370.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(BkColors.DeepSpace)
                .testTag("matrix_3d_canvas")
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            userYaw += dragAmount.x * 0.0085f
                            userPitch = (userPitch + dragAmount.y * 0.0065f).coerceIn(-1.05f, 0.95f)
                        }
                    }
                    .pointerInput(nodes, explodedProgress) {
                        detectTapGestures { tapOffset ->
                            val tapped = hitTargets
                                .sortedByDescending { it.depthZ }
                                .firstOrNull { p ->
                                    hypot(tapOffset.x - p.screenX, tapOffset.y - p.screenY) <=
                                        (p.radiusPx * 1.9f).coerceAtLeast(36f)
                                }
                            if (tapped != null) {
                                onSelectNode(tapped.node.targetKey)
                            }
                        }
                    }
            ) {
                val cx = size.width / 2f
                val cy = size.height * 0.48f
                val unitPx = (minOf(size.width, size.height) / 5.75f)
                val floatY = sin(floatPulse) * 0.06f

                fun zOffsetFor(group: LayerGroup): Float = when (group) {
                    LayerGroup.SQUARE -> -0.95f * explodedProgress
                    LayerGroup.DIAMOND -> 0.65f * explodedProgress
                    LayerGroup.INNER -> 1.15f * explodedProgress
                    LayerGroup.CORE -> 0f
                }

                // 1. Holographic pedestal ring at y = -2.42
                val pedestalPath = Path()
                val steps = 40
                for (i in 0..steps) {
                    val a = (i.toFloat() / steps) * 2f * PI.toFloat()
                    val rotated = rotate3D(Vec3(cos(a) * 2.35f, -2.42f, sin(a) * 2.35f), effectiveYaw, userPitch)
                    val (pt, _) = project3D(rotated, cx, cy, unitPx)
                    if (i == 0) pedestalPath.moveTo(pt.x, pt.y) else pedestalPath.lineTo(pt.x, pt.y)
                }
                pedestalPath.close()
                drawPath(pedestalPath, color = BkColors.CyanAccent.copy(alpha = 0.25f), style = Stroke(width = 2.5f))

                // Pedestal tick marks (24 ticks)
                for (i in 0 until 24) {
                    val a = (i.toFloat() / 24f) * 2f * PI.toFloat()
                    val rIn = 1.98f
                    val rOut = if (i % 3 == 0) 2.22f else 2.12f
                    val p1 = project3D(rotate3D(Vec3(cos(a) * rIn, -2.42f, sin(a) * rIn), effectiveYaw, userPitch), cx, cy, unitPx).first
                    val p2 = project3D(rotate3D(Vec3(cos(a) * rOut, -2.42f, sin(a) * rOut), effectiveYaw, userPitch), cx, cy, unitPx).first
                    drawLine(BkColors.CyanAccent.copy(alpha = 0.45f), p1, p2, strokeWidth = 2f)
                }

                // 2. Square Energy Conduit (cyan)
                val sqZ = zOffsetFor(LayerGroup.SQUARE)
                val sqCorners = listOf(
                    Vec3(-1.52f, 1.52f + floatY, sqZ),
                    Vec3(1.52f, 1.52f + floatY, sqZ),
                    Vec3(1.52f, -1.52f + floatY, sqZ),
                    Vec3(-1.52f, -1.52f + floatY, sqZ)
                ).map { project3D(rotate3D(it, effectiveYaw, userPitch), cx, cy, unitPx).first }
                val sqPath = Path().apply {
                    moveTo(sqCorners[0].x, sqCorners[0].y)
                    lineTo(sqCorners[1].x, sqCorners[1].y)
                    lineTo(sqCorners[2].x, sqCorners[2].y)
                    lineTo(sqCorners[3].x, sqCorners[3].y)
                    close()
                }
                drawPath(sqPath, color = BkColors.CyanAccent.copy(alpha = 0.72f), style = Stroke(width = 3f))
                drawLine(BkColors.TealLight.copy(alpha = 0.35f), sqCorners[0], sqCorners[2], strokeWidth = 2f)
                drawLine(BkColors.TealLight.copy(alpha = 0.35f), sqCorners[1], sqCorners[3], strokeWidth = 2f)

                // 3. Diamond Energy Conduit (indigo)
                val dmZ = zOffsetFor(LayerGroup.DIAMOND)
                val dmCorners = listOf(
                    Vec3(-2.15f, floatY, dmZ),
                    Vec3(0f, 2.15f + floatY, dmZ),
                    Vec3(2.15f, floatY, dmZ),
                    Vec3(0f, -2.15f + floatY, dmZ)
                ).map { project3D(rotate3D(it, effectiveYaw, userPitch), cx, cy, unitPx).first }
                val dmPath = Path().apply {
                    moveTo(dmCorners[0].x, dmCorners[0].y)
                    lineTo(dmCorners[1].x, dmCorners[1].y)
                    lineTo(dmCorners[2].x, dmCorners[2].y)
                    lineTo(dmCorners[3].x, dmCorners[3].y)
                    close()
                }
                drawPath(dmPath, color = BkColors.IndigoLight.copy(alpha = 0.85f), style = Stroke(width = 3.2f))
                drawLine(BkColors.SkyLight.copy(alpha = 0.45f), dmCorners[0], dmCorners[2], strokeWidth = 2f)
                drawLine(BkColors.SkyLight.copy(alpha = 0.45f), dmCorners[1], dmCorners[3], strokeWidth = 2f)

                // 4. Outer gyroscopic orbital ring
                val gyroPath = Path()
                for (i in 0..48) {
                    val a = (i.toFloat() / 48f) * 2f * PI.toFloat()
                    val rot = rotate3D(Vec3(cos(a) * 2.52f, sin(a) * 2.52f * cos(0.35f) + floatY, sin(a) * 2.52f * sin(0.35f)), effectiveYaw, userPitch)
                    val (pt, _) = project3D(rot, cx, cy, unitPx)
                    if (i == 0) gyroPath.moveTo(pt.x, pt.y) else gyroPath.lineTo(pt.x, pt.y)
                }
                drawPath(gyroPath, color = BkColors.CyanAccent.copy(alpha = 0.22f), style = Stroke(width = 2f))

                // 5. Project and depth-sort the 11 interactive nodes
                val projected = nodes.map { node ->
                    val world = Vec3(node.x, node.y + floatY, node.z + zOffsetFor(node.layerGroup))
                    val rotated = rotate3D(world, effectiveYaw, userPitch)
                    val (pt, persp) = project3D(rotated, cx, cy, unitPx)
                    val baseR = 13.5.dp.toPx() * node.radiusScale * persp
                    val selectedBoost = if (node.targetKey == selectedNode) 1.18f else 1.0f
                    ProjectedNode(
                        node = node,
                        screenX = pt.x,
                        screenY = pt.y,
                        depthZ = rotated.z,
                        scale = persp,
                        radiusPx = baseR * selectedBoost
                    )
                }.sortedBy { it.depthZ }

                hitTargets = projected

                // 6. Draw nodes back-to-front
                projected.forEach { p ->
                    val center = Offset(p.screenX, p.screenY)
                    val isSelected = p.node.targetKey == selectedNode

                    if (isSelected) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    BkColors.AmberAccent.copy(alpha = 0.45f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = p.radiusPx * 2.1f
                            ),
                            radius = p.radiusPx * 2.1f,
                            center = center
                        )
                        drawCircle(
                            color = BkColors.AmberLight,
                            radius = p.radiusPx * 1.35f,
                            center = center,
                            style = Stroke(width = 2.5f)
                        )
                    }

                    // Metallic equatorial collar
                    drawOval(
                        color = Color(0xFFE2E8F0).copy(alpha = 0.55f),
                        topLeft = Offset(center.x - p.radiusPx * 1.24f, center.y - p.radiusPx * 0.42f),
                        size = Size(p.radiusPx * 2.48f, p.radiusPx * 0.84f),
                        style = Stroke(width = 2f)
                    )

                    // Sphere shading gradient
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.72f),
                                p.node.color,
                                p.node.badgeBg
                            ),
                            center = Offset(center.x - p.radiusPx * 0.3f, center.y - p.radiusPx * 0.3f),
                            radius = p.radiusPx * 1.3f
                        ),
                        radius = p.radiusPx,
                        center = center
                    )

                    // Number inside sphere
                    val numLayout = textMeasurer.measure(
                        text = p.node.value.toString(),
                        style = TextStyle(
                            fontFamily = ChakraPetchFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = (11.5f * p.scale).coerceIn(9f, 16f).sp,
                            color = if (p.node.id == "inti") BkColors.DeepSpace else Color.White
                        )
                    )
                    drawText(
                        textLayoutResult = numLayout,
                        topLeft = Offset(
                            center.x - numLayout.size.width / 2f,
                            center.y - numLayout.size.height / 2f
                        )
                    )

                    // Floating tactical badge above primary nodes (or selected nodes)
                    if (p.node.layerGroup != LayerGroup.SQUARE || isSelected) {
                        val labelStr = "${p.node.shortCode} #${p.node.value}"
                        val badgeLayout = textMeasurer.measure(
                            text = labelStr,
                            style = TextStyle(
                                fontFamily = IbmPlexMonoFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = (8.5f * p.scale).coerceIn(7.5f, 10.5f).sp,
                                color = Color.White
                            )
                        )
                        val padX = 6.dp.toPx()
                        val padY = 2.5.dp.toPx()
                        val pillW = badgeLayout.size.width + padX * 2f
                        val pillH = badgeLayout.size.height + padY * 2f
                        val pillLeft = center.x - pillW / 2f
                        val pillTop = center.y - p.radiusPx - pillH - 5.dp.toPx()

                        drawRoundRect(
                            color = p.node.badgeBg.copy(alpha = 0.9f),
                            topLeft = Offset(pillLeft, pillTop),
                            size = Size(pillW, pillH),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                        drawRoundRect(
                            color = if (isSelected) BkColors.AmberAccent else p.node.color.copy(alpha = 0.85f),
                            topLeft = Offset(pillLeft, pillTop),
                            size = Size(pillW, pillH),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                            style = Stroke(width = 1.5f)
                        )
                        drawText(
                            textLayoutResult = badgeLayout,
                            topLeft = Offset(pillLeft + padX, pillTop + padY)
                        )
                    }
                }
            }

            // Top-Left HUD Readout
            Surface(
                color = BkColors.PanelBg.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, BkColors.BorderCyan),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "INTI #${matrix.titikTengah}",
                        style = MaterialTheme.typography.labelMedium,
                        color = BkColors.AmberAccent
                    )
                    Text(
                        text = "· Seret putar · Ketuk simpul",
                        style = MaterialTheme.typography.labelSmall,
                        color = BkColors.TextSecondary
                    )
                }
            }

            // Top-Right Switch to 2D Button
            Surface(
                onClick = onSwitchTo2D,
                color = BkColors.PanelBg.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, BkColors.BorderCyan),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .testTag("switch_to_2d_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.GridView,
                        contentDescription = null,
                        tint = BkColors.CyanAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Diagram 2D",
                        style = MaterialTheme.typography.labelSmall,
                        color = BkColors.TextPrimary
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Bottom 3D Interactive Controls
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            FilterChip(
                selected = autoRotate,
                onClick = { autoRotate = !autoRotate },
                label = { Text(if (autoRotate) "Rotasi Aktif" else "Rotasi Jeda") },
                leadingIcon = {
                    Icon(Icons.Filled.Autorenew, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BkColors.CyanAccent.copy(alpha = 0.2f),
                    selectedLabelColor = BkColors.TextPrimary,
                    selectedLeadingIconColor = BkColors.CyanAccent
                ),
                modifier = Modifier.testTag("toggle_autorotate_chip")
            )
            FilterChip(
                selected = exploded,
                onClick = { exploded = !exploded },
                label = { Text(if (exploded) "Lapisan Terurai" else "Urai Lapisan") },
                leadingIcon = {
                    Icon(Icons.Filled.Layers, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BkColors.AmberAccent.copy(alpha = 0.22f),
                    selectedLabelColor = BkColors.AmberLight,
                    selectedLeadingIconColor = BkColors.AmberAccent
                ),
                modifier = Modifier.testTag("toggle_exploded_chip")
            )
            FilterChip(
                selected = false,
                onClick = {
                    userYaw = 0.28f
                    userPitch = -0.22f
                },
                label = { Text("Reset Kamera") },
                leadingIcon = {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                modifier = Modifier.testTag("reset_camera_chip")
            )
        }
    }
}
