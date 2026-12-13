package com.fakenewsdetection.app.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.fakenewsdetection.app.model.AnalysisResult
import com.fakenewsdetection.app.model.FindingItem
import com.fakenewsdetection.app.model.PlatformType
import com.fakenewsdetection.app.model.SignalScores
import com.fakenewsdetection.app.model.StrictnessMode
import com.fakenewsdetection.app.model.VerdictType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/* ==================== CLIENT-SIDE NLP HEURISTIC ENGINE ==================== */

object FakeNewsAnalyzer
{
    private data class PatternRule(
        val regex: Regex,
        val category: String,
        val weight: Int
    )

    private val redRules = listOf(
        PatternRule(
            Regex("\\b(urgent|breaking|shocking|exposed|secret|hidden|conspiracy|miracle|guaranteed|100%\\s*confirmed|hoax|banned|alert)\\b", RegexOption.IGNORE_CASE),
            "sensational",
            16
        ),
        PatternRule(
            Regex("\\b(forward\\s+(this|to|immediately|now)|share\\s+(immediately|right\\s+now|before)|before\\s+they\\s+delete|send\\s+to\\s+\\d+)\\b", RegexOption.IGNORE_CASE),
            "urgency",
            22
        ),
        PatternRule(
            Regex("\\b(doctors\\s+hide|big\\s+pharma|they\\s+don't\\s+want\\s+you\\s+to\\s+know|my\\s+uncle\\s+works|unannounced\\s+order|free\\s+laptop|click\\s+the\\s+hidden\\s+link)\\b", RegexOption.IGNORE_CASE),
            "unverified",
            20
        ),
        PatternRule(
            Regex("(!{2,}|\\?{2,})"),
            "emotion",
            10
        )
    )

    private val greenRules = listOf(
        PatternRule(
            Regex("\\b(according\\s+to|official\\s+statement|bulletin|press\\s+release|ministry|department|university|municipal|meteorological|dr\\.|director|spokesperson|report|published\\s+on)\\b", RegexOption.IGNORE_CASE),
            "attribution",
            15
        ),
        PatternRule(
            Regex("\\b(\\d+(\\.\\d+)?%|\\d{1,2}:\\d{2}\\s*(am|pm)|monday|tuesday|wednesday|thursday|friday|saturday|sunday|48\\s*hours|notice\\s*#[a-z0-9-]+|quarterly)\\b", RegexOption.IGNORE_CASE),
            "specificity",
            12
        )
    )

