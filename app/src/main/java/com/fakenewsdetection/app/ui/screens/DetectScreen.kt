package com.fakenewsdetection.app.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakenewsdetection.app.engine.FakeNewsAnalyzer
import com.fakenewsdetection.app.model.AnalysisResult
import com.fakenewsdetection.app.model.AppContent
import com.fakenewsdetection.app.model.PlatformType
import com.fakenewsdetection.app.model.StrictnessMode
import com.fakenewsdetection.app.model.VerdictType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DetectScreen(
    isHindi: Boolean,
    isDark: Boolean,
    strictness: StrictnessMode,
    animatePipeline: Boolean,
    history: List<AnalysisResult>,
    currentResult: AnalysisResult,
    inputText: String,
    selectedPlatform: PlatformType,
    onInputChange: (String) -> Unit,
    onPlatformChange: (PlatformType) -> Unit,
    onResultReady: (AnalysisResult) -> Unit,
    onClearHistory: () -> Unit
)
{
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var activeStep by remember { mutableIntStateOf(4) }
    var isScanning by remember { mutableStateOf(false) }

    val crimson = Color(0xFFF43F5E)
    val emerald = Color(0xFF10B981)
    val amber = Color(0xFFF59E0B)
    val indigo = Color(0xFF6366F1)

    fun triggerAnalyze(textToRun: String, platformToRun: PlatformType)
    {
        if (textToRun.isBlank())
        {
            return
        }

        scope.launch {
            isScanning = true
            // Auto-scroll straight to the Verdict & Credibility Score card (item index 3)
            listState.animateScrollToItem(3)

            if (animatePipeline)
            {
                for (step in 1..4)
                {
                    activeStep = step
                    delay(140)
                }
            }
            else
            {
                activeStep = 4
            }

            val res = FakeNewsAnalyzer.analyze(textToRun, platformToRun, strictness)
            onResultReady(res)
            isScanning = false
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 0: Hero Banner
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, crimson.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp))
                {
                    Text(
                        text = if (isHindi) "एआई जांच पाइपलाइन" else "AI DETECTION PIPELINE",
                        color = crimson,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isHindi) "समाचार या फॉरवर्ड असली है या फेक, तुरंत जांचें" else "Check if a News Story or Forward is Real or Fake",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (isHindi)
                        {
                            "कोई भी हेडलाइन या व्हाट्सएप संदेश पेस्ट करें। एआई पैटर्न जांचकर सत्यता स्कोर दिखाएगा।"
                        }
                        else
                        {
                            "Paste any headline or WhatsApp forward. Our NLP engine runs the 4-stage pipeline and scores credibility."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 1: 4-Stage Pipeline Indicator (Slide 7)
        item {
            val steps = listOf(
                Pair("1", if (isHindi) "पढ़ें" else "Read"),
                Pair("2", if (isHindi) "पैटर्न" else "Match"),
                Pair("3", if (isHindi) "तुलना" else "Compare"),
                Pair("4", if (isHindi) "परिणाम" else "Predict")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                steps.forEachIndexed { idx, (num, label) ->
                    val stepNum = idx + 1
                    val isDone = activeStep >= stepNum && !isScanning
                    val isCurrent = activeStep == stepNum && isScanning
                    val borderColor = when
                    {
                        isCurrent -> crimson
                        isDone -> emerald.copy(alpha = 0.6f)
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, borderColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = num,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isCurrent) crimson else indigo,
                                fontSize = 13.sp
                            )
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 2: Input Card & Samples
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp))
                {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "समाचार टेक्स्ट / संदेश" else "News Text / Forward",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        val wc = if (inputText.isBlank()) 0 else inputText.trim().split(Regex("\\s+")).size
                        Text(
                            text = if (isHindi) "$wc शब्द" else "$wc words",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Platform selector chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlatformType.entries.forEach { platform ->
                            val selected = platform == selectedPlatform
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) crimson.copy(alpha = 0.16f) else MaterialTheme.colorScheme.background,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) crimson else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.clickable { onPlatformChange(platform) }
                            ) {
                                Text(
                                    text = platform.label,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) crimson else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = onInputChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        placeholder = {
                            Text(
                                text = if (isHindi) "यहां समाचार या व्हाट्सएप संदेश पेस्ट करें..." else "Paste a news headline or viral message here...",
                                fontSize = 13.sp
                            )
                        },
                        shape = RoundedCornerShape(14.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { triggerAnalyze(inputText, selectedPlatform) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = crimson)
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isHindi) "समाचार जांचें" else "Analyze News",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = { onInputChange("") },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }

                    // Quick Sample Presets
                    Text(
                        text = if (isHindi) "उदाहरण आज़माएं:" else "Quick Test Samples:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppContent.samples.forEach { sample ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, indigo.copy(alpha = 0.25f)),
                                modifier = Modifier.clickable {
                                    onInputChange(sample.text)
                                    onPlatformChange(sample.platform)
                                    triggerAnalyze(sample.text, sample.platform)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (isHindi) sample.labelHi else sample.labelEn,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    val tagColor = when (sample.tag)
                                    {
                                        "Fake" -> crimson
                                        "Real" -> emerald
                                        else -> amber
                                    }
                                    Text(
                                        text = sample.tag,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = tagColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3: Verdict & Animated Circular Radial Score Card (Auto-Scroll Target!)
        item {
            val accentColor = when (currentResult.verdict)
            {
                VerdictType.FAKE -> crimson
                VerdictType.REAL -> emerald
                VerdictType.CHECK -> amber
            }
            val verdictTitle = when (currentResult.verdict)
            {
                VerdictType.FAKE -> if (isHindi) "संभावित फेक न्यूज़" else "Likely Fake"
                VerdictType.REAL -> if (isHindi) "संभावित असली समाचार" else "Likely Real"
                VerdictType.CHECK -> if (isHindi) "सत्यापन आवश्यक" else "Needs Verification"
            }

            val animatedProgress by animateFloatAsState(
                targetValue = currentResult.authenticity / 100f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                label = "scoreRing"
            )

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp))
                {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp))
                        {
                            Text(
                                text = if (isScanning)
                                {
                                    if (isHindi) "स्कैनिंग जारी..." else "SCANNING..."
                                }
                                else
                                {
                                    if (isHindi) "एआई निष्कर्ष" else "AI PREDICTION"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = CircleShape,
                                color = accentColor.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = verdictTitle,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    color = accentColor,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }
                            Text(
                                text = (if (isHindi) "विश्वास: " else "Confidence: ") + "${currentResult.confidence}%",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    scope.launch { listState.animateScrollToItem(2) }
                                }
                            ) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = indigo, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isHindi) "टेक्स्ट बदलें" else "Edit News Text",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = indigo
                                )
                            }
                        }

                        // Circular Radial Score Gauge
                        Column(horizontalAlignment = Alignment.CenterHorizontally)
                        {
                            Box(
                                modifier = Modifier.size(86.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                Canvas(modifier = Modifier.fillMaxSize())
                                {
                                    drawArc(
                                        color = trackColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = accentColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f * animatedProgress,
                                        useCenter = false,
                                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                                Text(
                                    text = "${currentResult.authenticity}%",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = accentColor
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isHindi) "विश्वसनीयता" else "Credibility",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Key Findings
                    currentResult.findings.forEach { finding ->
                        val fColor = when (finding.type)
                        {
                            "red" -> crimson
                            "green" -> emerald
                            else -> amber
                        }
                        val fIcon = when (finding.type)
                        {
                            "red" -> Icons.Default.Error
                            "green" -> Icons.Default.CheckCircle
                            else -> Icons.Default.Help
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(fColor.copy(alpha = 0.11f))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(fIcon, contentDescription = null, tint = fColor, modifier = Modifier.size(16.dp))
                            Text(text = finding.text, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        // 4: NLP Signal Breakdown Bars
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp))
                {
                    Text(
                        text = if (isHindi) "एनएलपी सिग्नल विश्लेषण (0-100)" else "NLP Signal Analysis (0–100)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    val bars = listOf(
                        Triple(if (isHindi) "सनसनीखेज" else "Sensationalism", currentResult.signals.sensational, crimson),
                        Triple(if (isHindi) "फॉरवर्ड दबाव" else "Urgency Bait", currentResult.signals.urgency, Color(0xFFFB7185)),
                        Triple(if (isHindi) "भावनात्मक टोन" else "Emotional Tone", currentResult.signals.emotion, amber),
                        Triple(if (isHindi) "स्रोत विश्वसनीयता" else "Source Attribution", currentResult.signals.attribution, emerald),
                        Triple(if (isHindi) "तथ्यात्मक विवरण" else "Factual Detail", currentResult.signals.specificity, indigo)
                    )
                    bars.forEach { (label, value, color) ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp))
                        {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text(text = "$value%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
                            }
                            LinearProgressIndicator(
                                progress = { value / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = color,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
                            )
                        }
                    }
                }
            }
        }

        // 5: Highlighted Text Inspection
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp))
                {
                    Text(
                        text = if (isHindi) "पैटर्न मैच निरीक्षण" else "Pattern Match Inspection",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    val annotated = remember(currentResult, isDark)
                    {
                        FakeNewsAnalyzer.buildHighlightedText(
                            currentResult.text,
                            currentResult.redTerms,
                            currentResult.greenTerms,
                            isDark
                        )
                    }
                    Text(
                        text = annotated,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        // 6: Session History
        if (history.isNotEmpty())
        {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp))
                    {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isHindi) "हाल की जांच" else "Recent Checks",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = if (isHindi) "मिटाएं" else "Clear",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = crimson,
                                modifier = Modifier.clickable { onClearHistory() }
                            )
                        }
                        history.take(5).forEach { item ->
                            val c = when (item.verdict)
                            {
                                VerdictType.FAKE -> crimson
                                VerdictType.REAL -> emerald
                                VerdictType.CHECK -> amber
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.background)
                                    .clickable {
                                        onInputChange(item.text)
                                        onPlatformChange(item.platform)
                                        onResultReady(item)
                                    }
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.text,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${item.authenticity}%",
                                    color = c,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
