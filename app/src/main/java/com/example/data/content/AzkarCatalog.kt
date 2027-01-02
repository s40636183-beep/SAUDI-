package com.example.data.content

import com.example.data.model.AzkarCategory
import com.example.data.model.AzkarItem

object AzkarCatalog {
    val allAzkar: List<AzkarItem> = listOf(
        // Morning
        AzkarItem(
            "m1", AzkarCategory.MORNING, "آية الكرسي",
            "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ.",
            "Allah - there is no deity except Him, the Ever-Living, the Sustainer of all existence. Neither drowsiness overtakes Him nor sleep...",
            1, "سورة البقرة: 255", "Surah Al-Baqarah: 255"
        ),
        AzkarItem(
            "m2", AzkarCategory.MORNING, "أصبحنا وأصبح الملك لله",
            "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ.",
            "We have reached the morning and at this very time all sovereignty belongs to Allah, and all praise is for Allah.",
            1, "صحيح مسلم", "Sahih Muslim"
        ),
        AzkarItem(
            "m3", AzkarCategory.MORNING, "سيد الاستغفار",
            "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.",
            "O Allah, You are my Lord, none has the right to be worshipped except You. You created me and I am Your servant...",
            1, "صحيح البخاري", "Sahih al-Bukhari"
        ),
        AzkarItem(
            "m4", AzkarCategory.MORNING, "بسم الله الذي لا يضر مع اسمه شيء",
            "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            "In the name of Allah with whose name nothing is harmed on earth nor in the heavens, and He is the All-Hearing, the All-Knowing.",
            3, "سنن أبي داود والترمذي", "Abu Dawud & Tirmidhi"
        ),
        AzkarItem(
            "m5", AzkarCategory.MORNING, "رضيت بالله رباً",
            "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا.",
            "I am pleased with Allah as a Lord, with Islam as a religion, and with Muhammad ﷺ as a Prophet.",
            3, "أبو داود", "Abu Dawud"
        ),
        AzkarItem(
            "m6", AzkarCategory.MORNING, "سبحان الله وبحمده",
            "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، عَدَدَ خَلْقِهِ، وَرِضَا نَفْسِهِ، وَزِنَةَ عَرْشِهِ، وَمِدَادَ كَلِمَاتِهِ.",
            "Glory be to Allah and praise Him, by the number of His creation, His pleasure, the weight of His Throne, and the ink of His words.",
            3, "صحيح مسلم", "Sahih Muslim"
        ),

        // Evening
        AzkarItem(
            "e1", AzkarCategory.EVENING, "أمسينا وأمسى الملك لله",
            "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ.",
            "We have reached the evening and at this very time all sovereignty belongs to Allah, and all praise is for Allah.",
            1, "صحيح مسلم", "Sahih Muslim"
        ),
        AzkarItem(
            "e2", AzkarCategory.EVENING, "اللهم بك أمسينا",
            "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ.",
            "O Allah, by You we enter the evening, by You we enter the morning, by You we live, by You we die, and to You is the final return.",
            1, "سنن الترمذي", "At-Tirmidhi"
        ),
        AzkarItem(
            "e3", AzkarCategory.EVENING, "أعوذ بكلمات الله التامات",
            "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            "I seek refuge in the perfect words of Allah from the evil of what He has created.",
            3, "صحيح مسلم", "Sahih Muslim"
        ),
        AzkarItem(
            "e4", AzkarCategory.EVENING, "حسبي الله",
            "حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ ۖ عَلَيْهِ تَوَكَّلْتُ ۖ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ.",
            "Sufficient for me is Allah; there is no deity except Him. On Him I have relied, and He is the Lord of the Great Throne.",
            7, "أبو داود", "Abu Dawud"
        ),

        // Sleep
        AzkarItem(
            "s1", AzkarCategory.SLEEP, "باسمك اللهم أموت وأحيا",
            "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا.",
            "In Your name, O Allah, I die and I live.",
            1, "صحيح البخاري", "Sahih al-Bukhari"
        ),
        AzkarItem(
            "s2", AzkarCategory.SLEEP, "اللهم قني عذابك",
            "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ.",
            "O Allah, protect me from Your punishment on the Day You resurrect Your servants.",
            3, "أبو داود والترمذي", "Abu Dawud & Tirmidhi"
        ),
        AzkarItem(
            "s3", AzkarCategory.SLEEP, "تسبيح فاطمة قبل النوم",
            "سُبْحَانَ اللَّهِ (33)، وَالْحَمْدُ لِلَّهِ (33)، وَاللَّهُ أَكْبَرُ (34).",
            "SubhanAllah (33), Alhamdulillah (33), Allahu Akbar (34).",
            1, "صحيح البخاري ومسلم", "Bukhari & Muslim"
        ),

        // Waking up
        AzkarItem(
            "w1", AzkarCategory.WAKING, "الحمد لله الذي أحيانا",
            "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ.",
            "All praise is due to Allah who gave us life after causing us to die, and to Him is the resurrection.",
            1, "صحيح البخاري", "Sahih al-Bukhari"
        ),
        AzkarItem(
            "w2", AzkarCategory.WAKING, "الحمد لله الذي عافاني في جسدي",
            "الْحَمْدُ لِلَّهِ الَّذِي عَافَانِي فِي جَسَدِي، وَرَدَّ عَلَيَّ رُوحِي، وَأَذِنَ لِي بِذِكْرِهِ.",
            "Praise be to Allah who restored health to my body, returned my soul to me, and permitted me to remember Him.",
            1, "سنن الترمذي", "At-Tirmidhi"
        ),

        // After Prayer
        AzkarItem(
            "ap1", AzkarCategory.AFTER_PRAYER, "الاستغفار والسلام",
            "أَسْتَغْفِرُ اللَّهَ (ثلاثاً). اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.",
            "I seek forgiveness from Allah (3x). O Allah, You are Peace and from You comes peace. Blessed are You, O Possessor of majesty and honor.",
            1, "صحيح مسلم", "Sahih Muslim"
        ),
        AzkarItem(
            "ap2", AzkarCategory.AFTER_PRAYER, "لا إله إلا الله وحده لا شريك له",
            "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ.",
            "There is no deity worthy of worship except Allah alone, with no partner. To Him belongs dominion and praise, and He is over all things capable.",
            1, "صحيح البخاري ومسلم", "Bukhari & Muslim"
        ),
        AzkarItem(
            "ap3", AzkarCategory.AFTER_PRAYER, "اللهم أعني على ذكرك",
            "اللَّهُمَّ أَعِنِّي عَلَىٰ ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ.",
            "O Allah, help me to remember You, give thanks to You, and worship You in the best manner.",
            1, "أبو داود والنسائي", "Abu Dawud & Nasai"
        ),

        // Travel
        AzkarItem(
            "t1", AzkarCategory.TRAVEL, "دعاء السفر",
            "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَىٰ رَبِّنَا لَمُنقَلِبُونَ. اللَّهُمَّ إِنَّا نَسْأَلُكَ فِي سَفَرِنَا هَٰذَا الْبِرَّ وَالتَّقْوَىٰ، وَمِنَ الْعَمَلِ مَا تَرْضَىٰ.",
            "Glory be to Him who has subjected this to us, and we could never have done so ourselves. Surely to our Lord we shall return...",
            1, "صحيح مسلم", "Sahih Muslim"
        ),

        // Quranic & Prophetic Duas
        AzkarItem(
            "d1", AzkarCategory.DUAS, "دعاء خيري الدنيا والآخرة",
            "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ.",
            "Our Lord, give us in this world that which is good and in the Hereafter that which is good and protect us from the punishment of the Fire.",
            1, "سورة البقرة: 201", "Surah Al-Baqarah: 201"
        ),
        AzkarItem(
            "d2", AzkarCategory.DUAS, "دعاء الثبات على الحق",
            "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً ۚ إِنَّكَ أَنتَ الْوَهَّابُ.",
            "Our Lord, let not our hearts deviate after You have guided us and grant us from Yourself mercy. Indeed, You are the Bestower.",
            1, "سورة آل عمران: 8", "Surah Ali 'Imran: 8"
        ),
        AzkarItem(
            "d3", AzkarCategory.DUAS, "دعاء نبي الله يونس عليه السلام",
            "لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ.",
            "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
            3, "سورة الأنبياء: 87", "Surah Al-Anbya: 87"
        ),
        AzkarItem(
            "d4", AzkarCategory.DUAS, "دعاء الوالدين",
            "رَبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا.",
            "My Lord, have mercy upon them as they brought me up when I was small.",
            1, "سورة الإسراء: 24", "Surah Al-Isra: 24"
        ),
        AzkarItem(
            "d5", AzkarCategory.DUAS, "دعاء العفو والمغفرة",
            "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي.",
            "O Allah, You are Pardoning and love to pardon, so pardon me.",
            3, "سنن الترمذي", "At-Tirmidhi"
        )
    )
}
