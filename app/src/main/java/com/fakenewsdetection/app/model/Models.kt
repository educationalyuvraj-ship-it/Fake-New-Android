package com.fakenewsdetection.app.model

/* ==================== ENUMS & CORE DATA MODELS ==================== */

enum class AppTab
{
    DETECT,
    SPREAD,
    COMPARE,
    QUIZ,
    ABOUT
}

enum class StrictnessMode(val labelEn: String, val labelHi: String, val offset: Int)
{
    LENIENT("Lenient", "उदार", 8),
    BALANCED("Balanced", "संतुलित", 0),
    STRICT("Strict", "कठोर", -10)
}

enum class PlatformType(val label: String)
{
    WHATSAPP("WhatsApp"),
    SOCIAL("Social Media"),
    NEWS("News Site"),
    YOUTUBE("YouTube")
}

enum class VerdictType
{
    REAL,
    CHECK,
    FAKE
}

data class SignalScores(
    val sensational: Int,
    val urgency: Int,
    val emotion: Int,
    val attribution: Int,
    val specificity: Int
)

data class FindingItem(
    val type: String,
    val text: String
)

data class AnalysisResult(
    val id: Long,
    val timestamp: String,
    val platform: PlatformType,
    val text: String,
    val wordCount: Int,
    val verdict: VerdictType,
    val authenticity: Int,
    val confidence: Int,
    val signals: SignalScores,
    val redTerms: List<String>,
    val greenTerms: List<String>,
    val findings: List<FindingItem>
)

data class SampleNews(
    val id: String,
    val labelEn: String,
    val labelHi: String,
    val tag: String,
    val platform: PlatformType,
    val text: String
)

data class InfoCardItem(
    val titleEn: String,
    val titleHi: String,
    val descEn: String,
    val descHi: String,
    val extraEn: String = "",
    val extraHi: String = ""
)

data class QuizItem(
    val platform: String,
    val textEn: String,
    val textHi: String,
    val isFake: Boolean,
    val explainEn: String,
    val explainHi: String
)

data class ChecklistItem(
    val id: String,
    val textEn: String,
    val textHi: String
)

/* ==================== PRESENTATION-GROUNDED CONTENT ==================== */

object AppContent
{
    val samples = listOf(
        SampleNews(
            id = "school-rumor",
            labelEn = "School Closure Rumor (Slide 3)",
            labelHi = "स्कूल बंद होने की अफवाह (स्लाइड 3)",
            tag = "Fake",
            platform = PlatformType.WHATSAPP,
            text = "URGENT!! Breaking news: All schools and colleges in the city are CLOSED tomorrow due to a secret government order!! My uncle works in the office and 100% confirmed this. Forward this message to 10 groups right now before they delete it!!!"
        ),
        SampleNews(
            id = "miracle-cure",
            labelEn = "Viral Health Hoax Forward",
            labelHi = "वायरल स्वास्थ्य अफवाह",
            tag = "Fake",
            platform = PlatformType.WHATSAPP,
            text = "SHOCKING CURE DOCTORS HIDE FROM YOU! Drinking boiled lemon peels with salt at midnight cures all viral infections in 2 hours. Big pharma does not want you to know this secret! Share immediately to save your family!"
        ),
        SampleNews(
            id = "official-weather",
            labelEn = "Verified Weather Advisory",
            labelHi = "आधिकारिक मौसम सूचना",
            tag = "Real",
            platform = PlatformType.NEWS,
            text = "According to the India Meteorological Department (IMD) bulletin released on Tuesday at 10:00 AM, light to moderate rainfall is expected across northern districts over the next 48 hours. Officials noted that all public schools will operate on normal schedules."
        ),
        SampleNews(
            id = "isro-update",
            labelEn = "Space Mission Press Release",
            labelHi = "अंतरिक्ष मिशन प्रेस विज्ञप्ति",
            tag = "Real",
            platform = PlatformType.NEWS,
            text = "In an official statement published on its website, the space agency reported that the orbital satellite completed its scheduled calibration phase with 99.4% telemetry stability. Project director Dr. R. Sharma stated that data sharing with university research labs will begin next month."
        ),
        SampleNews(
            id = "free-laptop",
            labelEn = "Clickbait Free Laptop Scam",
            labelHi = "फ्री लैपटॉप क्लिकबेट",
            tag = "Fake",
            platform = PlatformType.SOCIAL,
            text = "CONGRATULATIONS!! Every B.Tech student is getting a FREE laptop today under a secret scheme!! Click the hidden link now and forward to 15 friends within 5 minutes or you will lose your chance forever!!!"
        ),
        SampleNews(
            id = "ambiguous-post",
            labelEn = "Unverified Rumor (Needs Check)",
            labelHi = "अपुष्ट खबर (जांच आवश्यक)",
            tag = "Check",
            platform = PlatformType.SOCIAL,
            text = "Hearing from several people online that the metro timings might change starting next week because of maintenance work. Has anyone seen an official circular yet?"
        )
    )

