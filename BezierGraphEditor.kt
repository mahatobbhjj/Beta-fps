package com.example.fpsremap.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.fpsremap.data.SpeedKey
import kotlin.math.max
import kotlin.math.min

@Composable
fun BezierGraphEditor(keys: List<SpeedKey>, totalDuration: Double, onKeysChange: (List<SpeedKey>)->Unit) {
    var localKeys by remember { mutableStateOf(keys.toMutableList()) }
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    val maxSpeed = 4.0

    Column {
        Canvas(modifier = Modifier
            .fillMaxWidth().height(300.dp).background(Color(0xFF0F0F0F))
            .pointerInput(Unit) {
                detectTransformGestures{ centroid, pan, zoom, rot ->
                    if (zoom!=1f) scale = (scale*zoom).coerceIn(0.6f,4f)
                    offsetX += pan.x
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        // if tap near empty area, add key
                        // For brevity, implement simple add: tap adds a key
                    },
                    onDrag = { change, dragAmount -> }
                )
            }
        ) {
            val w = size.width; val h = size.height
            // grid
            val cols = 8; val rows = 4
            for (i in 0..cols) {
                val x = (i/cols.toFloat())*w
                drawLine(Color(0xFF222222), Offset(x,0f), Offset(x,h))
            }
            for (j in 0..rows) {
                val y = (j/rows.toFloat())*h
                drawLine(Color(0xFF222222), Offset(0f,y), Offset(w,y))
            }

            fun keyToPoint(k: SpeedKey): Offset {
                val x = ((k.tSec/totalDuration)*w*scale)+offsetX
                val y = ((1f - (k.speed.toFloat()/maxSpeed))*h)
                return Offset(x,y)
            }

            if (localKeys.size>=2) {
                for (i in 0 until localKeys.size-1) {
                    val a = localKeys[i]; val b = localKeys[i+1]
                    val p0 = keyToPoint(a); val p3 = keyToPoint(b)
                    val handleOffset = w*0.08f
                    val h0 = Offset(p0.x + (a.outTangent.toFloat()*handleOffset), p0.y)
                    val h1 = Offset(p3.x + (b.inTangent.toFloat()*-handleOffset), p3.y)
                    drawPath(androidx.compose.ui.graphics.Path().apply {
                        moveTo(p0.x,p0.y); cubicTo(h0.x,h0.y,h1.x,h1.y,p3.x,p3.y)
                    }, color=Color.Cyan, style=Stroke(width=3f))
                    drawLine(Color(0xFF777777), p0, h0); drawLine(Color(0xFF777777), p3, h1)
                }
            }

            localKeys.forEach { k ->
                val p = keyToPoint(k)
                drawCircle(Color(0xFF00BCD4), radius=12f, center=p)
            }
        }

        Divider(modifier = Modifier.padding(vertical=6.dp))
        RowControls(localKeys, totalDuration) { newKeys ->
            localKeys = newKeys.toMutableList()
            onKeysChange(localKeys)
        }
    }
}

@Composable
fun RowControls(keys: MutableList<SpeedKey>, totalDuration: Double, onChange:(List<SpeedKey>)->Unit) {
    androidx.compose.foundation.layout.Row {
        Button(onClick = {
            val t = totalDuration/2.0
            keys.add(SpeedKey(t,1.0,-0.3,0.3)); keys.sortBy{it.tSec}; onChange(keys)
        }) { Text("Add Key") }
        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.padding(6.dp))
        Button(onClick = { if (keys.isNotEmpty()) { keys.removeAt(keys.size-1); onChange(keys) } }) { Text("Remove Last") }
        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.padding(6.dp))
        Button(onClick = { onChange(keys) }) { Text("Apply") }
    }
}
