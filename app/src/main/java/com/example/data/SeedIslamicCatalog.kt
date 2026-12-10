package com.example.data

data class QuranSurah(
    val number: Int,
    val nameArabic: String,
    val nameEn: String,
    val nameBn: String,
    val revelationPlace: String,
    val ayahs: List<QuranAyah>
)

data class QuranAyah(
    val globalAyahNumber: Int,
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabic: String,
    val english: String,
    val bengali: String,
    val audioUrl: String = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/$globalAyahNumber.mp3"
)

data class HadithItem(
    val id: String,
    val collectionEn: String,
    val collectionBn: String,
    val hadithNumber: String,
    val authenticityEn: String,
    val authenticityBn: String,
    val topicEn: String,
    val topicBn: String,
    val arabic: String,
    val english: String,
    val bengali: String,
    val sourceUrl: String,
    val educationalNoteEn: String? = null,
    val educationalNoteBn: String? = null
)

data class QuizQuestion(
    val id: String,
    val categoryEn: String,
    val categoryBn: String,
    val questionEn: String,
    val questionBn: String,
    val optionsEn: List<String>,
    val optionsBn: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationBn: String,
    val reference: String
)

data class WuduStep(
    val stepNumber: Int,
    val titleEn: String,
    val titleBn: String,
    val instructionEn: String,
    val instructionBn: String,
    val arabicPhrase: String? = null,
    val repetitions: Int = 1
)

data class SalahPrayerGuide(
    val id: String,
    val nameArabic: String,
    val nameEn: String,
    val nameBn: String,
    val fardRakats: Int,
    val sunnahBefore: Int,
    val sunnahAfter: Int,
    val witrRakats: Int = 0,
    val timeWindowEn: String,
    val timeWindowBn: String,
    val stepsSummaryEn: String,
    val stepsSummaryBn: String
)

data class CityOption(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val countryEn: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val isBangladesh: Boolean = false
)

data class IbrahimLorePillar(
    val id: Int,
    val titleEn: String,
    val titleBn: String,
    val quranRef: String,
    val arabicAyah: String,
    val quranTextEn: String,
    val quranTextBn: String,
    val commentaryEn: String,
    val commentaryBn: String
)

object SeedIslamicCatalog {

    val defaultMissions = listOf(
        MissionEntity(
            missionId = "mission_ibrahim_trail",
            titleEn = "Prophet Ibrahim (AS): Faith & The Cool Sanctuary",
            titleBn = "নবী ইব্রাহীম (আ.): ঈমান ও শান্তিময় অগ্নিকুণ্ড",
            summaryEn = "Explore 4 historical storytelling pillars in the ancient desert sanctuary and learn from Surah Al-Anbiya 21:68-70.",
            summaryBn = "প্রাচীন মরু-প্রাঙ্গণের ৪টি ঐতিহাসিক শিক্ষামূলক স্তম্ভ অন্বেষণ করুন এবং সূরা আল-আম্বিয়া ২১:৬৮-৭০ থেকে শিক্ষা নিন।",
            category = "HISTORICAL",
            targetCount = 4,
            rewardXp = 120,
            rewardCoins = 40,
            badgeId = "badge_tawakkul_seeker",
            referenceText = "Quran — Surah Al-Anbiya 21:68–70",
            isEnabled = true,
            sortOrder = 1
        ),
        MissionEntity(
            missionId = "mission_gecko_challenge",
            titleEn = "Desert Gecko Challenge & Hadith Reflection",
            titleBn = "মরু-টিকটিকি চ্যালেঞ্জ ও হাদিস শিক্ষা",
            summaryEn = "Locate and tap 5 desert geckos in the 3D village using a non-graphic light-seal mechanic, and read Sahih Muslim 2240a.",
            summaryBn = "অ-সহিংস আলোক-চিহ্ন মেকানিকের মাধ্যমে ৩ডি গ্রামে ৫টি টিকটিকি শনাক্ত ও ট্যাপ করুন এবং সহীহ মুসলিম ২২৪০ক পড়ুন।",
            category = "GECKO",
            targetCount = 5,
            rewardXp = 100,
            rewardCoins = 35,
            badgeId = "badge_sharp_observer",
            referenceText = "Hadith — Sahih Muslim 2240a",
            isEnabled = true,
            sortOrder = 2
        ),
        MissionEntity(
            missionId = "mission_mosque_oasis",
            titleEn = "Oasis Wudu & Mosque Discovery",
            titleBn = "মরূদ্যান অজু ও মসজিদ অন্বেষণ",
            summaryEn = "Visit the Oasis Water Fountain and the Village Mosque inside the 3D world to unlock Wudu and Salah mastery.",
            summaryBn = "অজু ও সালাহ শিক্ষা সম্পন্ন করতে ৩ডি জগতের মরূদ্যান ফোয়ারা ও গ্রামের মসজিদ পরিদর্শন করুন।",
            category = "MOSQUE",
            targetCount = 2,
            rewardXp = 80,
            rewardCoins = 25,
            badgeId = "badge_mosque_traveler",
            referenceText = "Hadith — Sahih Muslim 223",
            isEnabled = true,
            sortOrder = 3
        ),
        MissionEntity(
            missionId = "mission_knowledge_quiz",
            titleEn = "Scholarly Knowledge Quiz",
            titleBn = "ইসলামিক জ্ঞান কুইজ",
            summaryEn = "Complete an Islamic Knowledge Quiz with verified Quran and Hadith references to earn Quiz XP.",
            summaryBn = "যাচাইকৃত কুরআন ও হাদিসের সূত্রসহ ইসলামিক জ্ঞান কুইজ সম্পন্ন করে কুইজ এক্সপি অর্জন করুন।",
            category = "QUIZ",
            targetCount = 1,
            rewardXp = 50,
            rewardCoins = 20,
            badgeId = "badge_knowledge_keeper",
            referenceText = "Quran & Sahih Collections",
            isEnabled = true,
            sortOrder = 4
        )
    )

