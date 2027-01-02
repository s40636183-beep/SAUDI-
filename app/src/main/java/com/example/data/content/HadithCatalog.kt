package com.example.data.content

import com.example.data.model.HadithCollection
import com.example.data.model.HadithItem

object HadithCatalog {
    val allHadiths: List<HadithItem> = listOf(
        HadithItem(
            "b1", HadithCollection.BUKHARI, "1",
            "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى، فَمَنْ كَانَتْ هِجْرَتُهُ إِلَى دُنْيَا يُصِيبُهَا أَوْ إِلَى امْرَأَةٍ يَنْكِحُهَا فَهِجْرَتُهُ إِلَى مَا هَاجَرَ إِلَيْهِ.",
            "Actions are judged by intentions, and every person will get what they intended.",
            "عمر بن الخطاب رضي الله عنه", "Umar ibn al-Khattab (RA)",
            "صحيح متفق عليه", "Sahih (Agreed Upon)", "بدء الوحي", "Book of Revelation"
        ),
        HadithItem(
            "b2", HadithCollection.BUKHARI, "13",
            "لاَ يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ.",
            "None of you truly believes until he loves for his brother what he loves for himself.",
            "أنس بن مالك رضي الله عنه", "Anas ibn Malik (RA)",
            "صحيح متفق عليه", "Sahih (Agreed Upon)", "الإيمان", "Book of Faith"
        ),
        HadithItem(
            "b3", HadithCollection.BUKHARI, "5027",
            "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ.",
            "The best among you are those who learn the Quran and teach it.",
            "عثمان بن عفان رضي الله عنه", "Uthman ibn Affan (RA)",
            "صحيح", "Sahih", "فضائل القرآن", "Virtues of the Quran"
        ),
        HadithItem(
            "b4", HadithCollection.BUKHARI, "6018",
            "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ.",
            "Whoever believes in Allah and the Last Day should speak good or remain silent.",
            "أبو هريرة رضي الله عنه", "Abu Hurairah (RA)",
            "صحيح متفق عليه", "Sahih (Agreed Upon)", "الأدب", "Good Manners"
        ),
        HadithItem(
            "b5", HadithCollection.BUKHARI, "6412",
            "نِعْمَتَانِ مَغْبُونٌ فِيهِمَا كَثِيرٌ مِنَ النَّاسِ: الصِّحَّةُ وَالْفَرَاغُ.",
            "There are two blessings that many people lose out on: health and free time.",
            "عبد الله بن عباس رضي الله عنهما", "Ibn Abbas (RA)",
            "صحيح", "Sahih", "الرقاق", "Heart Softeners"
        ),
        HadithItem(
            "m1", HadithCollection.MUSLIM, "223",
            "الطُّهُورُ شَطْرُ الإِيمَانِ، وَالْحَمْدُ لِلَّهِ تَمْلأُ الْمِيزَانَ، وَسُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ تَمْلَآنِ مَا بَيْنَ السَّمَاوَاتِ وَالأَرْضِ.",
            "Purity is half of faith. Alhamdulillah fills the scale, and SubhanAllah and Alhamdulillah fill what is between the heavens and the earth.",
            "أبو مالك الأشعري رضي الله عنه", "Abu Malik al-Ash'ari (RA)",
            "صحيح", "Sahih", "الطهارة", "Purification"
        ),
        HadithItem(
            "m2", HadithCollection.MUSLIM, "55",
            "الدِّينُ النَّصِيحَةُ. قُلْنَا: لِمَنْ؟ قَالَ: لِلَّهِ وَلِكِتَابِهِ وَلِرَسُولِهِ وَلأَئِمَّةِ الْمُسْلِمِينَ وَعَامَّتِهِمْ.",
            "Religion is sincere advice. We asked: To whom? He said: To Allah, His Book, His Messenger, the leaders of the Muslims, and their common folk.",
            "تميم الداري رضي الله عنه", "Tamim ad-Dari (RA)",
            "صحيح", "Sahih", "الإيمان", "Book of Faith"
        ),
        HadithItem(
            "m3", HadithCollection.MUSLIM, "2564",
            "إِنَّ اللَّهَ لاَ يَنْظُرُ إِلَى صُوَرِكُمْ وَأَمْوَالِكُمْ، وَلَكِنْ يَنْظُرُ إِلَى قُلُوبِكُمْ وَأَعْمَالِكُمْ.",
            "Indeed Allah does not look at your appearance or your wealth, rather He looks at your hearts and your deeds.",
            "أبو هريرة رضي الله عنه", "Abu Hurairah (RA)",
            "صحيح", "Sahih", "البر والصلة", "Virtue and Good Relations"
        ),
        HadithItem(
            "m4", HadithCollection.MUSLIM, "2588",
            "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ، وَمَا زَادَ اللَّهُ عَبْدًا بِعَفْوٍ إِلَّا عِزًّا، وَمَا تَوَاضَعَ أَحَدٌ لِلَّهِ إِلَّا رَفَعَهُ اللَّهُ.",
            "Charity does not decrease wealth; Allah increases the one who forgives in honor, and whoever humbles himself for Allah, Allah elevates him.",
            "أبو هريرة رضي الله عنه", "Abu Hurairah (RA)",
            "صحيح", "Sahih", "البر والصلة", "Virtue and Good Relations"
        ),
        HadithItem(
            "n1", HadithCollection.NAWAWI, "12",
            "مِنْ حُسْنِ إِسْلَامِ الْمَرْءِ تَرْكُهُ مَا لَا يَعْنِيهِ.",
            "Part of the perfection of one's Islam is leaving alone that which does not concern him.",
            "أبو هريرة رضي الله عنه", "Abu Hurairah (RA)",
            "حديث حسن صحيح", "Hasan Sahih", "الأربعون النووية", "Forty Hadith"
        ),
        HadithItem(
            "n2", HadithCollection.NAWAWI, "16",
            "أَنَّ رَجُلًا قَالَ لِلنَّبِيِّ ﷺ: أَوْصِنِي. قَالَ: لَا تَغْضَبْ، فَرَدَّدَ مِرَارًا، قَالَ: لَا تَغْضَبْ.",
            "A man said to the Prophet ﷺ: 'Advise me.' He replied: 'Do not become angry.' The man repeated his request several times, and he said: 'Do not become angry.'",
            "أبو هريرة رضي الله عنه", "Abu Hurairah (RA)",
            "صحيح", "Sahih", "الأربعون النووية", "Forty Hadith"
        ),
        HadithItem(
            "n3", HadithCollection.NAWAWI, "18",
            "اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ.",
            "Be mindful of Allah wherever you are, follow a bad deed with a good deed to erase it, and treat people with good character.",
            "أبو ذر ومعاذ بن جبل رضي الله عنهما", "Abu Dharr & Mu'adh (RA)",
            "حديث حسن صحيح", "Hasan Sahih", "الأربعون النووية", "Forty Hadith"
        ),
        HadithItem(
            "n4", HadithCollection.NAWAWI, "19",
            "يَا غُلَامُ، إِنِّي أُعَلِّمُكَ كَلِمَاتٍ: احْفَظِ اللَّهَ يَحْفَظْكَ، احْفَظِ اللَّهَ تَجِدْهُ تُجَاهَكَ، إِذَا سَأَلْتَ فَاسْأَلِ اللَّهَ، وَإِذَا اسْتَعَنْتَ فَاسْتَعِنْ بِاللَّهِ.",
            "Young man, I will teach you some words: Be mindful of Allah and He will protect you. Be mindful of Allah and you will find Him before you. When you ask, ask Allah; when you seek help, seek help from Allah.",
            "عبد الله بن عباس رضي الله عنهما", "Ibn Abbas (RA)",
            "حديث حسن صحيح", "Hasan Sahih", "الأربعون النووية", "Forty Hadith"
        ),
        HadithItem(
            "n5", HadithCollection.NAWAWI, "34",
            "مَنْ رَأَى مِنْكُمْ مُنْكَرًا فَلْيُغَيِّرْهُ بِيَدِهِ، فَإِنْ لَمْ يَسْتَطِعْ فَبِلِسَانِهِ، فَإِنْ لَمْ يَسْتَطِعْ فَبِقَلْبِهِ، وَذَلِكَ أَضْعَفُ الْإِيمَانِ.",
            "Whoever among you sees an evil, let him change it with his hand; if he cannot, then with his tongue; if he cannot, then with his heart — and that is the weakest of faith.",
            "أبو سعيد الخدري رضي الله عنه", "Abu Sa'id al-Khudri (RA)",
            "صحيح مسلم", "Sahih Muslim", "الأربعون النووية", "Forty Hadith"
        )
    )
}