    val dangers = listOf(
        InfoCardItem(
            "Confuses People",
            "लोगों को भ्रमित करता है",
            "It can confuse people and distort their understanding of reality.",
            "यह लोगों को भ्रमित करता है और वास्तविकता की उनकी समझ को बिगाड़ता है।"
        ),
        InfoCardItem(
            "Spreads Rumors",
            "अफवाहें फैलाता है",
            "It can spread rumors that are hard to stop once they begin.",
            "यह ऐसी अफवाहें फैलाता है जिन्हें शुरू होने के बाद रोकना कठिन होता है।"
        ),
        InfoCardItem(
            "Creates Fear & Panic",
            "डर और घबराहट पैदा करता है",
            "It can create fear and panic among the public.",
            "यह आम जनता के बीच अनावश्यक डर और घबराहट पैदा कर सकता है।"
        ),
        InfoCardItem(
            "Damages Reputation",
            "प्रतिष्ठा को नुकसान",
            "It can damage a person's or organization's reputation.",
            "यह किसी व्यक्ति या संस्था की प्रतिष्ठा को गंभीर नुकसान पहुंचा सकता है।"
        ),
        InfoCardItem(
            "Wrong Decisions",
            "गलत निर्णय",
            "It can make people take wrong decisions based on false information.",
            "गलत जानकारी के आधार पर लोग गलत और नुकसानदेह निर्णय ले सकते हैं।"
        )
    )

    val techLayers = listOf(
        InfoCardItem(
            "1. Artificial Intelligence (AI)",
            "1. आर्टिफिशियल इंटेलिजेंस (AI)",
            "The overarching field that enables machines to simulate human thinking.",
            "यह मुख्य क्षेत्र है जो मशीनों को मानव सोच की तरह निर्णय लेने में सक्षम बनाता है।",
            "Orchestrates automated fact-checking 24/7.",
            "24/7 स्वचालित फैक्ट-चेकिंग का संचालन।"
        ),
        InfoCardItem(
            "2. Machine Learning (ML)",
            "2. मशीन लर्निंग (ML)",
            "Allows systems to learn from data and improve over time without explicit programming.",
            "यह सिस्टम को डेटा से सीखने और समय के साथ सटीकता सुधारने में मदद करता है।",
            "Classifies articles using learned credibility weights.",
            "सीखे गए पैटर्न से असली और फेक का वर्गीकरण।"
        ),
        InfoCardItem(
            "3. Natural Language Processing (NLP)",
            "3. नेचुरल लैंग्वेज प्रोसेसिंग (NLP)",
            "Helps computers understand human language and text — the key to reading news articles.",
            "यह कंप्यूटर को मानव भाषा और टेक्स्ट संरचना समझने में मदद करता है।",
            "Flags sensationalism, clickbait, and missing sources.",
            "सनसनीखेज शब्दों और क्लिकबेट की पहचान।"
        )
    )

