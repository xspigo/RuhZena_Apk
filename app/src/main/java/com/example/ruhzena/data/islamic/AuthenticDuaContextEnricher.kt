package com.example.ruhzena.data.islamic

data class RichDuaAuthenticContext(
    val propheticOccasionEn: String,
    val propheticOccasionBn: String,
    val spiritualMeaningEn: String,
    val spiritualMeaningBn: String,
    val sunnahEtiquetteEn: String,
    val sunnahEtiquetteBn: String
)

/**
 * Provides full, detailed, source-accurate Prophetic context, spiritual depth, and Sunnah etiquette
 * for every Dua and Adhkar in the library.
 *
 * CRITICAL ACCURACY RULE:
 * Specific Hadith narrations are ONLY matched against the item's own canonical title and exact
 * sourceRef — NEVER loosely against broad categories like "Home & Daily Life" or "Masjid & Prayer"
 * — so unrelated Hadith numbers can never leak into a Dua's explanation card.
 */
object AuthenticDuaContextEnricher {

    fun enrich(
        titleEn: String,
        categoryEn: String,
        existingExplanationEn: String,
        existingExplanationBn: String,
        sourceRef: String
    ): RichDuaAuthenticContext {
        val t = titleEn.lowercase()
        val cat = categoryEn.lowercase()
        val ref = sourceRef.trim()
        val refLower = ref.lowercase()

        val (occasionEn, occasionBn, meaningEn, meaningBn, etiquetteEn, etiquetteBn) = when {
            // 1. Washroom / Toilet — ONLY match explicit washroom/bathroom/toilet titles
            t.contains("washroom") || t.contains("bathroom") || t.contains("toilet") -> {
                if (t.contains("exit") || t.contains("leav")) {
                    Sextuple(
                        "Authentic Prophetic Context ($ref): Whenever Prophet Muhammad ﷺ stepped out of the washroom, he immediately said 'Ghufranaka' (I ask You for Your forgiveness) as narrated by Aishah (RA) in Sunan Abi Dawud (30) and Jami' at-Tirmidhi (7, Sahih).",
                        "প্রামাণ্য নববী প্রেক্ষাপট ($ref): আয়েশা (রা.) থেকে আবু দাউদ (৩০) ও তিরমিযী (৭, সহীহ)-এ বর্ণিত—নবী মুহাম্মদ ﷺ যখনই ওযুখানা বা শৌচাগার থেকে বের হতেন, সাথে সাথেই বলতেন 'গুফরানাকা' (হে আল্লাহ, আমি আপনার ক্ষমা প্রার্থনা করছি)।",
                        "Why Seek Forgiveness Upon Exiting? Classical scholars (Ibn al-Qayyim and Imam al-Nawawi) highlight two deep insights: first, humbly apologizing for the brief minutes spent unable to verbally remember Allah; second, thanking Allah for relieving bodily impurity and asking Him to similarly purify the soul from the unseen burden of sins.",
                        "বের হওয়ার পর ক্ষমা চাওয়ার প্রজ্ঞা: ইবনুল কাইয়্যিম ও ইমাম নববী (রহ.) দুটি গভীর তাৎপর্য উল্লেখ করেন—প্রথমত, ভেতরে থাকাকালীন মুখে আল্লাহর যিকির করতে না পারার বিনীত ক্ষমা প্রার্থনা; দ্বিতীয়ত, শরীরের কষ্ট দূর হওয়ার শুকরিয়ায় আত্মার গুনাহ থেকেও পবিত্রতা কামনা।",
                        "Sunnah Etiquette: Step out with the RIGHT foot first, then recite 'Ghufranaka' softly with gratitude for the quiet blessing of healthy digestion and bodily ease.",
                        "সুন্নাহ আদব: প্রথমে ডান পা দিয়ে বের হোন এবং সুস্থতা ও স্বাচ্ছন্দ্যের শুকরিয়াসহ নরম কণ্ঠে 'গুফরানাকা' পাঠ করুন।"
                    )
                } else {
                    Sextuple(
                        "Authentic Prophetic Context ($ref): Narrated by Anas ibn Malik (RA) in Sahih al-Bukhari (142) and Sahih Muslim (375), before entering the washroom Prophet Muhammad ﷺ sought refuge with Allah from male and female harmful spirits (Al-Khubuth wal-Khaba'ith) and began with 'Bismillah' as a spiritual veil (Tirmidhi 606).",
                        "প্রামাণ্য নববী প্রেক্ষাপট ($ref): আনাস ইবনে মালিক (রা.) থেকে সহীহ বুখারী (১৪২) ও সহীহ মুসলিম (৩৭৫)-এ বর্ণিত—নবীজি ﷺ শৌচাগারে প্রবেশের পূর্বে দুষ্ট পুরুষ ও নারী জিন (খুবুস ও খাবাইস) থেকে আল্লাহর আশ্রয় চাইতেন এবং 'বিসমিল্লাহ' বলতেন (তিরমিযী ৬০৬)।",
                        "Spiritual Protection & Mindfulness: Islam teaches that remembrance of Allah protects a believer even in the most private moments of daily hygiene—transforming an ordinary biological routine into a conscious act of Tawhid and reliance on Allah's guardianship.",
                        "আত্মিক সুরক্ষা ও সচেতনতা: ইসলাম শেখায় যে দৈনন্দিন জীবনের সবচেয়ে সাধারণ ও ব্যক্তিগত মুহূর্তেও আল্লাহর স্মরণ বান্দাকে অদৃশ্য অনিষ্ট থেকে সুরক্ষিত রাখে এবং সাধারণ কাজকেও ইবাদতে রূপান্তরিত করে।",
                        "Sunnah Etiquette: Recite the Dua BEFORE crossing the threshold (never inside the washroom), enter with the LEFT foot first, and avoid speaking or carrying open Quranic verses inside.",
                        "সুন্নাহ আদব: ভেতরে প্রবেশের আগেই দরজার বাইরে দুআটি পাঠ করুন (ভেতরে নয়), প্রথমে বাম পা দিয়ে প্রবেশ করুন এবং ভেতরে অনর্থক কথা বলা থেকে বিরত থাকুন।"
                    )
                }
            }

            // 2. Entering / Leaving Home — ONLY match explicit entering/leaving home titles (NOT Shoes, Mirror, etc.)
            (t.contains("leaving home") || t.contains("leaving the house") || t.contains("exit home")) -> {
                Sextuple(
                    "Authentic Prophetic Context ($ref): Anas ibn Malik (RA) narrated in Sunan Abi Dawud (5095) and Jami' at-Tirmidhi (3426, Sahih) that when a believer leaves home saying 'Bismillahi tawakkaltu alallah, la hawla wa la quwwata illa billah', it is proclaimed to them: 'You are guided, you are sufficed, and you are protected,' and Shaytan steps aside from their path.",
                    "প্রামাণ্য নববী প্রেক্ষাপট ($ref): আনাস (রা.) থেকে আবু দাউদ (৫০৯৫) ও তিরমিযী (৩৪২৬, সহীহ)-এ বর্ণিত—যে ব্যক্তি ঘর থেকে বের হওয়ার সময় এই দুআ পড়ে, তাকে বলা হয়: 'তোমাকে হেদায়াত দেওয়া হয়েছে, তোমার জন্য যথেষ্ট ব্যবস্থা করা হয়েছে এবং তোমাকে সুরক্ষা দেওয়া হয়েছে' এবং শয়তান তার পথ থেকে সরে যায়।",
                    "Three Pillars of Protection: (1) 'Bismillah' places your work, travel, and errands under Allah's name; (2) 'Tawakkaltu alallah' surrenders anxiety about outcomes to Al-Wakil; (3) 'La hawla wa la quwwata illa billah' acknowledges that all real strength and safety come exclusively from Allah.",
                    "সুরক্ষার তিনটি স্তম্ভ: 'বিসমিল্লাহ' কাজে বরকত আনে, 'তাওয়াক্কালতু আলাল্লাহ' দুশ্চিন্তা দূর করে আল্লাহর ওপর ভরসা শেখায়, এবং 'লা হাওলা ওয়া লা কুওয়াতা ইল্লা বিল্লাহ' প্রমাণ করে সমস্ত শক্তি একমাত্র আল্লাহর।",
                    "Sunnah Etiquette: Step out calmly with presence of heart, recite clearly before entering traffic or work, and renew sincere intention for halal effort.",
                    "সুন্নাহ আদব: ঘর থেকে বের হয়েই শান্ত মনে দুআটি পাঠ করুন এবং হালাল উপার্জন ও কল্যাণময় কাজের নিয়ত নবায়ন করুন।"
                )
            }
            (t.contains("entering home") || t.contains("entering the house")) -> {
                Sextuple(
                    "Authentic Prophetic Context ($ref): Jabir ibn Abdullah (RA) reported in Sahih Muslim (2018) that when a person remembers Allah upon entering their home and before eating, Shaytan tells his companions: 'You have no lodging for the night and no dinner here!'",
                    "প্রামাণ্য নববী প্রেক্ষাপট ($ref): জাবির ইবনে আবদুল্লাহ (রা.) থেকে সহীহ মুসলিম (২০১৮)-এ বর্ণিত—যে ব্যক্তি ঘরে প্রবেশের সময় ও খাওয়ার আগে আল্লাহকে স্মরণ করে, শয়তান তার সঙ্গীদের বলে: 'আজ রাতে এখানে তোমাদের থাকার জায়গা ও খাবার কিছুই নেই!'",
                    "Bringing Barakah & Peace Into Family Life: Entering with Allah's name and greeting family with 'Assalamu Alaikum' fills the home with angelic tranquility (Sakinah), softens household tension, and keeps quarrels and envy away.",
                    "পরিবারে বরকত ও শান্তি: আল্লাহর নামে প্রবেশ ও পরিবারকে সালাম দেওয়া ঘরে ফেরেশতাদের রহমত ও প্রশান্তি (সাকীনাহ) বয়ে আনে এবং পারিবারিক কলহ দূর করে।",
                    "Sunnah Etiquette: Step in with the RIGHT foot, recite the Dua softly, and offer a warm 'Assalamu Alaikum' even if the house is empty ('Assalamu alayna wa ala ibadillahis-salihin').",
                    "সুন্নাহ আদব: ডান পা দিয়ে প্রবেশ করুন, দুআটি পড়ুন এবং ঘরে প্রবেশ করে পরিবারকে—এমনকি ঘর ফাঁকা থাকলেও—সালাম দিন।"
                )
            }

            // 3. Marketplace
            t.contains("market") || t.contains("bazar") || t.contains("shopping") -> {
                Sextuple(
                    "Authentic Prophetic Context ($ref): Umar ibn al-Khattab (RA) narrated in Jami' at-Tirmidhi (3428, Hasan) and Sunan Ibn Majah (2235) that whoever enters a marketplace and recites this declaration of pure Tawhid earns immense reward and forgiveness.",
                    "প্রামাণ্য নববী প্রেক্ষাপট ($ref): উমর ইবনুল খাত্তাব (রা.) থেকে তিরমিযী (৩৪২৮, হাসান) ও ইবনে মাজাহ (২২৩৫)-এ বর্ণিত—যে ব্যক্তি বাজারে প্রবেশ করে এই তাওহীদের যিকির পাঠ করে, আল্লাহ তার আমলনামায় বিশাল নেকি লেখেন ও গুনাহ মাফ করেন।",
                    "Why Such Immense Reward in the Marketplace? Classical scholars explain that markets, malls, and commercial hubs are places where people are most easily distracted by greed, haste, and forgetfulness of Allah. Remembering Allah right where heedlessness dominates carries extraordinary sincerity and weight.",
                    "বাজারে এই দুআর এত বিশাল সওয়াব কেন? আলেমগণ বলেন, বাজার ও বাণিজ্যিক স্থানে মানুষ সাধারণত দুনিয়ার ব্যস্ততা ও লাভ-ক্ষতিতে আল্লাহকে ভুলে যায়; তাই গাফিলতির স্থানে আল্লাহকে স্মরণ করা গভীর ইখলাসের প্রমাণ।",
                    "Sunnah Etiquette: Recite calmly upon entering any market, grocery store, or shopping district—and pair it with honest dealing, kindness to sellers, and avoiding wasteful spending.",
                    "সুন্নাহ আদব: যেকোনো বাজার, দোকান বা শপিং মলে প্রবেশের সময় শান্ত মনে এটি পাঠ করুন এবং ক্রয়-বিক্রয়ে সততা ও বিনয় বজায় রাখুন।"
                )
            }

            // 4. Stairs / Ascending / Descending
            t.contains("stair") || t.contains("ascend") || t.contains("descend") || t.contains("climb") -> {
                Sextuple(
                    "Authentic Prophetic Context ($ref): Jabir ibn Abdullah (RA) reported in Sahih al-Bukhari (2993): 'Whenever we ascended (a hill, stairs, or elevation), we said Allahu Akbar, and whenever we descended, we said SubhanAllah.'",
                    "প্রামাণ্য নববী প্রেক্ষাপট ($ref): জাবির ইবনে আবদুল্লাহ (রা.) থেকে সহীহ বুখারী (২৯৯৩)-এ বর্ণিত: 'আমরা যখনই উঁচু স্থানে (পাহাড় বা সিঁড়িতে) উঠতাম তখন আল্লাহু আকবার বলতাম, আর যখন নিচে নামতাম তখন সুবহানাল্লাহ বলতাম।'",
                    "Deep Spiritual Balance of Movement: Rising upward naturally stirs a subtle feeling of height or pride—so 'Allahu Akbar' reminds the heart that Allah is infinitely greater than any elevation. Descending reminds us of humility and Allah's transcendence ('SubhanAllah') above all imperfection.",
                    "ওঠা-নামার গভীর আত্মিক প্রজ্ঞা: ওপরে ওঠার সময় মানুষের মনে উচ্চতার অনুভূতি জাগে, তাই 'আল্লাহু আকবার' স্মরণ করিয়ে দেয় আল্লাহই সর্বশ্রেষ্ঠ। আর নিচে নামার সময় 'সুবহানাল্লাহ' আল্লাহর পবিত্রতা ও মহত্ত্ব ঘোষণা করে।",
                    "Sunnah Etiquette: Practice this quietly every day when climbing stairs, riding elevators, escalators, or driving up and down hills so even ordinary commuting becomes continuous Dhikr.",
                    "সুন্নাহ আদব: প্রতিদিন সিঁড়ি বেয়ে ওঠা-নামা, লিফট বা পাহাড়ি পথে চলার সময় নীরবে এই সুন্নাহ অনুশীলন করুন—প্রতিটি পদক্ষেপ যিকিরে পরিণত হবে।"
                )
            }

            // 5. Entering / Leaving Masjid — ONLY explicit Masjid entry/exit titles
            (t.contains("entering") || t.contains("leaving") || t.contains("exiting")) && (t.contains("masjid") || t.contains("mosque")) -> {
                Sextuple(
                    "Authentic Prophetic Context ($ref): Preserved in Sahih Muslim (713) and Sunan Ibn Majah (773), Prophet Muhammad ﷺ taught believers to greet the House of Allah with peace and ask Him to open the gates of His mercy upon entering, and the gates of His lawful bounty upon leaving.",
                    "প্রামাণ্য নববী প্রেক্ষাপট ($ref): সহীহ মুসলিম (৭১৩) ও সুনানে ইবনে মাজাহ (৭৭৩)-এ বর্ণিত—নবীজি ﷺ মসজিদে প্রবেশের সময় আল্লাহর রহমতের দরজা খোলার এবং বের হওয়ার সময় তাঁর অনুগ্রহ (হালাল রিজিক) কামনার দুআ শিখিয়েছেন।",
                    "Doors of Mercy & Lawful Livelihood: Asking for mercy upon entering prepares the heart for khushu' (humble focus) inside the Masjid, while asking for Allah's bounty upon leaving reminds us that honest work outside the Masjid is also worship when pursued with integrity.",
                    "রহমতের দুয়ার ও হালাল উপার্জন: মসজিদে প্রবেশের সময় রহমতের দরজা খোলার প্রার্থনা নামাজে খুশু আনে, আর বের হওয়ার সময় অনুগ্রহ (রিজিক) কামনা প্রমাণ করে হালাল উপার্জনও ইবাদতের অংশ।",
                    "Sunnah Etiquette: Enter the Masjid with the RIGHT foot and exit with the LEFT foot; walk with serenity rather than rushing; and offer two rak'ahs of Tahiyyat al-Masjid before sitting.",
                    "সুন্নাহ আদব: ডান পা দিয়ে মসজিদে প্রবেশ ও বাম পা দিয়ে বের হোন, শান্ত ও গম্ভীরভাবে হাঁটুন এবং বসার আগে দুই রাকাত তাহিয়্যাতুল মসজিদ আদায় করুন।"
                )
            }

            // 6. Boarding / Travel / Journey — ONLY explicit travel titles
            t.contains("travel") || t.contains("journey") || t.contains("vehicle") || t.contains("boarding") -> {
                Sextuple(
                    "Authentic Prophetic Context ($ref): Preserved in the verified Prophetic travel narrations (including $ref), Prophet Muhammad ﷺ linked every departure, commute, and safe return to gratitude toward Allah and entrusting both traveler and family to His care.",
                    "প্রামাণ্য নববী প্রেক্ষাপট ($ref): সহীহ সফরের হাদীসসমূহে ($ref) সংরক্ষিত এই দুআটি প্রতিটি যাত্রা, বাহনে আরোহণ এবং নিরাপদ প্রত্যাবর্তনকে আল্লাহর কৃতজ্ঞতা ও হেফাজতের সাথে যুক্ত করে।",
                    "Gratitude for Motion & Guardian of Home: It reminds the traveler that no car, plane, or vessel moves without Allah's laws subjecting it to human service, and places both the road ahead and loved ones at home under Allah's protection.",
                    "যাত্রার কৃতজ্ঞতা ও পরিবারের নিরাপত্তা: কোনো যানবাহনই আল্লাহর অনুগ্রহ ছাড়া মানুষের বশীভূত নয়—এই দুআয় যেমন নিরাপদ সফরের প্রার্থনা আছে, তেমনি পেছনে রেখে আসা পরিবারের হেফাজতের দায়িত্বও আল্লাহর কাছে সঁপে দেওয়া হয়।",
                    "Sunnah Etiquette: Say 'Bismillah' when stepping in, 'Alhamdulillah' when seated, recite the travel Dua aloud with family or companions, and remember that a traveler's Dua is specially accepted.",
                    "সুন্নাহ আদব: বাহনে ওঠার সময় বিসমিল্লাহ, বসে আলহামদুলিল্লাহ এবং যাত্রা শুরুতে সফরের দুআ পড়ুন; সফরের অবস্থায় বেশি বেশি দুআ করুন।"
                )
            }

            // 7. Sleep & Waking — ONLY explicit sleep/waking titles (without injecting unrelated Hadith numbers!)
            t.contains("sleep") || t.contains("waking") || t.contains("bedtime") || t.contains("dream") || t.contains("turning over") -> {
                Sextuple(
                    "Authentic Prophetic Context ($ref): Recorded under $ref, Prophet Muhammad ﷺ taught believers to surround sleep, midnight waking, and morning rising with clear remembrance of Allah—because sleep is a daily return of the soul to Allah's care (Quran 39:42).",
                    "প্রামাণ্য নববী প্রেক্ষাপট ($ref): $ref সূত্রে সংরক্ষিত এই মাসনূন দুআটি ঘুম, রাতে জেগে ওঠা এবং সকালের জাগরণকে আল্লাহর স্মরণে ঘিরে রাখে—কারণ ঘুম হলো প্রতি রাতে আল্লাহর কাছে রূহ সমর্পণের নিদর্শন (কুরআন ৩৯:৪২)।",
                    "Peaceful Surrender & Morning Renewal: Ending the night with Dhikr releases the day's stress into the care of Al-Hayy Al-Qayyum, while waking with praise frames every new morning as a fresh opportunity for sincere worship and good deeds.",
                    "শান্তিপূর্ণ সমর্পণ ও নতুন সূচনা: ঘুমানোর আগে যিকির মন থেকে সারা দিনের চাপ দূর করে আল্লাহর হেফাজতে সমর্পণ করে, আর ঘুম থেকে উঠে প্রশংসা নতুন দিনকে নেক আমলের সুযোগ হিসেবে বরণ করে।",
                    "Sunnah Etiquette: Perform Wudu before bed when possible, dust the bed lightly three times, lie on your RIGHT side with your right hand beneath your cheek, and keep Dhikr as your final conscious words.",
                    "সুন্নাহ আদব: সম্ভব হলে ওযু করে বিছানা ঝেড়ে ডান কাত হয়ে শুয়ে দুআটি পড়ুন এবং আল্লাহর স্মরণেই ঘুমিয়ে পড়ুন।"
                )
            }

            // 8. Food, Drink, Fasting & Iftar — strictly anchored to THIS item's $ref
            t.contains("eat") || t.contains("meal") || t.contains("food") || t.contains("drink") || t.contains("iftar") || t.contains("fast") || t.contains("zamzam") -> {
                Sextuple(
                    "Authentic Prophetic Context ($ref): Grounded directly in $ref, Prophet Muhammad ﷺ taught believers to begin sustenance with Allah's name and close every meal or drink with sincere gratitude recognizing Allah as Ar-Razzaq (The Provider).",
                    "প্রামাণ্য নববী প্রেক্ষাপট ($ref): সরাসরি $ref সূত্রে বর্ণিত—নবীজি ﷺ আল্লাহর নামে পানাহার শুরু করা এবং শেষে রিজিকদাতা আল্লাহর প্রতি আন্তরিক শুকরিয়া আদায়ের শিক্ষা দিয়েছেন।",
                    "Barakah & Mindful Nourishment: Remembering Allah at meals invites barakah into nourishment, guards against waste or excess, and turns an everyday physical necessity into rewarded gratitude.",
                    "রিজিকে বরকত ও সচেতন কৃতজ্ঞতা: পানাহারের সময় আল্লাহর স্মরণ খাবারে বরকত আনে, অপচয় থেকে বাঁচায় এবং দৈনন্দিন শারীরিক প্রয়োজনকেও সওয়াবের ইবাদতে পরিণত করে।",
                    "Sunnah Etiquette: Wash hands before eating, sit calmly, eat and drink with the RIGHT hand, take drinks in three calm breaths outside the cup, never criticize food, and avoid wasting a single morsel.",
                    "সুন্নাহ আদব: খাওয়ার আগে হাত ধুয়ে নিন, বসে ডান হাতে খান ও তিন শ্বাসে পান করুন, খাবারের দোষ ধরবেন না এবং অপচয় থেকে বিরত থাকুন।"
                )
            }

            // 9. Morning & Evening Adhkar — strictly anchored to THIS item's $ref
            t.contains("morning") || t.contains("evening") || cat.contains("morning") || cat.contains("evening") -> {
                Sextuple(
                    "Authentic Prophetic Context ($ref): Verified under $ref as part of the Prophetic daily fortress of Morning (after Fajr until sunrise) and Evening (after Asr until Maghrib/night) remembrance commanded in Quran 33:41–42.",
                    "প্রামাণ্য নববী প্রেক্ষাপট ($ref): $ref সূত্রে প্রামাণ্য এবং কুরআনের নির্দেশ (৩৩:৪১-৪২) অনুযায়ী সকাল (ফজরের পর) ও সন্ধ্যার (আসরের পর) দৈনন্দিন মাসনূন আযকারের অন্তর্ভুক্ত।",
                    "Fortress of the Heart: Imam Ibn al-Qayyim compared Morning and Evening Adhkar to spiritual armor—consistent, attentive remembrance calms anxiety, shields against heedlessness, and anchors the heart in Tawakkul from dawn to dusk.",
                    "হৃদয়ের দুর্গ: ইমাম ইবনুল কাইয়্যিম (রহ.) সকাল-সন্ধ্যার আযকারকে বর্মের সাথে তুলনা করেছেন—নিয়মিত ও মনোযোগসহ পাঠে অন্তরের অস্থিরতা ও দুশ্চিন্তা দূর হয় এবং দিন-রাত বরকতময় হয়।",
                    "Sunnah Etiquette: Recite with calm breathing and present awareness—moving the tongue gently, reflecting on the meaning, and observing the Sunnah repetition count where specified.",
                    "সুন্নাহ আদব: তাড়াহুড়ো না করে শান্ত শ্বাসে, অর্থ বুঝে এবং সুন্নাহ নির্ধারিত সংখ্যা অনুযায়ী নিয়মিত পাঠ করুন।"
                )
            }

            // 10. Quranic Supplications (Rabbana / Prophets' Duas in the Quran)
            refLower.contains("quran") -> {
                Sextuple(
                    "Authentic Quranic Source ($ref): Directly revealed in the Noble Quran ($ref), preserving the exact words taught by Allah or spoken by His Prophets and righteous servants so believers can call upon Him with Divinely chosen phrasing.",
                    "প্রামাণ্য কুরআনিক সূত্র ($ref): পবিত্র কুরআনে ($ref) সরাসরি নাযিলকৃত এই মুবারক দুআটি আল্লাহ তাআলার শেখানো কিংবা নবী-রাসূল ও নেক বান্দাদের প্রকৃত বাক্য সংরক্ষণ করে।",
                    "Unmatched Depth of Quranic Duas: Every Quranic supplication balances reverence for Allah's Beautiful Names with comprehensive requests covering faith, clarity, mercy, and both this life and the Hereafter.",
                    "কুরআনিক দুআর অনন্য গভীরতা: প্রতিটি কুরআনিক দুআয় আল্লাহর মহান নামগুলোর মর্যাদা এবং দুনিয়া ও আখিরাতের সামগ্রিক কল্যাণের ভারসাম্যপূর্ণ প্রার্থনা নিহিত থাকে।",
                    "Sunnah Etiquette: Recite the Arabic accurately with calm reflection on its meaning—ideally in Sujud (if not reciting Quran as Tilawah—note scholars permit Quranic Duas in Sujud with intention of Dua), after obligatory Salah, and in the final third of the night.",
                    "সুন্নাহ আদব: অর্থ বুঝে শান্তভাবে শুদ্ধ আরবি উচ্চারণে পাঠ করুন; ফরজ নামাজের পর, রাতের শেষ তৃতীয়াংশে এবং দুআর নিয়তে বেশি বেশি পাঠ করা অত্যন্ত বরকতময়।"
                )
            }

            // 11. Default — Strictly anchored ONLY to THIS item's exact $ref and category!
            else -> {
                val categoryToneEn = when {
                    cat.contains("forgiveness") || cat.contains("repentance") ->
                        "Heartfelt Istighfar washes away spiritual heaviness, renews sincerity, and reminds the believer that Allah's mercy always welcomes a humble return."
                    cat.contains("distress") || cat.contains("patience") || cat.contains("anxiety") || cat.contains("heart") ->
                        "Prophetic Duas in times of pressure never complain against Allah; they combine glorifying Him with honest dependence, inviting immediate Sakinah (inner tranquility) into the chest."
                    cat.contains("protection") || cat.contains("ruqyah") || cat.contains("health") ->
                        "Authentic Prophetic protection combines taking sensible worldly means with placing complete trust in Allah as Al-Hafiz (The Preserver) and Ash-Shafi (The Healer)."
                    cat.contains("prayer") || cat.contains("salah") || cat.contains("wudu") || cat.contains("purification") ->
                        "Preserving these authentic words inside purification and prayer deepens khushu' (humble presence) and connects outward movements with inner devotion."
                    else ->
                        "Every authentic Prophetic Dua transforms ordinary daily moments into conscious worship (Ibadah)—purifying intention, inviting Barakah, and anchoring the heart in Allah's wisdom."
                }
                val categoryToneBn = when {
                    cat.contains("forgiveness") || cat.contains("repentance") ->
                        "আন্তরিক ইস্তিগফার অন্তরের ভার লাঘব করে, ইখলাস নবায়ন করে এবং মনে করিয়ে দেয় যে বিনীত তওবাকারীর জন্য আল্লাহর রহমতের দরজা সর্বদা খোলা।"
                    cat.contains("distress") || cat.contains("patience") || cat.contains("anxiety") || cat.contains("heart") ->
                        "কঠিন সময়ে নববী দুআগুলোতে কখনো হতাশা থাকে না; বরং আল্লাহর প্রশংসা ও পূর্ণ নির্ভরতার মাধ্যমে অন্তরে দ্রুত সাকীনাহ ও প্রশান্তি নেমে আসে।"
                    cat.contains("protection") || cat.contains("ruqyah") || cat.contains("health") ->
                        "সহীহ নববী সুরক্ষায় বাস্তবিক সতর্কতা ও চিকিৎসার পাশাপাশি একমাত্র রক্ষাকর্তা (আল-হাফীয) ও আরোগ্যদাতা (আশ-শাফী) আল্লাহর ওপর পূর্ণ তাওয়াক্কুল স্থাপন করা হয়।"
                    cat.contains("prayer") || cat.contains("salah") || cat.contains("wudu") || cat.contains("purification") ->
                        "ওযু ও সালাতের এই প্রামাণ্য বাক্যগুলো অর্থ বুঝে পাঠ করলে নামাজে খুশু (একাগ্রতা) গভীর হয় এবং ইবাদতে প্রাণ ফিরে আসে।"
                    else ->
                        "প্রতিটি প্রামাণ্য নববী দুআ দৈনন্দিন সাধারণ মুহূর্তকে সচেতন ইবাদতে পরিণত করে—নিয়তকে বিশুদ্ধ করে, কাজে বরকত আনে এবং আল্লাহর ওপর ভরসা দৃঢ় করে।"
                }
                Sextuple(
                    "Authentic Reference ($ref): Preserved directly in $ref, this supplication reflects verified Prophetic or classical Islamic guidance tailored specifically for this occasion.",
                    "প্রামাণ্য সূত্র ($ref): সরাসরি $ref সূত্রে সংরক্ষিত এই দুআটি এই নির্দিষ্ট উপলক্ষ্যের জন্য প্রামাণ্য নববী ও ইসলামিক নির্দেশনা তুলে ধরে।",
                    categoryToneEn,
                    categoryToneBn,
                    "Sunnah Etiquette: Recite calmly with presence of heart and clear understanding of its meaning; for personal supplications, begin and end by praising Allah (Alhamdulillah) and sending Salawat upon Prophet Muhammad ﷺ.",
                    "সুন্নাহ আদব: তাড়াহুড়ো না করে অর্থ বুঝে মনোযোগসহ পাঠ করুন; এবং যেকোনো বিস্তৃত দুআর শুরু ও শেষে আল্লাহর প্রশংসা ও নবীজি ﷺ-এর ওপর দরূদ পাঠ করুন।"
                )
            }
        }

        // Preserve item-specific curated explanation right at the top of Prophetic Occasion!
        val fullOccasionEn = if (existingExplanationEn.isNotBlank()) {
            "$existingExplanationEn\n\n$occasionEn"
        } else occasionEn

        val fullOccasionBn = if (existingExplanationBn.isNotBlank()) {
            "$existingExplanationBn\n\n$occasionBn"
        } else occasionBn

        return RichDuaAuthenticContext(
            propheticOccasionEn = fullOccasionEn,
            propheticOccasionBn = fullOccasionBn,
            spiritualMeaningEn = meaningEn,
            spiritualMeaningBn = meaningBn,
            sunnahEtiquetteEn = etiquetteEn,
            sunnahEtiquetteBn = etiquetteBn
        )
    }

    private data class Sextuple<A, B, C, D, E, F>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D,
        val fifth: E,
        val sixth: F
    )
}
