/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.showcase

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val Ink = Color(0xFF202D26)
internal val Paper = Color(0xFFF7F7F1)
internal val Muted = Color(0xFF56655B)
internal val Rule = Color(0xFFD8DED4)
internal val Acid = Color(0xFFE2F99D)
internal val Round = RoundedCornerShape(16.dp)

@Composable
internal fun StudioHeader() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Canvas(Modifier.size(38.dp).background(Ink, RoundedCornerShape(12.dp)).padding(5.dp)) {
            rotate(-36f) {
                drawOval(Acid, Offset(0f, size.height * .28f), Size(size.width, size.height * .44f),
                    style = Stroke(1.8.dp.toPx()))
                drawCircle(Acid, 3.dp.toPx(), Offset(size.width * .77f, size.height * .31f))
            }
        }
        Text("Lytorbit", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
        Box(Modifier.height(18.dp).width(1.dp).background(Rule))
        Text("Sample studio", color = Muted, fontSize = 14.sp)
    }
}

@Composable
internal fun Caption(value: String, color: Color = Muted) {
    Text(value, fontSize = 11.sp, letterSpacing = 1.sp, fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium, color = color)
}

@Composable
internal fun Choices(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().selectableGroup().background(Color.White, Round).border(1.dp, Rule, Round).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        labels.forEachIndexed { index, label ->
            val active = index == selected
            Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                .background(if (active) Ink else Color.Transparent)
                .selectable(active, role = Role.Tab) { onSelect(index) }
                .heightIn(min = 42.dp).padding(horizontal = 3.dp),
                contentAlignment = Alignment.Center) {
                Text(label, color = if (active) Color.White else Ink, fontSize = 13.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

@Composable
internal fun StageBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
        val step = 24.dp.toPx()
        var x = step / 2
        while (x < size.width) {
            var y = step / 2
            while (y < size.height) {
                drawCircle(Color.White.copy(alpha = .13f), 0.85.dp.toPx(), Offset(x, y))
                y += step
            }
            x += step
        }
        val width = size.width * .80f
        val height = size.height * .18f
        drawOval(Acid.copy(alpha = .30f), Offset((size.width - width) / 2, size.height * .74f),
            Size(width, height), style = Stroke(1.dp.toPx()))
    }
}
