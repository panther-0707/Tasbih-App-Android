package com.tasbih.counter.data

import java.util.UUID

data class DhikrPhrase(
    val id: String = UUID.randomUUID().toString(),
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val defaultCount: Int = 100,
    val isPreset: Boolean = false
) {
    companion object {
        val defaultPhrases = listOf(
            DhikrPhrase(
                id = "preset_1",
                arabic = "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
                transliteration = "Astaghfirullah",
                translation = "I seek forgiveness from Allah and turn to Him in repentance",
                defaultCount = 100,
                isPreset = true
            ),
            DhikrPhrase(
                id = "preset_2",
                arabic = "سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ",
                transliteration = "SubhanAllahi wa bihamdihi",
                translation = "Glory and praise be to Allah",
                defaultCount = 100,
                isPreset = true
            ),
            DhikrPhrase(
                id = "preset_3",
                arabic = "لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير",
                transliteration = "La ilaha illallah wahdahu la sharika lah",
                translation = "There is no god but Allah alone, He has no partner, to Him belongs the dominion and praise, and He is over all things capable",
                defaultCount = 100,
                isPreset = true
            ),
            DhikrPhrase(
                id = "preset_4",
                arabic = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَىٰ نَبِيِّنَا مُحَمَّدٍ وَعَلَىٰ آلِهِ وَصَحْبِهِ أَجْمَعِينَ",
                transliteration = "Send blessing upon the prophet ﷺ",
                translation = "O Allah, send blessings, peace and grace upon our Prophet Muhammad and upon his family and all his companions",
                defaultCount = 100,
                isPreset = true
            )
        )
        
        val defaultDhikr = DhikrPhrase(
            id = "default",
            arabic = "",
            transliteration = "Dhikr",
            translation = "",
            defaultCount = 100,
            isPreset = true
        )
    }
}
