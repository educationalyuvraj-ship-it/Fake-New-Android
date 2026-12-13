package com.fakenewsdetection.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fakenewsdetection.app.engine.FakeNewsAnalyzer
import com.fakenewsdetection.app.model.AnalysisResult
import com.fakenewsdetection.app.model.AppContent
import com.fakenewsdetection.app.model.AppTab
import com.fakenewsdetection.app.model.PlatformType
import com.fakenewsdetection.app.model.StrictnessMode
import com.fakenewsdetection.app.ui.screens.AboutScreen
import com.fakenewsdetection.app.ui.screens.CompareScreen
import com.fakenewsdetection.app.ui.screens.DetectScreen
import com.fakenewsdetection.app.ui.screens.QuizScreen
import com.fakenewsdetection.app.ui.screens.SpreadScreen

class MainActivity : ComponentActivity()
{
    override fun onCreate(savedInstanceState: Bundle?)
    {
        super.onCreate(savedInstanceState)
        setContent {
            FakeNewsDetectionRoot()
        }
    }
}

private val PresentationDarkColors = darkColorScheme(
    primary = Color(0xFFF43F5E),
    secondary = Color(0xFF6366F1),
    background = Color(0xFF0E0A33),
    surface = Color(0xFF1B164A),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFFC7D2FE)
)

private val PresentationLightColors = lightColorScheme(
    primary = Color(0xFFE11D48),
    secondary = Color(0xFF4F46E5),
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    onSurfaceVariant = Color(0xFF475569)
)

@Composable
fun FakeNewsDetectionRoot()
{
    var isDark by remember { mutableStateOf(true) }
    var isHindi by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(AppTab.DETECT) }
    var showSettings by remember { mutableStateOf(false) }
    var strictness by remember { mutableStateOf(StrictnessMode.BALANCED) }
    var animatePipeline by remember { mutableStateOf(true) }

    var inputText by remember { mutableStateOf(AppContent.samples.first().text) }
    var selectedPlatform by remember { mutableStateOf(PlatformType.WHATSAPP) }

    val initialResult = remember {
        FakeNewsAnalyzer.analyze(
            AppContent.samples.first().text,
            PlatformType.WHATSAPP,
            StrictnessMode.BALANCED
        )
    }
    var currentResult by remember { mutableStateOf(initialResult) }
    val history = remember { mutableStateListOf(initialResult) }

    MaterialTheme(colorScheme = if (isDark) PresentationDarkColors else PresentationLightColors)
    {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(modifier = Modifier.fillMaxSize())
            {
                // Top Header (No version badge; compact हिंदी/EN pill + circular Theme + circular Settings)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically)
                        {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(Color(0xFFF43F5E)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isHindi) "फेक न्यूज़ डिटेक्शन" else "Fake News Detection",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = if (isHindi) "एआई सत्यापन ऐप" else "AI Verification App",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Compact हिंदी/EN Pill
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier.clickable { isHindi = !isHindi }
                            ) {
                                Text(
                                    text = if (isHindi) "EN/हिंदी" else "हिंदी/EN",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Circular Theme Toggle
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .size(34.dp)
                                    .clickable { isDark = !isDark }
                            ) {
                                Box(contentAlignment = Alignment.Center)
                                {
                                    Icon(
                                        imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = "Theme",
                                        modifier = Modifier.size(17.dp),
                                        tint = if (isDark) Color(0xFFFBBF24) else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // Circular Settings Button
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .size(34.dp)
                                    .clickable { showSettings = true }
                            ) {
                                Box(contentAlignment = Alignment.Center)
                                {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Settings",
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Active Tab Screen
                Box(modifier = Modifier.weight(1f))
                {
                    when (activeTab)
                    {
                        AppTab.DETECT -> DetectScreen(
                            isHindi = isHindi,
                            isDark = isDark,
                            strictness = strictness,
                            animatePipeline = animatePipeline,
                            history = history,
                            currentResult = currentResult,
                            inputText = inputText,
                            selectedPlatform = selectedPlatform,
                            onInputChange = { inputText = it },
                            onPlatformChange = { selectedPlatform = it },
                            onResultReady = { res ->
                                currentResult = res
                                if (history.none { it.text == res.text })
                                {
                                    history.add(0, res)
                                }
                            },
                            onClearHistory = { history.clear() }
                        )

                        AppTab.SPREAD -> SpreadScreen(isHindi = isHindi)
                        AppTab.COMPARE -> CompareScreen(isHindi = isHindi)
                        AppTab.QUIZ -> QuizScreen(isHindi = isHindi)
                        AppTab.ABOUT -> AboutScreen(isHindi = isHindi)
                    }
                }
            }

            // Floating 5-Icon Bottom Navigation Dock
            FloatingBottomDock(
                activeTab = activeTab,
                isHindi = isHindi,
                onSelect = { activeTab = it },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }

        // Settings Dialog
        if (showSettings)
        {
            AlertDialog(
                onDismissRequest = { showSettings = false },
                title = {
                    Text(
                        text = if (isHindi) "सेटिंग्स" else "Settings",
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp))
                    {
                        Text(
                            text = if (isHindi) "जांच संवेदनशीलता" else "Detection Sensitivity",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        StrictnessMode.entries.forEach { mode ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { strictness = mode },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = strictness == mode,
                                    onClick = { strictness = mode }
                                )
                                Text(
                                    text = if (isHindi) mode.labelHi else mode.labelEn,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isHindi) "4-चरण एनिमेशन" else "Animate Pipeline",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Switch(
                                checked = animatePipeline,
                                onCheckedChange = { animatePipeline = it }
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSettings = false })
                    {
                        Text(text = if (isHindi) "पूर्ण" else "Done", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
private fun FloatingBottomDock(
    activeTab: AppTab,
    isHindi: Boolean,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier
)
{
    val crimson = Color(0xFFF43F5E)
    val items = listOf(
        Triple(AppTab.DETECT, Icons.Default.Search, if (isHindi) "जांचें" else "Detect"),
        Triple(AppTab.SPREAD, Icons.Default.Share, if (isHindi) "प्रसार" else "Spread"),
        Triple(AppTab.COMPARE, Icons.Default.Balance, if (isHindi) "तुलना" else "Compare"),
        Triple(AppTab.QUIZ, Icons.Default.Psychology, if (isHindi) "क्विज़" else "Quiz"),
        Triple(AppTab.ABOUT, Icons.Default.Info, if (isHindi) "परिचय" else "About")
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            items.forEach { (tab, icon, label) ->
                DockItem(
                    icon = icon,
                    label = label,
                    selected = tab == activeTab,
                    accent = crimson,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(tab) }
                )
            }
        }
    }
}

@Composable
private fun DockItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
)
{
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
