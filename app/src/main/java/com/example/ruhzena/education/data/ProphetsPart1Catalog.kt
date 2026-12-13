package com.example.ruhzena.education.data

import com.example.ruhzena.education.model.EduQuestion
import com.example.ruhzena.education.model.EduQuestionType
import com.example.ruhzena.education.model.ProphetBiography
import com.example.ruhzena.education.model.ProphetChapter
import com.example.ruhzena.education.model.SourceType
import com.example.ruhzena.education.model.VerifiedSource

/**
 * Complete, richly detailed multi-chapter biographies for Prophets #1 through #13.
 * Grounded strictly in the Noble Quran, Sahih al-Bukhari, Sahih Muslim, and classical Tafsir.
 */
internal object ProphetsPart1Catalog {

    val prophets: List<ProphetBiography> = listOf(
        // 1. PROPHET ADAM (AS)
        ProphetBiography(
            id = "p_01_adam",
            orderNumber = 1,
            nameEn = "Prophet Adam (AS)",
            nameArabic = "آدَم",
            titleOrRole = "Father of Humanity & First Prophet of Allah",
            peopleOrRegion = "Paradise, then Earth — Ancestor of all humankind",
            quranMentionsNote = "Named 25 times in the Quran (Surah Al-Baqarah 2:30–39, Al-A'raf 7:11–25, Al-Hijr 15:26–44, Taha 20:115–124, Sad 38:71–85)",
            background = "Prophet Adam (AS) was the very first human being and the first Messenger of pure monotheism. Allah personally shaped him from clay gathered across diverse soils of the earth—accounting for the rich variety of human complexions and temperaments (Jami' at-Tirmidhi 2955)—and breathed a noble soul into him. Endowed with intellect, free will, and direct divine instruction, Adam (AS) established both human stewardship (Khilafah) and the enduring path of sincere repentance.",
            mission = "Establish righteous stewardship upon the earth, worship Allah alone, uphold the dignity of knowledge, and teach humanity how to return humbly to Allah whenever they stumble.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. The Decree of Stewardship & Creation From Clay",
                    content = "Before humanity walked the earth, Allah informed the angels that He was appointing a steward (Khalifah) on earth (Surah Al-Baqarah 2:30). Seeking understanding rather than protesting, the angels wondered why creatures capable of conflict would be placed there when angels already praised Allah endlessly. Allah answered that He possessed wisdom far beyond what they knew.\n\nAllah molded Adam (AS) from dark, resonant clay (Surah Al-Hijr 15:26–29) and breathed life into him. In Sahih al-Bukhari (3326), the Prophet Muhammad ﷺ narrated that Allah created Adam sixty cubits tall and instructed him to greet a gathering of angels with Salam (peace). The angels replied by adding Allah's mercy, establishing 'As-salamu alaykum' as the eternal greeting for Adam and all his offspring.",
                    quranRef = "Surah Al-Baqarah 2:30; Al-Hijr 15:26–29",
                    surahNumber = 2,
                    ayahNumber = 30
                ),
                ProphetChapter(
                    title = "2. The Dignity of Knowledge & Iblis's Pride",
                    content = "To reveal humanity's unique gift for learning and moral reasoning, Allah taught Adam the names and natures of all created things and then asked the angels to name them (Surah Al-Baqarah 2:31–33). The angels humbly acknowledged that they knew nothing except what Allah had taught them, whereas Adam articulated the names fluently. Allah then commanded the angels to bow in honor before Adam—a gesture of respect in obedience to Allah, not worship.\n\nEvery angel prostrated immediately except Iblis, a being from the Jinn (Surah Al-Kahf 18:50). Blinded by vanity, Iblis argued that his fiery origin made him superior to Adam's earthen clay (Surah Al-A'raf 7:12). That single act of arrogance became the root sin of pride in creation. Expelled from divine favor, Iblis vowed to lure Adam's descendants from every angle, while Allah assured humanity that Shaytan holds zero power over sincere, devoted servants (Surah Al-Hijr 15:42).",
                    quranRef = "Surah Al-Baqarah 2:31–34; Al-A'raf 7:11–18",
                    surahNumber = 7,
                    ayahNumber = 12
                ),
                ProphetChapter(
                    title = "3. Hawwa (Eve), The Single Boundary & Shaytan's Deception",
                    content = "From the same soul Allah created Hawwa (Eve) so that Adam would enjoy peace, companionship, and love (Surah An-Nisa 4:1; Al-A'raf 7:189). Both were welcomed to dwell comfortably in Paradise and eat freely from every tree save one single tree, placed as a simple test of conscious obedience (Surah Al-Baqarah 2:35). Allah explicitly warned Adam that Iblis was an open enemy seeking to strip them of Paradise's comfort (Surah Taha 20:117).\n\nShaytan returned relentlessly with whispered flattery, claiming the forbidden fruit granted immortality and an everlasting kingdom, and even swore false oaths in Allah's name that he only wished them well (Surah Al-A'raf 7:20–21). In a moment of human lapse and forgetfulness (Surah Taha 20:115), both tasted from the tree and immediately felt acute regret, hastily covering themselves with garden leaves.",
                    quranRef = "Surah Al-A'raf 7:19–22; Taha 20:115–121",
                    surahNumber = 7,
                    ayahNumber = 19
                ),
                ProphetChapter(
                    title = "4. Humble Repentance (Tawbah) & Beginning Life on Earth",
                    content = "What separates Prophet Adam (AS) from Iblis is how each responded after erring. Iblis blamed Allah, defended his ego, and persisted in rebellion. Adam and Hawwa made zero excuses. Broken in humility, they accepted complete responsibility and pleaded with the words of repentance Allah Himself mercifully taught them (Surah Al-A'raf 7:23): confessing they had wronged their own souls and begging for His forgiveness and mercy so they would not be among the losers.\n\nAllah accepted their Tawbah completely and chose Adam for guidance (Surah Al-Baqarah 2:37; Taha 20:122). Thus Islam affirms no inherited 'original sin'—every newborn enters the world pure upon Fitrah. Allah then sent Adam and Hawwa to earth to live out human stewardship, promising complete peace without fear or sorrow to everyone who follows His revealed guidance (2:38).",
                    quranRef = "Surah Al-A'raf 7:23–25; Al-Baqarah 2:37–38",
                    surahNumber = 7,
                    ayahNumber = 23
                ),
                ProphetChapter(
                    title = "5. The Two Sons (Habil & Qabil) & Adam's Legacy",
                    content = "On earth, Adam and Hawwa nurtured the first human community in Tawheed, gratitude, and lawful livelihood. The Quran recounts a sobering test between two of Adam's sons, Habil and Qabil (Surah Al-Ma'idah 5:27–31). Both presented an offering to Allah; Allah accepted Habil's offering because of his sincerity and God-consciousness, while rejecting Qabil's insincere offering. Consumed by envy, Qabil threatened his brother's life. Habil refused to retaliate out of awe for Allah, reminding his brother that Allah accepts deeds solely from the righteous.\n\nAfter Qabil committed the first murder in human history, Allah sent a raven scratching the soil to teach him how to bury his brother's body, overwhelming Qabil with remorse. From this tragedy Allah legislated the supreme sanctity of every innocent human life (5:32). Prophet Adam (AS) guided generations of his descendants in pure monotheism until his peaceful passing, when angels attended his burial to teach humanity funeral etiquette.",
                    quranRef = "Surah Al-Ma'idah 5:27–32",
                    surahNumber = 5,
                    ayahNumber = 27
                )
            ),
            keyChallenges = listOf(
                "Detecting Shaytan's deception when disguised as sincere friendship",
                "Transitioning from the serenity of Paradise to earthly stewardship and labor",
                "Bearing a father's grief when jealousy caused the first bloodshed between his sons"
            ),
            practicalLessons = listOf(
                "Pride and excuses (Iblis's response) ruin the soul; immediate honesty and repentance (Adam's response) bring you straight back to Allah's mercy.",
                "Every person is born pure and responsible only for their own actions—there is no inherited guilt in Islam.",
                "Envy destroys families and deeds; Allah values the sincerity and Taqwa inside the heart (5:27).",
                "All human beings share one single parentage in Adam and Hawwa, leaving zero room for racism or arrogance."
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Baqarah 2:30–39", "The Noble Quran", "2:30–39", null, SourceType.QURAN, "https://quran.com/2/30", 2, 30),
                VerifiedSource("Surah Al-A'raf 7:11–25", "The Noble Quran", "7:11–25", null, SourceType.QURAN, "https://quran.com/7/23", 7, 23),
                VerifiedSource("Surah Al-Ma'idah 5:27–32", "The Noble Quran", "5:27–32", null, SourceType.QURAN, "https://quran.com/5/27", 5, 27),
                VerifiedSource("Creation of Adam & Greeting of Salam", "Sahih al-Bukhari", "Hadith 3326", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:3326")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_adam_1", "prophet_adam", EduQuestionType.MULTIPLE_CHOICE, "How did Prophet Adam (AS) respond after slipping and eating from the forbidden tree?", listOf("He took full responsibility and begged Allah for forgiveness (Surah Al-A'raf 7:23)", "He argued stubbornly like Iblis", "He despaired and gave up praying", "He denied the mistake"), 0, "Adam (AS) modeled immediate, humble Tawbah (Surah Al-A'raf 7:23).", "Surah Al-A'raf 7:23")
            )
        ),

        // 2. PROPHET IDRIS (AS)
        ProphetBiography(
            id = "p_02_idris",
            orderNumber = 2,
            nameEn = "Prophet Idris (AS)",
            nameArabic = "إِدْرِيس",
            titleOrRole = "As-Siddiq — The Truthful, Patient & Elevated Prophet",
            peopleOrRegion = "Early generations of humanity after Adam (AS) and Shith (AS)",
            quranMentionsNote = "Explicitly honored twice by name in the Quran (Surah Maryam 19:56–57; Surah Al-Anbiya 21:85–86)",
            background = "Prophet Idris (AS) belonged to the earliest generations after Adam (AS) and is recognized by major Islamic historians such as Ibn Kathir as an ancestor of Prophet Nuh (AS). Although the Quran keeps his narrative concise, every adjective Allah assigns him carries extraordinary honor: he is titled a Siddiq (utterly truthful in belief, speech, and conduct), a chosen Prophet, one of the Sabirin (deeply steadfast), and elevated by Allah to a high, noble station.",
            mission = "Safeguard pure monotheism during the earliest centuries of human civilization, embody absolute honesty, and guide society toward devout worship and beneficial knowledge.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Quranic Testimony: Siddiq, Patience & Lofty Elevation",
                    content = "In Surah Maryam (19:56–57), Allah commands that Idris be remembered in the Book as an exemplar of unshakable truthfulness and prophethood whom Allah raised to a high station (Makanan 'Aliyya). The rank of Siddiq signifies total harmony between inward conviction, spoken word, and righteous action.\n\nIn Surah Al-Anbiya (21:85–86), Allah lists Idris alongside Prophet Isma'il and Prophet Dhul-Kifl, praising them all for their extraordinary steadfastness (Sabr) and affirming that He admitted them into His vast mercy as righteous servants.",
                    quranRef = "Surah Maryam 19:56–57; Al-Anbiya 21:85–86",
                    surahNumber = 19,
                    ayahNumber = 56
                ),
                ProphetChapter(
                    title = "2. Classical Historical Notes & The Fourth Heaven Encounter",
                    content = "Classical Tafsir scholars including Ibn Kathir note early reports describing Idris (AS) as calling early communities to worship Allah alone as moral heedlessness began to appear, and crediting him with early skills in writing with the pen and tailoring—while carefully emphasizing that Muslims treat unverified historical details cautiously and anchor belief strictly in revelation.\n\nWhat is firmly established in Sahih al-Bukhari (3207, 3887) and Sahih Muslim (162) is Prophet Muhammad's ﷺ encounter with Idris (AS) during the Night Journey (Al-Isra' wal-Mi'raj). Ascending to the fourth heaven with Angel Jibril (AS), the Prophet ﷺ was warmly welcomed by Idris (AS) as a righteous brother and Prophet—vividly illuminating the lofty station promised in Surah Maryam 19:57.",
                    quranRef = "Surah Maryam 19:57 (Sahih al-Bukhari 3207)",
                    surahNumber = 19,
                    ayahNumber = 57
                )
            ),
            keyChallenges = listOf(
                "Protecting pure monotheism and personal integrity across early human settlements",
                "Maintaining lifelong consistency, patience, and devotion"
            ),
            practicalLessons = listOf(
                "Consistency in honesty (Sidq) and quiet patience (Sabr) elevate a believer to the highest spiritual stations.",
                "Sound Islamic knowledge distinguishes clearly between verified Quran/Sunnah facts and unconfirmed stories.",
                "Combining heartfelt worship with practical learning and honest craftsmanship reflects the Prophetic ideal."
            ),
            sources = listOf(
                VerifiedSource("Surah Maryam 19:56–57", "The Noble Quran", "19:56–57", null, SourceType.QURAN, "https://quran.com/19/56", 19, 56),
                VerifiedSource("Surah Al-Anbiya 21:85–86", "The Noble Quran", "21:85–86", null, SourceType.QURAN, "https://quran.com/21/85", 21, 85),
                VerifiedSource("Meeting Idris (AS) in the Fourth Heaven", "Sahih al-Bukhari", "Hadith 3207", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:3207")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_idris_1", "prophet_idris", EduQuestionType.MULTIPLE_CHOICE, "Which two core virtues does the Quran explicitly highlight in Prophet Idris (AS)?", listOf("Truthfulness (Siddiq) and patience (Sabr)", "Military conquest and trade", "Wealth and kingship", "Poetry and music"), 0, "Surah Maryam 19:56 praises him as a man of truth, and Surah Al-Anbiya 21:85 counts him among the steadfast.", "Surah Maryam 19:56; 21:85")
            )
        ),

        // 3. PROPHET NUH (AS)
        ProphetBiography(
            id = "p_03_nuh",
            orderNumber = 3,
            nameEn = "Prophet Nuh (AS)",
            nameArabic = "نُوح",
            titleOrRole = "First Messenger Sent to Idolaters & First of the Ulul-'Azm",
            peopleOrRegion = "Ancient Mesopotamia (the people of Nuh)",
            quranMentionsNote = "Named 43 times across 28 Surahs; Surah Nuh (71) bears his name; detailed in Surah Hud 11:25–49 & Al-A'raf 7:59–64",
            background = "As Ibn Abbas (RA) explains in Sahih al-Bukhari (4920), humanity lived upon pure monotheism for ten generations after Adam (AS). After five righteous elders—Wadd, Suwa', Yaghuth, Ya'uq, and Nasr—passed away, Shaytan persuaded people to erect statues in their memory; once knowledge faded in later generations, Shaytan deceived people into worshipping those statues as deities. Allah sent Prophet Nuh (AS) as the very first Messenger (Rasul) dispatched to an idolatrous nation and the first of the five Great Messengers of Resolve (Ulul-'Azm).",
            mission = "Invite his people tirelessly for 950 years—by night and day, privately and publicly—to abandon idolatry, worship Allah alone, seek His forgiveness, and rescue the believers aboard the Ark.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. The Entry of Idolatry & 950 Years of Tireless Calling",
                    content = "Prophet Nuh (AS) preached among his people for nine hundred and fifty years (Surah Al-'Ankabut 29:14). Surah Nuh (71:5–20) illustrates his remarkable creativity and persistence: he addressed them publicly in gatherings and privately in gentle personal talks, calling out day and night without exhausting his compassion.\n\nHe promised them that sincere Istighfar (seeking forgiveness) would unlock abundant rain, wealth, children, fertile gardens, and flowing rivers (71:10–12). He invited them to reflect upon the layered heavens, the moon's serene light, the sun's brilliance, and the earth spread wide for their journeys (71:15–20). Yet proud elites mocked him, blocked their ears with their fingers, pulled garments over their heads to avoid even seeing him, and arrogantly demanded he expel his poor, humble believers before they would listen—a demand Nuh resolutely refused (Surah Hud 11:27–30).",
                    quranRef = "Surah Nuh 71:1–20; Al-'Ankabut 29:14",
                    surahNumber = 71,
                    ayahNumber = 5
                ),
                ProphetChapter(
                    title = "2. Constructing the Ark Under Relentless Ridicule",
                    content = "After nearly a millennium, only a small band of sincere believers had accepted faith (Surah Hud 11:40). Allah informed Nuh that no additional disbelievers from that stubborn society would ever believe, relieving him of grief (11:36). Only then did Nuh supplicate against the entrenched corruptors who were actively misguiding every newborn generation (Surah Nuh 71:26–27).\n\nAllah commanded Nuh to build a vast ship under His direct care and guidance (Surah Hud 11:37). Far inland from any ocean, Nuh cut timber and assembled the Ark plank by plank. Whenever haughty leaders passed by, they burst into mockery, ridiculing a Prophet turned desert carpenter. Nuh answered calmly that their ridicule would soon reverse when divine truth arrived (11:38–39).",
                    quranRef = "Surah Hud 11:36–39",
                    surahNumber = 11,
                    ayahNumber = 37
                ),
                ProphetChapter(
                    title = "3. The Rising Flood & The Heartbreak of His Son",
                    content = "When the appointed sign appeared—boiling springs erupting from the earth's ovens while the skies unleashed torrential rain (Surah Al-Qamar 54:11–12)—Allah instructed Nuh to board pairs of creatures along with the believers and his believing family members, invoking Allah's name over the ship's sailing and anchoring (Surah Hud 11:40–41).\n\nAs colossal waves towered like mountain peaks, Nuh spotted one of his own sons standing apart in defiance. With a father's aching plea, he begged him to climb aboard and leave the disbelievers. Confident in his own strength, the son insisted he would climb a tall peak to escape the flood. Nuh cried out that nothing could shield anyone from Allah's decree except Allah's mercy—yet a massive surge rose between them and swept the son away (11:42–43). When Nuh humbly asked Allah about his son, Allah gently reminded him that true kinship in the Hereafter rests on faith and righteous deeds rather than bloodline alone (11:45–46).",
                    quranRef = "Surah Hud 11:40–46; Al-Qamar 54:11–14",
                    surahNumber = 11,
                    ayahNumber = 42
                ),
                ProphetChapter(
                    title = "4. Resting Upon Mount Judi & A New Beginning",
                    content = "At Allah's command, the earth absorbed its floodwaters, the skies ceased their downpour, and the Ark settled securely atop Mount Judi (Surah Hud 11:44). Allah welcomed Nuh and the believers ashore in peace and abundant blessing (11:48).\n\nAllah immortalized Nuh's memory across all generations (Surah As-Saffat 37:75–81), decreeing that humanity would continue through his grateful descendants and sending eternal greetings of peace upon him. Classical historians honor him as the Elder of the Messengers and the second father of humankind.",
                    quranRef = "Surah Hud 11:44–49; As-Saffat 37:75–81",
                    surahNumber = 11,
                    ayahNumber = 44
                )
            ),
            keyChallenges = listOf(
                "Preaching patiently for 950 consecutive years amidst ridicule and physical threats",
                "Protecting the dignity of poor, humble believers against aristocratic pressure",
                "Enduring the profound grief of a disbelieving spouse and son refusing salvation"
            ),
            practicalLessons = listOf(
                "A believer's success is measured by faithful perseverance, not by applause or crowd size.",
                "Excessive veneration of righteous elders opened the door to Shirk (Bukhari 4920)—keep worship purely for Allah.",
                "Regular Istighfar brings spiritual pardon alongside earthly provision and relief (Surah Nuh 71:10–12).",
                "Build your spiritual Ark of prayer, knowledge, and integrity while the weather is calm."
            ),
            sources = listOf(
                VerifiedSource("Surah Hud 11:25–49", "The Noble Quran", "11:25–49", null, SourceType.QURAN, "https://quran.com/11/25", 11, 25),
                VerifiedSource("Surah Nuh 71:1–28", "The Noble Quran", "71:1–28", null, SourceType.QURAN, "https://quran.com/71/1", 71, 1),
                VerifiedSource("Origin of the Idols of Nuh's People", "Sahih al-Bukhari", "Hadith 4920", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:4920")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_nuh_1", "prophet_nuh", EduQuestionType.MULTIPLE_CHOICE, "According to Surah Al-'Ankabut 29:14, how long did Prophet Nuh (AS) stay among his people calling them to Allah?", listOf("950 years (a thousand years less fifty)", "40 years", "120 years", "300 years"), 0, "Surah Al-'Ankabut 29:14 explicitly states 'a thousand years less fifty years' (950 years).", "Surah Al-'Ankabut 29:14")
            )
        ),

        // 4. PROPHET HUD (AS)
        ProphetBiography(
            id = "p_04_hud",
            orderNumber = 4,
            nameEn = "Prophet Hud (AS)",
            nameArabic = "هُود",
            titleOrRole = "Messenger to the Towering Ancient Nation of 'Ad",
            peopleOrRegion = "Al-Ahqaf (winding sand dunes of Southern Arabia, between Yemen and Oman)",
            quranMentionsNote = "Named 7 times; Surah Hud (11) bears his name; recounted in Surah Al-A'raf 7:65–72, Hud 11:50–60, Ash-Shu'ara 26:123–140, Al-Ahqaf 46:21–26",
            background = "Following the era of Nuh (AS), the ancient Arabian nation of 'Ad grew famous for massive physical stature, prosperity, and breathtaking monumental cities—described in Surah Al-Fajr (89:7–8) as pillared Iram, unmatched across the lands. Drunk on their own might and wealth, they fell into idol worship and ruthless bullying of weaker neighbors, arrogantly asking who could possibly rival their power (Surah Fussilat 41:15). Allah sent their own brother, Prophet Hud (AS), to call them back to humility and gratitude.",
            mission = "Call the nation of 'Ad to worship Allah alone, abandon arrogance and tyranny, seek Allah's forgiveness, and remember that all strength belongs solely to the Creator.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Prosperity Turned to Vanity & Hud's Compassionate Warning",
                    content = "Allah had favored 'Ad with rich herds, children, lush orchards, fresh springs, and imposing strength (Surah Ash-Shu'ara 26:132–134). Yet instead of showing gratitude, they erected showy monuments atop every ridge purely out of vanity and struck others with merciless tyranny (26:128–130).\n\nProphet Hud (AS) stood calmly among them asking zero payment, reminding them that his reward rested solely with the Creator (Surah Hud 11:50–51). He invited them warmly to ask Allah's forgiveness and turn back in repentance, promising that Allah would send abundant rains upon their valleys and multiply their true strength even further (11:52).",
                    quranRef = "Surah Hud 11:50–52; Ash-Shu'ara 26:123–135",
                    surahNumber = 11,
                    ayahNumber = 50
                ),
                ProphetChapter(
                    title = "2. Fearless Reliance (Tawakkul) Before United Opposition",
                    content = "The arrogant chiefs dismissed Hud as misguided and even claimed their idols had struck him with madness (Surah Hud 11:53–54). Standing virtually alone against an empire's elite, Hud uttered one of the boldest statements of pure Tawakkul in scripture.\n\nHe called Allah and the people themselves as witnesses that he completely disowned their false gods, challenging them to plot against him together without delay—because his reliance rested completely on Allah, the Lord who holds complete sovereignty over every living creature in existence (11:54–56).",
                    quranRef = "Surah Hud 11:53–57",
                    surahNumber = 11,
                    ayahNumber = 56
                ),
                ProphetChapter(
                    title = "3. The Storm Cloud & Seven Nights of Freezing Wind",
                    content = "When 'Ad defiantly dared Hud to produce the punishment he warned of, severe drought gripped their region. One day they spotted a dense, wide cloud sweeping toward their dry valleys and celebrated, thinking relief and rain had finally arrived. Hud warned them gravely that it was the very calamity they had impatiently challenged—a ferocious wind carrying painful punishment (Surah Al-Ahqaf 46:24).\n\nFor seven continuous nights and eight days, an icy, roaring gale tore across Al-Ahqaf without pause (Surah Al-Haqqah 69:6–8). Neither their giant frames nor their towering fortresses could save them; they fell like uprooted, hollow palm trunks while Allah mercifully delivered Prophet Hud (AS) and all the believers with him (Surah Hud 11:58).",
                    quranRef = "Surah Al-Ahqaf 46:21–26; Al-Haqqah 69:6–8",
                    surahNumber = 46,
                    ayahNumber = 24
                )
            ),
            keyChallenges = listOf(
                "Challenging a wealthy civilization intoxicated by physical strength and architectural pride",
                "Maintaining calm, fearless Tawakkul while facing united threats from tribal leaders"
            ),
            practicalLessons = listOf(
                "Technological power, wealth, and towering cities cannot shield a society that chooses arrogance and oppression.",
                "Seeking forgiveness (Istighfar) actually increases authentic strength, blessing, and resilience (11:52).",
                "Every person and circumstance rests completely under Allah's sovereignty (11:56)—rely on Him without fear."
            ),
            sources = listOf(
                VerifiedSource("Surah Hud 11:50–60", "The Noble Quran", "11:50–60", null, SourceType.QURAN, "https://quran.com/11/50", 11, 50),
                VerifiedSource("Surah Al-Ahqaf 46:21–26", "The Noble Quran", "46:21–26", null, SourceType.QURAN, "https://quran.com/46/21", 46, 21),
                VerifiedSource("Surah Al-Haqqah 69:6–8", "The Noble Quran", "69:6–8", null, SourceType.QURAN, "https://quran.com/69/6", 69, 6)
            ),
            quizQuestions = listOf(
                EduQuestion("qp_hud_1", "prophet_hud", EduQuestionType.MULTIPLE_CHOICE, "To which ancient nation was Prophet Hud (AS) sent?", listOf("The people of 'Ad", "The people of Madyan", "The people of Nineveh", "The people of Saba"), 0, "Prophet Hud (AS) was sent as a brother and warner to the people of 'Ad (Surah Hud 11:50).", "Surah Hud 11:50")
            )
        ),

        // 5. PROPHET SALIH (AS)
        ProphetBiography(
            id = "p_05_salih",
            orderNumber = 5,
            nameEn = "Prophet Salih (AS)",
            nameArabic = "صَالِح",
            titleOrRole = "Messenger to the Mountain-Carving People of Thamud",
            peopleOrRegion = "Al-Hijr (Northwestern Arabia, along the trade route between Madinah and Ash-Sham)",
            quranMentionsNote = "Named 9 times (Surah Al-A'raf 7:73–79, Hud 11:61–68, Ash-Shu'ara 26:141–159, An-Naml 27:45–53, Ash-Shams 91:11–15)",
            background = "Generations after 'Ad, the Arabian nation of Thamud inherited prosperity in the valley of Al-Hijr. Master craftsmen and builders, they raised palaces on fertile plains and chiseled elaborate residences straight out of sheer sandstone cliffs (Surah Al-A'raf 7:74). Prior to his prophethood, Salih (AS) was deeply admired among his kinsmen as a figure of wisdom and hope (Surah Hud 11:62)—until he called them away from ancestral idols to pure Tawheed.",
            mission = "Call Thamud back to worship Allah alone, halt corruption and arrogance across the land, and honor the miraculous She-Camel (Naqatullah) sent by Allah as a direct sign.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. The Call to Gratitude & The Miraculous She-Camel",
                    content = "Prophet Salih (AS) urged Thamud to remember how Allah had made them successors after 'Ad, blessing them with springs, orchards, palm groves, and secure mountain homes (Surah Al-A'raf 7:74; Ash-Shu'ara 26:146–149). When proud nobles sneered at the poor, humble believers and demanded a tangible miracle to test Salih's prophethood, Allah answered with an unmistakable sign: the miraculous She-Camel of Allah (Naqatullah — Surah Hud 11:64).\n\nAllah established a clear, fair boundary to test their obedience: the She-Camel was allotted the valley's water on one day, and Thamud took the water on the alternating day, and they were strictly commanded to let her graze safely without harming a hair on her (Surah Ash-Shu'ara 26:155–156).",
                    quranRef = "Surah Al-A'raf 7:73–76; Ash-Shu'ara 26:154–156",
                    surahNumber = 7,
                    ayahNumber = 73
                ),
                ProphetChapter(
                    title = "2. The Plot of Nine Conspirators & Killing the Sacred Sign",
                    content = "Rather than softening in awe before a living miracle, nine corrupt conspirators inside the city spread turmoil and refused reform (Surah An-Naml 27:48–49). They secretly swore an oath to assassinate Salih and his family by night and deny any knowledge of it afterward.\n\nMeanwhile, egged on by defiant elites, the most reckless wrongdoer among them stepped forward (Surah Ash-Shams 91:11–12), hamstrung the miraculous She-Camel, and killed her in brazen defiance of Allah's command. Arrogantly, they challenged Salih to bring on the promised punishment immediately if he were truly a Messenger (Surah Al-A'raf 7:77).",
                    quranRef = "Surah An-Naml 27:48–50; Ash-Shams 91:11–14",
                    surahNumber = 91,
                    ayahNumber = 12
                ),
                ProphetChapter(
                    title = "3. Three Days of Respite, The Mighty Blast & Salih's Sorrow",
                    content = "Salih (AS) gave them one final three-day window—a solemn, unfailing warning (Surah Hud 11:65). Still they refused to repent. At dawn after the third day, Allah rescued Salih and all the believers by His mercy, while a thunderous heavenly blast (As-Sayhah) and violent tremor (Ar-Rajfah) overtook the defiant wrongdoers, leaving them lifeless inside their carved stone dwellings as though they had never thrived there (11:66–68).\n\nTurning away from the silent ruins with prophetic grief, Salih lamented that he had conveyed his Lord's message and given them sincere counsel, yet they despised sincere advisors (Surah Al-A'raf 7:79). Centuries later, passing Al-Hijr on the Tabuk expedition, Prophet Muhammad ﷺ taught his Companions to pass the ruins rapidly in humility and awe of Allah (Sahih al-Bukhari 3380).",
                    quranRef = "Surah Hud 11:65–68; Al-A'raf 7:78–79",
                    surahNumber = 11,
                    ayahNumber = 65
                )
            ),
            keyChallenges = listOf(
                "Enduring sudden hostility from kinsmen who had admired him until he challenged idolatry",
                "Surviving a secret night assassination conspiracy by nine corrupt elites",
                "Watching proud hearts reject even a visible miracle granted at their own request"
            ),
            practicalLessons = listOf(
                "External miracles never convince an arrogant heart—guidance requires humility and honesty.",
                "Mercy toward animals and respect for Allah's sacred limits are real tests of faith.",
                "Cherish people who offer honest, caring advice (Nasihah) rather than pushing them away (7:79)."
            ),
            sources = listOf(
                VerifiedSource("Surah Hud 11:61–68", "The Noble Quran", "11:61–68", null, SourceType.QURAN, "https://quran.com/11/61", 11, 61),
                VerifiedSource("Surah Al-A'raf 7:73–79", "The Noble Quran", "7:73–79", null, SourceType.QURAN, "https://quran.com/7/73", 7, 73),
                VerifiedSource("Passing Al-Hijr With Humility", "Sahih al-Bukhari", "Hadith 3380", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:3380")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_salih_1", "prophet_salih", EduQuestionType.MULTIPLE_CHOICE, "What clear sign did Allah send to the people of Thamud through Prophet Salih (AS)?", listOf("The miraculous She-Camel (Naqatullah)", "A splitting sea", "A flying carpet", "A talking mountain"), 0, "The She-Camel was sent as a clear sign and test of obedience (Surah Hud 11:64).", "Surah Hud 11:64")
            )
        ),

        // 6. PROPHET IBRAHIM (AS)
        ProphetBiography(
            id = "p_06_ibrahim",
            orderNumber = 6,
            nameEn = "Prophet Ibrahim (AS)",
            nameArabic = "إِبْرَاهِيم",
            titleOrRole = "Khalilullah (Close Friend of Allah), Imam of Humanity & Ulul-'Azm",
            peopleOrRegion = "Babylon (Mesopotamia), Harran, Ash-Sham (Palestine), Egypt & Makkah",
            quranMentionsNote = "Named 69 times across 25 Surahs; Surah Ibrahim (14) bears his name; honored as an entire Ummah (model nation) in himself (Surah An-Nahl 16:120)",
            background = "Born in ancient Babylon inside a household of idol-makers—his own father Azar sculpted statues for worship—Prophet Ibrahim (AS) was blessed from youth with razor-sharp clarity, compassionate speech, and absolute submission to Allah. Honored by Allah as His Khalil (intimate friend — Surah An-Nisa 4:125), Ibrahim passed extraordinary trials of intellect, fire, migration, and sacrifice, becoming a spiritual leader for all nations and the shared patriarch of both Prophet Isma'il's lineage (culminating in Prophet Muhammad ﷺ) and Prophet Ishaq's lineage.",
            mission = "Dismantle idol and star worship through clear reasoning and gentle persuasion, migrate for pure Tawheed, fulfill the supreme trials of trust and sacrifice, and raise the foundations of the Holy Ka'bah in Makkah alongside Isma'il (AS).",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Tender Dawah to His Father & Reasoning Against Celestial Bodies",
                    content = "Ibrahim began his call at home with remarkable tenderness. Four consecutive times in Surah Maryam (19:42–45), he addressed his father warmly as 'Ya Abati' ('O my dear father'), gently asking why he worshipped lifeless statues that can neither hear, see, nor bring any benefit. Even when his father grew angry, threatened to stone him, and banished him, Ibrahim responded with serene dignity and promised to pray for his guidance (19:46–47).\n\nAddressing countrymen who venerated the heavens (Surah Al-An'am 6:76–79), Ibrahim led them step by step through clear observation: a gleaming star faded, the luminous moon vanished, and even the radiant sun set at dusk. Declaring that he could never worship created objects that rise and disappear, Ibrahim turned his face purely toward the Originator of the heavens and earth.",
                    quranRef = "Surah Maryam 19:41–48; Al-An'am 6:74–79",
                    surahNumber = 6,
                    ayahNumber = 79
                ),
                ProphetChapter(
                    title = "2. Breaking the Idols, Silencing the Tyrant & The Cool Fire",
                    content = "During a public festival when the temple emptied, Ibrahim shattered the smaller idols and hung his axe around the largest statue's neck. Summoned before a furious assembly, he pointed calmly to the intact statue and challenged them to ask the idols themselves if they could speak (Surah Al-Anbiya 21:58–63). For a fleeting moment their consciences awakened and they admitted among themselves that carved stones are utterly helpless—before stubborn pride pulled them back.\n\nWhen a tyrannical ruler (identified in classical Tafsir as Namrud) boasted of holding power over life and death, Ibrahim silenced him instantly with an irrefutable challenge: since Allah brings the sun up from the east, let the king make it rise from the west! (Surah Al-Baqarah 2:258). Enraged, his people ignited a towering furnace and cast Ibrahim into the blaze. Trusting solely in Allah ('Hasbunallahu wa ni'mal-wakil' — Sahih al-Bukhari 4563), Ibrahim heard Allah command the flames to become coolness and safety for him (Surah Al-Anbiya 21:69). Only his bindings burned away, and he emerged completely unharmed.",
                    quranRef = "Surah Al-Anbiya 21:51–70; Al-Baqarah 2:258",
                    surahNumber = 21,
                    ayahNumber = 69
                ),
                ProphetChapter(
                    title = "3. Migration, Hajar & The Gushing Spring of Zamzam",
                    content = "Accompanied by his faithful wife Sarah and his nephew Prophet Lut (AS), Ibrahim migrated from Babylon toward the blessed land of Ash-Sham (Surah Al-Anbiya 21:71). After many years without children, Sarah gifted Hajar to Ibrahim, and Allah granted him in old age his firstborn son, Prophet Isma'il (AS). By direct divine command, Ibrahim escorted Hajar and infant Isma'il across arid deserts to the completely barren valley of Makkah (Sahih al-Bukhari 3364).\n\nOnce Hajar confirmed that Allah Himself had ordered this, her heart filled with serene certainty that Allah would never abandon them. Turning back out of sight, Ibrahim prayed deeply for Makkah to become a sanctuary of peace, prayer, and welcoming hearts (Surah Ibrahim 14:37). When their water ran dry and Hajar ran swiftly seven times between Safa and Marwah seeking help, Angel Jibril struck the earth and the eternal spring of Zamzam burst forth beside baby Isma'il.",
                    quranRef = "Surah Ibrahim 14:35–41 (Sahih al-Bukhari 3364)",
                    surahNumber = 14,
                    ayahNumber = 37
                ),
                ProphetChapter(
                    title = "4. The Supreme Test of Sacrifice & Raising the Sacred Ka'bah",
                    content = "When Isma'il grew old enough to walk and assist his father, Ibrahim faced the ultimate trial of devotion: in prophetic dreams he saw himself sacrificing his beloved son (Surah As-Saffat 37:102). Consulting Isma'il openly, he heard his son reply with breathtaking courage and courtesy—urging his father to fulfill Allah's command and trusting Allah to keep him steadfast. The instant both surrendered completely, Allah called out that Ibrahim had already fulfilled the vision and ransomed Isma'il with a magnificent sacrifice, remembered every year during Eid al-Adha (37:104–107).\n\nLater, Allah guided Ibrahim to the ancient foundations of the Sacred House in Makkah. Elderly father and youthful son carried stones together to raise the Holy Ka'bah, weeping in humility as they asked Allah to accept their offering (Surah Al-Baqarah 2:127) and send a final Messenger from their descendants (2:129)—answered in Prophet Muhammad ﷺ. In old age, Allah also gifted Ibrahim and Sarah with Prophet Ishaq (AS) and grandson Ya'qub (AS).",
                    quranRef = "Surah As-Saffat 37:99–113; Al-Baqarah 2:124–129",
                    surahNumber = 2,
                    ayahNumber = 127
                )
            ),
            keyChallenges = listOf(
                "Inviting his own idol-making father gently despite threats of stoning and exile",
                "Confronting a boastful king and surviving a roaring furnace for defending Tawheed",
                "Leaving Hajar and baby Isma'il in barren Makkah and passing the supreme test of sacrifice"
            ),
            practicalLessons = listOf(
                "Pair fearless commitment to truth with gentle, respectful speech—especially toward parents.",
                "Unconditional reliance on Allah turns even the hottest trials into coolness, safety, and legacy.",
                "Never grow proud after great worship or service—beg Allah humbly to accept it ('Rabbana taqabbal minna').",
                "In every Salah's Darood Ibrahim, Muslims celebrate the unbroken bond between Ibrahim (AS) and Muhammad ﷺ."
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Baqarah 2:124–129", "The Noble Quran", "2:124–129", null, SourceType.QURAN, "https://quran.com/2/127", 2, 127),
                VerifiedSource("Surah Al-Anbiya 21:51–70", "The Noble Quran", "21:51–70", null, SourceType.QURAN, "https://quran.com/21/69", 21, 69),
                VerifiedSource("Surah As-Saffat 37:99–113", "The Noble Quran", "37:99–113", null, SourceType.QURAN, "https://quran.com/37/102", 37, 102),
                VerifiedSource("Hajar, Isma'il & Zamzam", "Sahih al-Bukhari", "Hadith 3364", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:3364")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_ibrahim_1", "prophet_ibrahim", EduQuestionType.MULTIPLE_CHOICE, "Who assisted Prophet Ibrahim (AS) in raising the foundations of the Ka'bah in Makkah?", listOf("Prophet Isma'il (AS)", "Prophet Yunus (AS)", "Prophet Dawud (AS)", "Prophet Musa (AS)"), 0, "Surah Al-Baqarah 2:127 recounts Ibrahim and Isma'il raising the foundations of the Sacred House together.", "Surah Al-Baqarah 2:127")
            )
        ),

        // 7. PROPHET LUT (AS)
        ProphetBiography(
            id = "p_07_lut",
            orderNumber = 7,
            nameEn = "Prophet Lut (AS)",
            nameArabic = "لُوط",
            titleOrRole = "Messenger of Moral Courage & Purity",
            peopleOrRegion = "Cities of the Plain (Sodom & neighboring towns near the Dead Sea)",
            quranMentionsNote = "Named 27 times (Surah Al-A'raf 7:80–84, Hud 11:77–83, Al-Hijr 15:58–77, Ash-Shu'ara 26:160–175, Al-'Ankabut 29:26–35)",
            background = "Prophet Lut (AS) was the nephew of Prophet Ibrahim (AS) and the earliest believer to accept Ibrahim's message and migrate alongside him from Babylon (Surah Al-'Ankabut 29:26). Gifted by Allah with sound judgment and knowledge (Surah Al-Anbiya 21:74), Lut was appointed as a Messenger to prosperous towns near the Dead Sea where public immorality, highway banditry, and mistreatment of strangers had become widespread.",
            mission = "Call the cities of the plain to revere Allah, abandon unprecedented public indecency and highway robbery, uphold moral purity, and safeguard the honor of travelers and guests.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Moral Courage Inside a Hostile Society",
                    content = "Lut (AS) stood calmly against entrenched corruption where public indecency was celebrated openly in assemblies and travelers were ambushed on the roads (Surah Al-'Ankabut 29:28–29). Asking no earthly reward, he appealed to their consciences as a trustworthy warner (Surah Ash-Shu'ara 26:162–164).\n\nTheir sneering reply revealed a complete inversion of moral values: they threatened to banish Lut's household simply because they insisted on keeping themselves pure (Surah An-Naml 27:56). Adding to his hardship, his own wife chose to sympathize with the corrupt townspeople rather than stand with his faith (Surah At-Tahrim 66:10).",
                    quranRef = "Surah Al-'Ankabut 29:28–30; An-Naml 27:54–56",
                    surahNumber = 29,
                    ayahNumber = 28
                ),
                ProphetChapter(
                    title = "2. Protecting the Angelic Guests",
                    content = "After visiting Prophet Ibrahim (AS) with glad tidings of Ishaq (AS), angels appeared at Lut's home disguised as handsome young travelers. Knowing his townspeople's aggression, Lut felt deep anxiety and hurried to shelter the guests inside his home (Surah Hud 11:77). Alerted by his disbelieving wife, an unruly crowd surrounded his house demanding the visitors.\n\nStanding courageously at his door, Lut pleaded with them to fear Allah, honor his guests, and show at least a spark of moral decency (11:78). When they pressed forward shamelessly, the guests calmly revealed that they were angelic messengers whom no wrongdoer could ever touch (11:81), and Allah struck the mob's vision with confusion so they stumbled away helplessly (Surah Al-Qamar 54:37).",
                    quranRef = "Surah Hud 11:77–81; Al-Hijr 15:61–71",
                    surahNumber = 11,
                    ayahNumber = 77
                ),
                ProphetChapter(
                    title = "3. Departure Before Dawn & The Overturned Cities",
                    content = "The angels directed Lut to depart quietly with his believing family during the late night without looking back, informing him that his disbelieving wife would remain behind with the defiant townspeople and that judgment would arrive at daybreak (Surah Hud 11:81).\n\nBefore sunrise, Allah led Lut and his believing daughters safely away. At dawn, a deafening blast struck, the cities were completely overturned, and marked stones of baked clay rained down upon the unrepentant aggressors (11:82–83). Allah left the desolate Dead Sea region along ancient caravan routes as a stark, enduring warning for reflective hearts (Surah Al-Hijr 15:75–77).",
                    quranRef = "Surah Hud 11:81–83; Al-Hijr 15:72–77",
                    surahNumber = 11,
                    ayahNumber = 81
                )
            ),
            keyChallenges = listOf(
                "Defending moral purity in a society that mocked righteousness and normalized vice",
                "Experiencing painful betrayal from his own disbelieving wife",
                "Standing alone at his doorway to protect vulnerable guests from an aggressive mob"
            ),
            practicalLessons = listOf(
                "Never abandon Islamic ethics simply because wrongdoing becomes fashionable or widespread.",
                "Generosity, hospitality, and defending vulnerable guests are timeless Prophetic virtues.",
                "Every individual is accountable for their own faith—even sharing a Prophet's home cannot replace personal Iman (66:10)."
            ),
            sources = listOf(
                VerifiedSource("Surah Hud 11:77–83", "The Noble Quran", "11:77–83", null, SourceType.QURAN, "https://quran.com/11/77", 11, 77),
                VerifiedSource("Surah Al-A'raf 7:80–84", "The Noble Quran", "7:80–84", null, SourceType.QURAN, "https://quran.com/7/80", 7, 80),
                VerifiedSource("Surah Al-'Ankabut 29:26–35", "The Noble Quran", "29:26–35", null, SourceType.QURAN, "https://quran.com/29/26", 29, 26)
            ),
            quizQuestions = listOf(
                EduQuestion("qp_lut_1", "prophet_lut", EduQuestionType.TRUE_FALSE, "True or False: Prophet Lut (AS) was a contemporary who believed in and supported Prophet Ibrahim (AS).", listOf("True", "False"), 0, "True. Surah Al-'Ankabut 29:26 explicitly notes Lut believed in Ibrahim.", "Surah Al-'Ankabut 29:26")
            )
        ),

        // 8. PROPHET ISMA'IL (AS)
        ProphetBiography(
            id = "p_08_ismail",
            orderNumber = 8,
            nameEn = "Prophet Isma'il (AS)",
            nameArabic = "إِسْمَاعِيل",
            titleOrRole = "Al-Halim (The Forbearing) & Sadiq al-Wa'd (True to His Promise)",
            peopleOrRegion = "Makkah & the Arabian tribes (Jurhum and surrounding tribes)",
            quranMentionsNote = "Named 12 times (Surah Al-Baqarah 2:125–129, Maryam 19:54–55, Al-Anbiya 21:85, As-Saffat 37:101–107)",
            background = "Firstborn son of Prophet Ibrahim (AS) and Hajar (AS), Prophet Isma'il (AS) was granted in answer to Ibrahim's heartfelt plea for a righteous child (Surah As-Saffat 37:100). Before he was even born, Allah characterized him as 'Ghulamin Halim'—a deeply forbearing, gentle, and composed youth (37:101). Raised beside the blessed well of Zamzam in Makkah, he mastered eloquent Arabic among the tribe of Jurhum, co-built the Holy Ka'bah, and became the revered ancestor of Prophet Muhammad ﷺ.",
            mission = "Build and purify the Sacred Ka'bah alongside Prophet Ibrahim (AS), model absolute faithfulness to every promise, and guide his family and Arabian tribes to establish Salah, Zakat, and pure monotheism.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Child of Zamzam & Growing Up in Makkah",
                    content = "As a nursing baby, Isma'il was brought by Prophet Ibrahim (AS) and Hajar to the quiet, uninhabited valley of Makkah. When their water finished and Hajar ran seven times between Safa and Marwah seeking help, Allah honored baby Isma'il by causing the fresh spring of Zamzam to gush forth beneath his heels (Sahih al-Bukhari 3364).\n\nNoticing birds circling water, the traveling Arabian tribe of Jurhum respectfully sought Hajar's permission to settle in the valley while acknowledging her right to the spring. Growing up among them, Isma'il learned pure Arabic, archery, and horsemanship, earning deep affection for his honesty, composure, and kindness.",
                    quranRef = "Surah Ibrahim 14:37 (Sahih al-Bukhari 3364)",
                    surahNumber = 14,
                    ayahNumber = 37
                ),
                ProphetChapter(
                    title = "2. The Ultimate Test of Forbearance & Submission",
                    content = "When Ibrahim (AS) visited Makkah and transparently told young Isma'il about his prophetic vision commanding his sacrifice, Isma'il answered with awe-inspiring poise and faith (Surah As-Saffat 37:102). Rather than panicking or pleading for escape, he comforted his father, urged him to carry out Allah's command immediately, and humbly added 'if Allah wills' while promising steadfastness.\n\nOnce both father and son demonstrated total submission, Allah praised Ibrahim for fulfilling the vision and ransomed Isma'il with a magnificent ram—a devotion honored by believers worldwide every Eid al-Adha (37:104–107).",
                    quranRef = "Surah As-Saffat 37:101–107",
                    surahNumber = 37,
                    ayahNumber = 102
                ),
                ProphetChapter(
                    title = "3. Raising the Ka'bah & Keeping Every Promise",
                    content = "Years later, Ibrahim returned to inform Isma'il of Allah's command to construct the Sacred House (Sahih al-Bukhari 3364). Isma'il faithfully hauled stones while Ibrahim raised the walls; when the walls climbed above reach, Isma'il placed the standing stone (Maqam Ibrahim) beneath his father's feet. Together they supplicated humbly for Allah's acceptance and for a final Messenger to arise from their offspring (Surah Al-Baqarah 2:127–129).\n\nSurah Maryam (19:54–55) highlights two unforgettable pillars of Isma'il's character: he was completely true to every promise he made (Sadiq al-Wa'd), and he lovingly enjoined regular Salah and Zakat upon his household and people, earning Allah's full pleasure.",
                    quranRef = "Surah Al-Baqarah 2:125–129; Maryam 19:54–55",
                    surahNumber = 19,
                    ayahNumber = 54
                )
            ),
            keyChallenges = listOf(
                "Growing up in an arid desert valley with long intervals between his father's visits",
                "Demonstrating extraordinary serenity during the supreme trial of sacrifice",
                "Establishing prayer, charity, and monotheism among Arabian tribes"
            ),
            practicalLessons = listOf(
                "Honor every commitment you make—keeping promises earned Isma'il eternal Quranic praise (19:54).",
                "Youthful obedience to Allah and gentle respect for parents unlock lifelong barakah.",
                "True spiritual leadership starts at home by encouraging Salah and generosity within your own family (19:55)."
            ),
            sources = listOf(
                VerifiedSource("Surah Maryam 19:54–55", "The Noble Quran", "19:54–55", null, SourceType.QURAN, "https://quran.com/19/54", 19, 54),
                VerifiedSource("Surah As-Saffat 37:101–107", "The Noble Quran", "37:101–107", null, SourceType.QURAN, "https://quran.com/37/102", 37, 102),
                VerifiedSource("Building the Ka'bah", "Sahih al-Bukhari", "Hadith 3364", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:3364")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_ismail_1", "prophet_ismail", EduQuestionType.MULTIPLE_CHOICE, "What distinctive personal virtue does Surah Maryam 19:54 highlight about Prophet Isma'il (AS)?", listOf("He was 'Sadiq al-Wa'd' — completely true to his promise", "He ruled Rome", "He built ships", "He spoke to ants"), 0, "Surah Maryam 19:54 praises Isma'il (AS) as 'true to his promise'.", "Surah Maryam 19:54")
            )
        ),

        // 9. PROPHET ISHAQ (AS)
        ProphetBiography(
            id = "p_09_ishaq",
            orderNumber = 9,
            nameEn = "Prophet Ishaq (AS)",
            nameArabic = "إِسْحَاق",
            titleOrRole = "The Miraculous Son of Knowledge & Blessed Prophetic Lineage",
            peopleOrRegion = "Ash-Sham (Canaan / Palestine)",
            quranMentionsNote = "Named 17 times (Surah Hud 11:69–73, Al-Anbiya 21:72–73, As-Saffat 37:112–113, Sad 38:45–47, Adh-Dhariyat 51:24–30)",
            background = "Prophet Ishaq (AS) was the second son of Prophet Ibrahim (AS) and his faithful wife Sarah, born miraculously when both parents had reached advanced old age. Honored messengers from heaven foretold his birth as a 'deeply knowledgeable son' (Surah Adh-Dhariyat 51:28) along with the glad tidings of his future son, Prophet Ya'qub (AS). Through Ishaq and Ya'qub, Allah blessed the Children of Israel with a long line of noble Prophets.",
            mission = "Carry forward the Abrahamic covenant of pure monotheism in Ash-Sham, lead by Allah's command, cultivate Salah and Zakat, and keep hearts centered on the eternal Hereafter.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. The Angelic Visitors & Miraculous Glad Tidings",
                    content = "Modeling legendary hospitality, Prophet Ibrahim (AS) hastily prepared a roasted calf for dignified guests who arrived at his home. When he saw them refrain from eating, he felt uneasy—until they calmed his heart, announcing that they were angels sent with glad tidings of a wise, knowledgeable son for him and Sarah, followed by a grandson named Ya'qub (Surah Hud 11:69–71; Adh-Dhariyat 51:24–28).\n\nOvercome with wonder, Sarah smiled and marveled how she could bear a child in advanced old age alongside an elderly husband. The angels gently reminded her never to marvel at Allah's boundless decree, invoking Allah's mercy and blessings upon the noble household of Ibrahim (Surah Hud 11:72–73).",
                    quranRef = "Surah Hud 11:69–73; Adh-Dhariyat 51:24–30",
                    surahNumber = 11,
                    ayahNumber = 71
                ),
                ProphetChapter(
                    title = "2. Strength in Worship, Insight & A Noble Chain of Prophets",
                    content = "Raised under the loving mentorship of Prophet Ibrahim (AS) in Ash-Sham, Ishaq (AS) became a steadfast guide for his generation. Surah Al-Anbiya (21:72–73) praises Ibrahim, Ishaq, and Ya'qub as righteous leaders who guided strictly by Allah's command and were inspired to practice good deeds, establish Salah, and pay Zakat.\n\nIn Surah Sad (38:45–47), Allah commends them as men of strength in obedience and penetrating spiritual insight (Absar), purified by constant remembrance of the Hereafter. Prophet Muhammad ﷺ celebrated this blessed lineage in Sahih al-Bukhari (3382), honoring Yusuf as the noble son of Ya'qub, son of Ishaq, son of Ibrahim.",
                    quranRef = "Surah Al-Anbiya 21:72–73; Sad 38:45–47",
                    surahNumber = 21,
                    ayahNumber = 72
                )
            ),
            keyChallenges = listOf(
                "Upholding pure Tawheed across Ash-Sham after Prophet Ibrahim's passing",
                "Nurturing a spiritually strong household to pass on revelation across generations"
            ),
            practicalLessons = listOf(
                "Nothing is ever 'too late' or impossible for Allah—keep praying with optimism (11:73).",
                "True spiritual leadership blends sound knowledge, active charity, regular Salah, and focus on the Hereafter.",
                "Warm hospitality toward guests invites unexpected barakah into a home."
            ),
            sources = listOf(
                VerifiedSource("Surah Hud 11:69–73", "The Noble Quran", "11:69–73", null, SourceType.QURAN, "https://quran.com/11/71", 11, 71),
                VerifiedSource("Surah Al-Anbiya 21:72–73", "The Noble Quran", "21:72–73", null, SourceType.QURAN, "https://quran.com/21/72", 21, 72),
                VerifiedSource("The Noble Chain of Prophets", "Sahih al-Bukhari", "Hadith 3382", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:3382")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_ishaq_1", "prophet_ishaq", EduQuestionType.MULTIPLE_CHOICE, "Who was the renowned son of Prophet Ishaq (AS) who also became a Prophet?", listOf("Prophet Ya'qub (AS)", "Prophet Hud (AS)", "Prophet Salih (AS)", "Prophet Yunus (AS)"), 0, "Prophet Ya'qub (Israel) was the son of Prophet Ishaq (AS) (Surah Hud 11:71).", "Surah Hud 11:71")
            )
        ),

        // 10. PROPHET YA'QUB (AS)
        ProphetBiography(
            id = "p_10_yaqub",
            orderNumber = 10,
            nameEn = "Prophet Ya'qub (AS)",
            nameArabic = "يَعْقُوب",
            titleOrRole = "Isra'il — Servant of Allah & Exemplar of Beautiful Patience (Sabr Jamil)",
            peopleOrRegion = "Canaan (Ash-Sham) & later reunited with his family in Egypt",
            quranMentionsNote = "Named 16 times (Surah Al-Baqarah 2:132–133, Surah Yusuf 12:4–100, Maryam 19:49, Sad 38:45)",
            background = "Son of Prophet Ishaq (AS) and grandson of Prophet Ibrahim (AS), Prophet Ya'qub (AS) also carried the title Isra'il ('Servant of Allah'), from whom the twelve tribes of Bani Isra'il descended through his twelve sons—including Prophet Yusuf (AS) and Binyamin. He embodies fatherly compassion, keen spiritual insight, dignified patience during decades of heartbreak, and an unyielding commitment to his children's faith until his very last breath.",
            mission = "Anchor his entire household on pure submission to Allah, model 'Sabr Jamil' (beautiful, dignified patience without despair), and bequeath living Tawheed to future generations.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Prophetic Insight & The Loss of Yusuf",
                    content = "When young Yusuf confided his radiant vision of eleven stars, the sun, and the moon bowing before him, Prophet Ya'qub (AS) recognized instantly that Allah was preparing Yusuf for prophethood and dream interpretation (Surah Yusuf 12:4–6). Aware of how Shaytan fuels sibling rivalry, he gently advised Yusuf not to share the dream with his older brothers.\n\nWhen those ten brothers later returned at dusk feigning tears and displaying Yusuf's shirt smeared with false blood—yet untouched by any wolf's claws—Ya'qub perceived their deceit immediately. Even in shock, he refused bitter outbursts and chose 'Sabr Jamil' (beautiful patience), turning straight to Allah for strength (12:18).",
                    quranRef = "Surah Yusuf 12:4–18",
                    surahNumber = 12,
                    ayahNumber = 18
                ),
                ProphetChapter(
                    title = "2. Decades of Dignified Grief & Unbreakable Hope",
                    content = "For long years, Ya'qub bore quiet anguish until his eyes turned white from constant weeping (Surah Yusuf 12:84). When his younger son Binyamin was also detained in Egypt, his older sons feared he would grieve himself away. Ya'qub offered a timeless lesson in emotional honesty paired with pure faith: he poured out his sorrow and pain exclusively to Allah, knowing from Allah truths others could not perceive (12:86).\n\nRefusing despair even at rock bottom, he dispatched his sons back to Egypt to search for Yusuf and Binyamin, reminding them firmly that believers never lose hope in Allah's relief (12:87). Soon after, Yusuf's shirt was placed over Ya'qub's eyes, miraculously restoring his sight. He forgave his remorseful sons, promised to pray for their pardon (12:98), and traveled to Egypt for an unforgettable family reunion.",
                    quranRef = "Surah Yusuf 12:83–100",
                    surahNumber = 12,
                    ayahNumber = 86
                ),
                ProphetChapter(
                    title = "3. The Final Covenant on His Deathbed",
                    content = "Surah Al-Baqarah (2:132–133) preserves Ya'qub's final conversation as a guiding light for every Muslim parent. As death drew near, his concern was neither estates nor wealth; instead, he gathered his twelve sons and asked who they would worship after he was gone. Together they pledged to worship the One God of their forefathers—Ibrahim, Isma'il, and Ishaq—in complete submission (Islam).",
                    quranRef = "Surah Al-Baqarah 2:132–133",
                    surahNumber = 2,
                    ayahNumber = 133
                )
            ),
            keyChallenges = listOf(
                "Enduring decades of separation from Yusuf (AS) and losing his eyesight through sorrow",
                "Maintaining fairness, calm wisdom, and eventual forgiveness toward his envious older sons",
                "Holding firm to optimism when every worldly sign looked bleak"
            ),
            practicalLessons = listOf(
                "Sabr Jamil never demands hiding human tears—it means bringing your ache directly to Allah without losing hope.",
                "Never despair of relief from Allah (12:87): a single turn of divine mercy can mend decades of loss.",
                "A parent's greatest wealth is leaving behind children anchored in pure monotheism (2:133)."
            ),
            sources = listOf(
                VerifiedSource("Surah Yusuf 12:4–100", "The Noble Quran", "12:83–87", null, SourceType.QURAN, "https://quran.com/12/86", 12, 86),
                VerifiedSource("Surah Al-Baqarah 2:132–133", "The Noble Quran", "2:132–133", null, SourceType.QURAN, "https://quran.com/2/133", 2, 133)
            ),
            quizQuestions = listOf(
                EduQuestion("qp_yaqub_1", "prophet_yaqub", EduQuestionType.MULTIPLE_CHOICE, "What phrase in Surah Yusuf (12:18, 12:83) captures Prophet Ya'qub's dignified patience during hardship?", listOf("Sabr Jamil (Beautiful patience)", "Qasr", "Ijma'", "Tawaf"), 0, "Ya'qub (AS) famously declared 'Fa-sabrun jamil'—beautiful, dignified patience anchored in hope in Allah.", "Surah Yusuf 12:83")
            )
        ),

        // 11. PROPHET YUSUF (AS)
        ProphetBiography(
            id = "p_11_yusuf",
            orderNumber = 11,
            nameEn = "Prophet Yusuf (AS)",
            nameArabic = "يُوسُف",
            titleOrRole = "The Noble Son of Noble Prophets — Model of Chastity & Forgiveness",
            peopleOrRegion = "Canaan (Ash-Sham) & Egypt",
            quranMentionsNote = "The entire 111-verse Surah Yusuf (12) tells his full life journey—honored by Allah as 'the Best of Stories' (12:3)",
            background = "Prophet Yusuf (AS), son of Ya'qub, son of Ishaq, son of Ibrahim (peace be upon them all), was granted half of all human beauty (Sahih Muslim 162), rare moral integrity, and the prophetic gift of interpreting dreams. His life unfolds across one complete Surah—moving from sibling betrayal and a pitch-black well, to servitude, fierce moral temptation, wrongful imprisonment, wise national stewardship during seven years of famine, and legendary forgiveness.",
            mission = "Model absolute chastity in private temptation, call inmates and leaders alike to pure Tawheed, safeguard a nation's food supply with integrity, and heal his family through magnanimous forgiveness.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. The Childhood Vision, Betrayal & The Dark Well",
                    content = "As a boy, Yusuf dreamed of eleven stars, the sun, and the moon prostrating before him (Surah Yusuf 12:4). Jealous of Ya'qub's tender bond with Yusuf and young Binyamin, the ten older brothers persuaded their father to let Yusuf join them outdoors, stripped his shirt, and lowered him into the bottom of a deep, lonely well.\n\nRight inside that terrifying darkness, Allah comforted young Yusuf with revelation promising that one day he would remind his brothers of this deed when they least expected it (12:15). A passing caravan drew him up, carried him to Egypt, and sold him cheaply into the household of Egypt's Chief Minister (Al-Aziz), who recognized Yusuf's noble bearing and instructed his wife to treat him honorably (12:21).",
                    quranRef = "Surah Yusuf 12:4–22",
                    surahNumber = 12,
                    ayahNumber = 15
                ),
                ProphetChapter(
                    title = "2. Purity Behind Locked Doors & Calling to Tawheed in Prison",
                    content = "Reaching young adulthood with wisdom and knowledge, Yusuf faced an overwhelming moral test when the minister's wife shut every door and tried to seduce him. With no human witness and every temptation present, Yusuf sought refuge immediately in Allah ('Ma'adhallah!'), honoring his host's trust and fleeing toward the door (Surah Yusuf 12:23–25). A wise household member proved Yusuf's innocence because his shirt was torn from behind as he fled.\n\nWhen powerful society women pressured him further, Yusuf prayed that he preferred prison over disobeying Allah (12:33). Wrongfully imprisoned for years, he remained radiant in character; fellow inmates immediately recognized him as a doer of goodness (Muhsin). Before interpreting two prisoners' dreams, he used the occasion gently to invite them away from multiple idols toward the One Almighty Allah (12:37–40).",
                    quranRef = "Surah Yusuf 12:23–42",
                    surahNumber = 12,
                    ayahNumber = 23
                ),
                ProphetChapter(
                    title = "3. The King's Dream, Public Vindicated Honor & Managing Famine",
                    content = "Years later, the King of Egypt dreamed of seven emaciated cows devouring seven plump cows, alongside seven green ears of grain and seven withered ones. When royal scholars were baffled, the former cupbearer remembered Yusuf. From his cell, Yusuf clearly explained the vision—seven fertile years followed by seven severe famine years—and crafted a practical 15-year grain-storage plan leaving harvested grain in its stalks so it stayed fresh (12:47–49).\n\nSummoned eagerly by the King, Yusuf displayed remarkable self-respect: he declined release until the King formally investigated the false charges against him. The minister's wife publicly confessed her own guilt and testified to Yusuf's truthfulness (12:51). Fully exonerated, Yusuf stepped forward to serve Egypt as a trustworthy, knowledgeable guardian of its storehouses (12:55).",
                    quranRef = "Surah Yusuf 12:43–57",
                    surahNumber = 12,
                    ayahNumber = 55
                ),
                ProphetChapter(
                    title = "4. Complete Forgiveness, Family Reunion & A Believer's Final Prayer",
                    content = "When regional famine drove Yusuf's ten brothers to Egypt for food, Yusuf recognized them immediately while they had no idea who stood before them. Hosting them generously, he arranged wisely for Binyamin to be brought safely to his side and gently guided his brothers to reflect on their past cruelty. When they finally recognized him in astonishment, Yusuf testified humbly that whoever practices Taqwa and patience will never see their good deeds wasted by Allah (12:90).\n\nHolding full authority over the brothers who threw him in a well, Yusuf forgave them utterly—declaring no blame upon them that day and praying for Allah's mercy upon them (12:92), the very words Prophet Muhammad ﷺ echoed at the Conquest of Makkah. Reunited joyfully with Ya'qub and his whole family as his childhood vision came true, Yusuf closed not in royal pride, but praying that Allah cause him to die in Islam and join him with the righteous (12:101).",
                    quranRef = "Surah Yusuf 12:89–101",
                    surahNumber = 12,
                    ayahNumber = 92
                )
            ),
            keyChallenges = listOf(
                "Betrayal by his own brothers, abandonment in a well, and years separated from his father",
                "Resisting intense private temptation behind locked doors",
                "Remaining compassionate and faithful through years of wrongful imprisonment",
                "Steering an entire region safely through seven years of severe drought and famine"
            ),
            practicalLessons = listOf(
                "Painful twists can be Allah's quiet stepping stones—every trial in Yusuf's journey prepared his later leadership.",
                "Guarding chastity and honesty when nobody is watching brings honor no human scheming can undo.",
                "True excellence combines spiritual Taqwa with practical competence and public service (12:55).",
                "Forgiving completely when you hold full power to retaliate is the height of Prophetic character."
            ),
            sources = listOf(
                VerifiedSource("Surah Yusuf 12:1–111", "The Noble Quran", "Surah 12", null, SourceType.QURAN, "https://quran.com/12", 12, 1),
                VerifiedSource("Noble Lineage of Prophet Yusuf", "Sahih al-Bukhari", "Hadith 3382", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:3382")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_yusuf_1", "prophet_yusuf", EduQuestionType.MULTIPLE_CHOICE, "How did Prophet Yusuf (AS) treat his brothers when they finally recognized him in Egypt?", listOf("He forgave them completely, saying 'No blame upon you today' (12:92)", "He imprisoned them permanently", "He refused to give them food", "He banished them"), 0, "Surah Yusuf 12:92 records Yusuf's extraordinary mercy and forgiveness.", "Surah Yusuf 12:92")
            )
        ),

        // 12. PROPHET AYYUB (AS)
        ProphetBiography(
            id = "p_12_ayyub",
            orderNumber = 12,
            nameEn = "Prophet Ayyub (AS)",
            nameArabic = "أَيُّوب",
            titleOrRole = "Universal Exemplar of Patience, Gratitude & Healing",
            peopleOrRegion = "Hawran / Ash-Sham region (descendant of Prophet Ishaq AS)",
            quranMentionsNote = "Named 4 times (Surah An-Nisa 4:163, Al-An'am 6:84, Al-Anbiya 21:83–84, Sad 38:41–44)",
            background = "Initially blessed with generous prosperity—fertile estates, flocks, loving children, and vibrant health—Prophet Ayyub (AS) spent freely to shelter orphans, feed the poor, and thank Allah constantly. Then Allah placed him under a monumental trial: stripping away his property, his children, and his physical health through an agonizing eighteen-year illness (as reported in classical narrations cited by Ibn Kathir). Through every year of pain, his tongue never ceased praising Allah.",
            mission = "Prove that authentic servitude to Allah never depends on comfort—a faithful believer remains grateful, courteous in dua, and steadfast through both wealth and crushing loss.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Eighteen Years of Illness & Loyal Companionship",
                    content = "As Ayyub's wealth disappeared and his chronic skin affliction persisted year after year, old companions drifted away until only his devoted wife remained at his side, working daily to earn their food and tending him with tenderness. Classical reports noted by Ibn Kathir recount that when she gently asked him to pray for relief, Ayyub responded with breathtaking perspective: having enjoyed seventy years of health and abundance, he felt shy before Allah to complain before his trial even matched the years of his ease.\n\nThroughout his long ordeal, Ayyub never spoke a word of anger against Allah's decree and never let Shaytan's whispers sour his gratitude.",
                    quranRef = "Surah Sad 38:41–42",
                    surahNumber = 38,
                    ayahNumber = 41
                ),
                ProphetChapter(
                    title = "2. Exquisite Courtesy (Adab) in Supplication",
                    content = "When the prolonged affliction intensified and threatened his strength for worship, Ayyub called upon Allah with unforgettable refinement and humility (Surah Al-Anbiya 21:83): simply stating that hardship had touched him while praising Allah as the Most Merciful of all who show mercy. In Surah Sad (38:41), he attributed the distress to Shaytan's harassment rather than speaking rudely of Allah.\n\nHe issued no demands and asked no bitter 'why'—he placed his weakness gently before Allah's boundless compassion.",
                    quranRef = "Surah Al-Anbiya 21:83",
                    surahNumber = 21,
                    ayahNumber = 83
                ),
                ProphetChapter(
                    title = "3. The Healing Spring, Double Restoration & Golden Locusts",
                    content = "Allah answered immediately, instructing Ayyub to strike the ground with his foot so a cool, miraculous spring gushed forth for bathing and drinking (Surah Sad 38:42). Washing and drinking from it healed every outward and inward ailment, restoring his strength completely. Out of pure mercy, Allah reunited and multiplied his family and blessings twofold as a lasting encouragement for all worshippers (Surah Al-Anbiya 21:84).\n\nAllah also granted a compassionate legal resolution so Ayyub could honor an oath regarding his loyal wife using a gentle bundle of grass without causing her any harm (Surah Sad 38:44). Sahih al-Bukhari (279) further narrates that Allah showered golden locusts upon him while bathing; gathering them joyfully, Ayyub explained humbly that no servant can ever be independent of Allah's blessings. Allah crowned his story with eternal praise as a patient, excellent servant who constantly turned back to his Lord (38:44).",
                    quranRef = "Surah Al-Anbiya 21:84; Sad 38:42–44",
                    surahNumber = 38,
                    ayahNumber = 44
                )
            ),
            keyChallenges = listOf(
                "Enduring eighteen years of painful chronic illness alongside the loss of wealth and children",
                "Guarding the heart from resentment and despair during prolonged isolation"
            ),
            practicalLessons = listOf(
                "Prolonged illness or loss never means Allah has forsaken you—it can elevate you to His highest praise.",
                "Adopt Ayyub's etiquette in dua: state your pain honestly while magnifying Allah's mercy (21:83).",
                "Weighing temporary hardship against years of unseen health and favors nurtures deep resilience.",
                "Faithful loyalty between spouses in poverty and sickness reflects the highest beauty of marriage."
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Anbiya 21:83–84", "The Noble Quran", "21:83–84", null, SourceType.QURAN, "https://quran.com/21/83", 21, 83),
                VerifiedSource("Surah Sad 38:41–44", "The Noble Quran", "38:41–44", null, SourceType.QURAN, "https://quran.com/38/41", 38, 41),
                VerifiedSource("Ayyub (AS) & The Golden Locusts", "Sahih al-Bukhari", "Hadith 279", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:279")
            ),
            quizQuestions = listOf(
                EduQuestion("qp_ayyub_1", "prophet_ayyub", EduQuestionType.MULTIPLE_CHOICE, "What quality does Surah Sad 38:44 specifically celebrate in Prophet Ayyub (AS)?", listOf("Steadfast patience through prolonged affliction", "Building cities", "Sea voyages", "Leading armies"), 0, "Allah praised Ayyub (AS): 'Indeed, We found him patient, an excellent servant' (Surah Sad 38:44).", "Surah Sad 38:44")
            )
        ),

        // 13. PROPHET SHU'AYB (AS)
        ProphetBiography(
            id = "p_13_shuayb",
            orderNumber = 13,
            nameEn = "Prophet Shu'ayb (AS)",
            nameArabic = "شُعَيْب",
            titleOrRole = "Orator of the Prophets & Champion of Economic Justice",
            peopleOrRegion = "Madyan & Al-Aykah (Northwestern Arabia / Gulf of Aqaba trade crossroads)",
            quranMentionsNote = "Named 11 times (Surah Al-A'raf 7:85–93, Hud 11:84–95, Ash-Shu'ara 26:176–191, Al-'Ankabut 29:36–37)",
            background = "Positioned along busy caravan routes near the Gulf of Aqaba, the prosperous merchants of Madyan and the People of the Thicket (Al-Aykah) combined idol worship with systematic marketplace fraud—shortchanging customers on scales and weights, harassing travelers on highways, and exploiting the weak. Allah sent their own eloquent kinsman, Prophet Shu'ayb (AS), revered by classical scholars as 'Khatib al-Anbiya' (Orator of the Prophets) for the clarity, grace, and persuasive force of his call.",
            mission = "Call Madyan to worship Allah alone, restore honest weights and fair commercial ethics, halt highway intimidation, and demonstrate that authentic Salah directly shapes how a believer conducts business.",
            chapters = listOf(
                ProphetChapter(
                    title = "1. Connecting Salah to Honest Commerce",
                    content = "Prophet Shu'ayb (AS) addressed his townspeople plainly: worship Allah alone, give full measure and fair weight in justice, stop cheating customers out of what belongs to them, and stop spreading corruption across the earth (Surah Hud 11:84–85; Al-A'raf 7:85). He reminded them that modest halal profits blessed by Allah are far superior to dishonest wealth (11:86).\n\nExposing their materialistic mindset, the wealthy elites mocked him sarcastically—asking whether his prayers (Salah) actually dared tell them to give up ancestral idols and stop using their wealth however they pleased (11:87). Their taunt highlighted an enduring Islamic principle: genuine Salah never stays locked inside a prayer room; it governs contracts, scales, and social justice.",
                    quranRef = "Surah Hud 11:84–87; Al-A'raf 7:85–87",
                    surahNumber = 11,
                    ayahNumber = 85
                ),
                ProphetChapter(
                    title = "2. The Motto of Sincere Reform & Answering Threats",
                    content = "Shu'ayb answered with dignity and consistency: he promised never to secretly do what he forbade others from doing, affirming that his sole desire was genuine reform to the utmost of his ability, relying completely upon Allah for every bit of success (Surah Hud 11:88).\n\nGently reminding them of the fallen nations of Nuh, Hud, Salih, and nearby Lut, he invited them to seek forgiveness from their Merciful, Loving Lord (Rahimun Wadud — 11:89–90). Arrogantly, the leaders dismissed him and warned that only respect for his family clan kept them from stoning him. Shu'ayb asked with piercing clarity how they could fear a human tribe more than Allah, whom they had cast behind their backs (11:91–92).",
                    quranRef = "Surah Hud 11:88–93",
                    surahNumber = 11,
                    ayahNumber = 88
                ),
                ProphetChapter(
                    title = "3. The Day of the Canopy & Rescue of the Believers",
                    content = "When the elites threatened to exile Shu'ayb and every believer unless they rejoined corruption, Shu'ayb prayed for Allah—the Best of Judges—to decide in truth between them (Surah Al-A'raf 7:88–89). Allah delivered Shu'ayb and all who believed with him.\n\nUpon the unrepentant wrongdoers, oppressive heat first drove them underneath a dark looming cloud seeking relief—the Punishment of the Day of the Canopy (Surah Ash-Shu'ara 26:189)—from which fire descended alongside a devastating blast (Sayhah) and earthquake (Rajfah), silencing their prosperous markets overnight (Surah Hud 11:94–95). Walking away with calm grief, Shu'ayb noted he had faithfully delivered his Lord's counsel (Surah Al-A'raf 7:93).",
                    quranRef = "Surah Hud 11:94–95; Ash-Shu'ara 26:187–191",
                    surahNumber = 11,
                    ayahNumber = 94
                )
            ),
            keyChallenges = listOf(
                "Confronting deep-rooted marketplace fraud, cheating, and greed in a wealthy trading hub",
                "Resisting threats of stoning and forced expulsion from influential elites",
                "Refuting those who sought to divorce worship from business ethics"
            ),
            practicalLessons = listOf(
                "Halal modest income blessed by Allah is infinitely richer than dishonest fortunes (11:86).",
                "Live by Shu'ayb's motto of reform: strive to improve things sincerely as much as you can, trusting Allah for success (11:88).",
                "Always practice what you preach—personal integrity makes advice persuasive.",
                "Authentic Salah must show up in honest work, fair pricing, and honoring every trust."
            ),
            sources = listOf(
                VerifiedSource("Surah Hud 11:84–95", "The Noble Quran", "11:84–95", null, SourceType.QURAN, "https://quran.com/11/84", 11, 84),
                VerifiedSource("Surah Al-A'raf 7:85–93", "The Noble Quran", "7:85–93", null, SourceType.QURAN, "https://quran.com/7/85", 7, 85),
                VerifiedSource("Surah Ash-Shu'ara 26:176–191", "The Noble Quran", "26:176–191", null, SourceType.QURAN, "https://quran.com/26/176", 26, 176)
            ),
            quizQuestions = listOf(
                EduQuestion("qp_shuayb_1", "prophet_shuayb", EduQuestionType.MULTIPLE_CHOICE, "Besides Tawheed, what major social sin did Prophet Shu'ayb (AS) call the people of Madyan to stop?", listOf("Cheating in weights, measures, and trade", "Fasting on Mondays", "Building bridges", "Traveling at night"), 0, "Surah Hud 11:84–85 focuses on economic justice and full measure in trade.", "Surah Hud 11:84–85")
            )
        )
    )
}
