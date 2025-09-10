package com.example.geoattend

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp

@Composable
fun SwipeToCheckButton(
    buttonText: String,
    onSwiped: () -> Unit
) {
    var dragOffset by remember { mutableStateOf(0f) }
    val maxOffset = 250f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(Color.LightGray)
            .pointerInput(Unit) {
                detectHorizontalDragGestures { _, dragAmount ->
                    dragOffset = (dragOffset + dragAmount).coerceIn(0f, maxOffset)
                    if (dragOffset >= maxOffset) {
                        dragOffset = 0f
                        onSwiped()
                    }
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = buttonText,
            modifier = Modifier.align(Alignment.Center),
            color = Color.Black
        )

        Box(
            modifier = Modifier
                .offset(x = dragOffset.dp)
                .size(60.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(Color.DarkGray),
            contentAlignment = Alignment.Center
        ) {
            Text("➤", color = Color.White)
        }
    }
}
