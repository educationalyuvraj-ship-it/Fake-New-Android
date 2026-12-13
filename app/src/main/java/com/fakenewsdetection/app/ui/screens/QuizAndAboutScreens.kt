package com.fakenewsdetection.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakenewsdetection.app.model.AppContent

@Composable
fun QuizScreen(isHindi: Boolean)
{
    val crimson = Color(0xFFF43F5E)
    val emerald = Color(0xFF10B981)
    val indigo = Color(0xFF6366F1)

    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var answered by remember { mutableStateOf(false) }
    var choseFake by remember { mutableStateOf(false) }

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
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp))
                {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "फेक न्यूज़ पहचानें" else "Spot the Fake Challenge",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = (if (isHindi) "स्कोर: " else "Score: ") + "$score / ${AppContent.quizItems.size}",
                            fontWeight = FontWeight.ExtraBold,
                            color = emerald,
                            fontSize = 13.sp
                        )
                    }

                    if (index >= AppContent.quizItems.size)
                    {
                        val pct = (score * 100) / AppContent.quizItems.size
                        Text(
                            text = "$pct% " + if (isHindi) "सटीकता!" else "Accuracy!",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = emerald
                        )
                        Text(
                            text = if (isHindi)
                            {
                                "आपने ${AppContent.quizItems.size} में से $score सही पहचाने।"
                            }
                            else
                            {
                                "You identified $score out of ${AppContent.quizItems.size} items correctly."
                            },
                            fontSize = 14.sp
                        )
                        Button(
                            onClick = {
                                index = 0
                                score = 0
                                answered = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = crimson)
                        ) {
                            Text(text = if (isHindi) "फिर से खेलें" else "Play Again", fontWeight = FontWeight.Bold)
                        }
                    }
                    else
                    {
                        val item = AppContent.quizItems[index]
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = indigo.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "${item.platform} • ${index + 1}/${AppContent.quizItems.size}",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = indigo
                            )
                        }

                        Text(
                            text = if (isHindi) item.textHi else item.textEn,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 22.sp
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp))
                        {
                            Button(
                                onClick = {
                                    if (!answered)
                                    {
                                        answered = true
                                        choseFake = false
                                        if (!item.isFake) score++
                                    }
                                },
                                enabled = !answered,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = emerald)
                            ) {
                                Text(text = if (isHindi) "असली" else "Real News", fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    if (!answered)
                                    {
                                        answered = true
                                        choseFake = true
                                        if (item.isFake) score++
                                    }
                                },
                                enabled = !answered,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = crimson)
                            ) {
                                Text(text = if (isHindi) "फेक" else "Fake News", fontWeight = FontWeight.Bold)
                            }
                        }

                        if (answered)
                        {
                            val correct = choseFake == item.isFake
                            val boxColor = if (correct) emerald else crimson
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = boxColor.copy(alpha = 0.12f)),
                                border = BorderStroke(1.dp, boxColor.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp))
                                {
                                    Text(
                                        text = if (correct)
                                        {
                                            if (isHindi) "सही जवाब!" else "Correct!"
                                        }
                                        else
                                        {
                                            if (isHindi) "गलत जवाब!" else "Not quite!"
                                        },
                                        fontWeight = FontWeight.ExtraBold,
                                        color = boxColor
                                    )
                                    Text(
                                        text = if (isHindi) item.explainHi else item.explainEn,
                                        fontSize = 13.sp
                                    )
                                    Button(
                                        onClick = {
                                            index++
                                            answered = false
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = indigo)
                                    ) {
                                        Text(text = if (isHindi) "अगला प्रश्न →" else "Next Question →")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AboutScreen(isHindi: Boolean)
{
    val emerald = Color(0xFF10B981)
    val indigo = Color(0xFF6366F1)
    val checkedMap = remember { mutableStateMapOf<String, Boolean>() }

    val doneCount = AppContent.checklist.count { checkedMap[it.id] == true }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, indigo.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp))
                {
                    Text(
                        text = "B.Tech CSE • Use of AI to Detect Fake News",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = indigo
                    )
                    Text(
                        text = if (isHindi) "फेक न्यूज़ डिटेक्शन" else "Fake News Detection",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Presented by: Shweta Yadav & Shruti Giri",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = if (isHindi)
                        {
                            "फेक न्यूज़ वह गलत जानकारी है जिसे असली समाचार की तरह प्रस्तुत किया जाता है। यह ऐप दिखाता है कि AI, ML और NLP कैसे भ्रामक खबरों की पहचान करते हैं।"
                        }
                        else
                        {
                            "Fake news is false information presented as real news. This Android app demonstrates how AI, Machine Learning, and NLP help detect misinformation quickly and responsibly."
                        },
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(AppContent.conclusions) { item ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp))
                {
                    Text(
                        text = if (isHindi) item.titleHi else item.titleEn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = if (isHindi) item.descHi else item.descEn,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp))
                {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "शेयर करने से पहले जांचें" else "Check Before You Share",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "$doneCount / ${AppContent.checklist.size}",
                            fontWeight = FontWeight.ExtraBold,
                            color = emerald,
                            fontSize = 12.sp
                        )
                    }

                    LinearProgressIndicator(
                        progress = { doneCount.toFloat() / AppContent.checklist.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = emerald
                    )

                    AppContent.checklist.forEach { chk ->
                        val isChecked = checkedMap[chk.id] == true
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { checkedMap[chk.id] = !isChecked }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checkedMap[chk.id] = it }
                            )
                            Text(
                                text = if (isHindi) chk.textHi else chk.textEn,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