    val benefits = listOf(
        InfoCardItem(
            "Detects Fake News Faster",
            "तेज़ी से फेक न्यूज़ की पहचान",
            "AI can analyze and flag fake news far more quickly than any human reviewer.",
            "एआई किसी भी मानव समीक्षक की तुलना में कहीं अधिक तेज़ी से विश्लेषण करता है।"
        ),
        InfoCardItem(
            "Handles Large Amounts of Information",
            "विशाल डेटा की जांच",
            "Can check a large amount of information simultaneously across multiple platforms.",
            "एक साथ कई प्लेटफॉर्म पर बड़ी मात्रा में जानकारी की जांच कर सकता है।"
        ),
        InfoCardItem(
            "Reduces Spread of False Information",
            "गलत जानकारी के प्रसार में कमी",
            "Helps reduce the spread of false information before it reaches millions.",
            "लाखों लोगों तक पहुंचने से पहले ही झूठी खबरों के प्रसार को रोकता है।"
        ),
        InfoCardItem(
            "Saves Time",
            "समय की बचत",
            "Saves valuable time for journalists, researchers, and everyday users.",
            "पत्रकारों, शोधकर्ताओं और आम उपयोगकर्ताओं का कीमती समय बचाता है।"
        ),
        InfoCardItem(
            "Better Decision Making",
            "बेहतर निर्णय लेना",
            "Helps people make better decisions by ensuring they access accurate information.",
            "सटीक जानकारी उपलब्ध कराकर लोगों को सही निर्णय लेने में मदद करता है।"
        )
    )

    val conclusions = listOf(
        InfoCardItem(
            "A Serious Problem",
            "एक गंभीर समस्या",
            "Fake news is a serious problem in today's digital world.",
            "आज की डिजिटल दुनिया में फेक न्यूज़ एक गंभीर समस्या है।"
        ),
        InfoCardItem(
            "Spreads Rapidly",
            "तेज़ी से फैलती है",
            "It spreads quickly through the internet and social media.",
            "यह इंटरनेट और सोशल मीडिया के माध्यम से बहुत तेज़ी से फैलती है।"
        ),
        InfoCardItem(
            "AI is the Solution",
            "एआई ही समाधान है",
            "AI and Machine Learning can help detect fake news effectively.",
            "AI और Machine Learning प्रभावी रूप से फेक न्यूज़ पहचान सकते हैं।"
        ),
        InfoCardItem(
            "Be Responsible",
            "जिम्मेदार बनें",
            "We should always check information before sharing it.",
            "हमें कोई भी जानकारी शेयर करने से पहले हमेशा जांच करनी चाहिए।"
        )
    )

    val checklist = listOf(
        ChecklistItem(
            "c1",
            "Verify the original source — Is it from a recognized outlet or official agency?",
            "मूल स्रोत जांचें — क्या यह किसी मान्यता प्राप्त संस्थान या आधिकारिक वेबसाइट से है?"
        ),
        ChecklistItem(
            "c2",
            "Watch out for ALL CAPS, urgent 'Forward Now!' pressure, or emotional panic.",
            "सनसनीखेज शब्दों या 'तुरंत फॉरवर्ड करें!' जैसे दबाव से सावधान रहें।"
        ),
        ChecklistItem(
            "c3",
            "Check the date and context — Old photos or videos are often recycled.",
            "तारीख और संदर्भ जांचें — पुरानी तस्वीरें या वीडियो अक्सर नई खबर बताकर शेयर किए जाते हैं।"
        ),
        ChecklistItem(
            "c4",
            "Cross-check on at least two independent trusted websites before believing.",
            "विश्वास करने से पहले कम से कम दो विश्वसनीय स्रोतों से पुष्टि करें।"
        ),
        ChecklistItem(
            "c5",
            "When in doubt, pause and do not forward the message.",
            "संदेह होने पर रुकें और संदेश को आगे फॉरवर्ड न करें।"
        )
    )

