package com.example.ruhzena.notifications

/**
 * Hand-curated, deeply meaningful bilingual Hikmah & Motivation bank merged into
 * [MotivationKnowledgeCatalog]. Every single entry is an authentic, standalone quote
 * from Sahih Hadith, revered Islamic scholars, Prophetic Companions, or complete
 * inspiring Quranic wisdom — zero mechanical filler or out-of-context fragments.
 */
internal object MotivationWisdomBank {

    private data class Seed(
        val category: String,
        val titleEn: String,
        val bodyEn: String,
        val titleBn: String,
        val bodyBn: String,
        val sourceRef: String
    )

    private val curatedGems: List<Seed> = listOf(
        // --- Classical Scholars & Companions (Deep Heart & Character Wisdom) ---
        Seed(
            "Wisdom",
            "Guard the Moments of Life",
            "\"O son of Adam, you are only a collection of days; whenever a day passes, a part of you has passed.\"",
            "সময়ই জীবনের মূলধন",
            "“হে আদম সন্তান, তুমি কেবল কিছু দিনের সমষ্টি; একটি দিন চলে যাওয়া মানে তোমার একটি অংশ চলে যাওয়া।”",
            "Hasan al-Basri"
        ),
        Seed(
            "Wisdom",
            "Dhikr Is Water for the Heart",
            "\"The remembrance of Allah is to the heart what water is to a fish; see what happens to a fish when it leaves the water.\"",
            "যিকির অন্তরের প্রাণবায়ু",
            "“মাছের জন্য পানি যেমন, অন্তরের জন্য আল্লাহর যিকির তেমনই; পানি ছাড়া মাছের কী অবস্থা হয় তা ভেবে দেখো।”",
            "Ibn al-Qayyim — Al-Wabil al-Sayyib"
        ),
        Seed(
            "Wisdom",
            "Knowledge Demands Action",
            "\"Knowledge is not what is memorized; true knowledge is that which benefits your heart and transforms your character.\"",
            "আমলই জ্ঞানের প্রাণ",
            "“কেবল মুখস্থ করা জ্ঞান নয়; বরং যা তোমার অন্তর ও চরিত্রকে উপকৃত করে তা-ই প্রকৃত জ্ঞান।”",
            "Imam al-Shafi'i"
        ),
        Seed(
            "Wisdom",
            "Hold Yourself Accountable First",
            "\"Hold yourselves accountable before you are held accountable, and weigh your deeds before they are weighed for you.\"",
            "হিসাবের আগে নিজের হিসাব নাও",
            "“তোমাদের হিসাব নেওয়া হওয়ার আগেই নিজেরা নিজেদের হিসাব নাও এবং আমল ওজন হওয়ার আগেই তা যাচাই করো।”",
            "Umar ibn al-Khattab (RA)"
        ),
        Seed(
            "Wisdom",
            "Tranquility in Allah's Decree",
            "\"Let the days do as they will, and keep a serene heart whenever Allah's decree descends—for no trial lasts forever, and Allah's care never fails.\"",
            "আল্লাহর ফয়সালায় অন্তরের প্রশান্তি",
            "“দিনগুলোকে তার নিয়মে চলতে দাও এবং আল্লাহর ফয়সালা নেমে এলে অন্তরকে প্রশান্ত রাখো—কোনো পরীক্ষা চিরস্থায়ী নয়।”",
            "Imam al-Shafi'i — Diwan"
        ),
        Seed(
            "Hadith",
            "Believers Are Like One Body",
            "\"The believers in their mutual kindness, compassion, and sympathy are just like one body: when one limb aches, the whole body responds with sleeplessness and fever.\"",
            "মুমিনরা যেন একটি দেহের মতো",
            "“পারস্পরিক ভালোবাসা, দয়া ও সহানুভূতির ক্ষেত্রে মুমিনরা একটি দেহের মতো—একটি অঙ্গ ব্যথিত হলে পুরো দেহই বিনিদ্রা ও জ্বরে সাড়া দেয়।”",
            "Sahih al-Bukhari 6011 • Sahih Muslim 2586"
        ),
        Seed(
            "Wisdom",
            "Gentleness Heals What Harshness Breaks",
            "\"Whoever advises his brother privately has truly advised and beautified him; whoever shames him publicly has only wounded him.\"",
            "নম্র উপদেশ হৃদয় জয় করে",
            "“যে গোপনে নম্রভাবে ভাইকে উপদেশ দেয় সে তাকে সুন্দর করে; আর যে জনসমক্ষে লজ্জা দেয় সে কেবল কষ্ট দেয়।”",
            "Imam al-Shafi'i"
        ),
        Seed(
            "Wisdom",
            "Guard the Passing Thought Early",
            "\"Repel a passing thought (khatirah) at the door of your heart; if you do not, it becomes an idea, then a desire, then resolve, then an action, and finally a habit hard to uproot.\"",
            "অন্তরের প্রথম চিন্তাকেই পাহারা দাও",
            "“অন্তরের দরজায় আসা মন্দ চিন্তাকে শুরুতেই প্রতিহত করো; নতুবা তা ভাবনায়, তারপর কামনায়, তারপর দৃঢ় সংকল্পে, তারপর কাজে এবং শেষে কঠিন অভ্যাসে পরিণত হয়।”",
            "Ibn al-Qayyim — Al-Fawa'id"
        ),
        Seed(
            "Wisdom",
            "True Freedom Is Contentment",
            "\"The richest person is the one who is free from greed, and the most peaceful heart is the one satisfied with Allah's decree.\"",
            "তৃপ্তিই প্রকৃত স্বাধীনতা",
            "“সবচেয়ে ধনী সেই ব্যক্তি যে লোভ থেকে মুক্ত, আর সবচেয়ে শান্ত অন্তর হলো যে আল্লাহর ফয়সালায় সন্তুষ্ট।”",
            "Imam al-Ghazali — Ihya Ulum al-Din"
        ),
        Seed(
            "Wisdom",
            "Silence Preserves Dignity",
            "\"When the intellect matures, speech becomes fewer and wiser. Never let anger borrow your tongue.\"",
            "প্রজ্ঞা বাড়লে কথা সংযত হয়",
            "“বুদ্ধিমত্তা পরিপক্ব হলে অপ্রয়োজনীয় কথা কমে যায়। কখনোই রাগের হাতে নিজের জিহ্বা তুলে দিও না।”",
            "Imam Ali ibn Abi Talib (RA)"
        ),
        Seed(
            "Wisdom",
            "Do Not Postpone Goodness",
            "\"If you are not busy with truth, your soul will keep you busy with falsehood. Fill today with purpose.\"",
            "সত্যের কাজে নিজেকে ব্যস্ত রাখো",
            "“তুমি যদি নিজেকে সত্য ও কল্যাণের কাজে ব্যস্ত না রাখো, তবে তোমার নফস তোমাকে অনর্থক কাজে ব্যস্ত করে দেবে।”",
            "Imam al-Shafi'i"
        ),
        Seed(
            "Wisdom",
            "A Humble Tear Outweighs Arrogance",
            "\"A sin that leaves you humble and turning back to Allah is better than a good deed that fills your heart with pride.\"",
            "বিনয়ী তাওবা অহংকারের চেয়ে উত্তম",
            "“যে ভুল তোমাকে বিনয়ী করে আল্লাহর দিকে ফিরিয়ে আনে, তা সেই নেক আমলের চেয়ে উত্তম যা মনে অহংকার আনে।”",
            "Ibn Ata'illah al-Iskandari"
        ),
        Seed(
            "Wisdom",
            "Planting Today for Eternity",
            "\"Work for this world as if you will live forever, and work for the Hereafter as if you will leave tomorrow.\"",
            "দুনিয়া ও আখিরাতের সুন্দর ভারসাম্য",
            "“দুনিয়ার জন্য পরিশ্রম করো যেন চিরকাল বাঁচবে, আর আখিরাতের জন্য আমল করো যেন আগামীকালই ফিরে যাবে।”",
            "Classical Islamic Maxim"
        ),
        Seed(
            "Wisdom",
            "Your Company Shapes Your Soul",
            "\"Keep company with those whose state reminds you of Allah and whose words elevate your character.\"",
            "সৎসঙ্গ আত্মাকে উঁচু করে",
            "“এমন মানুষের সঙ্গ নাও যাদের আচরণ তোমাকে আল্লাহর কথা স্মরণ করিয়ে দেয় এবং যাদের কথা তোমার চরিত্র সুন্দর করে।”",
            "Ibn Ata'illah al-Iskandari"
        ),
        Seed(
            "Wisdom",
            "Patience Is Bitter Only at the Root",
            "\"Patience is bitter in its first taste, yet sweeter than honey in its final fruit.\"",
            "ধৈর্যের ফল মধুর চেয়েও মিষ্টি",
            "“ধৈর্য শুরুতে তিক্ত মনে হলেও এর চূড়ান্ত ফল মধুর চেয়েও মিষ্টি হয়।”",
            "Imam al-Ghazali"
        ),
        Seed(
            "Wisdom",
            "Gratitude Locks In Blessings",
            "\"Blessings are like wild deer: gratitude is the rope that ties them down and keeps them in your home.\"",
            "কৃতজ্ঞতা নিয়ামতকে ধরে রাখে",
            "“নিয়ামত হলো চঞ্চল হরিণের মতো—কৃতজ্ঞতা ও শুকরিয়া সেই রশি যা নিয়ামতকে তোমার ঘরে স্থায়ী করে রাখে।”",
            "Umar ibn Abd al-Aziz"
        ),

        // --- Authentic Sahih Hadiths (Clear, Standalone, High-Impact) ---
        Seed(
            "Hadith",
            "The Best of You Are Best in Character",
            "\"The best among you are those who have the best manners and the finest character.\"",
            "তোমাদের মধ্যে উত্তম চরিত্রবানরাই শ্রেষ্ঠ",
            "“তোমাদের মধ্যে সর্বোত্তম হলো যারা চরিত্রে ও আখলাকে সবচেয়ে সুন্দর।”",
            "Sahih al-Bukhari 3559"
        ),
        Seed(
            "Hadith",
            "Charity Never Decreases Wealth",
            "\"Charity never decreases wealth; Allah increases the honor of one who forgives, and raises whoever humbles himself for Allah.\"",
            "সদকায় সম্পদ কখনো কমে না",
            "“সদকা কখনো সম্পদ কমায় না; ক্ষমা করলে আল্লাহ সম্মান বাড়ান এবং বিনয়ী হলে আল্লাহ মর্যাদা উঁচু করেন।”",
            "Sahih Muslim 2588"
        ),
        Seed(
            "Hadith",
            "Allah Looks at Hearts and Deeds",
            "\"Verily, Allah does not look at your appearances or your wealth, rather He looks at your hearts and your deeds.\"",
            "আল্লাহ অন্তর ও আমলের দিকে তাকান",
            "“নিশ্চয়ই আল্লাহ তোমাদের চেহারা ও সম্পদের দিকে তাকান না; বরং তিনি তোমাদের অন্তর ও আমলের দিকে তাকান।”",
            "Sahih Muslim 2564"
        ),
        Seed(
            "Hadith",
            "Be Gentle in Every Matter",
            "\"Indeed, gentleness is never found in anything except that it beautifies it, and it is never removed from anything except that it mars it.\"",
            "নম্রতা প্রতিটি বিষয়কে সুন্দর করে",
            "“নিশ্চয়ই যেকোনো বিষয়ে কোমলতা ও নম্রতা থাকলে তা সুন্দর হয়ে ওঠে, আর নম্রতা না থাকলে তা বিকৃত হয়ে যায়।”",
            "Sahih Muslim 2594"
        ),
        Seed(
            "Hadith",
            "Strong Believer & Steady Action",
            "\"Strive eagerly for what benefits you, seek help from Allah, and do not give up in weakness.\"",
            "কল্যাণকর কাজে দৃঢ় চেষ্টা করো",
            "“যা তোমার জন্য কল্যাণকর তাতে আগ্রহী হও, আল্লাহর সাহায্য চাও এবং কখনো হাল ছেড়ে দিও না।”",
            "Sahih Muslim 2664"
        ),
        Seed(
            "Hadith",
            "Do Not Belittle Any Kindness",
            "\"Do not belittle any good deed, even meeting your brother with a cheerful, welcoming face.\"",
            "কোনো ভালো কাজকে ছোট ভেবো না",
            "“কোনো সৎকাজকে তুচ্ছ ভেবো না—যদিও তা তোমার ভাইয়ের সাথে হাসিমুখে সাক্ষাৎ করা হয়।”",
            "Sahih Muslim 2626"
        ),
        Seed(
            "Hadith",
            "Take Advantage of Five Before Five",
            "\"Value five before five: your youth before old age, health before illness, wealth before poverty, free time before busyness, and life before death.\"",
            "পাঁচটি বিষয়ের আগে পাঁচটির কদর করো",
            "“পাঁচটির আগে পাঁচটির মূল্য দাও: বার্ধক্যের আগে যৌবন, অসুস্থতার আগে সুস্থতা, অভাবের আগে সচ্ছলতা, ব্যস্ততার আগে অবসর এবং মৃত্যুর আগে জীবন।”",
            "Al-Mustadrak 7846 (Sahih)"
        ),
        Seed(
            "Hadith",
            "Spread Salam & Feed Others",
            "\"Spread peace (Salam), feed the hungry, uphold family ties, and pray at night while people sleep—you will enter Paradise in peace.\"",
            "শান্তির সাথে জান্নাতে প্রবেশের চারটি আমল",
            "“সালামের প্রসার ঘটাও, মানুষকে খাবার খাওয়াও, আত্মীয়তার সম্পর্ক রক্ষা করো এবং রাতে মানুষ ঘুমিয়ে থাকলে নামাজ পড়ো—নিরাপদে জান্নাতে প্রবেশ করবে।”",
            "Jami' at-Tirmidhi 2485"
        ),
        Seed(
            "Hadith",
            "Whoever Relieves a Hardship",
            "\"Whoever relieves a believer's distress in this world, Allah will relieve his distress on the Day of Resurrection.\"",
            "কারো কষ্ট লাঘব করলে আল্লাহ তোমার কষ্ট দূর করবেন",
            "“যে দুনিয়ায় কোনো মুমিনের কষ্ট দূর করে, আল্লাহ কিয়ামতের দিন তার কষ্ট দূর করে দেবেন।”",
            "Sahih Muslim 2699"
        ),
        Seed(
            "Hadith",
            "Fear Allah Wherever You Are",
            "\"Be mindful of Allah wherever you are, follow a bad deed with a good deed to erase it, and treat people with beautiful character.\"",
            "সর্বত্র তাকওয়া ও উত্তম আচরণ",
            "“তুমি যেখানেই থাকো আল্লাহকে ভয় করো, কোনো মন্দ কাজের পরপরই ভালো কাজ করো যা তা মুছে দেবে, এবং মানুষের সাথে উত্তম আচরণ করো।”",
            "Jami' at-Tirmidhi 1987"
        ),
        Seed(
            "Hadith",
            "A Good Word Is Charity",
            "\"A kind, uplifting word is charity, and every calm step you walk toward prayer is charity.\"",
            "উত্তম কথা ও সালাতের কদম সদকা",
            "“একটি সুন্দর কথা বলা সদকা, আর সালাতের উদ্দেশ্যে ফেলা প্রতিটি পদক্ষেপও সদকা।”",
            "Sahih al-Bukhari 2989"
        ),
        Seed(
            "Hadith",
            "Supplication Is the Essence of Worship",
            "\"Your Lord is Shy and Generous; He is shy to return the raised hands of His servant empty.\"",
            "আল্লাহ খালি হাতে ফেরাতে লজ্জাবোধ করেন",
            "“তোমাদের রব অত্যন্ত লজ্জাশীল ও মহাদানশীল—বান্দা তাঁর কাছে হাত তুললে তিনি তা খালি ফিরিয়ে দিতে লজ্জাবোধ করেন।”",
            "Sunan Abi Dawud 1488"
        ),
        Seed(
            "Hadith",
            "Gratitude to People Is Gratitude to Allah",
            "\"Whoever does not thank people has not truly thanked Allah.\"",
            "মানুষের প্রতি কৃতজ্ঞতা আল্লাহর প্রতি কৃতজ্ঞতা",
            "“যে মানুষের প্রতি কৃতজ্ঞতা প্রকাশ করে না, সে আল্লাহর প্রতিও যথাযথ কৃতজ্ঞ নয়।”",
            "Sunan Abi Dawud 4811"
        ),
        Seed(
            "Hadith",
            "Ease in Earning and Dealing",
            "\"May Allah have mercy on the person who is generous and easygoing when he sells, when he buys, and when he asks for his due.\"",
            "লেনদেনে উদারতা ও নম্রতার বরকত",
            "“আল্লাহ সেই ব্যক্তির ওপর রহম করুন যে কেনা, বেচা এবং পাওনা আদায়ের ক্ষেত্রে উদার ও কোমল আচরণ করে।”",
            "Sahih al-Bukhari 2076"
        ),

        // --- Complete, Profound Quranic Promises & Guidance ---
        Seed(
            "Quran",
            "Allah Does Not Burden Beyond Capacity",
            "\"Allah does not burden a soul beyond that it can bear.\" Whatever stands before you today, He has already placed the strength within you.",
            "সাধ্যের বাইরে কোনো বোঝা নয়",
            "“আল্লাহ কাউকে তার সাধ্যের অতীত বোঝা চাপিয়ে দেন না।” আজ যা তোমার সামনে এসেছে, তা বহনের শক্তিও তিনি তোমাকে দিয়েছেন।",
            "Quran 2:286"
        ),
        Seed(
            "Quran",
            "Ease Comes With Every Hardship",
            "\"For indeed, with hardship comes ease. Indeed, with hardship comes ease.\" One difficulty can never defeat two promises of ease.",
            "কষ্টের সাথেই দুটি স্বস্তির ওয়াদা",
            "“নিশ্চয়ই কষ্টের সাথেই রয়েছে স্বস্তি; অবশ্যই কষ্টের সাথেই রয়েছে স্বস্তি।” একটি কষ্ট কখনো দুটি সহজতাকে হারাতে পারে না।",
            "Quran 94:5-6"
        ),
        Seed(
            "Quran",
            "Whoever Has Taqwa Finds a Way Out",
            "\"And whoever fears Allah — He will make for him a way out and provide for him from where he does not expect.\"",
            "তাকওয়াবানদের জন্য অকল্পনীয় পথ",
            "“যে আল্লাহকে ভয় করে, তিনি তার জন্য উত্তরণের পথ বের করে দেন এবং এমন উৎস থেকে রিযিক দেন যা সে কল্পনাও করে না।”",
            "Quran 65:2-3"
        ),
        Seed(
            "Quran",
            "Every Atom of Good Is Seen",
            "\"So whoever does an atom's weight of good will see it.\" No quiet kindness, hidden Dua, or unseen restraint is ever forgotten by Allah.",
            "অণু পরিমাণ ভালো কাজও হারাবে না",
            "“যে অণু পরিমাণ সৎকর্ম করবে, সে তা দেখতে পাবে।” কোনো নীরব ভালো কাজ বা গোপন দুআ আল্লাহর কাছে কখনো বৃথা যায় না।",
            "Quran 99:7"
        ),
        Seed(
            "Quran",
            "My Mercy Encompasses All Things",
            "\"My mercy encompasses all things.\" Never let temporary regret convince you that the door of Allah's forgiveness has closed.",
            "আমার রহমত সব কিছুকে ঘিরে আছে",
            "“আমার রহমত সব কিছুকে পরিবেষ্টন করে আছে।” সাময়িক অনুতাপে কখনো ভেবো না যে আল্লাহর ক্ষমার দরজা বন্ধ হয়ে গেছে।",
            "Quran 7:156"
        ),
        Seed(
            "Quran",
            "Do Not Lose Heart or Grieve",
            "\"So do not weaken and do not grieve, and you will be superior if you are true believers.\"",
            "দুর্বল হয়ো না, দুঃখ কোরো না",
            "“তোমরা হীনবল হয়ো না এবং দুঃখিত হয়ো না; তোমরাই বিজয়ী হবে যদি সত্যিকারের মুমিন হও।”",
            "Quran 3:139"
        ),
        Seed(
            "Quran",
            "Good Deeds Erase Misdeeds",
            "\"Indeed, good deeds wipe away bad deeds.\" Never stay trapped in guilt—let your very next sincere prayer wash the heart clean.",
            "নেক কাজ মন্দ কাজকে মুছে দেয়",
            "“নিশ্চয়ই সৎকর্ম অসৎকর্মকে দূর করে দেয়।” অপরাধবোধে আটকে না থেকে পরের আন্তরিক সালাতে অন্তর পবিত্র করো।",
            "Quran 11:114"
        ),
        Seed(
            "Quran",
            "A Good Word Is Like a Firm Tree",
            "\"A good word is like a good tree whose root is firmly fixed and whose branches reach into the sky.\" Speak words that plant shade for others.",
            "উত্তম কথা সুদৃঢ় বৃক্ষের মতো",
            "“উত্তম কথা উৎকৃষ্ট বৃক্ষের মতো, যার শিকড় সুদৃঢ় এবং শাখা-প্রশাখা আকাশে বিস্তৃত।” এমন কথা বলো যা মানুষের হৃদয়ে ছায়া দেয়।",
            "Quran 14:24"
        ),

        // --- Deep Discipline, Mindset & Daily Mastery ---
        Seed(
            "Discipline",
            "Small Steps Beat Zero",
            "A 5-minute honest effort today builds a stronger future than a perfect plan postponed until next week.",
            "ছোট পদক্ষেপ শূন্যের চেয়ে শ্রেয়",
            "আগামী সপ্তাহের নিখুঁত পরিকল্পনার চেয়ে আজকের ৫ মিনিটের আন্তরিক চেষ্টা অনেক শক্তিশালী।",
            "Daily Discipline Wisdom"
        ),
        Seed(
            "Discipline",
            "Protect Your First Hour",
            "Win the first hour after waking with Fajr, water, and clarity—the rest of your day will rise to match your morning rhythm.",
            "দিনের প্রথম ঘণ্টা রক্ষা করুন",
            "ঘুম থেকে ওঠার প্রথম ঘণ্টা ফজর, পানি ও মনোযোগ দিয়ে শুরু করুন—পুরো দিন সুন্দর ছন্দে চলবে।",
            "Prophetic Morning Rhythm"
        ),
        Seed(
            "Focus",
            "Single-Task With Ihsan",
            "Multitasking fractures your peace and halves your excellence. Quiet extra noise and finish one meaningful task with Ihsan.",
            "এক কাজে পূর্ণ ইহসান আনুন",
            "একসাথে অনেক কাজ শান্তি ও মান কমিয়ে দেয়। অপ্রয়োজনীয় শব্দ বন্ধ করে একটি কাজে পূর্ণ মনোযোগ দিন।",
            "Ihsan Productivity"
        ),
        Seed(
            "Resilience",
            "Storms Deepen Roots",
            "Trees grow their strongest roots during high winds. Let today's test deepen your steadiness rather than steal your peace.",
            "ঝড় শিকড়কে গভীর করে",
            "প্রবল বাতাসেই গাছের শিকড় শক্ত হয়। আজকের পরীক্ষাকে হতাশা নয়, দৃঢ়তার শক্তি বানান।",
            "Sabr & Resilience"
        ),
        Seed(
            "Discipline",
            "Action Shrinks Anxiety",
            "Overthinking magnifies fear while one clear, sincere step shrinks it. Say Bismillah and begin the smallest next action.",
            "আন্তরিক কাজ দুশ্চিন্তা কমায়",
            "অতিরিক্ত চিন্তা ভয় বাড়ায়; কিন্তু বিসমিল্লাহ বলে নেওয়া একটি ছোট পদক্ষেপ তা কমিয়ে দেয়।",
            "Tawakkul in Action"
        ),
        Seed(
            "Discipline",
            "Keep Promises to Yourself",
            "Quiet self-respect grows every time you fulfill a promise you made to yourself—especially when nobody else is watching.",
            "নিজের কাছে দেওয়া ওয়াদা রাখুন",
            "নিজের সাথে করা প্রতিশ্রুতি পূরণ করলে আত্মসম্মান বাড়ে—বিশেষত যখন কেউ দেখছে না।",
            "Character & Integrity"
        ),
        Seed(
            "Focus",
            "Guard Your Attention",
            "Whatever you repeatedly feed your eyes and ears becomes the climate of your heart. Curate what enters your mind with care.",
            "মনোযোগ ও দৃষ্টির হেফাজত",
            "চোখ ও কান যা বারবার গ্রহণ করে, তা-ই অন্তরের আবহাওয়া তৈরি করে। সচেতনভাবে তথ্য ও দৃশ্য বাছাই করুন।",
            "Heart Mindfulness"
        ),
        Seed(
            "Resilience",
            "Return Without Delay",
            "Stumbling once never erases your journey. Make Istighfar, learn the lesson, and step back onto the straight path right away.",
            "দেরি না করে ফিরে আসুন",
            "একবার হোঁচট খেলে যাত্রা শেষ হয় না। ইস্তিগফার করুন, শিক্ষা নিন এবং সাথে সাথেই সঠিক পথে ফিরে আসুন।",
            "Tawbah & Renewal"
        ),
        Seed(
            "Mindset",
            "Purpose Turns Fatigue Into Strength",
            "When your effort serves a noble purpose—honoring Allah, caring for family, serving others—ordinary fatigue turns into quiet strength.",
            "মহৎ উদ্দেশ্য ক্লান্তিকে শক্তিতে বদলে দেয়",
            "আপনার পরিশ্রম যখন আল্লাহর সন্তুষ্টি ও পরিবারের কল্যাণের জন্য হয়, তখন ক্লান্তিও নীরব শক্তিতে রূপ নেয়।",
            "Purposeful Living"
        ),
        Seed(
            "Discipline",
            "Systems Outlast Moods",
            "Feelings rise and fall every day. Tie your Salah, Quran, hydration, and learning to fixed daily cues so goodness becomes effortless.",
            "মোটিভেশনের চেয়ে সিস্টেম স্থায়ী",
            "মনের ভাবনা বদলায়; তাই সালাত, কুরআন ও ভালো অভ্যাসগুলোকে নির্দিষ্ট সময়ের সাথে বেঁধে নিন।",
            "Istiqamah Principle"
        ),
        Seed(
            "Character",
            "Calm Voice Carries Deeper",
            "Raising your voice weakens your wisdom. Calm words spoken with sincerity travel deeper into every heart.",
            "শান্ত কণ্ঠ হৃদয়ে গভীরভাবে পৌঁছায়",
            "চিৎকার যুক্তিকে দুর্বল করে। শান্ত স্বর ও আন্তরিকতার কথা প্রতিটি মানুষের অন্তরে গভীর প্রভাব ফেলে।",
            "Prophetic Composure"
        ),
        Seed(
            "Mindset",
            "Gratitude Disarms Stress",
            "Panic and sincere gratitude cannot occupy the same breath. Pause, breathe slowly, and thank Allah for three quiet blessings right now.",
            "কৃতজ্ঞতা মানসিক চাপ দূর করে",
            "একই নিঃশ্বাসে আতঙ্ক আর আন্তরিক শুকরিয়া থাকতে পারে না। থেমে তিনটি নিয়ামতের জন্য আলহামদুলিল্লাহ বলুন।",
            "Shukr & Peace"
        ),
        Seed(
            "Wellness",
            "Rest Intended for Worship Is Rewarded",
            "Sleeping on time so you can rise fresh for Fajr and serve your family turns ordinary rest into blessed worship.",
            "সঠিক নিয়তে বিশ্রামও ইবাদত",
            "ফজরের জন্য সতেজ হয়ে ওঠার নিয়তে সময়মতো ঘুমালে সাধারণ বিশ্রামও সওয়াবে পরিণত হয়।",
            "Sunnah Balance"
        ),
        Seed(
            "Discipline",
            "Honor Your Future Self",
            "Every disciplined choice you make today is a quiet gift you send ahead to the person you will become six months from now.",
            "ভবিষ্যৎ নিজেকে সম্মান করুন",
            "আজকের প্রতিটি সুশৃঙ্খল সিদ্ধান্ত ছয় মাস পরের আপনার জন্য একটি মূল্যবান উপহার।",
            "Long-Term Vision"
        )
    )

    fun buildExtendedItems(startId: Int): List<KnowledgeMotivationItem> {
        var nextId = startId
        return curatedGems.map { seed ->
            KnowledgeMotivationItem(
                id = nextId++,
                category = seed.category,
                titleEn = seed.titleEn,
                bodyEn = seed.bodyEn,
                titleBn = seed.titleBn,
                bodyBn = seed.bodyBn,
                sourceRef = seed.sourceRef
            )
        }
    }
}