    val ibrahimLorePillars = listOf(
        IbrahimLorePillar(
            id = 1,
            titleEn = "Pillar I — Standing Against Idol Worship",
            titleBn = "স্তম্ভ ১ — মূর্তিপূজার বিরুদ্ধে সত্যের আহ্বান",
            quranRef = "Surah Al-Anbiya 21:66–67 (Historical Context)",
            arabicAyah = "أَفَتَعْبُدُونَ مِن دُونِ اللَّهِ مَا لَا يَنفَعُكُمْ شَيْئًا وَلَا يَضُرُّكُمْ",
            quranTextEn = "Prophet Ibrahim (AS) reasoned clearly with his people, questioning why they worshipped carved stones that could neither benefit nor harm anyone.",
            quranTextBn = "নবী ইব্রাহীম (আ.) তাঁর সম্প্রদায়ের কাছে যুক্তি দিয়ে প্রশ্ন করেছিলেন—কেন তারা এমন পাথরের উপাসনা করে যা কোনো উপকার বা ক্ষতি করতে পারে না।",
            commentaryEn = "Historical Note: Through wisdom and courage, he invited his community to worship the One Creator alone, without relying on any fabricated depiction.",
            commentaryBn = "ঐতিহাসিক বিবরণ: প্রজ্ঞা ও দৃঢ়তার সাথে তিনি এক আল্লাহর ইবাদতের দাওয়াত দিয়েছিলেন।"
        ),
        IbrahimLorePillar(
            id = 2,
            titleEn = "Pillar II — The People's Decision",
            titleBn = "স্তম্ভ ২ — সম্প্রদায়ের সিদ্ধান্ত",
            quranRef = "Surah Al-Anbiya 21:68",
            arabicAyah = "قَالُوا حَرِّقُوهُ وَانصُرُوا آلِهَتَكُمْ إِن كُنتُمْ فَاعِلِينَ",
            quranTextEn = "They said, \"Burn him and support your gods — if you are to act.\"",
            quranTextBn = "তারা বলল, \"তাকে পুড়িয়ে দাও এবং তোমাদের উপাস্যদের সাহায্য করো, যদি তোমরা কিছু করতে চাও।\"",
            commentaryEn = "Historical Commentary: Unable to answer his clear logic, the leaders gathered firewood and prepared a massive blaze in an open courtyard.",
            commentaryBn = "ঐতিহাসিক ব্যাখ্যা: স্পষ্ট যুক্তির জবাব দিতে না পেরে তারা একটি বিশাল অগ্নিকুণ্ড প্রস্তুত করেছিল।"
        ),
        IbrahimLorePillar(
            id = 3,
            titleEn = "Pillar III — Coolness and Safety by Allah's Command",
            titleBn = "স্তম্ভ ৩ — আল্লাহর নির্দেশে আগুন শীতল ও নিরাপদ",
            quranRef = "Surah Al-Anbiya 21:69",
            arabicAyah = "قُلْنَا يَا نَارُ كُونِي بَرْدًا وَسَلَامًا عَلَىٰ إِبْرَاهِيمَ",
            quranTextEn = "We [Allah] said, \"O fire, be coolness and safety upon Ibrahim.\"",
            quranTextBn = "আমি [আল্লাহ] বললাম, \"হে আগুন! ইব্রাহীমের জন্য শীতল ও নিরাপদ হয়ে যাও।\"",
            commentaryEn = "Quranic Lesson: Notice the word 'salaman' (safety/peace) alongside 'bardan' (coolness)—by Allah's mercy, the fire caused no harm at all.",
            commentaryBn = "কুরআনিক শিক্ষা: 'বার্দান' (শীতল) এর পাশাপাশি 'সালামান' (নিরাপদ) বলা হয়েছে—আল্লাহর রহমতে আগুন কোনো ক্ষতি করতে পারেনি।"
        ),
        IbrahimLorePillar(
            id = 4,
            titleEn = "Pillar IV — Faith, Trust (Tawakkul), and Deliverance",
            titleBn = "স্তম্ভ ৪ — ঈমান, তাওয়াক্কুল ও পরাজিত ষড়যন্ত্র",
            quranRef = "Surah Al-Anbiya 21:70",
            arabicAyah = "وَأَرَادُوا بِهِ كَيْدًا فَجَعَلْنَاهُمُ الْأَخْسَرِينَ",
            quranTextEn = "And they intended for him a plan [of harm], but We made them the greatest losers.",
            quranTextBn = "আর তারা তাঁর বিরুদ্ধে চক্রান্ত করতে চেয়েছিল, কিন্তু আমি তাদেরকেই সর্বাধিক ক্ষতিগ্রস্ত করে দিলাম।",
            commentaryEn = "Core Lesson: True trust in Allah (Tawakkul) brings inner peace even during the hardest trials. No human depiction of Prophet Ibrahim (AS) is shown out of Islamic reverence.",
            commentaryBn = "মূল শিক্ষা: কঠিন বিপদেও আল্লাহর ওপর ভরসা (তাওয়াক্কুল) মুমিনকে প্রশান্তি দেয়। ইসলামী আদব রক্ষার্থে নবীর কোনো প্রতিকৃতি এখানে প্রদর্শন করা হয়নি।"
        )
    )

