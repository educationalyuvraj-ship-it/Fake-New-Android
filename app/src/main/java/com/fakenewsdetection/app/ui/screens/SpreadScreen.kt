package com.fakenewsdetection.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakenewsdetection.app.model.AppContent
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class SimNode(
    val xFrac: Float,
    val yFrac: Float,
    val status: Int // 0 = clean, 1 = infected, 2 = blocked by AI
)

@Composable
fun SpreadScreen(isHindi: Boolean)
{
    val crimson = Color(0xFFF43F5E)
    val emerald = Color(0xFF10B981)
    val indigo = Color(0xFF6366F1)

    var isRunning by remember { mutableStateOf(false) }
    var aiShield by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(3f) }
    var minutes by remember { mutableIntStateOf(0) }

    val nodes = remember { mutableStateListOf<SimNode>() }

    fun resetGraph()
    {
        isRunning = false
        minutes = 0
        nodes.clear()
        nodes.add(SimNode(0.10f, 0.50f, 1))
        val rng = Random(42)
        for (i in 1..38)
        {
            val col = i / 39f
            val x = (0.16f + col * 0.78f).coerceIn(0.14f, 0.94f)
            val spread = 0.40f * (0.25f + col * 0.75f)
            val y = (0.50f + (rng.nextFloat() * 2f - 1f) * spread).coerceIn(0.10f, 0.90f)
            nodes.add(SimNode(x, y, 0))
        }
    }

    LaunchedEffect(Unit)
    {
        if (nodes.isEmpty())
        {
            resetGraph()
        }
    }

    LaunchedEffect(isRunning, speed, aiShield)
    {
        while (isRunning)
        {
            delay((620L - (speed.toLong() * 100L)).coerceAtLeast(140L))
            minutes += 1
            val currentInfected = nodes.count { it.status == 1 }
            val stepCount = (currentInfected * 0.6f).toInt().coerceAtLeast(1)
            var updated = 0

            for (i in nodes.indices)
            {
                if (nodes[i].status == 0 && updated < stepCount)
                {
                    val nextStatus = if (aiShield && Random.nextFloat() < 0.72f) 2 else 1
                    nodes[i] = nodes[i].copy(status = nextStatus)
                    updated++
                }
            }

            if (nodes.none { it.status == 0 } || minutes >= 30)
            {
                isRunning = false
            }
        }
    }

    val infectedCount = nodes.count { it.status == 1 }
    val blockedCount = nodes.count { it.status == 2 }
    val stage = when
    {
        infectedCount > 15 -> if (isHindi) "लाखों देखते हैं" else "Many See It"
        infectedCount > 4 -> if (isHindi) "तेज़ प्रसार" else "Rapid Spread"
        else -> if (isHindi) "एक शेयर" else "Single Share"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp))
                {
                    Text(
                        text = if (isHindi) "फेक न्यूज़ कैसे फैलती है?" else "How Does Fake News Spread?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (isHindi)
                        {
                            "एक शेयर → तेज़ प्रसार → लाखों लोग देखते हैं। एआई रोकथाम चालू करके अंतर देखें।"
                        }
                        else
                        {
                            "Single Share → Rapid Spread → Many See It. Toggle AI Early Detection to intercept viral hoaxes."
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Live Telemetry Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TelemetryBox(Modifier.weight(1f), if (isHindi) "चरण" else "Stage", stage, crimson)
                        TelemetryBox(Modifier.weight(1f), if (isHindi) "पहुंच" else "Reached", "${if (infectedCount == 1) 1 else infectedCount * 240}", Color(0xFFF59E0B))
                        TelemetryBox(Modifier.weight(1f), if (isHindi) "एआई रोक" else "Blocked", "${blockedCount * 240}", emerald)
                    }

                    // Viral Funnel Canvas
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0B0826)),
                        border = BorderStroke(1.dp, indigo.copy(alpha = 0.35f))
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .padding(8.dp)
                        ) {
                            val w = size.width
                            val h = size.height

                            val funnel = Path().apply {
                                moveTo(w * 0.08f, h * 0.50f)
                                lineTo(w * 0.94f, h * 0.08f)
                                lineTo(w * 0.94f, h * 0.92f)
                                close()
                            }
                            drawPath(funnel, color = crimson.copy(alpha = 0.28f), style = Stroke(width = 2.dp.toPx()))

                            for (i in 0 until nodes.size - 1)
                            {
                                val a = nodes[i]
                                val b = nodes[i + 1]
                                val lineCol = when
                                {
                                    a.status == 1 && b.status == 1 -> crimson.copy(alpha = 0.45f)
                                    b.status == 2 -> emerald.copy(alpha = 0.35f)
                                    else -> indigo.copy(alpha = 0.18f)
                                }
                                drawLine(
                                    color = lineCol,
                                    start = Offset(a.xFrac * w, a.yFrac * h),
                                    end = Offset(b.xFrac * w, b.yFrac * h),
                                    strokeWidth = 1.5.dp.toPx()
                                )
                            }

                            nodes.forEach { n ->
                                val col = when (n.status)
                                {
                                    1 -> crimson
                                    2 -> emerald
                                    else -> indigo.copy(alpha = 0.5f)
                                }
                                drawCircle(
                                    color = col,
                                    radius = if (n.xFrac < 0.12f) 7.dp.toPx() else 5.dp.toPx(),
                                    center = Offset(n.xFrac * w, n.yFrac * h)
                                )
                            }
                        }
                    }

                    // Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isHindi) "एआई प्रारंभिक रोकथाम" else "AI Early Detection",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Switch(checked = aiShield, onCheckedChange = { aiShield = it })
                    }

                    Column {
                        Text(
                            text = (if (isHindi) "फॉरवर्ड गति: " else "Forwarding Rate: ") + "${speed.toInt()}x",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Slider(value = speed, onValueChange = { speed = it }, valueRange = 1f..5f, steps = 3)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp))
                    {
                        Button(
                            onClick = { isRunning = !isRunning },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = crimson)
                        ) {
                            Text(
                                text = if (isRunning)
                                {
                                    if (isHindi) "रोकें" else "Pause"
                                }
                                else
                                {
                                    if (isHindi) "प्रसार चलाएं" else "Start Simulation"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = { resetGraph() },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(text = if (isHindi) "रीसेट" else "Reset")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (isHindi) "फेक न्यूज़ क्यों खतरनाक है?" else "Why is Fake News Dangerous?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        items(AppContent.dangers) { danger ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp))
                {
                    Text(
                        text = if (isHindi) danger.titleHi else danger.titleEn,
                        fontWeight = FontWeight.Bold,
                        color = crimson,
                        fontSize = 14.sp
                    )
                    Text(
                        text = if (isHindi) danger.descHi else danger.descEn,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryBox(modifier: Modifier, label: String, value: String, color: Color)
{
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(10.dp))
        {
            Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = color)
        }
    }
}