    val quizItems = listOf(
        QuizItem(
            "WhatsApp Forward",
            ""URGENT!! All schools in the district are closed tomorrow due to an unannounced order. Forward to all parents immediately!!"",
            ""अर्जेंट!! जिले के सभी स्कूल कल गुप्त आदेश के कारण बंद रहेंगे। तुरंत सभी अभिभावकों को फॉरवर्ड करें!!"",
            true,
            "Fake! Official school closures come from verified district or school portals — never anonymous 'forward immediately' chains.",
            "फेक! स्कूल बंद होने की आधिकारिक सूचना हमेशा जिला प्रशासन या स्कूल पोर्टल से आती है।"
        ),
        QuizItem(
            "Official News Bulletin",
            ""The Municipal Corporation announced on Wednesday that water supply maintenance in Sector 4 will take place between 2:00 PM and 5:00 PM, per official notice #MC-204."",
            ""नगर निगम ने बुधवार को आधिकारिक नोटिस #MC-204 में बताया कि सेक्टर 4 में दोपहर 2 से 5 बजे तक जल आपूर्ति रखरखाव होगा।"",
            false,
            "Real! Cites a specific official authority, clear time window, and verifiable notice reference.",
            "असली! इसमें स्पष्ट आधिकारिक संस्था, निश्चित समय और नोटिस संख्या दी गई है।"
        ),
        QuizItem(
            "Social Media Post",
            ""SHOCKING! Scientists confirm smartphones will automatically shut down for 48 hours tonight due to cosmic rays. Share before this post gets deleted!"",
            ""चौंकाने वाला! वैज्ञानिकों ने पुष्टि की कि कॉस्मिक किरणों से आज रात सभी फोन 48 घंटे बंद रहेंगे। डिलीट होने से पहले शेयर करें!"",
            true,
            "Fake! Uses sensational fear and vague 'Scientists' attribution with zero named agencies.",
            "फेक! इसमें डर पैदा करने वाले शब्द और बिना किसी नामित संस्था का अस्पष्ट दावा है।"
        ),
        QuizItem(
            "University Notice",
            ""B.Tech CSE semester examination timetables have been published on the university exam portal. Students are advised to download admit cards by Friday."",
            ""बी.टेक सीएसई सेमेस्टर परीक्षा की समय-सारिणी विश्वविद्यालय पोर्टल पर जारी कर दी गई है। छात्र शुक्रवार तक प्रवेश पत्र डाउनलोड करें।"",
            false,
            "Real! Directs students to an official verifiable portal using calm, factual language.",
            "असली! यह शांत और तथ्यात्मक भाषा में आधिकारिक पोर्टल से जानकारी जांचने को कहता है।"
        ),
        QuizItem(
            "YouTube Post",
            ""100% GUARANTEED!! Government giving ₹50,000 cash to every citizen who comments YES and shares this video with 20 friends right now!!!"",
            ""100% गारंटी!! इस वीडियो को 20 दोस्तों को शेयर करने और YES कमेंट करने वाले हर नागरिक को ₹50,000 मिल रहे हैं!!!"",
            true,
            "Fake! Engagement-bait scam using impossible financial promises and forced sharing quotas.",
            "फेक! यह एक क्लिकबेट झांसा है जो झूठे पैसों के लालच में शेयर करने को कहता है।"
        ),
        QuizItem(
            "Health Department Update",
            ""According to the Health Ministry quarterly report, seasonal vaccination drives reached 1.2 million residents across 18 districts last month."",
            ""स्वास्थ्य मंत्रालय की तिमाही रिपोर्ट के अनुसार, पिछले महीने 18 जिलों में 12 लाख निवासियों का टीकाकरण किया गया।"",
            false,
            "Real! Contains specific verifiable figures, named official report, and neutral journalistic tone.",
            "असली! इसमें विशिष्ट आंकड़े, आधिकारिक रिपोर्ट का संदर्भ और तटस्थ शैली है।"
        )
    )
}
