package com.example.ruhzena.education.data

import com.example.ruhzena.education.model.EduQuestion
import com.example.ruhzena.education.model.EduQuestionType
import com.example.ruhzena.education.model.ProphetBiography
import com.example.ruhzena.education.model.ProphetChapter
import com.example.ruhzena.education.model.SourceType
import com.example.ruhzena.education.model.VerifiedSource

/**
 * Complete, richly detailed multi-chapter biographies for Prophets #14 through #25.
 * Grounded strictly in the Noble Quran, Sahih al-Bukhari, Sahih Muslim, and classical Tafsir.
 */
internal object ProphetsPart2Catalog {

    val prophets: List<ProphetBiography> = listOf(
        // 14. PROPHET MUSA (AS)
        ProphetBiography(
            id = "p_14_musa",
            orderNumber = 14,
            nameEn = "Prophet Musa (AS)",
            nameArabic = "مُوسَى",
            titleOrRole = "Kalimullah (Spoken to Directly by Allah) & Ulul-'Azm",
            peopleOrRegion = "Egypt, Madyan & Sinai (Children of Israel)",
            quranMentionsNote = "Most frequently named Prophet in the Quran (136 times across 34 Surahs, including Surah Taha 20, Al-Qasas 28, Al-A'raf 7, Ash-Shu'ara 26)",
            background = "No Prophet's life is explored in greater breadth across the Quran than Prophet Musa (AS), honored as Kalimullah because Allah spoke to him directly without an angelic intermediary (Surah An-Nisa 4:164). Born in Egypt during Pharaoh's brutal slaughter of newborn Israelite boys, Musa was miraculously preserved in the Nile River, raised inside Pharaoh's very palace, tempered through ten years of humble work in Madyan, called at Mount Tur, entrusted with liberating an enslaved nation, and gifted the revealed Torah (Tawrah).",
            mission = "Confront Pharaoh's arrogance with principled, gentle courage; liberate the oppressed Children of Israel; convey the Torah and the Ten Commandments; and guide his people patiently toward pure monotheism.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Infant on the Nile & Raised Inside Pharaoh's Palace",
                    content = "To crush the Children of Israel, Egypt's arrogant Pharaoh decreed that every newborn Israelite boy be executed while sparing the girls (Surah Al-Qasas 28:4). Allah inspired Musa's mother with remarkable reassurance: nurse him, and when fear grew acute, place him inside a sealed chest and cast it onto the Nile, trusting Allah's promise to return him to her arms and make him a Messenger (28:7).\n\nBy stunning divine irony, the river carried infant Musa straight to Pharaoh's own royal garden. Pharaoh's believing wife, Asiyah (RA), fell immediately in love with the baby and convinced Pharaoh to spare and adopt him (28:9). Allah caused baby Musa to refuse every Egyptian wet nurse; Musa's brave older sister tracked the basket and suggested a caring household—reuniting newborn Musa with his own mother the very same day (28:11–13).",
                    quranRef = "Surah Al-Qasas 28:3–13",
                    surahNumber = 28,
                    ayahNumber = 7
                ),
                ProphetChapter(
                    title = "2. Years in Madyan & Direct Divine Call at Mount Tur",
                    content = "Reaching adulthood with vigor and knowledge, Musa unintentionally killed an aggressive Egyptian while intervening to protect a beaten Israelite, immediately repented in deep remorse, and was warned to flee Egypt when palace chiefs plotted his execution (Surah Al-Qasas 28:14–21). Arriving weary in Madyan, he chivalrously drew water for two modest sisters who waited aside from the crowding shepherds, then sat under a tree making one of the Quran's most beloved duas for whatever good Allah might send down (28:24). Their righteous elderly father invited him, offered marriage to one daughter, and employed Musa honestly for ten full years (28:25–28).\n\nJourneying back toward Egypt on a chilly night, Musa spotted a radiant fire on Mount Tur. Approaching to fetch a glowing ember, he entered the sacred valley of Tuwa where Allah spoke to him directly, establishing Tawheed and Salah, granting him two clear miracles—his staff turning into a swift serpent and his hand emerging glowing white without blemish—and commissioning him alongside his eloquent brother Harun (AS) to address Pharaoh with gentle, persuasive speech (Surah Taha 20:9–44).",
                    quranRef = "Surah Al-Qasas 28:22–35; Taha 20:9–44",
                    surahNumber = 20,
                    ayahNumber = 44
                ),
                ProphetChapter(
                    title = "3. Confronting Pharaoh, The Magicians' Faith & Nine Clear Signs",
                    content = "Musa and Harun stood fearlessly before Pharaoh's court, proclaiming the Lord of all worlds and calling him to release the enslaved Israelites. Pharaoh mocked them and summoned the empire's greatest magicians for a public festival showdown. When the magicians cast ropes and staffs that appeared to slither, Musa cast his staff by Allah's command and it swallowed every illusion instantly (Surah Taha 20:65–69).\n\nRecognizing an undeniable divine miracle, the magicians immediately fell prostrate in faith—refusing to recant even when Pharaoh threatened horrific crucifixion, choosing eternal reward with Allah over fleeting earthly life (20:70–73). Allah then sent nine consecutive signs upon Egypt—drought, floods, locusts, lice, frogs, and blood—yet each time relief came, Pharaoh broke his promise in stubborn pride (Surah Al-A'raf 7:130–135).",
                    quranRef = "Surah Taha 20:56–73; Al-A'raf 7:130–136",
                    surahNumber = 20,
                    ayahNumber = 70
                ),
                ProphetChapter(
                    title = "4. Parting the Red Sea, Mount Sinai & Journey With Al-Khidr",
                    content = "Commanded by Allah to lead the Israelites out of Egypt by night, Musa reached the Red Sea at sunrise with Pharaoh's massive armed force closing rapidly behind them. Panic erupted among his followers until Musa declared with crystal certainty that his Lord stood with him and would guide the way (Surah Ash-Shu'ara 26:61–62). Striking the water with his staff, the sea parted into dry pathways flanked by towering walls of water; Musa's people crossed safely, while Pharaoh and his army drowned, with Pharaoh's body preserved as a lesson for future generations (Surah Yunus 10:90–92).\n\nLater, Musa spent forty nights in devotion on Mount Sinai receiving the Tablets of the Torah (Surah Al-A'raf 7:142–145), patiently corrected his people after the trial of the golden calf, and traveled humbly in search of higher wisdom alongside the righteous servant Al-Khidr (Surah Al-Kahf 18:60–82)—showing that even the greatest scholars never stop learning.",
                    quranRef = "Surah Ash-Shu'ara 26:61–66; Al-Kahf 18:60–82",
                    surahNumber = 26,
                    ayahNumber = 62
                )
            ),
            keyChallenges = listOf(
                "Confronting the mightiest tyrant of his era while protecting an enslaved, fearful community",
                "Leading a newly liberated nation patiently through decades of wilderness tests and complaints",
                "Balancing firm justice with humility in continuous learning (journey with Al-Khidr)"
            ),
            practicalLessons = listOf(
                "Even when addressing the worst tyrants, start with dignified, gentle speech (Surah Taha 20:44).",
                "True certainty (Yaqin) trusts Allah BEFORE seeing the escape route—just as Musa trusted before the sea split (26:62).",
                "Never underestimate small acts of kindness: watering flocks for strangers in Madyan opened Musa's entire future.",
                "Stay a humble lifelong student of wisdom, just as Musa walked far to learn from Al-Khidr."
            ),
            sources = listOf(
                VerifiedSource("Surah Taha 20:9–98", "The Noble Quran", "20:9–98", null, SourceType.QURAN, "https://quran.com/20/9", 20, 9),
                VerifiedSource("Surah Al-Qasas 28:3–43", "The Noble Quran", "28:3–43", null, SourceType.QURAN, "https://quran.com/28/7", 28, 7),
                VerifiedSource("Surah Ash-Shu'ara 26:61–66", "The Noble Quran", "26:61–66", null, SourceType.QURAN, "https://quran.com/26/62", 26, 62),
                VerifiedSource("Ashura & Rescue of Musa (AS)", "Sahih al-Bukhari", "Hadith 2004", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:2004")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_musa_1", "prophet_musa", EduQuestionType.MULTIPLE_CHOICE, "How did Allah instruct Musa and Harun (AS) to address Pharaoh initially in Surah Taha 20:44?", listOf("With gentle speech (Qawlan Layyinan)", "With curses and shouting", "Only in secret letters", "By ignoring him"), 0, "Surah Taha 20:44 instructs: 'And speak to him with gentle speech that perhaps he may be reminded or fear Allah.'", "Surah Taha 20:44")
            )
        ),

        // 15. PROPHET HARUN (AS)
        ProphetBiography(
            id = "p_15_harun",
            orderNumber = 15,
            nameEn = "Prophet Harun (AS)",
            nameArabic = "هَارُون",
            titleOrRole = "Eloquent Prophet, Partner & Peacemaker Alongside Musa (AS)",
            peopleOrRegion = "Egypt & Sinai (Children of Israel)",
            quranMentionsNote = "Named 20 times (Surah Taha 20:29–36, 90–94; Al-Qasas 28:34–35; Al-A'raf 7:142, 150; Maryam 19:53)",
            background = "Elder brother of Prophet Musa (AS), Prophet Harun (AS) was gifted with remarkable eloquence, calm diplomacy, and deep devotion. In one of the most moving acts of brotherly generosity in history, Musa (AS) prayed at Mount Tur for Allah to share the honor of prophethood with Harun as his ministerial partner—and Allah graciously granted Harun prophethood straight out of His mercy (Surah Maryam 19:53).",
            mission = "Stand shoulder-to-shoulder with Prophet Musa (AS) before Pharaoh, articulate revelation clearly, and protect unity and pure Tawheed among the Children of Israel.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Appointed Through Brotherly Dua & Facing Pharaoh Together",
                    content = "Recognizing Harun's superior fluency in speech, Musa prayed humbly at Mount Tur for Allah to appoint Harun from his own family as his helper, strengthen his back through him, and let him share fully in the prophetic mission so both could glorify and remember Allah abundantly (Surah Taha 20:29–35; Al-Qasas 28:34). Classical scholars remark that no brother ever gave a finer gift to his brother than Musa securing prophethood for Harun.\n\nAllah reassured both brothers that He would strengthen their arm, guard them with His presence, and stand with them—listening and watching as they stepped calmly into Pharaoh's imposing palace (Surah Taha 20:46).",
                    quranRef = "Surah Taha 20:29–46; Al-Qasas 28:34–35",
                    surahNumber = 20,
                    ayahNumber = 29
                ),
                ProphetChapter(
                    title = "2. Safeguarding Unity During the Golden Calf Crisis",
                    content = "When Musa ascended Mount Sinai for forty nights to receive the Torah, he entrusted Harun with leading the community in uprightness and resisting corruption (Surah Al-A'raf 7:142). During his absence, a craftsman named Samiri melted jewelry into a hollow golden calf that produced a lowing sound, luring a large faction into idolatry.\n\nHarun immediately stood up and warned them plainly that the calf was merely a grave test and that their true Lord was Ar-Rahman (the Most Merciful), urging them to follow him and obey (Surah Taha 20:90). Outnumbered and threatened with death (Surah Al-A'raf 7:150), Harun wisely refrained from sparking deadly civil war among the tribes until Musa returned. When Musa initially reacted with alarm, Harun addressed him gently as 'Son of my mother'—appealing to fraternal warmth—and explained his protective care for community unity, prompting Musa to pray tenderly for Allah's forgiveness and mercy upon both of them (7:150–151). During the Night Journey, Prophet Muhammad ﷺ met Harun (AS) in the fifth heaven (Sahih al-Bukhari 3887).",
                    quranRef = "Surah Taha 20:90–94; Al-A'raf 7:150–151",
                    surahNumber = 20,
                    ayahNumber = 90
                )
            ),
            keyChallenges = listOf(
                "Speaking truth to power alongside Musa before Pharaoh's hostile court",
                "Confronting sudden mass idolatry while preventing internal bloodshed among the Israelites",
                "De-escalating intense tension with gentle, fraternal communication"
            ),
            practicalLessons = listOf(
                "Asking trusted allies for support multiplies impact—teamwork for Allah's sake is wisdom, never weakness.",
                "True leadership defends core principles clearly while wisely avoiding needless community division.",
                "Gentle words in heated moments ('O son of my mother') cool anger and restore brotherhood."
            ),
            sources = listOf(
                VerifiedSource("Surah Taha 20:29–36 & 90–94", "The Noble Quran", "20:29–36, 90–94", null, SourceType.QURAN, "https://quran.com/20/29", 20, 29),
                VerifiedSource("Surah Al-A'raf 7:142 & 150–151", "The Noble Quran", "7:142, 150–151", null, SourceType.QURAN, "https://quran.com/7/150", 7, 150),
                VerifiedSource("Meeting Harun (AS) in the Fifth Heaven", "Sahih al-Bukhari", "Hadith 3887", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:3887")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_harun_1", "prophet_harun", EduQuestionType.MULTIPLE_CHOICE, "Why did Prophet Musa (AS) ask Allah to appoint Harun (AS) as his helper in Surah Al-Qasas 28:34?", listOf("Because Harun was more eloquent in speech", "Because Harun was a king", "Because Harun lived in Makkah", "Because Musa refused to travel"), 0, "Surah Al-Qasas 28:34 records Musa saying: 'My brother Harun is more fluent than me in tongue.'", "Surah Al-Qasas 28:34")
            )
        ),

        // 16. PROPHET DHUL-KIFL (AS)
        ProphetBiography(
            id = "p_16_dhulkifl",
            orderNumber = 16,
            nameEn = "Prophet Dhul-Kifl (AS)",
            nameArabic = "ذُو الْكِفْل",
            titleOrRole = "The Steadfast Keeper of Trusts & Righteous Judge",
            peopleOrRegion = "Ash-Sham / Heritage of the Prophets of the Levant",
            quranMentionsNote = "Explicitly honored twice by name (Surah Al-Anbiya 21:85–86; Surah Sad 38:48)",
            background = "Prophet Dhul-Kifl (AS) is celebrated in the Noble Quran alongside Prophet Isma'il, Prophet Idris, and Prophet Al-Yasa' as one of Allah's most patient (Sabirin), righteous (Salihin), and chosen elite servants (Al-Akhyar). His title 'Dhul-Kifl' literally signifies 'the Possessor of a Double Portion of Reward' or 'the One Who Guaranteed and Fulfilled a Heavy Trust.'",
            mission = "Uphold impartial justice, fulfill solemn responsibilities without losing patience or composure, and guide his community in unwavering obedience to Allah.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Quranic Rank Among the Steadfast & Chosen Elite",
                    content = "In Surah Al-Anbiya (21:85–86), Allah singles out Isma'il, Idris, and Dhul-Kifl for their monumental endurance, affirming that every one of them belonged to the Sabirin and was welcomed into Allah's boundless mercy as a righteous servant.\n\nIn Surah Sad (38:48), Allah again commands believers to remember Isma'il, Al-Yasa', and Dhul-Kifl, testifying that all of them stand among 'Al-Akhyar'—the finest, purest, and most outstanding servants of Allah.",
                    quranRef = "Surah Al-Anbiya 21:85–86; Sad 38:48",
                    surahNumber = 21,
                    ayahNumber = 85
                ),
                ProphetChapter(
                    title = "2. Classical Commentary on His Name & Mastering Anger",
                    content = "Major Tafsir scholars such as Ibn Kathir explain why he earned the honorific title Dhul-Kifl: when an aging righteous leader sought a successor willing to fast by day, stand in night prayer, and judge disputes among people without ever giving in to anger, Dhul-Kifl stepped forward and solemnly guaranteed ('takaffala') to uphold all three conditions.\n\nAccording to classical narrations reported by Ibn Jarir at-Tabari and Ibn Kathir, even when provoked relentlessly at the very hour of his brief afternoon rest by an adversary trying to trigger his temper, Dhul-Kifl preserved total calm, fairness, and self-mastery—earning his revered name. Ibn Kathir also notes scholarly discussions linking him to the Israelite prophetic heritage (some identifying him with Ezekiel or a son of Ayyub), while stressing that what is certain through revelation is his noble prophethood, steadfastness, and righteousness.",
                    quranRef = "Surah Sad 38:48",
                    surahNumber = 38,
                    ayahNumber = 48
                )
            ),
            keyChallenges = listOf(
                "Fulfilling demanding civic and spiritual commitments consistently day after day",
                "Controlling anger and upholding fairness even under deliberate provocation"
            ),
            practicalLessons = listOf(
                "Quiet, faithful fulfillment of responsibilities wins Allah's highest praise even when few stories are widely circulated.",
                "Self-restraint and mastery of anger are defining qualities of prophetic maturity.",
                "Anchor belief in what the Quran and Sahih Sunnah verify while honoring classical scholarly care."
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Anbiya 21:85–86", "The Noble Quran", "21:85–86", null, SourceType.QURAN, "https://quran.com/21/85", 21, 85),
                VerifiedSource("Surah Sad 38:48", "The Noble Quran", "38:48", null, SourceType.QURAN, "https://quran.com/38/48", 38, 48)
            ),
            quizQuestions = listOf(
                EduQuestion("qp_dhulkifl_1", "prophet_dhulkifl", EduQuestionType.TRUE_FALSE, "True or False: The Quran explicitly praises Prophet Dhul-Kifl (AS) among the patient and outstanding servants of Allah.", listOf("True", "False"), 0, "True. Surah Al-Anbiya 21:85 and Surah Sad 38:48 explicitly honor him.", "Surah Al-Anbiya 21:85; Surah Sad 38:48")
            )
        ),

        // 17. PROPHET DAWUD (AS)
        ProphetBiography(
            id = "p_17_dawud",
            orderNumber = 17,
            nameEn = "Prophet Dawud (AS)",
            nameArabic = "دَاوُود",
            titleOrRole = "Prophet-King, Recipient of the Zabur & Master of Balanced Worship",
            peopleOrRegion = "Jerusalem / Palestine (Children of Israel)",
            quranMentionsNote = "Named 16 times (Surah Al-Baqarah 2:251, An-Nisa 4:163, Al-Anbiya 21:78–80, Saba 34:10–11, Sad 38:17–26)",
            background = "Rising from a courageous young soldier in King Talut's disciplined army who toppled the feared giant Jalut (Goliath) by Allah's permission (Surah Al-Baqarah 2:251), Prophet Dawud (AS) was blessed with both prophethood and just kingship. Allah revealed the Zabur (Psalms) to him, gifted him an enchanting voice echoed by mountains and wild birds in morning and evening praise, softened iron like wax in his hands so he earned his own livelihood crafting protective chainmail, and honored him for the most balanced voluntary fasting and night worship in history.",
            mission = "Govern the Children of Israel with strict impartial justice, recite the Zabur in constant glorification of Allah, earn an honest living through manual craftsmanship, and model sustainable lifelong devotion.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Victory Over Jalut & Kingship Grounded in Humility",
                    content = "When the oppressed Israelites marched under King Talut against the formidable army of Jalut (Goliath), only a small band of deeply faithful warriors remained steadfast, reminding themselves how often a small sincere group overcomes a vast host by Allah's permission (Surah Al-Baqarah 2:249–250). Stepping forward armed only with a sling and towering faith, young Dawud defeated Jalut.\n\nAllah subsequently granted Dawud kingship, deep wisdom, and prophethood (2:251). Despite ruling a mighty realm, he never grew arrogant or lived off public taxes: Allah miraculously made solid iron pliable in his hands so he forged fine armor with measured rings (Surah Saba 34:10–11). Prophet Muhammad ﷺ praised him in Sahih al-Bukhari (2072), teaching that nobody eats food better than what they earn by the honest labor of their own hands, just like Prophet Dawud.",
                    quranRef = "Surah Al-Baqarah 2:249–251; Saba 34:10–11",
                    surahNumber = 2,
                    ayahNumber = 251
                ),
                ProphetChapter(
                    title = "2. The Zabur, Echoing Mountains & The Most Beloved Worship",
                    content = "Allah gifted Dawud (AS) the revealed Book of Psalms (Az-Zabur — Surah An-Nisa 4:163) and a voice of unmatched spiritual beauty. Whenever Dawud chanted Allah's praises at dawn and sunset, surrounding mountain ranges and flocks of birds gathered and resonated in chorus with his Tasbih (Surah Sad 38:18–19; Al-Anbiya 21:79).\n\nIn Sahih al-Bukhari (1131), Prophet Muhammad ﷺ singled out Dawud's routine as the most beloved voluntary worship to Allah: he slept half the night, stood in heartfelt Qiyam prayer for a third, and rested the final sixth; and he fasted every alternate day—staying energetic, joyful, and ready to serve his people without ever burning out.",
                    quranRef = "Surah Sad 38:17–20 (Sahih al-Bukhari 1131)",
                    surahNumber = 38,
                    ayahNumber = 18
                ),
                ProphetChapter(
                    title = "3. The Parable of the Two Disputants & Impartial Justice",
                    content = "Surah Sad (38:21–26) recounts a profound judicial test. Two visitors scaled the wall of Dawud's private prayer chamber, startling him, and presented a dispute: one possessed ninety-nine ewes while his brother owned only one, yet demanded that single ewe too. Reacting immediately before hearing the second party's side, Dawud declared the first man unjust.\n\nRealizing instantly that Allah was testing his judicial discipline, Dawud fell down in humble prostration and sought Allah's forgiveness. Allah pardoned him, drew him even closer, and gave every judge and leader an eternal constitutional principle: always judge between people strictly in truth after hearing every side, never following personal impulse or bias (38:26).",
                    quranRef = "Surah Sad 38:21–26",
                    surahNumber = 38,
                    ayahNumber = 26
                )
            ),
            keyChallenges = listOf(
                "Facing a towering opponent as a youth with pure trust in Allah",
                "Keeping humility, manual work, and impartiality alive while wielding royal authority",
                "Judging complex disputes fairly without rushing to conclusions"
            ),
            practicalLessons = listOf(
                "Dignity lies in honest self-earned work—even a Prophet-King forged armor with his own hands (Bukhari 2072).",
                "Sustainable, balanced worship (like Dawud's rhythm) outlasts bursts of unsustainable burnout (Bukhari 1131).",
                "Never pass judgment until you have listened carefully to both sides of a dispute (38:26).",
                "Returning immediately to Allah in repentance ('Awwab') turns every human oversight into spiritual elevation."
            ),
            sources = listOf(
                VerifiedSource("Surah Sad 38:17–26", "The Noble Quran", "38:17–26", null, SourceType.QURAN, "https://quran.com/38/17", 38, 17),
                VerifiedSource("Surah Al-Baqarah 2:249–251", "The Noble Quran", "2:249–251", null, SourceType.QURAN, "https://quran.com/2/251", 2, 251),
                VerifiedSource("Honest Labor of Dawud (AS)", "Sahih al-Bukhari", "Hadith 2072", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:2072"),
                VerifiedSource("Most Beloved Fast & Night Prayer", "Sahih al-Bukhari", "Hadith 1131", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:1131")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_dawud_1", "prophet_dawud", EduQuestionType.MULTIPLE_CHOICE, "Which revealed scripture was given to Prophet Dawud (AS)?", listOf("Az-Zabur (The Psalms)", "At-Tawrah", "Al-Injil", "Suhuf Ibrahim"), 0, "Surah An-Nisa 4:163 states: 'And to Dawud We gave the book [of Psalms] (Zabur).'", "Surah An-Nisa 4:163")
            )
        ),

        // 18. PROPHET SULAYMAN (AS)
        ProphetBiography(
            id = "p_18_sulayman",
            orderNumber = 18,
            nameEn = "Prophet Sulayman (AS)",
            nameArabic = "سُلَيْمَان",
            titleOrRole = "The Wise Prophet-King of Unmatched Kingdom & Gratitude",
            peopleOrRegion = "Jerusalem / Ash-Sham (and diplomatic outreach to Saba / Yemen)",
            quranMentionsNote = "Named 17 times (Surah Al-Baqarah 2:102, Al-Anbiya 21:78–82, An-Naml 27:15–44, Saba 34:12–14, Sad 38:30–40)",
            background = "Son and spiritual heir of Prophet Dawud (AS), Prophet Sulayman (AS) displayed astonishing judicial clarity even in youth (Surah Al-Anbiya 21:78–79). Allah granted him a unique, never-to-be-equaled kingdom—subjecting swift winds to carry him across a month's journey in a single morning, flowing a fountain of molten copper for his builders, placing disciplined Jinn under his command to construct grand works including Bayt al-Maqdis, and teaching him the languages of birds and insects. Yet amidst unmatched glory, his defining trait was deep humility and gratitude.",
            mission = "Wield vast miracles and sovereignty strictly in humble servitude to Allah, invite distant kingdoms such as Saba to pure monotheism through wisdom, and prove that power is a test of Shukr (gratitude).",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Miraculous Kingdom & Compassion in the Valley of Ants",
                    content = "Both Dawud and Sulayman instantly attributed their extraordinary gifts to Allah, praising Him for favoring them above many believing servants (Surah An-Naml 27:15–16). Sulayman commanded organized legions composed of humans, jinn, and birds.\n\nOne day, marching across the Valley of the Ants, his miraculous hearing caught a tiny female ant urgently warning her colony to hurry inside their nests lest Sulayman and his soldiers accidentally crush them without noticing (27:18). Moved by the ant's awareness—and its fairness in excusing his army's lack of intent—the mighty king broke into a warm smile, halted carefully to protect the tiny creatures, and prayed immediately for Allah to inspire him with constant gratitude for the blessings upon himself and his parents and to guide him into righteous works that please Allah (27:19).",
                    quranRef = "Surah An-Naml 27:15–19",
                    surahNumber = 27,
                    ayahNumber = 19
                ),
                ProphetChapter(
                    title = "2. The Hoopoe Bird & Inviting Queen Bilqis of Saba to Tawheed",
                    content = "During a disciplined inspection of his avian ranks, Sulayman noticed the Hoopoe bird (Hudhud) absent. Returning shortly, the Hoopoe brought verified news from Saba (Sheba, in ancient Yemen): a wise queen ruled a prosperous nation with a magnificent throne, yet Shaytan had led them to prostrate to the sun rather than Allah (Surah An-Naml 27:20–26). Practicing strict journalistic ethics, Sulayman verified the report before acting and sent a brief, dignified letter opening with 'Bismillahir-Rahmanir-Rahim'—inviting them humbly to submit to Allah (27:27–31).\n\nWhen Queen Bilqis wisely tested him with lavish gifts, Sulayman declined them firmly, stating that what Allah had granted him surpassed worldly treasure (27:36). As she journeyed to meet him, a righteous scholar with knowledge of scripture brought her throne before Sulayman in the blink of an eye. Rather than boasting, Sulayman immediately said this miracle was solely his Lord's favor to test whether he would be grateful or ungrateful (27:40). Witnessing the clear signs and the shimmering crystal-floored courtyard, Queen Bilqis declared willingly that she submitted alongside Sulayman to Allah, Lord of all worlds (27:44).",
                    quranRef = "Surah An-Naml 27:20–44",
                    surahNumber = 27,
                    ayahNumber = 40
                ),
                ProphetChapter(
                    title = "3. Innocence From Sorcery & His Quiet Passing",
                    content = "The Quran explicitly clears Prophet Sulayman (AS) of every false legend accusing him of magic: it was rebellious devils who spread sorcery, whereas Sulayman never disbelieved (Surah Al-Baqarah 2:102).\n\nEven his passing carried a profound theological lesson (Surah Saba 34:14): leaning upon his staff as he oversaw the Jinn completing construction work, his soul departed peacefully while his body remained upright until a small termite slowly gnawed through the base of his staff and he fell. Only then did the Jinn realize he had passed—proving forever to humanity that the Jinn do not possess knowledge of the unseen (Al-Ghayb), which belongs exclusively to Allah.",
                    quranRef = "Surah Al-Baqarah 2:102; Saba 34:14",
                    surahNumber = 34,
                    ayahNumber = 14
                )
            ),
            keyChallenges = listOf(
                "Staying deeply humble and grateful while holding greater worldly authority than any king after him",
                "Rejecting lavish diplomatic bribes while inviting powerful rulers gently toward Tawheed",
                "Administering vast teams of humans, jinn, and creatures with discipline and compassion"
            ),
            practicalLessons = listOf(
                "Treat every success as a test of gratitude: echo Sulayman's phrase that blessings come from Allah to test our Shukr (27:40).",
                "True strength notices and protects even the tiniest creature in its path (27:18–19).",
                "Verify news carefully before acting on rumors, just as Sulayman verified the Hoopoe's report (27:27).",
                "No human, jinn, or fortune-teller knows the unseen—only Allah knows Al-Ghayb (34:14)."
            ),
            sources = listOf(
                VerifiedSource("Surah An-Naml 27:15–44", "The Noble Quran", "27:15–44", null, SourceType.QURAN, "https://quran.com/27/19", 27, 19),
                VerifiedSource("Surah Saba 34:12–14", "The Noble Quran", "34:12–14", null, SourceType.QURAN, "https://quran.com/34/14", 34, 14),
                VerifiedSource("Surah Al-Baqarah 2:102", "The Noble Quran", "2:102", null, SourceType.QURAN, "https://quran.com/2/102", 2, 102)
            ),
            quizQuestions = listOf(
                EduQuestion("qp_sulayman_1", "prophet_sulayman", EduQuestionType.MULTIPLE_CHOICE, "In Surah An-Naml (27:40), how did Prophet Sulayman (AS) describe his extraordinary blessings?", listOf("'This is from the favor of my Lord to test whether I will be grateful or ungrateful'", "'This is solely due to my genius'", "'No one can challenge my power'", "'Wealth is permanent'"), 0, "Sulayman (AS) immediately attributed all success to Allah's favor as a test of gratitude.", "Surah An-Naml 27:40")
            )
        ),

        // 19. PROPHET ILYAS (AS)
        ProphetBiography(
            id = "p_19_ilyas",
            orderNumber = 19,
            nameEn = "Prophet Ilyas (AS)",
            nameArabic = "إِلْيَاس",
            titleOrRole = "Fearless Caller Against the Idol Ba'l",
            peopleOrRegion = "Baalbek / Northern Levant (Children of Israel after Sulayman)",
            quranMentionsNote = "Named in Surah Al-An'am 6:85 and detailed in Surah As-Saffat 37:123–132",
            background = "After the era of Prophet Sulayman (AS), political fragmentation and corrupt rulers dragged a region of the Levant (historically associated with Baalbek, named after the idol Ba'l) into brazen idol worship. Allah dispatched Prophet Ilyas (AS) from among the noble messengers—grouped in Surah Al-An'am (6:85) with Zakariyya, Yahya, and Isa among the righteous—to confront this corruption head-on.",
            mission = "Confront the cult of the idol Ba'l courageously, summon people back to Allah the Best of Creators, and persevere sincerely despite widespread rejection.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Challenging the Cult of Ba'l With Crystal Clarity",
                    content = "Surah As-Saffat (37:123–126) records Prophet Ilyas's unmistakable challenge to his people: appealing directly to their conscience and awe of Allah, he asked how they could possibly call upon a lifeless statue named Ba'l while abandoning the Best of Creators—Allah, their true Lord and the Lord of their earliest forefathers.\n\nInstead of softening his message to please corrupt rulers, Ilyas exposed the emptiness of idolatry with serene courage and unwavering devotion.",
                    quranRef = "Surah As-Saffat 37:123–126",
                    surahNumber = 37,
                    ayahNumber = 125
                ),
                ProphetChapter(
                    title = "2. Rejection, Sincere Believers & Eternal Peace Upon Ilyas",
                    content = "The majority rejected Ilyas and persisted in defiance—except Allah's sincere, purified servants who held fast to Tawheed (Surah As-Saffat 37:127–128). Classical exegetes such as Ibn Kathir note that after years of courageous dawah and severe hardship among hostile rulers, Allah honored Ilyas and passed the prophetic banner of reform to his devoted companion and successor, Prophet Al-Yasa' (AS).\n\nAllah sealed Ilyas's legacy across all future generations with one of the Quran's most radiant blessings: sending eternal peace upon Ilyas (Ilyasin), commending him as a doer of excellence (Muhsin), and testifying that he stood firmly among Allah's believing servants (37:129–132).",
                    quranRef = "Surah As-Saffat 37:127–132; Al-An'am 6:85",
                    surahNumber = 37,
                    ayahNumber = 130
                )
            ),
            keyChallenges = listOf(
                "Speaking pure monotheism openly in a society dominated by royal-sponsored idol worship",
                "Enduring rejection by the majority while nurturing a loyal core of sincere believers"
            ),
            practicalLessons = listOf(
                "Never compromise pure Tawheed to fit into prevailing cultural trends.",
                "Even if the majority rejects truth, sincere excellence (Ihsan) secures eternal peace and honor from Allah (37:130–131).",
                "Invest in mentoring righteous successors who will carry good work forward."
            ),
            sources = listOf(
                VerifiedSource("Surah As-Saffat 37:123–132", "The Noble Quran", "37:123–132", null, SourceType.QURAN, "https://quran.com/37/123", 37, 123),
                VerifiedSource("Surah Al-An'am 6:85", "The Noble Quran", "6:85", null, SourceType.QURAN, "https://quran.com/6/85", 6, 85)
            ),
            quizQuestions = listOf(
                EduQuestion("qp_ilyas_1", "prophet_ilyas", EduQuestionType.MULTIPLE_CHOICE, "Which idol did Prophet Ilyas (AS) warn his people against worshipping in Surah As-Saffat 37:125?", listOf("Ba'l", "Hubal", "Al-Lat", "Wadd"), 0, "Surah As-Saffat 37:125 quotes Ilyas asking: 'Do you call upon Ba'l and leave the best of creators?'", "Surah As-Saffat 37:125")
            )
        ),

        // 20. PROPHET AL-YASA' (AS)
        ProphetBiography(
            id = "p_20_alyasa",
            orderNumber = 20,
            nameEn = "Prophet Al-Yasa' (AS)",
            nameArabic = "الْيَسَع",
            titleOrRole = "Faithful Successor of Ilyas & Chosen Servant of Allah",
            peopleOrRegion = "Levant / Children of Israel",
            quranMentionsNote = "Honored explicitly twice by name (Surah Al-An'am 6:86; Surah Sad 38:48)",
            background = "Prophet Al-Yasa' (Elisha, AS) succeeded Prophet Ilyas (AS) in guiding the Children of Israel during a turbulent era when idolatry and political corruption continually threatened their covenant with Allah. The Quran places him in the highest tier of guided Messengers—honored above all contemporaries of his time and counted among Al-Akhyar (the purest, most outstanding servants of Allah).",
            mission = "Continue the prophetic reform initiated by Prophet Ilyas (AS), uphold the laws of the Torah, and call the Children of Israel steadfastly back to pure monotheism.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Favored Above the Worlds of His Era",
                    content = "In Surah Al-An'am (6:86), Allah places Al-Yasa' directly alongside Isma'il, Yunus, and Lut, declaring that Allah preferred every one of them above all people of their respective worlds, guided them onto a straight path, and chose them with His grace (6:86–88).\n\nIn Surah Sad (38:48), Allah again commands believers to recall Al-Yasa' beside Isma'il and Dhul-Kifl, honoring them all as belonging to the chosen, finest servants of Allah (Al-Akhyar).",
                    quranRef = "Surah Al-An'am 6:86–88; Sad 38:48",
                    surahNumber = 6,
                    ayahNumber = 86
                ),
                ProphetChapter(
                    title = "2. Classical Context: Carrying the Torch of Reform",
                    content = "Classical historians including Ibn Kathir note that Al-Yasa' served as the loyal companion and prophetic successor of Prophet Ilyas (AS), tirelessly reminding the Children of Israel of Allah's revelation and maintaining stability and faith throughout his lifetime despite fierce opposition from corrupt rulers.\n\nAlthough the Quran intentionally focuses on his honored status rather than lengthy episodes, his mention teaches a vital principle of Islamic scholarship: we believe wholeheartedly in his prophethood, honor his steadfast legacy, and refrain from adding unverified folklore beyond authentic sources.",
                    quranRef = "Surah Sad 38:48",
                    surahNumber = 38,
                    ayahNumber = 48
                )
            ),
            keyChallenges = listOf(
                "Sustaining spiritual reform and monotheism across a politically divided era",
                "Faithfully carrying forward the mission handed down by Prophet Ilyas (AS)"
            ),
            practicalLessons = listOf(
                "Faithfully sustaining good work begun by earlier mentors is deeply honored in Allah's sight.",
                "Every Prophet named in the Quran deserves equal love, reverence, and belief (Surah Al-Baqarah 2:285)."
            ),
            sources = listOf(
                VerifiedSource("Surah Al-An'am 6:86", "The Noble Quran", "6:86", null, SourceType.QURAN, "https://quran.com/6/86", 6, 86),
                VerifiedSource("Surah Sad 38:48", "The Noble Quran", "38:48", null, SourceType.QURAN, "https://quran.com/38/48", 38, 48)
            ),
            quizQuestions = listOf(
                EduQuestion("qp_alyasa_1", "prophet_alyasa", EduQuestionType.TRUE_FALSE, "True or False: Prophet Al-Yasa' (AS) is mentioned by name in both Surah Al-An'am (6:86) and Surah Sad (38:48).", listOf("True", "False"), 0, "True. Both verses honor Al-Yasa' (AS) among Allah's chosen prophets.", "Surah Al-An'am 6:86; Surah Sad 38:48")
            )
        ),

        // 21. PROPHET YUNUS (AS)
        ProphetBiography(
            id = "p_21_yunus",
            orderNumber = 21,
            nameEn = "Prophet Yunus (AS)",
            nameArabic = "يُونُس",
            titleOrRole = "Dhun-Nun (Companion of the Whale) — Prophet of Tawbah & Hope",
            peopleOrRegion = "Nineveh (Northern Iraq — over 100,000 inhabitants)",
            quranMentionsNote = "Surah Yunus (10) bears his name; story detailed across Surah As-Saffat 37:139–148, Al-Anbiya 21:87–88, Al-Qalam 68:48–50, Yunus 10:98",
            background = "Allah dispatched Prophet Yunus ibn Matta (AS) to the mighty Assyrian capital of Nineveh (near modern Mosul, Iraq), numbering more than one hundred thousand people (Surah As-Saffat 37:147). After years of tireless preaching met with stubborn rejection, Yunus grew frustrated and departed the city before receiving Allah's permission to leave—setting into motion one of the most unforgettable spiritual awakenings in human history.",
            mission = "Call the vast city of Nineveh to pure monotheism, model utter humility and Tasbih in the darkest moment of distress, and shepherd the only ancient city in Quranic history whose collective repentance averted divine punishment.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Leaving Nineveh & The Miracle of a Repenting City",
                    content = "After preaching passionately in Nineveh and facing persistent hostility, Yunus warned them of impending punishment and walked away in frustration without awaiting Allah's explicit leave (Surah Al-Anbiya 21:87). Unknown to him, dark omens of punishment soon loomed over Nineveh.\n\nAwakened to the truth of Yunus's warning, the entire city—men, women, elders, and children—streamed out into the open plains weeping, smashing their idols, and pleading sincerely for Allah's mercy. Surah Yunus (10:98) celebrates Nineveh as the unique city in history whose sincere collective faith averted humiliating punishment completely, allowing them to flourish in peace.",
                    quranRef = "Surah Yunus 10:98; Al-Anbiya 21:87",
                    surahNumber = 10,
                    ayahNumber = 98
                ),
                ProphetChapter(
                    title = "2. The Stormy Ship, Casting Lots & Swallowed by the Whale",
                    content = "Meanwhile, Yunus boarded a heavily laden merchant ship (Surah As-Saffat 37:140). Far out at sea, violent waves battered the vessel, threatening to sink everyone aboard. Following maritime tradition to lighten the load, the crew cast lots—and three times consecutively the lot fell on Yunus (37:141).\n\nRecognizing Allah's decree, Yunus leaped into the surging ocean. Instantly, Allah commanded a colossal whale to swallow him whole without crushing a single bone or tearing his skin (37:142). Trapped alive beneath three suffocating layers of darkness—the pitch-black night, the deep abyss of the sea, and the belly of the whale—Yunus felt utter helplessness.",
                    quranRef = "Surah As-Saffat 37:140–142",
                    surahNumber = 37,
                    ayahNumber = 142
                ),
                ProphetChapter(
                    title = "3. The Timeless Dua of Dhun-Nun & Joyful Return to Nineveh",
                    content = "In those three layers of darkness, Yunus blamed nobody—not his stubborn city, not the ship's crew, not the storm. Instead, he cried out with pure Tawheed, praise, and honest repentance: 'La ilaha illa Anta, Subhanaka inni kuntu minaz-zalimin'—declaring there is no god besides Allah, exalting His perfection, and humbly confessing his own wrongdoing (Surah Al-Anbiya 21:87).\n\nSurah As-Saffat (37:143–144) reveals a stunning spiritual secret: had Yunus not already been someone who constantly glorified Allah in comfortable days, he would have remained inside the whale until Resurrection Day! Allah answered him immediately, instructed the whale to cast him gently upon a quiet shore, caused a broad-leafed gourd plant (Yaqtin) to sprout for his shade and nourishment, restored his health, and sent him back to Nineveh—where more than 100,000 joyful believers welcomed him warmly (37:145–148). Allah sealed his rescue with a universal promise to every believer (21:88), and Prophet Muhammad ﷺ affirmed in Jami' at-Tirmidhi (3505) that no Muslim calls upon Allah with Yunus's dua in distress except that Allah responds.",
                    quranRef = "Surah Al-Anbiya 21:87–88; As-Saffat 37:143–148",
                    surahNumber = 21,
                    ayahNumber = 87
                )
            ),
            keyChallenges = listOf(
                "Battling exhaustion and frustration when years of dawah seemed fruitless",
                "Enduring terror and total isolation inside the belly of a whale in the ocean depths",
                "Learning complete patience with Allah's timing"
            ),
            practicalLessons = listOf(
                "Never give up on people or walk away from a righteous duty too soon—hearts can transform right after you think all is lost.",
                "Consistent Dhikr and Salah during easy days become your spiritual lifeline during sudden emergencies (37:143).",
                "Memorize and recite the Dua of Yunus (21:87) in every hardship: Tawheed + Praise + Honest Humility.",
                "Allah's mercy is vast enough to forgive an entire city of 100,000+ people the moment they repent sincerely (10:98)."
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Anbiya 21:87–88", "The Noble Quran", "21:87–88", null, SourceType.QURAN, "https://quran.com/21/87", 21, 87),
                VerifiedSource("Surah As-Saffat 37:139–148", "The Noble Quran", "37:139–148", null, SourceType.QURAN, "https://quran.com/37/139", 37, 139),
                VerifiedSource("Virtue of the Dua of Yunus (AS)", "Jami' at-Tirmidhi", "Hadith 3505", "Sahih", SourceType.HADITH, "https://sunnah.com/tirmidhi:3505")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_yunus_1", "prophet_yunus", EduQuestionType.MULTIPLE_CHOICE, "What happened to the people of Prophet Yunus (AS) in Nineveh (Surah Yunus 10:98)?", listOf("They sincerely repented and believed, so Allah spared and blessed them", "They were destroyed by flood", "They migrated to Rome", "None of them believed"), 0, "Surah Yunus 10:98 highlights Nineveh as the unique town whose sincere faith averted punishment.", "Surah Yunus 10:98")
            )
        ),

        // 22. PROPHET ZAKARIYYA (AS)
        ProphetBiography(
            id = "p_22_zakariyya",
            orderNumber = 22,
            nameEn = "Prophet Zakariyya (AS)",
            nameArabic = "زَكَرِيَّا",
            titleOrRole = "Guardian of Maryam & Master of Secret, Hopeful Dua",
            peopleOrRegion = "Jerusalem (Bayt al-Maqdis / Palestine)",
            quranMentionsNote = "Named 7 times (Surah Ali 'Imran 3:37–41, Maryam 19:2–11, Al-Anbiya 21:89–90)",
            background = "Prophet Zakariyya (AS) was a deeply devout elderly Prophet, priest of Bayt al-Maqdis, and honest carpenter (Sahih Muslim 2379) who was entrusted by Allah with the guardianship of young Maryam (AS), mother of Isa. Though both he and his righteous wife had reached frail old age without children, witnessing Allah's miraculous care for Maryam awakened inside him a tender, unforgettable secret prayer for a righteous heir to preserve faith.",
            mission = "Safeguard pure worship at Bayt al-Maqdis, mentor young Maryam (AS), model unshakeable optimism in dua despite impossible worldly odds, and raise Prophet Yahya (AS).",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Guardian of Maryam & The Inspiration of Miraculous Provision",
                    content = "When Maryam's pious mother dedicated her newborn daughter to serve Masjid Al-Aqsa, the righteous scholars cast lots with their pens to determine who would have the honor of raising her—and Allah granted guardianship to Prophet Zakariyya (AS) (Surah Ali 'Imran 3:37, 44).\n\nWhenever Zakariyya entered Maryam's quiet prayer sanctuary (Mihrab), he discovered fresh, out-of-season fruit—summer fruit in winter and winter fruit in summer! Amazed, he asked where it came from, and young Maryam replied simply that it came from Allah, who provides for whom He wills without limit (3:37). Realizing right then that the Lord who sends fruit out of season could surely grant a child out of season, Zakariyya turned straight to Allah in dua.",
                    quranRef = "Surah Ali 'Imran 3:37–38",
                    surahNumber = 3,
                    ayahNumber = 37
                ),
                ProphetChapter(
                    title = "2. The Whispered Prayer & Miraculous Glad Tidings of Yahya",
                    content = "Calling upon his Lord in a soft, private whisper inside the sanctuary (Surah Maryam 19:2–6), Zakariyya expressed his fragility with breathtaking tenderness: his bones had grown frail, his hair shone gray with age, and his wife was barren—yet he reminded Allah lovingly that he had never once been disappointed in praying to Him! His plea was completely selfless: not for worldly pride, but for a righteous spiritual heir who would inherit prophethood and please Allah.\n\nWhile Zakariyya still stood praying in the sanctuary, angels called out with joyous news: Allah was granting him a noble, chaste, righteous prophet-son named Yahya—a name no human had ever borne before (Surah Ali 'Imran 3:39; Maryam 19:7). When Zakariyya marveled at how this could happen in old age, the angel replied gently that creating something miraculous is effortless for Allah, who had already created Zakariyya from nothing (19:8–9). As a joyful sign of gratitude, Zakariyya stayed unable to speak to people for three days except by gestures while spending morning and evening glorifying Allah (19:10–11). Surah Al-Anbiya (21:90) highlights the family's secret to answered prayers: rushing eagerly toward good deeds, praying in both longing hope and reverent awe, and staying deeply humble.",
                    quranRef = "Surah Maryam 19:2–11; Al-Anbiya 21:89–90",
                    surahNumber = 19,
                    ayahNumber = 4
                )
            ),
            keyChallenges = listOf(
                "Decades of childlessness and advancing old age while worrying who would safeguard faith after him",
                "Earning an honest livelihood as a carpenter while carrying heavy sanctuary leadership"
            ),
            practicalLessons = listOf(
                "Keep good company: watching Maryam's pure faith inspired Zakariyya's own life-changing prayer.",
                "Never think you are too old or a situation is too impossible for Allah—make dua with husn az-zann (beautiful expectation of Allah).",
                "Secret, quiet duas whispered in sincerity often carry the greatest weight before Allah (19:3).",
                "Pair dua with rushing toward good deeds, hope, reverence, and humility (21:90)."
            ),
            sources = listOf(
                VerifiedSource("Surah Maryam 19:2–11", "The Noble Quran", "19:2–11", null, SourceType.QURAN, "https://quran.com/19/2", 19, 2),
                VerifiedSource("Surah Ali 'Imran 3:37–41", "The Noble Quran", "3:37–41", null, SourceType.QURAN, "https://quran.com/3/37", 3, 37),
                VerifiedSource("Zakariyya (AS) Was a Carpenter", "Sahih Muslim", "Hadith 2379", "Sahih", SourceType.HADITH, "https://sunnah.com/muslim:2379")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_zakariyya_1", "prophet_zakariyya", EduQuestionType.MULTIPLE_CHOICE, "Who was placed under the righteous guardianship of Prophet Zakariyya (AS) in Surah Ali 'Imran 3:37?", listOf("Maryam (AS), mother of Isa", "Asiyah", "Hajar", "Bilqis"), 0, "Surah Ali 'Imran 3:37 states Allah placed Maryam under the care of Zakariyya (AS).", "Surah Ali 'Imran 3:37")
            )
        ),

        // 23. PROPHET YAHYA (AS)
        ProphetBiography(
            id = "p_23_yahya",
            orderNumber = 23,
            nameEn = "Prophet Yahya (AS)",
            nameArabic = "يَحْيَى",
            titleOrRole = "The Wise Youth of Purity, Tenderness & Fearless Truth",
            peopleOrRegion = "Palestine / Jordan Valley & Jerusalem",
            quranMentionsNote = "Named 5 times (Surah Ali 'Imran 3:39, Al-An'am 6:85, Maryam 19:7 & 12–15, Al-Anbiya 21:90)",
            background = "Miraculously born to elderly Prophet Zakariyya (AS) and his previously barren wife, Prophet Yahya (AS) was named directly by Allah with a unique name no one had carried before (Surah Maryam 19:7). A contemporary and maternal cousin of Prophet Isa (AS), Yahya embodied luminous wisdom from boyhood, absolute moral purity, deep tenderness toward his aging parents, and fearless moral courage in confronting royal corruption.",
            mission = "Hold firmly to Allah's revealed Scripture, confirm the prophetic mission of Prophet Isa (AS), call people to purity, prayer, charity, and remembrance of Allah, and stand courageously for moral law.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Wisdom in Boyhood, Purity & Devotion to Parents",
                    content = "Allah addressed young Yahya with an inspiring charge: hold fast to the Scripture with determination and resolve (Surah Maryam 19:12). Remarkably, Allah granted him profound wisdom and sound judgment (Hukm) while still a young boy—refuting the notion that youth must be wasted in heedlessness.\n\nAllah adorned him with an unforgettable portrait of character (19:13–14): tender compassion (Hanan), spiritual purity (Zakah), deep God-consciousness (Taqwa), noble restraint (Hasur — Surah Ali 'Imran 3:39), and utmost kindness and dutifulness toward his elderly parents, completely free of arrogance or rebellion. Allah bestowed triple peace upon him: on the day he was born, the day he passed away, and the day he will be raised alive (19:15).",
                    quranRef = "Surah Maryam 19:12–15; Ali 'Imran 3:39",
                    surahNumber = 19,
                    ayahNumber = 12
                ),
                ProphetChapter(
                    title = "2. The Five Immortal Commandments of Prophet Yahya (AS)",
                    content = "In an extraordinary authentic Hadith recorded in Jami' at-Tirmidhi (2863), Prophet Muhammad ﷺ narrated that Allah commanded Prophet Yahya ibn Zakariyya (AS) with five foundational principles to practice himself and teach the Children of Israel—gathering them inside Bayt al-Maqdis until the sanctuary overflowed:\n\n1. Pure Tawheed: Worship Allah alone without associating any partner with Him.\n2. Focused Salah: Pray with full attentiveness—for Allah turns His face toward the praying servant as long as they do not turn away.\n3. Fasting: Like a person carrying fragrant musk in a crowd, the fasting believer's devotion is beloved above all fragrance to Allah.\n4. Charity (Sadaqah): Like a captive who ransoms themselves from enemies with generous giving.\n5. Abundant Dhikr: Like a traveler pursued by enemies who enters an impenetrable fortress—nothing shields a believer from Shaytan like constant remembrance of Allah.\n\nDuring the Night Journey, Prophet Muhammad ﷺ met the cousins Yahya and Isa (AS) together in the second heaven (Sahih al-Bukhari 3887).",
                    quranRef = "Surah Ali 'Imran 3:39 (Jami' at-Tirmidhi 2863)",
                    surahNumber = 3,
                    ayahNumber = 39
                )
            ),
            keyChallenges = listOf(
                "Guarding total spiritual purity and seriousness of purpose from boyhood onward",
                "Speaking clear moral truth fearlessly in a corrupt political climate"
            ),
            practicalLessons = listOf(
                "Young people can achieve extraordinary wisdom, leadership, and closeness to Allah right now—never postpone faith.",
                "True piety shines brightest through tenderness and obedience toward aging parents (19:14).",
                "Build your daily spiritual fortress around Yahya's five pillars: Tawheed, attentive Salah, fasting, charity, and constant Dhikr."
            ),
            sources = listOf(
                VerifiedSource("Surah Maryam 19:12–15", "The Noble Quran", "19:12–15", null, SourceType.QURAN, "https://quran.com/19/12", 19, 12),
                VerifiedSource("The Five Commandments of Yahya (AS)", "Jami' at-Tirmidhi", "Hadith 2863", "Sahih", SourceType.HADITH, "https://sunnah.com/tirmidhi:2863"),
                VerifiedSource("Meeting Yahya & Isa (AS) in the Second Heaven", "Sahih al-Bukhari", "Hadith 3887", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:3887")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_yahya_1", "prophet_yahya", EduQuestionType.MULTIPLE_CHOICE, "According to Surah Maryam 19:12–14, when was Prophet Yahya (AS) granted wisdom (Hukm)?", listOf("While still a young boy (Sabiyya)", "At age eighty", "Only after traveling to Egypt", "Never"), 0, "Surah Maryam 19:12 states: 'And We gave him wisdom while yet a boy.'", "Surah Maryam 19:12")
            )
        ),

        // 24. PROPHET ISA (AS)
        ProphetBiography(
            id = "p_24_isa",
            orderNumber = 24,
            nameEn = "Prophet Isa (AS)",
            nameArabic = "عِيسَى",
            titleOrRole = "Al-Masih (The Messiah), Servant & Messenger of Allah (Ulul-'Azm)",
            peopleOrRegion = "Palestine / Bethlehem & Jerusalem (Children of Israel)",
            quranMentionsNote = "Named 25 times as Isa and honored across Surah Ali 'Imran 3:45–59, An-Nisa 4:157–172, Al-Ma'idah 5:110–118, Maryam 19:16–36, As-Saff 61:6",
            background = "Prophet Isa ibn Maryam (Jesus, peace be upon him) is one of the five Greatest Messengers of Resolve (Ulul-'Azm), deeply loved and revered by every Muslim. Miraculously conceived without a human father by Allah's creative word 'Be'—just as Allah created Adam without father or mother (Surah Ali 'Imran 3:59)—he was born to the pure, honored Virgin Maryam (AS), spoke miraculously from the cradle, received the Injil (Gospel), performed stunning miracles solely by Allah's permission, foretold the coming of Prophet Muhammad ﷺ, and was raised alive to heaven by Allah.",
            mission = "Call the Children of Israel back to sincere monotheism and inward spiritual purity, convey the Injil, ease earlier strict burdens with mercy, foretell the final Messenger Ahmad (Muhammad ﷺ), and return before the Day of Judgment to establish justice.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. The Pure Maryam & Miraculous Birth Beneath the Palm Tree",
                    content = "Maryam (AS)—the only woman honored with an entire Surah named after her in the Quran—was chosen and purified by Allah above all women of the worlds (Surah Ali 'Imran 3:42). One day while she withdrew in private devotion, Angel Jibril (AS) appeared in dignified human form announcing Allah's gift of a pure, honored son who would be illustrious in both worlds (Surah Maryam 19:17–21).\n\nWhen childbirth pains overtook her alone beside a dry palm trunk, she felt anguished at the false accusations people might cast at her honor. Immediately Allah reassured her, causing a fresh stream to flow beneath her and instructing her to shake the palm trunk so ripe, nourishing dates showered down upon her (19:23–26)—showing how Allah's miracles lovingly meet even our smallest efforts.",
                    quranRef = "Surah Maryam 19:16–26; Ali 'Imran 3:42–47",
                    surahNumber = 19,
                    ayahNumber = 24
                ),
                ProphetChapter(
                    title = "2. Speaking From the Cradle & Affirming Pure Tawheed",
                    content = "Carrying infant Isa back to her community, Maryam was met with shocked accusations. Following Allah's instruction, she kept a dignified fast of silence and simply gestured toward the newborn in the cradle. Skeptics protested how anyone could converse with a baby.\n\nInstantly, by Allah's miracle, infant Isa spoke clearly to defend his mother's honor and establish his true identity forever (Surah Maryam 19:30–33): his very first declaration was that he is the servant of Allah ('Abdullah), granted scripture and prophethood, blessed wherever he goes, enjoined to observe Salah and Zakat lifelong, and made gentle and dutiful to his mother—never arrogant or wretched.",
                    quranRef = "Surah Maryam 19:27–36",
                    surahNumber = 19,
                    ayahNumber = 30
                ),
                ProphetChapter(
                    title = "3. The Injil, Miracles by Allah's Leave & Foretelling Ahmad ﷺ",
                    content = "Confirmed with the Holy Spirit (Angel Jibril) and gifted the Injil (Gospel) filled with guidance and light (Surah Al-Ma'idah 5:46, 110), Isa walked in utter humility and mercy. By Allah's explicit permission ('bi-idhnillah'), he shaped a bird of clay and breathed life into it, healed those born blind and afflicted with leprosy, and revived the dead—always reminding his followers to worship Allah alone, his Lord and their Lord (Surah Ali 'Imran 3:49–51).\n\nSupported by his loyal disciples (Al-Hawariyyun), he also delivered a historic prophecy recorded in Surah As-Saff (61:6): confirming the Torah before him and giving clear glad tidings of a final Messenger to come after him whose name would be Ahmad (Prophet Muhammad ﷺ).",
                    quranRef = "Surah Ali 'Imran 3:48–53; As-Saff 61:6",
                    surahNumber = 3,
                    ayahNumber = 49
                ),
                ProphetChapter(
                    title = "4. Protection From Crucifixion, Ascension & Future Return",
                    content = "When hostile elites conspired to kill and crucify Isa (AS), the Quran clarifies decisively that they neither killed nor crucified him—rather, it was made to appear so to them, while Allah protected His noble Messenger and raised him honorably alive unto Himself (Surah An-Nisa 4:157–158). In Surah Al-Ma'idah (5:116–117), Isa will affirm on the Day of Judgment that he never told people to worship himself or his mother besides Allah, only to worship Allah alone.\n\nAuthentic Hadiths (Sahih al-Bukhari 3448; Sahih Muslim 155) confirm that before the Day of Judgment, Prophet Isa (AS) will descend peacefully to earth as a just ruler following the Sharia of Islam, abolishing injustice and ushering in an era of remarkable peace and prosperity. Prophet Muhammad ﷺ cherished their closeness, declaring himself the nearest of all people to Isa son of Maryam in both worlds (Sahih al-Bukhari 3443).",
                    quranRef = "Surah An-Nisa 4:157–158; Al-Ma'idah 5:116–117",
                    surahNumber = 4,
                    ayahNumber = 157
                )
            ),
            keyChallenges = listOf(
                "Facing fierce hostility and assassination plots from corrupt religious and political elites",
                "Preserving pure monotheism amidst later theological exaggerations (clarified gently in Surah Al-Ma'idah 5:116)"
            ),
            practicalLessons = listOf(
                "Loving, honoring, and believing in Prophet Isa (AS) and his pure mother Maryam (AS) is an essential pillar of Islamic faith.",
                "Every blessing and miracle happens solely 'bi-idhnillah' (by Allah's permission) and points back to Tawheed.",
                "Emulate Isa's gentleness, humility, charity, and deep devotion to his mother (19:32).",
                "Engage people of other faiths with wisdom, clarity, and dignified respect."
            ),
            sources = listOf(
                VerifiedSource("Surah Maryam 19:16–36", "The Noble Quran", "19:16–36", null, SourceType.QURAN, "https://quran.com/19/30", 19, 30),
                VerifiedSource("Surah Ali 'Imran 3:45–59", "The Noble Quran", "3:45–59", null, SourceType.QURAN, "https://quran.com/3/49", 3, 49),
                VerifiedSource("Surah An-Nisa 4:157–158", "The Noble Quran", "4:157–158", null, SourceType.QURAN, "https://quran.com/4/157", 4, 157),
                VerifiedSource("Closeness & Return of Isa (AS)", "Sahih al-Bukhari", "Hadith 3443 & 3448", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:3448")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_isa_1", "prophet_isa", EduQuestionType.MULTIPLE_CHOICE, "What were the very first words infant Prophet Isa (AS) spoke from the cradle in Surah Maryam 19:30?", listOf("'Indeed, I am the servant of Allah. He has given me the Scripture and made me a prophet.'", "'I am the king of Jerusalem.'", "'Build a tower.'", "'Leave this land.'"), 0, "Surah Maryam 19:30 records Isa's clear affirmation of being Allah's servant and Prophet.", "Surah Maryam 19:30")
            )
        ),

        // 25. PROPHET MUHAMMAD ﷺ
        ProphetBiography(
            id = "p_25_muhammad",
            orderNumber = 25,
            nameEn = "Prophet Muhammad ﷺ",
            nameArabic = "مُحَمَّد ﷺ",
            titleOrRole = "Seal of the Prophets (Khatam an-Nabiyyin) & Mercy to All Worlds",
            peopleOrRegion = "Makkah, Madinah & Sent Universally to All Humanity",
            quranMentionsNote = "Named Muhammad 4 times (3:144, 33:40, 47:2, 48:29) and Ahmad once (61:6); addressed directly throughout the entire Noble Quran",
            background = "Born in Makkah around 570 CE (the Year of the Elephant) in the noble lineage of Ibrahim and Isma'il (AS), Prophet Muhammad ibn Abdullah ﷺ grew up an orphan—his father Abdullah passed before his birth and his mother Aminah when he was six—raised lovingly by his grandfather Abdul-Muttalib and uncle Abu Talib. Celebrated across Makkah long before prophethood as As-Sadiq al-Amin (the Truthful, the Trustworthy), he married the noble Khadijah bint Khuwaylid (RA) at age twenty-five and received the final, universally preserved revelation—Al-Quran—at age forty in Cave Hira.",
            mission = "Complete the grand chain of prophethood for all humanity until the Day of Judgment, convey and embody the preserved Noble Quran, establish justice, dignity, and mercy for all creation, and perfect noble human character.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Youth of Integrity, Cave Hira & First Revelation (570–610 CE)",
                    content = "Growing up amidst pre-Islamic Makkah's idolatry and tribal injustice, young Muhammad ﷺ never bowed to a single idol, never drank intoxicants, and stood by the Hilf al-Fudul pact defending oppressed travelers. Even rivals entrusted their life savings to him because his honesty was unmatched.\n\nAt age forty, while spending Ramadan in solitary contemplation inside Cave Hira atop Jabal an-Nur, Angel Jibril (AS) appeared and delivered the historic opening verses of Surah Al-'Alaq (96:1–5): commanding him to read in the Name of his Lord who created humanity and taught by the pen. Returning home in awe, his wife Khadijah (RA) comforted him with unforgettable wisdom—reassuring him that Allah would never forsake a man who upheld family ties, sheltered the weak, honored guests, and stood for truth (Sahih al-Bukhari 3). She immediately became the very first believer in Islam.",
                    quranRef = "Surah Al-'Alaq 96:1–5 (Sahih al-Bukhari 3)",
                    surahNumber = 96,
                    ayahNumber = 1
                ),
                ProphetChapter(
                    title = "2. Thirteen Makkan Years, Ta'if & The Night Journey (610–622 CE)",
                    content = "For thirteen arduous years in Makkah, the Prophet ﷺ called people patiently to pure Tawheed, care for orphans, and accountability before Allah. Early believers—like Bilal, Sumayyah, Yasir, and Khabbab—endured fierce torture, and the Prophet's clan suffered a brutal three-year starvation boycott. To protect vulnerable believers, he sent migrants to Abyssinia under its just Christian king, Al-Najashi.\n\nDuring the Year of Sorrow (10th year of prophethood), he lost both Khadijah (RA) and Abu Talib, then walked sixty miles to Ta'if only to be pelted with stones until his sandals filled with blood. When the Angel of the Mountains offered to crush the town, the Messenger of Mercy refused—praying instead that their descendants would worship Allah alone (Sahih al-Bukhari 3231). Shortly thereafter, Allah comforted him with the miraculous Night Journey (Al-Isra' wal-Mi'raj) to Masjid Al-Aqsa—where he led all earlier Prophets in prayer—and through the seven heavens, gifting the Ummah the five daily prayers (Surah Al-Isra 17:1).",
                    quranRef = "Surah Al-Isra 17:1; Al-Anbiya 21:107",
                    surahNumber = 17,
                    ayahNumber = 1
                ),
                ProphetChapter(
                    title = "3. The Hijrah & Building the Compassionate Society of Madinah",
                    content = "In 622 CE (marking Year 1 of the Hijri calendar), after Quraysh chiefs conspired to assassinate him, the Prophet ﷺ migrated to Madinah alongside his closest companion Abu Bakr as-Siddiq (RA)—leaving young Ali (RA) behind to return every single deposit entrusted to him even by his enemies! Sheltering three days inside Cave Thawr as trackers stood inches away, he calmed Abu Bakr with eternal certainty: 'Do not grieve; indeed, Allah is with us!' (Surah At-Tawbah 9:40).\n\nIn Madinah, his first steps built a timeless civilization: constructing Masjid an-Nabawi, uniting the Muhajirun (migrants) and Ansar (helpers) in unprecedented brotherhood, and drafting the Charter of Madinah guaranteeing mutual security, rule of law, and religious freedom. Over the next years, the community stood firm through defensive trials at Badr (2 AH), Uhud (3 AH), and the Trench (5 AH), before signing the visionary peace Treaty of Hudaybiyyah (6 AH), which Allah praised as a manifest victory (Surah Al-Fath 48:1) because peace opened thousands of hearts to Islam.",
                    quranRef = "Surah At-Tawbah 9:40; Al-Fath 48:1",
                    surahNumber = 9,
                    ayahNumber = 40
                ),
                ProphetChapter(
                    title = "4. Conquest of Makkah, Farewell Sermon & Finality of Prophethood",
                    content = "In Ramadan 8 AH (630 CE), after Quraysh violated the peace treaty, the Prophet ﷺ entered Makkah peacefully with ten thousand believers—bowing his head so humbly in gratitude upon his camel that his beard nearly touched the saddle. Purifying the Sacred Ka'bah of all 360 idols and choosing formerly enslaved Bilal ibn Rabah (RA) to call the Adhan from its roof, he stood before twenty years' worth of former persecutors and granted sweeping amnesty, echoing Prophet Yusuf (AS): 'No blame upon you today; go, for you are free!' (Sahih Muslim 1780).\n\nIn 10 AH during the Farewell Pilgrimage, he addressed over 100,000 Muslims, proclaiming the sanctity of human life and honor, upholding women's rights, abolishing interest and tribal racism ('No Arab is superior to a non-Arab except through Taqwa' — Musnad Ahmad 23489; Sahih Muslim 1218), and receiving the completion of the religion (Surah Al-Ma'idah 5:3). He passed away peacefully in Madinah in Rabi' al-Awwal 11 AH, leaving behind the preserved Quran, his living Sunnah, and his eternal station as Khatam an-Nabiyyin—the Seal of the Prophets (Surah Al-Ahzab 33:40; Sahih al-Bukhari 3535).",
                    quranRef = "Surah Al-Ahzab 33:21, 40; Al-Ma'idah 5:3",
                    surahNumber = 33,
                    ayahNumber = 21
                )
            ),
            keyChallenges = listOf(
                "Growing up an orphan and enduring 13 years of Makkan mockery, torture of followers, and starvation boycott",
                "Suffering the Year of Sorrow and stoning at Ta'if while still choosing mercy over vengeance",
                "Building a harmonious, resilient community in Madinah and forgiving former enemies at the peak of victory"
            ),
            practicalLessons = listOf(
                "Walking in Prophet Muhammad's ﷺ Sunnah of mercy, honesty, family gentleness, and sincere worship earns Allah's love (Surah Ali 'Imran 3:31).",
                "Pair thoughtful planning with deep Tawakkul, just as he demonstrated throughout the Hijrah.",
                "Real greatness reveals itself in humility and forgiveness when you hold total power.",
                "Send abundant Salawat upon him daily: Allahumma salli 'ala Muhammad wa 'ala ali Muhammad."
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Ahzab 33:21 & 33:40", "The Noble Quran", "33:21, 40", null, SourceType.QURAN, "https://quran.com/33/21", 33, 21),
                VerifiedSource("Surah Al-Anbiya 21:107", "The Noble Quran", "21:107", null, SourceType.QURAN, "https://quran.com/21/107", 21, 107),
                VerifiedSource("Beginning of Revelation & Ta'if", "Sahih al-Bukhari", "Hadith 3 & 3231", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:3231"),
                VerifiedSource("Seal of the Prophets & Farewell Sermon", "Sahih al-Bukhari 3535; Sahih Muslim 1218", "3535 / 1218", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:3535")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_muh_1", "prophet_muhammad", EduQuestionType.MULTIPLE_CHOICE, "Which Quranic verse affirms Prophet Muhammad ﷺ as Khatam an-Nabiyyin (Seal of the Prophets)?", listOf("Surah Al-Ahzab 33:40", "Surah Al-Kawthar 108:1", "Surah Al-Falaq 113:1", "Surah Al-Fil 105:1"), 0, "Surah Al-Ahzab 33:40 explicitly affirms he is the Messenger of Allah and Seal of the Prophets.", "Surah Al-Ahzab 33:40")
            )
        )
    )
}
