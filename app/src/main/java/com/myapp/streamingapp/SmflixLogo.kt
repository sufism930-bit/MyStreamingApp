package com.myapp.streamingapp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

data class SmflixLogoVariant(val id: String, val name: String, val colors: List<Color>, val glow: Color)

val smflixLogoVariants = listOf(
    SmflixLogoVariant("violet", "Obsidian Violet", listOf(Color(0xFF8B35FF), Color(0xFFE64ACB), Color(0xFFFF9CEB)), Color(0xFF9B35FF)),
    SmflixLogoVariant("magenta", "Neon Magenta", listOf(Color(0xFFFF287A), Color(0xFFFF4BCB), Color(0xFFFFA1C8)), Color(0xFFFF287A)),
    SmflixLogoVariant("arctic", "Arctic Blue", listOf(Color(0xFF167BFF), Color(0xFF35D8F2), Color(0xFFB7F6FF)), Color(0xFF24BDEB)),
    SmflixLogoVariant("emerald", "Emerald Pulse", listOf(Color(0xFF008F72), Color(0xFF32D69A), Color(0xFFB5FFE1)), Color(0xFF18B981)),
    SmflixLogoVariant("solar", "Solar Gold", listOf(Color(0xFFB65B12), Color(0xFFFFB52E), Color(0xFFFFE7A0)), Color(0xFFFFB52E))
)

@Composable
fun SmflixLogoMark(variantId: String, modifier: Modifier = Modifier, iconSize: Dp = 34.dp) {
    val variant = smflixLogoVariants.firstOrNull { it.id == variantId } ?: smflixLogoVariants.first()
    Canvas(modifier.size(iconSize)) {
        val canvasSize = this.size
        val ribbon = Path().apply {
            moveTo(canvasSize.width * 0.76f, canvasSize.height * 0.22f)
            cubicTo(canvasSize.width * 0.62f, canvasSize.height * 0.08f, canvasSize.width * 0.34f, canvasSize.height * 0.12f, canvasSize.width * 0.24f, canvasSize.height * 0.28f)
            cubicTo(canvasSize.width * 0.12f, canvasSize.height * 0.46f, canvasSize.width * 0.34f, canvasSize.height * 0.51f, canvasSize.width * 0.49f, canvasSize.height * 0.57f)
            cubicTo(canvasSize.width * 0.70f, canvasSize.height * 0.65f, canvasSize.width * 0.79f, canvasSize.height * 0.76f, canvasSize.width * 0.65f, canvasSize.height * 0.87f)
            cubicTo(canvasSize.width * 0.51f, canvasSize.height * 0.98f, canvasSize.width * 0.31f, canvasSize.height * 0.91f, canvasSize.width * 0.22f, canvasSize.height * 0.81f)
        }
        drawPath(ribbon, Color(0xFF09040F), style = Stroke(width = canvasSize.width * 0.22f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(ribbon, Brush.linearGradient(variant.colors), style = Stroke(width = canvasSize.width * 0.16f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(ribbon, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.75f), variant.colors.last().copy(alpha = 0.15f))), style = Stroke(width = canvasSize.width * 0.025f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun SmflixLogoPicker(selectedId: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)) {
        Text("CHOOSE YOUR APP LOGO", color = Color(0xFFA1A1AA), fontSize = 9.sp, fontWeight = FontWeight.Bold)
        smflixLogoVariants.forEach { variant ->
            val selected = selectedId == variant.id
            Surface(
                color = if (selected) variant.glow.copy(alpha = 0.13f) else Color(0xFF0D0D12),
                shape = RoundedCornerShape(15.dp),
                border = androidx.compose.foundation.BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) variant.glow else Color.White.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth().clickable { onSelect(variant.id) }
            ) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFF050507)), contentAlignment = Alignment.Center) {
                        SmflixLogoMark(variant.id, iconSize = 39.dp)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(variant.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("SMflix ribbon · " + variant.id.uppercase(), color = Color(0xFFA1A1AA), fontSize = 9.sp)
                    }
                    if (selected) Text("✓ ACTIVE", color = variant.glow, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text("Your choice is saved automatically and updates the in-app brand mark.", color = Color(0xFFA1A1AA), fontSize = 10.sp)
    }
}