    val surahs = listOf(
        QuranSurah(
            number = 21,
            nameArabic = "الأنبياء",
            nameEn = "Al-Anbiya (21:68–70)",
            nameBn = "আল-আম্বিয়া (২১:৬৮–৭০)",
            revelationPlace = "Makkah",
            ayahs = listOf(
                QuranAyah(
                    globalAyahNumber = 2551,
                    surahNumber = 21,
                    ayahNumber = 68,
                    arabic = "قَالُوا حَرِّقُوهُ وَانصُرُوا آلِهَتَكُمْ إِن كُنتُمْ فَاعِلِينَ",
                    english = "They said, \"Burn him and support your gods - if you are to act.\"",
                    bengali = "তারা বলল, \"তাকে পুড়িয়ে দাও এবং তোমাদের উপাস্যদের সাহায্য করো, যদি তোমরা কিছু করতে চাও।\""
                ),
                QuranAyah(
                    globalAyahNumber = 2552,
                    surahNumber = 21,
                    ayahNumber = 69,
                    arabic = "قُلْنَا يَا نَارُ كُونِي بَرْدًا وَسَلَامًا عَلَىٰ إِبْرَاهِيمَ",
                    english = "Allah said, \"O fire, be coolness and safety upon Ibrahim.\"",
                    bengali = "আল্লাহ বললেন, \"হে আগুন! ইব্রাহীমের জন্য শীতল ও নিরাপদ হয়ে যাও।\""
                ),
                QuranAyah(
                    globalAyahNumber = 2553,
                    surahNumber = 21,
                    ayahNumber = 70,
                    arabic = "وَأَرَادُوا بِهِ كَيْدًا فَجَعَلْنَاهُمُ الْأَخْسَرِينَ",
                    english = "And they intended for him harm, but We made them the greatest losers.",
                    bengali = "তারা তাঁর ক্ষতি করার ষড়যন্ত্র করেছিল, কিন্তু আমি তাদেরকেই সবচেয়ে ক্ষতিগ্রস্ত করলাম।"
                )
            )
        ),
        QuranSurah(
            number = 1,
            nameArabic = "الفاتحة",
            nameEn = "Al-Fatihah (The Opening)",
            nameBn = "আল-ফাতিহা (সূচনা)",
            revelationPlace = "Makkah",
            ayahs = listOf(
                QuranAyah(1, 1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "In the name of Allah, the Entirely Merciful, the Especially Merciful.", "পরম করুণাময় ও অসীম দয়ালু আল্লাহর নামে শুরু করছি।"),
                QuranAyah(2, 1, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "[All] praise is [due] to Allah, Lord of the worlds -", "সমস্ত প্রশংসা জগতসমূহের প্রতিপালক আল্লাহর জন্য।"),
                QuranAyah(3, 1, 3, "الرَّحْمَٰنِ الرَّحِيمِ", "The Entirely Merciful, the Especially Merciful,", "যিনি পরম করুণাময়, অসীম দয়ালু।"),
                QuranAyah(4, 1, 4, "مَالِكِ يَوْمِ الدِّينِ", "Sovereign of the Day of Recompense.", "প্রতিদান দিবসের মালিক।"),
                QuranAyah(5, 1, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "It is You we worship and You we ask for help.", "আমরা একমাত্র আপনারই ইবাদত করি এবং আপনারই নিকট সাহায্য চাই।"),
                QuranAyah(6, 1, 6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Guide us to the straight path -", "আমাদেরকে সরল পথ প্রদর্শন করুন।"),
                QuranAyah(7, 1, 7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.", "তাদের পথ, যাদের প্রতি আপনি অনুগ্রহ করেছেন; তাদের পথ নয়, যাদের প্রতি গজব বর্ষিত হয়েছে এবং যারা পথভ্রষ্ট হয়েছে।")
            )
        ),
        QuranSurah(
            number = 103,
            nameArabic = "العصر",
            nameEn = "Al-Asr (The Declining Day)",
            nameBn = "আল-আসর (সময়)",
            revelationPlace = "Makkah",
            ayahs = listOf(
                QuranAyah(6177, 103, 1, "وَالْعَصْرِ", "By time,", "সময়ের শপথ,"),
                QuranAyah(6178, 103, 2, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "Indeed, mankind is in loss,", "নিশ্চয়ই মানুষ ক্ষতির মধ্যে রয়েছে,"),
                QuranAyah(6179, 103, 3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "Except for those who have believed and done righteous deeds and advised each other to truth and advised each other to patience.", "তবে তারা ব্যতীত যারা ঈমান এনেছে, সৎকর্ম করেছে এবং পরস্পরকে সত্য ও ধৈর্যের উপদেশ দিয়েছে।")
            )
        ),
        QuranSurah(
            number = 112,
            nameArabic = "الإخلاص",
            nameEn = "Al-Ikhlas (The Sincerity)",
            nameBn = "আল-ইখলাস (একনিষ্ঠতা)",
            revelationPlace = "Makkah",
            ayahs = listOf(
                QuranAyah(6222, 112, 1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Say, \"He is Allah, [who is] One,", "বলুন, তিনি আল্লাহ, এক ও অদ্বিতীয়।"),
                QuranAyah(6223, 112, 2, "اللَّهُ الصَّمَدُ", "Allah, the Eternal Refuge.", "আল্লাহ অমুখাপেক্ষী।"),
                QuranAyah(6224, 112, 3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "He neither begets nor is born,", "তিনি কাউকে জন্ম দেননি এবং কারও থেকে জন্ম নেননি।"),
                QuranAyah(6225, 112, 4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Nor is there to Him any equivalent.\"", "এবং তাঁর সমতুল্য কেউ নেই।")
            )
        ),
        QuranSurah(
            number = 113,
            nameArabic = "الفلق",
            nameEn = "Al-Falaq (The Daybreak)",
            nameBn = "আল-ফালাক (উষা)",
            revelationPlace = "Makkah",
            ayahs = listOf(
                QuranAyah(6226, 113, 1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Say, \"I seek refuge in the Lord of daybreak", "বলুন, আমি আশ্রয় প্রার্থনা করছি ভোরের প্রতিপালকের,"),
                QuranAyah(6227, 113, 2, "مِن شَرِّ مَا خَلَقَ", "From the evil of that which He created", "তিনি যা সৃষ্টি করেছেন তার অনিষ্ট থেকে,"),
                QuranAyah(6228, 113, 3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "And from the evil of darkness when it settles", "রাতের অন্ধকারের অনিষ্ট থেকে যখন তা গভীর হয়,"),
                QuranAyah(6229, 113, 4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "And from the evil of the blowers in knots", "গিরায় ফুঁকদানকারিণীদের অনিষ্ট থেকে,"),
                QuranAyah(6230, 113, 5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "And from the evil of an envier when he envies.\"", "এবং হিংসুকের অনিষ্ট থেকে যখন সে হিংসা করে।")
            )
        ),
        QuranSurah(
            number = 114,
            nameArabic = "الناس",
            nameEn = "An-Nas (Mankind)",
            nameBn = "আন-নাস (মানবজাতি)",
            revelationPlace = "Makkah",
            ayahs = listOf(
                QuranAyah(6231, 114, 1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Say, \"I seek refuge in the Lord of mankind,", "বলুন, আমি আশ্রয় প্রার্থনা করছি মানুষের প্রতিপালকের,"),
                QuranAyah(6232, 114, 2, "مَلِكِ النَّاسِ", "The Sovereign of mankind,", "মানুষের অধিপতির,"),
                QuranAyah(6233, 114, 3, "إِلَٰهِ النَّاسِ", "The God of mankind,", "মানুষের উপাস্যের,"),
                QuranAyah(6234, 114, 4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "From the evil of the retreating whisperer -", "আত্মগোপনকারী কুমন্ত্রণাদাতার অনিষ্ট থেকে,"),
                QuranAyah(6235, 114, 5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Who whispers [evil] into the breasts of mankind -", "যে মানুষের অন্তরে কুমন্ত্রণা দেয়,"),
                QuranAyah(6236, 114, 6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "From among the jinn and mankind.\"", "জিন ও মানুষের মধ্য থেকে।")
            )
        )
    )

    val hadiths = listOf(
        HadithItem(
            id = "muslim_2240a",
            collectionEn = "Sahih Muslim",
            collectionBn = "সহীহ মুসলিম",
            hadithNumber = "2240a (Book 39, Hadith 196)",
            authenticityEn = "Sahih (Authentic)",
            authenticityBn = "সহীহ (বিশুদ্ধ)",
            topicEn = "Educational Context: Gecko Hadith",
            topicBn = "শিক্ষামূলক প্রাসঙ্গিকতা: টিকটিকি সংক্রান্ত হাদিস",
            arabic = "مَنْ قَتَلَ وَزَغًا فِي أَوَّلِ ضَرْبَةٍ كُتِبَتْ لَهُ مِائَةُ حَسَنَةٍ، وَفِي الثَّانِيَةِ دُونَ ذَٰلِكَ، وَفِي الثَّالِثَةِ دُونَ ذَٰلِكَ",
            english = "Abu Huraira reported Allah's Messenger (ﷺ) as saying: He who killed a gecko with the first stroke for him is such and such reward (a hundred good deeds), and for the second stroke somewhat less, and for the third stroke somewhat less.",
            bengali = "আবূ হুরাইরা (রা.) হতে বর্ণিত, রাসূলুল্লাহ (ﷺ) বলেছেন: যে ব্যক্তি প্রথম আঘাতেই একটি গিরগিটি/টিকটিকি (ওয়াযাগ) হত্যা করে তার জন্য একশত নেকি লেখা হয়, দ্বিতীয় আঘাতে তার চেয়ে কম এবং তৃতীয় আঘাতে তার চেয়েও কম।",
            sourceUrl = "https://sunnah.com/muslim:2240a",
            educationalNoteEn = "Important Clarification: This hadith explains the prophetic narration regarding the harm of the gecko (wazagh). Virtual actions inside this 3D game only award in-game XP, coins, and badges — they do NOT earn actual religious reward (Sawab), and this game never encourages cruelty toward animals.",
            educationalNoteBn = "গুরুত্বপূর্ণ স্পষ্টীকরণ: এই হাদিসটি টিকটিকি (ওয়াযাগ) সংক্রান্ত নবুওয়ী বর্ণনা তুলে ধরে। এই ৩ডি গেমের ভার্চুয়াল কার্যক্রম কেবল ইন-গেম XP, কয়েন ও ব্যাজ প্রদান করে—তা কোনোভাবেই প্রকৃত সওয়াব নয় এবং গেমটি প্রাণীর প্রতি নিষ্ঠুরতাকে উৎসাহিত করে না।"
        ),
        HadithItem(
            id = "bukhari_1",
            collectionEn = "Sahih al-Bukhari",
            collectionBn = "সহীহ আল-বুখারী",
            hadithNumber = "1",
            authenticityEn = "Sahih (Authentic)",
            authenticityBn = "সহীহ (বিশুদ্ধ)",
            topicEn = "Sincerity & Intentions",
            topicBn = "ইখলাস ও নিয়ত",
            arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            english = "Umar ibn al-Khattab reported: The Messenger of Allah (ﷺ) said: \"The reward of deeds depends upon the intentions and every person will get the reward according to what he has intended.\"",
            bengali = "উমর ইবনুল খাত্তাব (রা.) হতে বর্ণিত, রাসূলুল্লাহ (ﷺ) বলেছেন: \"সমস্ত আমল নিয়তের ওপর নির্ভরশীল, আর প্রত্যেক ব্যক্তি তাই পাবে যা সে নিয়ত করেছে।\"",
            sourceUrl = "https://sunnah.com/bukhari:1"
        ),
        HadithItem(
            id = "muslim_223",
            collectionEn = "Sahih Muslim",
            collectionBn = "সহীহ মুসলিম",
            hadithNumber = "223",
            authenticityEn = "Sahih (Authentic)",
            authenticityBn = "সহীহ (বিশুদ্ধ)",
            topicEn = "Cleanliness & Wudu",
            topicBn = "পবিত্রতা ও অজু",
            arabic = "الطُّهُورُ شَطْرُ الْإِيمَانِ",
            english = "Abu Malik al-Ash'ari reported: The Messenger of Allah (ﷺ) said: \"Cleanliness is half of faith.\"",
            bengali = "আবূ মালিক আল-আশআরী (রা.) হতে বর্ণিত, রাসূলুল্লাহ (ﷺ) বলেছেন: \"পবিত্রতা ঈমানের অর্ধেক।\"",
            sourceUrl = "https://sunnah.com/muslim:223"
        ),
        HadithItem(
            id = "bukhari_6116",
            collectionEn = "Sahih al-Bukhari",
            collectionBn = "সহীহ আল-বুখারী",
            hadithNumber = "6116",
            authenticityEn = "Sahih (Authentic)",
            authenticityBn = "সহীহ (বিশুদ্ধ)",
            topicEn = "Patience & Self-Control",
            topicBn = "ধৈর্য ও ক্রোধ নিয়ন্ত্রণ",
            arabic = "لَا تَغْضَبْ",
            english = "Abu Huraira reported: A man said to the Prophet (ﷺ), \"Advise me!\" The Prophet (ﷺ) said, \"Do not become angry.\" The man repeated his request several times, and he said, \"Do not become angry.\"",
            bengali = "আবূ হুরাইরা (রা.) হতে বর্ণিত, এক ব্যক্তি নবী করীম (ﷺ)-কে বললেন, \"আমাকে উপদেশ দিন।\" তিনি বললেন, \"রাগ করো না।\" লোকটি কয়েকবার একই কথা জিজ্ঞাসা করলে তিনি প্রতিবারই বললেন, \"রাগ করো না।\"",
            sourceUrl = "https://sunnah.com/bukhari:6116"
        ),
        HadithItem(
            id = "tirmidhi_1956",
            collectionEn = "Jami` at-Tirmidhi",
            collectionBn = "জামে আত-তিরমিযী",
            hadithNumber = "1956",
            authenticityEn = "Sahih (Albani) / Hasan",
            authenticityBn = "সহীহ / হাসান",
            topicEn = "Kindness & Good Character",
            topicBn = "সদাচার ও উত্তম চরিত্র",
            arabic = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            english = "Abu Dharr reported: The Messenger of Allah (ﷺ) said: \"Your smiling in the face of your brother is charity.\"",
            bengali = "আবূ যার (রা.) হতে বর্ণিত, রাসূলুল্লাহ (ﷺ) বলেছেন: \"তোমার ভাইয়ের মুখের দিকে তাকিয়ে মুচকি হাসাও একটি সদকা।\"",
            sourceUrl = "https://sunnah.com/tirmidhi:1956"
        ),
        HadithItem(
            id = "muslim_2564c",
            collectionEn = "Sahih Muslim",
            collectionBn = "সহীহ মুসলিম",
            hadithNumber = "2564c",
            authenticityEn = "Sahih (Authentic)",
            authenticityBn = "সহীহ (বিশুদ্ধ)",
            topicEn = "Hearts & Righteous Deeds",
            topicBn = "অন্তর ও সৎকর্ম",
            arabic = "إِنَّ اللَّهَ لَا يَنْظُرُ إِلَى صُوَرِكُمْ وَأَمْوَالِكُمْ، وَلَٰكِنْ يَنْظُرُ إِلَى قُلُوبِكُمْ وَأَعْمَالِكُمْ",
            english = "Abu Huraira reported Allah's Messenger (ﷺ) as saying: \"Verily Allah does not look to your faces and your wealth, but He looks to your hearts and to your deeds.\"",
            bengali = "আবূ হুরাইরা (রা.) হতে বর্ণিত, রাসূলুল্লাহ (ﷺ) বলেছেন: \"নিশ্চয়ই আল্লাহ তোমাদের বাহ্যিক আকৃতি ও সম্পদের দিকে তাকান না, বরং তিনি তোমাদের অন্তর ও আমলের দিকে তাকান।\"",
            sourceUrl = "https://sunnah.com/muslim:2564c"
        )
    )

    val quizQuestions = listOf(
        QuizQuestion(
            id = "q1",
            categoryEn = "Prophet Ibrahim (AS)",
            categoryBn = "নবী ইব্রাহীম (আ.)",
            questionEn = "In Surah Al-Anbiya (21:69), what did Allah command the fire to be for Prophet Ibrahim (AS)?",
            questionBn = "সূরা আল-আম্বিয়া (২১:৬৯) অনুসারে, আল্লাহ আগুনকে নবী ইব্রাহীম (আ.)-এর জন্য কী হতে নির্দেশ দিয়েছিলেন?",
            optionsEn = listOf("Coolness and safety", "Darkness and smoke", "Wind and rain", "Stone and ash"),
            optionsBn = listOf("শীতল ও নিরাপদ", "অন্ধকার ও ধোঁয়া", "বাতাস ও বৃষ্টি", "পাথর ও ছাই"),
            correctIndex = 0,
            explanationEn = "Surah Al-Anbiya 21:69 states: 'O fire, be coolness and safety (bardan wa salaman) upon Ibrahim.'",
            explanationBn = "সূরা আল-আম্বিয়া ২১:৬৯-এ বলা হয়েছে: 'হে আগুন! ইব্রাহীমের জন্য শীতল ও নিরাপদ হয়ে যাও।'",
            reference = "Quran 21:69"
        ),
        QuizQuestion(
            id = "q2",
            categoryEn = "Hadith Knowledge",
            categoryBn = "হাদিস জ্ঞান",
            questionEn = "Which authentic collection contains the famous narration 'Actions are judged by intentions' as Hadith #1?",
            questionBn = "'সমস্ত আমল নিয়তের ওপর নির্ভরশীল'—এই প্রসিদ্ধ হাদিসটি কোন গ্রন্থের ১ নম্বর হাদিস হিসেবে সংকলিত?",
            optionsEn = listOf("Sahih al-Bukhari", "Sunan Abi Dawud", "Muwatta Malik", "Musnad Ahmad"),
            optionsBn = listOf("সহীহ আল-বুখারী", "সুনান আবী দাউদ", "মুয়াত্তা মালিক", "মুসনাদ আহমাদ"),
            correctIndex = 0,
            explanationEn = "Sahih al-Bukhari opens with Hadith #1 narrated by Umar ibn al-Khattab (RA) on intentions.",
            explanationBn = "সহীহ আল-বুখারী উমর ইবনুল খাত্তাব (রা.) বর্ণিত নিয়ত সম্পর্কিত ১ নম্বর হাদিস দিয়ে শুরু হয়েছে।",
            reference = "Sahih al-Bukhari 1"
        ),
        QuizQuestion(
            id = "q3",
            categoryEn = "Wudu & Purity",
            categoryBn = "অজু ও পবিত্রতা",
            questionEn = "According to Sahih Muslim 223, what is described as 'half of faith'?",
            questionBn = "সহীহ মুসলিম ২২৩ অনুযায়ী, কোনটিকে 'ঈমানের অর্ধেক' বলা হয়েছে?",
            optionsEn = listOf("Cleanliness / Purity (At-Tuhur)", "Wealth", "Traveling", "Silence"),
            optionsBn = listOf("পবিত্রতা (আত-তুহুর)", "সম্পদ", "ভ্রমণ", "নীরবতা"),
            correctIndex = 0,
            explanationEn = "The Prophet (ﷺ) taught in Sahih Muslim 223 that At-Tuhur (cleanliness/purification) is half of faith.",
            explanationBn = "সহীহ মুসলিম ২২৩ অনুযায়ী নবী করীম (ﷺ) বলেছেন পবিত্রতা ঈমানের অর্ধেক।",
            reference = "Sahih Muslim 223"
        ),
        QuizQuestion(
            id = "q4",
            categoryEn = "Daily Salah",
            categoryBn = "দৈনিক সালাহ",
            questionEn = "How many Fard (obligatory) rakats are in Maghrib prayer?",
            questionBn = "মাগরিবের নামাজে কত রাকাত ফরজ রয়েছে?",
            optionsEn = listOf("2 Rakats", "3 Rakats", "4 Rakats", "1 Rakat"),
            optionsBn = listOf("২ রাকাত", "৩ রাকাত", "৪ রাকাত", "১ রাকাত"),
            correctIndex = 1,
            explanationEn = "Maghrib has 3 Fard rakats followed by 2 Sunnah Mu'akkadah rakats.",
            explanationBn = "মাগরিবে ৩ রাকাত ফরজ এবং এরপর ২ রাকাত সুন্নতে মুয়াক্কাদা রয়েছে।",
            reference = "Fiqh of Daily Salah"
        ),
        QuizQuestion(
            id = "q5",
            categoryEn = "Quran Knowledge",
            categoryBn = "কুরআন জ্ঞান",
            questionEn = "Which Surah reminds us that humanity is in loss except those who believe, do righteous deeds, and advise one another to truth and patience?",
            questionBn = "কোন সূরায় বলা হয়েছে মানুষ ক্ষতির মধ্যে রয়েছে, তবে ঈমানদার, সৎকর্মশীল এবং সত্য ও ধৈর্যের উপদেশদাতারা ব্যতীত?",
            optionsEn = listOf("Surah Al-Ikhlas", "Surah Al-Asr", "Surah Al-Falaq", "Surah Al-Kawthar"),
            optionsBn = listOf("সূরা আল-ইখলাস", "সূরা আল-আসর", "সূরা আল-ফালাক", "সূরা আল-কাওসার"),
            correctIndex = 1,
            explanationEn = "Surah Al-Asr (Chapter 103) summarizes the path of salvation in three concise verses.",
            explanationBn = "সূরা আল-আসর (১০৩ নং সূরা) মাত্র তিনটি আয়াতে মুক্তির পথ বর্ণনা করেছে।",
            reference = "Quran 103:1–3"
        ),
        QuizQuestion(
            id = "q6",
            categoryEn = "Hadith Verification",
            categoryBn = "হাদিস যাচাই",
            questionEn = "In Sahih Muslim 2240a, what lesson should a Muslim gamer remember about virtual actions?",
            questionBn = "সহীহ মুসলিম ২২৪০ক ও গেমিং নীতিমালা অনুযায়ী একজন মুসলিম খেলোয়াড়ের কী মনে রাখা উচিত?",
            optionsEn = listOf(
                "Virtual game coins equal actual religious Sawab",
                "Virtual points are only game XP/coins, never real Sawab",
                "Games replace daily Salah",
                "Animals should be harmed in real life"
            ),
            optionsBn = listOf(
                "ভার্চুয়াল গেম কয়েনই প্রকৃত সওয়াব",
                "ভার্চুয়াল পয়েন্ট শুধুই গেমের XP/কয়েন, প্রকৃত সওয়াব নয়",
                "গেম দৈনিক সালাহের বিকল্প",
                "বাস্তবে প্রাণীদের ক্ষতি করা উচিত"
            ),
            correctIndex = 1,
            explanationEn = "Virtual XP, coins, and badges are strictly entertainment and educational milestones—never real Sawab.",
            explanationBn = "ভার্চুয়াল XP, কয়েন ও ব্যাজ কেবল শিক্ষামূলক গেমের অংশ—এগুলো কখনোই প্রকৃত সওয়াব নয়।",
            reference = "Islamic Ethics & Sahih Muslim 2240a"
        )
    )

    val wuduSteps = listOf(
        WuduStep(
            1,
            "Intention (Niyyah) & Bismillah",
            "নিয়ত ও বিসমিল্লাহ",
            "Form a sincere intention in your heart to purify yourself for Salah, and say 'Bismillah' before starting.",
            "নামাজের জন্য পবিত্রতা অর্জনের আন্তরিক নিয়ত করুন এবং শুরুতে 'বিসমিল্লাহ' বলুন।",
            "بِسْمِ اللَّهِ",
            1
        ),
        WuduStep(
            2,
            "Wash Both Hands",
            "দুই হাত ধোয়া",
            "Wash both hands thoroughly up to the wrists three times, cleaning between the fingers.",
            "কবজি পর্যন্ত দুই হাত ভালোভাবে তিনবার ধৌত করুন এবং আঙুলের ফাঁকে খিলাল করুন।",
            null,
            3
        ),
        WuduStep(
            3,
            "Rinse the Mouth (Madmadah)",
            "কুলি করা",
            "Take clean water with your right hand and rinse your mouth thoroughly three times.",
            "ডান হাতে পানি নিয়ে ভালোভাবে তিনবার কুলি করুন।",
            null,
            3
        ),
        WuduStep(
            4,
            "Clean the Nose (Istinshaq)",
            "নাকে পানি দেওয়া",
            "Gently inhale water into the nostrils with the right hand and clear it using the left hand three times.",
            "ডান হাতে নরমভাবে নাকে পানি নিন এবং বাম হাত দিয়ে তিনবার পরিষ্কার করুন।",
            null,
            3
        ),
        WuduStep(
            5,
            "Wash the Face",
            "মুখমণ্ডল ধোয়া",
            "Wash the entire face evenly from the hairline to the chin and from ear to ear three times.",
            "কপালের চুলের গোড়া থেকে থুতনির নিচ পর্যন্ত এবং এক কানের লতি থেকে অন্য কানের লতি পর্যন্ত পুরো মুখ তিনবার ধৌত করুন।",
            null,
            3
        ),
        WuduStep(
            6,
            "Wash Forearms to Elbows",
            "কনুইসহ দুই হাত ধোয়া",
            "Wash the right arm from fingertips up to and including the elbow three times, then repeat with the left arm.",
            "প্রথমে ডান হাত আঙুলের ডগা থেকে কনুইসহ তিনবার ধৌত করুন, এরপর বাম হাত একইভাবে তিনবার ধৌত করুন।",
            null,
            3
        ),
        WuduStep(
            7,
            "Wipe Head & Ears (Masah)",
            "মাথা ও কান মাসেহ করা",
            "With wet hands, wipe over the head from front to back once, and gently wipe inside and behind the ears.",
            "ভেজা হাত দিয়ে একবার সম্পূর্ণ মাথা মাসেহ করুন এবং কানের ভেতর ও পেছনের অংশ পরিষ্কার করুন।",
            null,
            1
        ),
        WuduStep(
            8,
            "Wash Both Feet to Ankles",
            "টাখনুসহ দুই পা ধোয়া",
            "Wash the right foot including the ankle three times (cleaning between toes), then the left foot three times. Recite the Shahadah after finishing.",
            "প্রথমে ডান পা টাখনুসহ তিনবার ধৌত করুন (আঙুলের ফাঁকে পরিষ্কার করে), তারপর বাম পা তিনবার ধৌত করুন। শেষে কালিমা শাহাদাত পাঠ করুন।",
            "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
            3
        )
    )

    val salahGuides = listOf(
        SalahPrayerGuide(
            id = "fajr",
            nameArabic = "الفجر",
            nameEn = "Fajr (Dawn Prayer)",
            nameBn = "ফজর (ভোরের নামাজ)",
            fardRakats = 2,
            sunnahBefore = 2,
            sunnahAfter = 0,
            timeWindowEn = "True dawn until just before sunrise",
            timeWindowBn = "সুবহে সাদিক থেকে সূর্যোদয়ের আগ পর্যন্ত",
            stepsSummaryEn = "2 Sunnah Mu'akkadah + 2 Fard (recited aloud in congregation). Focus on calmness and Surah recitation.",
            stepsSummaryBn = "২ রাকাত সুন্নতে মুয়াক্কাদা + ২ রাকাত ফরজ (জামাতে সশব্দে কিরাত)।"
        ),
        SalahPrayerGuide(
            id = "dhuhr",
            nameArabic = "الظهر",
            nameEn = "Dhuhr (Noon Prayer)",
            nameBn = "যোহর (দুপুরের নামাজ)",
            fardRakats = 4,
            sunnahBefore = 4,
            sunnahAfter = 2,
            timeWindowEn = "After solar zenith until Asr begins",
            timeWindowBn = "সূর্য মধ্যাকাশ থেকে হেলে পড়ার পর থেকে আসরের আগ পর্যন্ত",
            stepsSummaryEn = "4 Sunnah before + 4 Fard (silent recitation) + 2 Sunnah after.",
            stepsSummaryBn = "৪ রাকাত সুন্নত + ৪ রাকাত ফরজ (নীরব কিরাত) + ২ রাকাত সুন্নত।"
        ),
        SalahPrayerGuide(
            id = "asr",
            nameArabic = "العصر",
            nameEn = "Asr (Afternoon Prayer)",
            nameBn = "আসর (বিকেলের নামাজ)",
            fardRakats = 4,
            sunnahBefore = 0,
            sunnahAfter = 0,
            timeWindowEn = "Afternoon shadow threshold until sunset",
            timeWindowBn = "বিকেলে ছায়ার নির্দিষ্ট অনুপাত থেকে সূর্যাস্তের আগ পর্যন্ত",
            stepsSummaryEn = "4 Fard (silent recitation). Maintain focus on Surah Al-Asr and afternoon remembrance.",
            stepsSummaryBn = "৪ রাকাত ফরজ (নীরব কিরাত)। ৪ রাকাত সুন্নতে গায়রে মুয়াক্কাদা পূর্বে পড়া উত্তম।"
        ),
        SalahPrayerGuide(
            id = "maghrib",
            nameArabic = "المغرب",
            nameEn = "Maghrib (Sunset Prayer)",
            nameBn = "মাগরিব (সন্ধ্যার নামাজ)",
            fardRakats = 3,
            sunnahBefore = 0,
            sunnahAfter = 2,
            timeWindowEn = "Immediately after sunset until twilight disappears",
            timeWindowBn = "সূর্যাস্তের পর থেকে শাফাক বা লাল আভা মিলিয়ে যাওয়া পর্যন্ত",
            stepsSummaryEn = "3 Fard (first 2 rakats aloud, 3rd silent) + 2 Sunnah Mu'akkadah after.",
            stepsSummaryBn = "৩ রাকাত ফরজ (প্রথম ২ রাকাত সশব্দে, ৩য় রাকাত নীরবে) + ২ রাকাত সুন্নত।"
        ),
        SalahPrayerGuide(
            id = "isha",
            nameArabic = "العشاء",
            nameEn = "Isha (Night Prayer)",
            nameBn = "ইশা (রাতের নামাজ)",
            fardRakats = 4,
            sunnahBefore = 0,
            sunnahAfter = 2,
            witrRakats = 3,
            timeWindowEn = "After twilight disappears until true dawn",
            timeWindowBn = "রাতের অন্ধকার নামার পর থেকে সুবহে সাদিকের আগ পর্যন্ত",
            stepsSummaryEn = "4 Fard (first 2 aloud) + 2 Sunnah Mu'akkadah + 3 Witr (Wajib/Sunnah Mu'akkadah).",
            stepsSummaryBn = "৪ রাকাত ফরজ + ২ রাকাত সুন্নতে মুয়াক্কাদা + ৩ রাকাত বিতর।"
        )
    )

    val cities = listOf(
        CityOption("dhaka", "Dhaka", "ঢাকা", "Bangladesh", 23.8103, 90.4125, "Asia/Dhaka", true),
        CityOption("chattogram", "Chattogram", "চট্টগ্রাম", "Bangladesh", 22.3569, 91.7832, "Asia/Dhaka", true),
        CityOption("sylhet", "Sylhet", "সিলেট", "Bangladesh", 24.8949, 91.8687, "Asia/Dhaka", true),
        CityOption("rajshahi", "Rajshahi", "রাজশাহী", "Bangladesh", 24.3745, 88.6042, "Asia/Dhaka", true),
        CityOption("khulna", "Khulna", "খুলনা", "Bangladesh", 22.8456, 89.5403, "Asia/Dhaka", true),
        CityOption("barishal", "Barishal", "বরিশাল", "Bangladesh", 22.7010, 90.3535, "Asia/Dhaka", true),
        CityOption("rangpur", "Rangpur", "রংপুর", "Bangladesh", 25.7439, 89.2752, "Asia/Dhaka", true),
        CityOption("mymensingh", "Mymensingh", "ময়মনসিংহ", "Bangladesh", 24.7471, 90.4203, "Asia/Dhaka", true),
        CityOption("cumilla", "Cumilla", "কুমিল্লা", "Bangladesh", 23.4607, 91.1809, "Asia/Dhaka", true),
        CityOption("makkah", "Makkah", "মক্কা", "Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh", false),
        CityOption("madinah", "Madinah", "মদিনা", "Saudi Arabia", 24.4672, 39.6112, "Asia/Riyadh", false),
        CityOption("istanbul", "Istanbul", "ইস্তাম্বুল", "Turkey", 41.0082, 28.9784, "Europe/Istanbul", false),
        CityOption("kuala_lumpur", "Kuala Lumpur", "কুয়ালালামপুর", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur", false),
        CityOption("london", "London", "লন্ডন", "United Kingdom", 51.5074, -0.1278, "Europe/London", false)
    )
}