    fun analyze(
        rawText: String,
        platform: PlatformType,
        strictness: StrictnessMode
    ): AnalysisResult
    {
        val text = rawText.trim()
        val words = if (text.isEmpty()) emptyList() else text.split(Regex("\\s+"))
        val wordCount = words.size

        val upperWords = words.count { w ->
            w.length >= 4 && w == w.uppercase() && w.any { it.isLetter() }
        }
        val capsRatio = if (wordCount > 0)
        {
            min(100, ((upperWords.toDouble() / wordCount) * 260.0).roundToInt())
        }
        else
        {
            0
        }

        var sensationalScore = capsRatio * 0.45
        var urgencyScore = 0.0
        var emotionScore = capsRatio * 0.5
        var attributionScore = 18.0
        var specificityScore = 15.0

        val redMatches = mutableListOf<String>()
        val greenMatches = mutableListOf<String>()

        redRules.forEach { rule ->
            rule.regex.findAll(text).forEach { match ->
                redMatches.add(match.value)
                when (rule.category)
                {
                    "sensational" -> sensationalScore += rule.weight
                    "urgency" -> urgencyScore += rule.weight
                    "unverified" ->
                    {
                        sensationalScore += rule.weight * 0.7
                        emotionScore += rule.weight * 0.6
                    }
                    "emotion" -> emotionScore += rule.weight
                }
            }
        }

        greenRules.forEach { rule ->
            rule.regex.findAll(text).forEach { match ->
                greenMatches.add(match.value)
                when (rule.category)
                {
                    "attribution" -> attributionScore += rule.weight
                    "specificity" -> specificityScore += rule.weight
                }
            }
        }

        if (platform == PlatformType.WHATSAPP && urgencyScore > 0.0)
        {
            urgencyScore += 14.0
        }
        if (platform == PlatformType.NEWS && greenMatches.isNotEmpty())
        {
            attributionScore += 12.0
        }

        val sSensational = min(100, sensationalScore.roundToInt())
        val sUrgency = min(100, urgencyScore.roundToInt())
        val sEmotion = min(100, emotionScore.roundToInt())
        val sAttribution = min(100, attributionScore.roundToInt())
        val sSpecificity = min(100, specificityScore.roundToInt())

        val riskIndex = (sSensational * 0.34) + (sUrgency * 0.34) + (sEmotion * 0.22)
        val trustIndex = (sAttribution * 0.55) + (sSpecificity * 0.45)

        val rawAuth = (54.0 + (trustIndex * 0.55) - (riskIndex * 0.78) + strictness.offset).roundToInt()
        val authenticity = max(4, min(97, rawAuth))

        val verdict = when
        {
            authenticity >= 68 -> VerdictType.REAL
            authenticity <= 42 -> VerdictType.FAKE
            else -> VerdictType.CHECK
        }

        val confidence = min(96, max(62, (58 + abs(authenticity - 50) * 0.8).roundToInt()))

        val findings = mutableListOf<FindingItem>()
        if (sUrgency >= 30)
        {
            findings.add(FindingItem("red", "Forwarding pressure / urgency bait detected — common in viral hoaxes."))
        }
        if (sSensational >= 35)
        {
            val sampleTerms = redMatches.distinct().take(3).joinToString(", ")
            findings.add(FindingItem("red", "Sensational or clickbait phrasing detected ($sampleTerms)."))
        }
        if (capsRatio >= 25)
        {
            findings.add(FindingItem("red", "High ALL-CAPS / punctuation intensity designed to trigger panic."))
        }
        if (sAttribution >= 45)
        {
            findings.add(FindingItem("green", "Contains named institutional attribution or official reporting cues."))
        }
        if (sSpecificity >= 40)
        {
            findings.add(FindingItem("green", "Includes specific verifiable dates, times, or factual metrics."))
        }
        if (findings.isEmpty())
        {
            findings.add(FindingItem("amber", "Limited verifiable citations — cross-check on trusted outlets before sharing."))
        }

        val timeFmt = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())

        return AnalysisResult(
            id = System.currentTimeMillis(),
            timestamp = timeFmt,
            platform = platform,
            text = text,
            wordCount = wordCount,
            verdict = verdict,
            authenticity = authenticity,
            confidence = confidence,
            signals = SignalScores(
                sensational = sSensational,
                urgency = sUrgency,
                emotion = sEmotion,
                attribution = sAttribution,
                specificity = sSpecificity
            ),
            redTerms = redMatches.distinct(),
            greenTerms = greenMatches.distinct(),
            findings = findings
        )
    }

    fun buildHighlightedText(
        text: String,
        redTerms: List<String>,
        greenTerms: List<String>,
        isDark: Boolean
    ): AnnotatedString
    {
        val redBg = Color(0x38F43F5E)
        val redFg = if (isDark) Color(0xFFFDA4AF) else Color(0xFFBE123C)
        val greenBg = Color(0x3310B981)
        val greenFg = if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857)

        return buildAnnotatedString {
            append(text)
            val lower = text.lowercase(Locale.getDefault())

            redTerms.sortedByDescending { it.length }.forEach { term ->
                val t = term.lowercase(Locale.getDefault())
                var idx = lower.indexOf(t)
                while (idx >= 0 && t.isNotEmpty())
                {
                    addStyle(
                        SpanStyle(color = redFg, background = redBg, fontWeight = FontWeight.Bold),
                        idx,
                        idx + t.length
                    )
                    idx = lower.indexOf(t, idx + t.length)
                }
            }

            greenTerms.sortedByDescending { it.length }.forEach { term ->
                val t = term.lowercase(Locale.getDefault())
                var idx = lower.indexOf(t)
                while (idx >= 0 && t.isNotEmpty())
                {
                    addStyle(
                        SpanStyle(color = greenFg, background = greenBg, fontWeight = FontWeight.Bold),
                        idx,
                        idx + t.length
                    )
                    idx = lower.indexOf(t, idx + t.length)
                }
            }
        }
    }
}
