package com.fakenewsdetection.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakenewsdetection.app.model.AppContent
import java.util.Locale

@Composable
fun CompareScreen(isHindi: Boolean)
{
    val crimson = Color(0xFFF43F5E)
    val emerald = Color(0xFF10B981)
    val indigo = Color(0xFF6366F1)

    var articleCount by remember { mutableFloatStateOf(1000f) }
    val countInt = articleCount.toInt()
    val manualHours = String.format(Locale.US, "%.1f", (countInt * 3.0) / 60.0)
    val aiSeconds = String.format(Locale.US, "%.1f", countInt * 0.02)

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
                        text = if (isHindi) "मैनुअल बनाम एआई जांच" else "Manual vs. AI Detection",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = (if (isHindi) "जांचने के लिए समाचार पोस्ट: " else "News Posts to Check: ") + "$countInt",
                        fontWeight = FontWeight.Bold,
                        color = crimson,
                        fontSize = 13.sp
                    )
                    Slider(
                        value = articleCount,
                        onValueChange = { articleCount = it },
                        valueRange = 10f..10000f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                            border = BorderStroke(1.dp, crimson.copy(alpha = 0.35f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp))
                            {
                                Text(
                                    text = if (isHindi) "मैनुअल जांच" else "Manual",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "$manualHours " + if (isHindi) "घंटे" else "hrs",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = crimson
                                )
                                Text(
                                    text = if (isHindi) "धीमी • सीमित • थकाऊ" else "Slow • Limited • Error-prone",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                            border = BorderStroke(1.dp, emerald.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp))
                            {
                                Text(
                                    text = if (isHindi) "एआई जांच" else "AI Detection",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "$aiSeconds " + if (isHindi) "सेकंड" else "sec",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = emerald
                                )
                                Text(
                                    text = if (isHindi) "तेज़ • स्केलेबल • स्वचालित" else "Fast • Scalable • Automated",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (isHindi) "उपयोग की गई तकनीक (AI / ML / NLP)" else "Technology Used (AI / ML / NLP)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        items(AppContent.techLayers) { tech ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, indigo.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp))
                {
                    Text(
                        text = if (isHindi) tech.titleHi else tech.titleEn,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = if (isHindi) tech.descHi else tech.descEn,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isHindi) tech.extraHi else tech.extraEn,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = emerald
                    )
                }
            }
        }

        item {
            Text(
                text = if (isHindi) "एआई के मुख्य लाभ" else "Key Benefits",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        items(AppContent.benefits) { benefit ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp))
                {
                    Text(
                        text = if (isHindi) benefit.titleHi else benefit.titleEn,
                        fontWeight = FontWeight.Bold,
                        color = emerald,
                        fontSize = 14.sp
                    )
                    Text(
                        text = if (isHindi) benefit.descHi else benefit.descEn,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
