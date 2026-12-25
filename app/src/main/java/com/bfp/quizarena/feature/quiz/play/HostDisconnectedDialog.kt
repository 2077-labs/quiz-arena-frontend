package com.bfp.quizarena.feature.quiz.play

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import android.os.SystemClock

@Composable
fun HostDisconnectedDialog(
    closesAt: Long,
    onLeaveRoom: () -> Unit
) {
    val startElapsedMillis = remember(closesAt) {
        SystemClock.elapsedRealtime()
    }

    val initialRemainingMillis = remember(closesAt) {
        (closesAt - System.currentTimeMillis()).coerceAtLeast(0L)
    }

    var elapsedNowMillis by remember(closesAt) {
        mutableStateOf(startElapsedMillis)
    }

    LaunchedEffect(closesAt) {
        while (elapsedNowMillis - startElapsedMillis < initialRemainingMillis) {
            elapsedNowMillis = SystemClock.elapsedRealtime()
            delay(250L)
        }
    }

    val elapsedMillis = (elapsedNowMillis - startElapsedMillis)
        .coerceAtLeast(0L)

    val remainingMillis = (initialRemainingMillis - elapsedMillis)
        .coerceAtLeast(0L)

    val remainingSeconds = (remainingMillis / 1000L).toInt()

    val progress = if (initialRemainingMillis > 0L) {
        (remainingMillis.toFloat() / initialRemainingMillis.toFloat())
            .coerceIn(0f, 1f)
    } else {
        0f
    }

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeText = "%02d:%02d".format(minutes, seconds)

    Dialog(
        onDismissRequest = {}
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF40109F)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = "Host utracił połączenie",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Box(
                    modifier = Modifier.size(190.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val strokeWidth = 12.dp.toPx()

                        drawArc(
                            color = Color(0xFF7554B5),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(
                                width = strokeWidth,
                                cap = StrokeCap.Round
                            )
                        )

                        drawArc(
                            color = Color(0xFFFFD54F),
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(
                                width = strokeWidth,
                                cap = StrokeCap.Round
                            )
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = timeText,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = androidx.compose.material3.MaterialTheme.typography.headlineLarge
                        )

                        Text(
                            text = "pozostało",
                            color = Color(0xFFE5D5FF)
                        )
                    }
                }

                Text(
                    text = "Czekamy, aż host ponownie się połączy.",
                    color = Color.White
                )

                Button(
                    onClick = onLeaveRoom,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFD54F),
                        contentColor = Color(0xFF40109F)
                    )
                ) {
                    Text(
                        text = "Opuść pokój",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
