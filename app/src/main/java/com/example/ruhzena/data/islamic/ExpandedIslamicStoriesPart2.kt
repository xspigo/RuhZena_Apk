package com.example.ruhzena.data.islamic

/**
 * Additional complete, richly detailed chronological Islamic stories (bilingual EN + BN)
 * grounded strictly in the Noble Quran, Sahih al-Bukhari, Sahih Muslim, and classical Tafsir.
 */
internal object ExpandedIslamicStoriesPart2 {

    val additionalStories: List<NarratedIslamicStory> = listOf(
        NarratedIslamicStory(
            id = "story_16_hud_salih_arabia",
            categoryEn = "Ancient Arabian Prophets",
            categoryBn = "প্রাচীন আরবের নবীগণ",
            titleEn = "Prophets Hud & Salih (AS) — Fall of 'Ad & The Miracle of Thamud",
            titleBn = "নবী হুদ ও সালেহ (আ.) — আদ জাতির পতন ও সামূদ জাতির অলৌকিক উষ্ট্রী",
            arabicName = "هود وصالح عليهما السلام",
            arabicNameTransliteration = "Hud wa Salih Alayhimas Salam",
            eraOrder = 16,
            eraLabelEn = "Era 16 • Warnings to Arrogant Civilizations",
            eraLabelBn = "অধ্যায় ১৬ • অহংকারী সভ্যতার সতর্কবার্তা",
            estimatedReadMinutes = 7,
            storyEn = """
                After the flood of Prophet Nuh (AS), two mighty Arabian civilizations rose in succession—first the towering people of 'Ad in the winding sand dunes of Al-Ahqaf (Southern Arabia), and generations later the mountain-carving people of Thamud in Al-Hijr (Northwestern Arabia). Both enjoyed immense wealth, fertile springs, and architectural brilliance that astonished neighboring peoples, yet both grew intoxicated by arrogance and fell into idolatry.

                To 'Ad, Allah sent their own noble brother, Prophet Hud (AS). Instead of thanking Allah for their extraordinary stature and pillared cities, 'Ad boasted that nobody on earth could match their might and ruthlessly oppressed weaker communities. Hud stood virtually alone before their chiefs, asking no payment and reminding them that seeking Allah's forgiveness (Istighfar) brings rain and true strength. When their elites threatened him and mocked his warning, Hud declared total reliance on Allah—the Lord who controls every creature. Severe drought struck, followed by a huge dark cloud drifting over their valleys. Rejoicing that rain had arrived, they heard Hud's solemn warning that it carried Allah's punishment: a fierce, freezing hurricane raged for seven continuous nights and eight days, shattering their fortresses while Allah rescued Hud and the believers safely.

                Generations later, Thamud inherited prosperity and carved palatial homes straight into towering sandstone mountains. Before prophethood, they deeply respected Prophet Salih (AS) as a man of wisdom; once he called them to worship Allah alone, proud elites turned sharply hostile and demanded a tangible miracle. Allah brought forth a wondrous She-Camel (Naqatullah) as a living test: she drank from the valley's water on alternate days while Thamud took water on the other days, and they were warned never to harm her. Defying the clear sign, nine corrupt conspirators plotted to murder Salih by night, and the most reckless wrongdoer hamstrung and slaughtered the She-Camel. Salih announced a final three-day window for repentance. When they persisted in mockery, Allah delivered Salih and the believers, while a thunderous blast (Sayhah) and tremor silenced Thamud inside their carved stone homes—preserving their ruins as a lasting warning against pride.
            """.trimIndent(),
            storyBn = """
                নবী নূহ (আ.)-এর মহাপ্লাবনের পর আরব ভূখণ্ডে পরপর দুটি শক্তিশালী সভ্যতার উত্থান ঘটে—প্রথমে দক্ষিণ আরবের আহকাফ অঞ্চলে মহাপরাক্রমশালী 'আদ' জাতি, এবং কয়েক প্রজন্ম পর উত্তর-পশ্চিম আরবের হিজর অঞ্চলে পাহাড় খোদাইকারী 'সামূদ' জাতি। উভয় জাতিকে আল্লাহ বিশাল সমৃদ্ধি, উদ্যান ও স্থাপত্যশিল্পে দক্ষতা দিয়েছিলেন, কিন্তু তারা অহংকার ও মূর্তিপূজায় নিমজ্জিত হয়ে পড়ে।

                আদ জাতির কাছে আল্লাহ তাদেরই ভাই নবী হুদ (আ.)-কে প্রেরণ করেন। তারা নিজেদের শারীরিক শক্তি ও সুউচ্চ প্রাসাদ নিয়ে দম্ভ করে বলত—আমাদের চেয়ে শক্তিশালী আর কে আছে? হুদ (আ.) কোনো পারিশ্রমিক না চেয়ে তাদের এক আল্লাহর ইবাদত ও ইস্তিগফারের দিকে ডাকলেন। অহংকারী নেতারা তাঁকে উপহাস ও হুমকি দিলে তিনি সম্পূর্ণ তাওয়াক্কুলের সাথে সত্যে অটল থাকলেন। অতঃপর খরার পর কালো মেঘ দেখে তারা বৃষ্টির আনন্দে মেতে উঠলে হুদ (আ.) সতর্ক করেন যে এটি আজাবের মেঘ। টানা সাত রাত আট দিন প্রবল শীতল ঝঞ্ঝাবায়ু তাদের সমস্ত অহংকার চূর্ণ করে দিল, আর আল্লাহ হুদ (আ.) ও মুমিনদের নিরাপদে রক্ষা করলেন।

                পরবর্তীতে সামূদ জাতি পাহাড় কেটে সুরম্য প্রাসাদ গড়ে তুলল। আল্লাহ তাদের কাছে প্রজ্ঞাবান নবী সালেহ (আ.)-কে পাঠালেন। তাদের দাবির প্রেক্ষিতে আল্লাহ স্পষ্ট মুজিযা হিসেবে এক অলৌকিক উষ্ট্রী (নাকাতুল্লাহ) প্রেরণ করলেন এবং পালাক্রমে পানি পানের নিয়ম বেঁধে দিয়ে তাকে কষ্ট দিতে নিষেধ করলেন। কিন্তু নয়জন চক্রান্তকারী ও এক হতভাগা পাপী সেই উষ্ট্রীকে হত্যা করল। তিন দিনের অবকাশ দেওয়ার পরও তাওবা না করায় আল্লাহ সালেহ (আ.) ও মুমিনদের উদ্ধার করলেন এবং প্রচণ্ড গর্জন ও ভূমিকম্পে অবাধ্য সামূদ জাতি ধ্বংস হলো।
            """.trimIndent(),
            explanationEn = """
                Scholarly Explanation & Tafsir Insights:
                1. Istighfar Brings Strength & Barakah: Prophet Hud (AS) taught a timeless Quranic law (11:52): asking Allah's forgiveness regularly increases both spiritual and material strength rather than weakening a person.
                2. Miracles Do Not Force Arrogant Hearts: Thamud saw an unmistakable miracle right before their eyes and still killed the She-Camel—proving that sincere guidance requires humility, not merely spectacular signs.
                3. Humility When Passing Ruins: Passing Thamud's ruins at Al-Hijr on the road to Tabuk, Prophet Muhammad ﷺ instructed his Companions not to linger casually in places of past punishment, but to pass with humility and awe of Allah (Sahih al-Bukhari 3380).
            """.trimIndent(),
            explanationBn = """
                তাফসীর ও প্রামাণ্য ব্যাখ্যা:
                ১. ইস্তিগফার শক্তি ও বরকত বাড়ায়: সূরা হুদ (১১:৫২)-এ নবী হুদ (আ.) জানিয়েছেন, আল্লাহর কাছে ক্ষমা প্রার্থনা করলে তিনি আকাশ থেকে বৃষ্টি বর্ষণ করেন এবং বান্দার শক্তি আরও বাড়িয়ে দেন।
                ২. অহংকারী হৃদয় মুজিযা দেখেও মানে না: চোখের সামনে অলৌকিক উষ্ট্রী দেখেও সামূদ জাতি অবাধ্যতায় লিপ্ত হয়েছিল—যা প্রমাণ করে, হেদায়েতের জন্য বিনয় অপরিহার্য।
                ৩. ধ্বংসস্তূপ থেকে শিক্ষা: তাবুক সফরে হিজর অতিক্রমকালে নবীজি ﷺ সাহাবীদের আল্লাহর ভয়ে বিনীত হয়ে দ্রুত স্থানটি অতিক্রম করতে বলেছিলেন (সহীহ বুখারী ৩৩৮০)।
            """.trimIndent(),
            keyVerseOrHadithEn = "Ask forgiveness of your Lord and turn to Him in repentance; He will shower abundant rain and add strength to your strength. — Surah Hud 11:52",
            keyVerseOrHadithBn = "তোমাদের রবের কাছে ক্ষমা প্রার্থনা করো এবং তাঁর দিকে ফিরে এসো; তিনি প্রচুর বৃষ্টি বর্ষণ করবেন এবং তোমাদের শক্তি আরও বাড়িয়ে দেবেন। — সূরা হুদ ১১:৫২",
            lessonEn = "Prosperity, intelligence, and towering architecture never protect an arrogant heart—anchor every achievement in gratitude, mercy, and Istighfar.",
            lessonBn = "সম্পদ ও স্থাপত্যের চাকচিক্য কখনো অহংকারী জাতিকে রক্ষা করতে পারে না—সকল সাফল্যের মাঝে বিনয়, শুকরিয়া ও ইস্তিগফার বজায় রাখুন।",
            sourceRef = "Quran 11:50–68 • 46:21–26 • Sahih al-Bukhari 3380",
            sourceUrl = "https://quran.com/11/52"
        ),
        NarratedIslamicStory(
            id = "story_17_shuayb_justice",
            categoryEn = "Prophets & Ethics",
            categoryBn = "নবীদের আদর্শ ও নৈতিকতা",
            titleEn = "Prophet Shu'ayb (AS) — Connecting Salah to Honest Commerce",
            titleBn = "নবী শুআইব (আ.) — নামাজ ও সৎ ব্যবসার অবিচ্ছেদ্য বন্ধন",
            arabicName = "شعيب عليه السلام • خطيب الأنبياء",
            arabicNameTransliteration = "Shu'ayb Alayhis Salam • Khatib al-Anbiya",
            eraOrder = 17,
            eraLabelEn = "Era 17 • Madyan & Economic Integrity",
            eraLabelBn = "অধ্যায় ১৭ • মাদইয়ান ও অর্থনৈতিক ন্যায়বিচার",
            estimatedReadMinutes = 6,
            storyEn = """
                At the bustling trade crossroads of Madyan near the Gulf of Aqaba, merchants grew rich by combining idol worship with systematic marketplace cheating: using tampered scales to shortchange buyers, demanding full measure when buying for themselves, and intimidating travelers along caravan roads. To awaken their consciences, Allah sent their eloquent brother, Prophet Shu'ayb (AS)—honored across classical scholarship as the Orator of the Prophets for the beauty and clarity of his counsel.

                Shu'ayb called Madyan to worship Allah alone and immediately tied faith to daily economic justice: give full measure and honest weight, never deprive people of what rightfully belongs to them, and recognize that modest lawful earnings blessed by Allah are far better than dishonest fortunes. Shocked that religion dared touch their business profits, the wealthy chiefs mocked him sarcastically—asking whether his prayers really ordered them to stop doing whatever they pleased with their own money!

                Without anger or pride, Shu'ayb answered with timeless nobility: he never secretly violated what he forbade others, his sole aim was sincere reform as far as his ability allowed, and every bit of success rested solely with Allah. He reminded them tenderly of the fate of Nuh, Hud, Salih, and nearby Lut, inviting them to turn back to their Merciful, Loving Lord (Rahimun Wadud). When the elites threatened to stone him or expel all believers from the town, Allah rescued Shu'ayb and his faithful followers while scorching heat drove the unrepentant wrongdoers beneath a looming canopy cloud that brought divine fire and a mighty tremor, silencing their dishonest markets overnight.
            """.trimIndent(),
            storyBn = """
                আকাবা উপসাগরের নিকটে ব্যস্ত বাণিজ্যকেন্দ্র মাদইয়ানের অধিবাসীরা মূর্তিপূজার পাশাপাশি ওজনে কম দেওয়া, ক্রেতাদের ঠকানো এবং পথিকদের ওপর জুলুম করার মতো চরম অর্থনৈতিক দুর্নীতিতে লিপ্ত ছিল। তাদের সংশোধনের জন্য আল্লাহ তাদেরই ভাই বাগ্মী নবী শুআইব (আ.)-কে প্রেরণ করেন, যাঁকে আলেমগণ 'খতিবুল আম্বিয়া' বা নবীদের শ্রেষ্ঠ বক্তা হিসেবে আখ্যায়িত করেন।

                শুআইব (আ.) তাওহীদের পাশাপাশি স্পষ্টভাবে সৎ ব্যবসার আহ্বান জানালেন—পরিমাপ ও ওজনে পূর্ণ ন্যায়বিচার করো, মানুষের প্রাপ্য কম দিও না এবং মনে রেখো আল্লাহর হালাল সামান্য উপার্জন হারাম বিপুল সম্পদের চেয়ে অনেক উত্তম। ধনী নেতারা বিদ্রূপ করে বলল: “হে শুআইব, তোমার নামাজ কি তোমাকে শেখায় যে আমরা আমাদের সম্পদ নিয়ে ইচ্ছেমতো ব্যবসা করতে পারব না?”

                রাগান্বিত না হয়ে শুআইব (আ.) অসাধারণ বিনয়ে বললেন: “আমি তোমাদের যা নিষেধ করি, গোপনে তা নিজে করি না; আমি সাধ্যমতো কেবল সংশোধনই চাই, আর আমার তাওফিক কেবল আল্লাহর পক্ষ থেকেই।” তিনি তাদের পরম দয়ালু ও ভালোবাসাময় (রাহীমুন ওয়াদূদ) রবের কাছে ক্ষমা চাইতে ডাকলেন। তবুও তারা তাঁকে পাথর মেরে ও বিতাড়িত করার হুমকি দিলে আল্লাহ শুআইব (আ.) ও মুমিনদের রক্ষা করলেন, এবং প্রচণ্ড তাপদাহের পর ছায়াদার মেঘের আজাব ও প্রলয়ংকরী গর্জনে অবাধ্য জালিমদের ধ্বংস করলেন।
            """.trimIndent(),
            explanationEn = """
                Scholarly Explanation & Tafsir Insights:
                1. Islam Unites Worship & Marketplace Ethics: Madyan's taunt ("Does your Salah command how we use our wealth?" — 11:87) exposes a mistake still common today: thinking religion stays inside a mosque while business operates without ethics. Authentic Salah transforms every contract, invoice, and interaction.
                2. Barakah Beats Dishonest Profit: "What remains lawful from Allah is better for you" (11:86) teaches that halal income carries peace and blessing, whereas cheating drains contentment.
                3. Practice What You Preach: Shu'ayb's declaration (11:88) sets the gold standard for every teacher, parent, and leader—personal consistency makes advice truly persuasive.
            """.trimIndent(),
            explanationBn = """
                তাফসীর ও প্রামাণ্য ব্যাখ্যা:
                ১. ইবাদত ও লেনদেন অবিচ্ছেদ্য: সূরা হুদ (১১:৮৭) প্রমাণ করে প্রকৃত নামাজ মানুষকে ব্যবসা, চাকরি ও সামাজিক লেনদেনে সৎ হতে শেখায়।
                ২. হালাল উপার্জনেই প্রকৃত বরকত: সামান্য হালাল রিজিক হারাম সম্পদের পাহাড়ের চেয়েও অনেক বেশি প্রশান্তিদায়ক (১১:৮৬)।
                ৩. কথা ও কাজের মিল: নিজে আমল করে তবেই অন্যকে উপদেশ দেওয়া—শুআইব (আ.)-এর এই নীতি (১১:৮৮) প্রতিটি নেতা ও অভিভাবকের জন্য আদর্শ।
            """.trimIndent(),
            keyVerseOrHadithEn = "I only intend reform as much as I am able, and my success comes only through Allah. — Surah Hud 11:88",
            keyVerseOrHadithBn = "আমি আমার সাধ্যমতো কেবল সংশোধনই চাই, আর আমার তাওফিক কেবল আল্লাহর সাহায্যেই। — সূরা হুদ ১১:৮৮",
            lessonEn = "Honesty in business, work, and daily dealings is a direct reflection of your Salah—never trade eternal barakah for a dishonest shortcut.",
            lessonBn = "কর্মক্ষেত্র ও ব্যবসায় সততাই আপনার নামাজের প্রকৃত প্রতিফলন—অসৎ লাভের লোভে কখনো আল্লাহর বরকত হারাবেন না।",
            sourceRef = "Quran 11:84–95 • 7:85–93 • 26:176–191",
            sourceUrl = "https://quran.com/11/88"
        ),
        NarratedIslamicStory(
            id = "story_18_musa_khidr",
            categoryEn = "Quranic Wisdom & Humility",
            categoryBn = "কুরআনী প্রজ্ঞা ও বিনয়",
            titleEn = "Prophet Musa (AS) & Al-Khidr — Seeking Hidden Divine Wisdom",
            titleBn = "নবী মূসা (আ.) ও খিজির (আ.) — জ্ঞানের বিনয় ও অদৃশ্য প্রজ্ঞা",
            arabicName = "موسى والخضر عليهما السلام",
            arabicNameTransliteration = "Musa wal-Khidr Alayhimas Salam",
            eraOrder = 18,
            eraLabelEn = "Era 18 • Surah Al-Kahf • Humility in Knowledge",
            eraLabelBn = "অধ্যায় ১৮ • সূরা কাহফ • জ্ঞানার্জনের বিনয়",
            estimatedReadMinutes = 7,
            storyEn = """
                Once, after delivering a deeply moving sermon to the Children of Israel, Prophet Musa (AS) was asked whether anyone on earth possessed greater knowledge than he. Because Musa did not immediately attribute all absolute knowledge solely to Allah, Allah gently revealed to him that at the junction of the two seas lived a righteous servant—Al-Khidr (AS)—to whom Allah had granted special insight Musa did not possess (Sahih al-Bukhari 122).

                Instantly modeling breathtaking humility, the mighty Prophet Musa set off on a long journey on foot alongside his young attendant Yusha' ibn Nun, vowing to travel for decades if needed until he reached the meeting of the two seas (Surah Al-Kahf 18:60). Carrying a salted fish as their sign, they rested by a coastal rock where the fish miraculously slipped back to life into the waves—pointing them straight to Al-Khidr! Greeting him politely, Musa asked permission to accompany him purely to learn the right guidance Allah had taught him. Al-Khidr cautioned gently that Musa would struggle to stay patient when witnessing events whose hidden wisdom he did not yet grasp, yet Musa promised steadfast obedience.

                Three astonishing tests unfolded. First, after poor ferrymen kindly carried them across the water for free, Al-Khidr pried loose a plank to damage their boat. Alarmed by apparent ingratitude toward kind workers, Musa protested—reminding himself after Al-Khidr's gentle nudge to stay patient. Second, encountering a boy along the road, Al-Khidr took the boy's life by divine command; horrified, Musa objected again and agreed that one more interruption would end their companionship. Third, entering an inhospitable town that refused them even basic hospitality, Al-Khidr spotted a crumbling wall and painstakingly rebuilt it without asking a single coin. Surprised, Musa remarked he could at least have asked for food or wages.

                At their parting, Al-Khidr unlocked the veil of divine mercy behind all three events (18:79–82): first, a ruthless tyrant king ahead was seizing every undamaged boat by force, so a minor repairable flaw actually saved the poor fishermen's livelihood; second, the boy was destined to crush his deeply believing parents with rebellion and disbelief, and Allah intended to replace him with a purer, more compassionate child; third, beneath the crumbling wall lay a buried treasure belonging to two young orphans whose righteous father had passed away—rebuilding it kept their inheritance safe until they reached adulthood. Every event that initially looked painful or puzzling was in reality pure mercy orchestrated by Allah.
            """.trimIndent(),
            storyBn = """
                একবার বনি ইসরাইলের এক হৃদয়স্পর্শী বয়ানের পর এক ব্যক্তি নবী মূসা (আ.)-কে জিজ্ঞাসা করল, পৃথিবীতে তাঁর চেয়ে বড় জ্ঞানী কেউ আছে কি? মূসা (আ.) সাথে সাথে জ্ঞানকে এককভাবে আল্লাহর দিকে সোপর্দ না করায় আল্লাহ তাঁকে জানালেন—দুই সাগরের মিলনস্থলে তাঁর এমন এক নেককার বান্দা (খিজির আ.) আছেন যাঁকে বিশেষ প্রজ্ঞা দেওয়া হয়েছে (সহীহ বুখারী ১২২)।

                তৎক্ষণাৎ অসাধারণ বিনয়ের পরিচয় দিয়ে মহান নবী মূসা (আ.) তাঁর যুবক সঙ্গী ইউশা ইবনে নূনকে নিয়ে দীর্ঘ সফরে বেরিয়ে পড়লেন। নির্ধারিত নিদর্শন অনুযায়ী উপকূলের এক পাথরের কাছে তাঁদের মৃত মাছ জীবিত হয়ে সাগরে চলে গেলে তাঁরা সেখানে খিজির (আ.)-এর সাক্ষাৎ পেলেন। মূসা (আ.) বিনীতভাবে তাঁর কাছ থেকে জ্ঞান শেখার অনুমতি চাইলেন। খিজির (আ.) সতর্ক করলেন যে অদৃশ্য কারণ না জেনে মূসা (আ.) ধৈর্য ধরতে পারবেন না; তবুও মূসা (আ.) ধৈর্যের অঙ্গীকার করলেন।

                সফরে পরপর তিনটি বিস্ময়কর ঘটনা ঘটল: প্রথমত, দরিদ্র মাঝিরা বিনা ভাড়ায় নৌকায় পার করে দেওয়ার পরও খিজির (আ.) নৌকার একটি তক্তা খুলে ছিদ্র করে দিলেন—মূসা (আ.) বিস্মিত হয়ে প্রতিবাদ করলেন। দ্বিতীয়ত, আল্লাহর নির্দেশে এক অবাধ্য বালককে প্রাণহীন দেখে মূসা (আ.) আবারও আপত্তি তুললেন। তৃতীয়ত, এক কৃপণ জনপদে খাবার না পাওয়া সত্ত্বেও খিজির (আ.) একটি ভেঙে পড়া দেয়াল বিনা পারিশ্রমিকে মেরামত করে দিলেন।

                বিদায়বেলায় খিজির (আ.) তিনটি ঘটনার গোপন রহস্য উন্মোচন করলেন (সূরা কাহফ ১৮:৭৯-৮২): প্রথমত, সামনে এক জালিম রাজা প্রতিটি ভালো নৌকা জোর করে দখল করছিল, তাই সামান্য ত্রুটি তৈরি করে দরিদ্র মাঝিদের জীবিকা রক্ষা করা হয়েছে; দ্বিতীয়ত, ঐ বালকটি তার মুমিন পিতামাতাকে অবাধ্যতা ও কুফরিতে জর্জরিত করত, তাই আল্লাহ তাদের আরও পবিত্র ও দয়ালু সন্তান দান করবেন; তৃতীয়ত, সেই দেয়ালের নিচে দুই এতিম শিশুর গুপ্তধন লুকানো ছিল যাদের পিতা ছিলেন অত্যন্ত নেককার—দেয়ালটি সোজা করে তাদের সম্পদ বড় হওয়া পর্যন্ত সুরক্ষিত রাখা হলো।
            """.trimIndent(),
            explanationEn = """
                Scholarly Explanation & Tafsir Insights:
                1. Lifelong Humility in Learning: Even Kalimullah—the Prophet who spoke directly to Allah—walked miles across deserts just to learn a few lessons from another servant. True scholars never stop saying "Allahu A'lam" (Allah knows best).
                2. The Bird Sipping From the Ocean: In Sahih al-Bukhari (122), a sparrow landed on the edge of their boat and dipped its beak once into the ocean; Al-Khidr remarked that his and Musa's combined knowledge compared to Allah's knowledge was less than that single drop compared to the entire sea.
                3. Righteous Parents Protect Future Generations: Notice Allah preserved the orphans' hidden treasure specifically because "their father was a righteous man" (18:82)—your sincere piety today quietly shields your children long after you are gone.
            """.trimIndent(),
            explanationBn = """
                তাফসীর ও প্রামাণ্য ব্যাখ্যা:
                ১. জ্ঞানার্জনের চিরন্তন বিনয়: কালীমুল্লাহ মূসা (আ.) হয়েও শিক্ষা লাভের জন্য দীর্ঘ পথ হেঁটে যাওয়া প্রমাণ করে—প্রকৃত জ্ঞানীরা কখনো অহংকারী হন না।
                ২. সমুদ্রের তুলনায় এক ফোঁটা পানি: সহীহ বুখারী (১২২)-এ বর্ণিত—একটি চড়ুই পাখি সাগর থেকে ঠোঁটে যেটুকু পানি তুলল, আল্লাহর জ্ঞানের তুলনায় সমস্ত সৃষ্টির জ্ঞান তার চেয়েও ক্ষুদ্র।
                ৩. পিতামাতার নেক আমলের বরকত: পিতা নেককার হওয়ার কারণেই আল্লাহ তাঁর এতিম সন্তানদের সম্পদ অলৌকিকভাবে রক্ষা করেছেন (১৮:৮২)।
            """.trimIndent(),
            keyVerseOrHadithEn = "And above every possessor of knowledge is One more knowing. — Surah Yusuf 12:76 • Surah Al-Kahf 18:60–82",
            keyVerseOrHadithBn = "আর প্রত্যেক জ্ঞানীর ওপরে রয়েছেন একজন সর্বজ্ঞানী। — সূরা ইউসুফ ১২:৭৬ • সূরা কাহফ ১৮:৬০-৮২",
            lessonEn = "When life hands you a painful setback you cannot yet understand, trust that Allah's unseen mercy may be shielding you from a far greater harm just ahead.",
            lessonBn = "জীবনের কোনো আপাত ক্ষতিকর ঘটনা বুঝতে না পারলে নিরাশ হবেন না—সম্ভবত এর আড়ালেই আল্লাহ আপনাকে সামনে থাকা বড় বিপদ থেকে রক্ষা করছেন।",
            sourceRef = "Quran 18:60–82 • Sahih al-Bukhari 122",
            sourceUrl = "https://quran.com/18/60"
        ),
        NarratedIslamicStory(
            id = "story_19_ashab_al_kahf",
            categoryEn = "Quranic Stories of Faith",
            categoryBn = "কুরআনের ঈমানী কাহিনী",
            titleEn = "Ashab al-Kahf — The Courageous Youths of the Cave",
            titleBn = "আসহাবে কাহফ — গুহাবাসী ঈমানদার যুবকদের অমর কাহিনী",
            arabicName = "أصحاب الكهف • فتية آمنوا بربهم",
            arabicNameTransliteration = "Ashab al-Kahf • Fityatun Amanu bi-Rabbihim",
            eraOrder = 19,
            eraLabelEn = "Era 19 • Surah Al-Kahf • Courage of Youth",
            eraLabelBn = "অধ্যায় ১৯ • সূরা কাহফ • যুবকদের অটল ঈমান",
            estimatedReadMinutes = 6,
            storyEn = """
                In an ancient city ruled by an oppressive idol-worshipping king who persecuted anyone refusing to bow to false gods, a small group of principled young men quietly discovered the truth of pure monotheism. Unlike older elites comfortable with social conformity, these youths felt an unquenchable yearning for truth. Standing upright together with courageous clarity, they proclaimed that their Lord is the Lord of the heavens and the earth—and they would never invoke any deity besides Him (Surah Al-Kahf 18:13–14).

                When the king learned of their faith and gave them an ultimatum to abandon Tawheed or face execution, the young men refused to trade eternal truth for fleeting safety. Realizing they could no longer worship Allah freely in the city, they left their comfortable homes behind, accompanied only by their loyal watchdog, and took shelter inside a secluded mountain cave. Raising their hands in pure trust, they whispered a timeless prayer: asking Allah to bestow direct mercy from Himself and prepare wise guidance out of their predicament (18:10).

                What happened next defied human imagination: Allah sealed their ears in a peaceful, miraculous sleep that lasted three hundred solar years—three hundred and nine lunar years (18:11, 25)! Throughout three centuries, Allah guarded them with astonishing care: sunlight gently grazed past their cave entrance from right and left without scorching them, He turned their bodies periodically from side to side so their frames stayed completely healthy, and their dog stretched its paws across the threshold as a silent sentry that filled intruders with awe (18:17–18).

                When Allah finally awakened them, they rubbed their eyes thinking they had slept merely a day or part of a day! Feeling hungry, they carefully sent one companion discreetly into the town with silver coins to buy pure, lawful food. To the shopkeepers' sheer amazement, those coins belonged to a tyrannical king dead for three centuries—and the entire city had long since embraced faith in the One God! Their awakening became a living miracle proving Allah's power to resurrect the dead and showing every generation that when youth sacrifice comfort for Allah, Allah protects them in ways beyond imagination.
            """.trimIndent(),
            storyBn = """
                প্রাচীন এক নগরে এক অত্যাচারী মূর্তিপূজক রাজা বাস করত, যে এক আল্লাহর ইবাদতকারীদের ওপর নির্মম নির্যাতন চালাত। সেই অন্ধকার পরিবেশে কয়েকজন সাহসী ও সচেতন যুবক সত্যের আলো খুঁজে পেলেন। সমাজের চাপে নতিস্বীকার না করে তাঁরা দৃঢ়কণ্ঠে ঘোষণা করলেন—আমাদের রব তো আসমান ও জমিনের রব, আমরা কখনো তাঁকে ছাড়া অন্য কাউকে ডাকব না (সূরা কাহফ ১৮:১৩-১৪)।

                রাজা তাঁদের ঈমানের খবর পেয়ে প্রাণনাশের হুমকি দিলে তাঁরা আরাম-আয়েশ ত্যাগ করে কেবল একটি বিশ্বস্ত কুকুরকে সাথে নিয়ে পাহাড়ের নির্জন গুহায় আশ্রয় নিলেন। সেখানে প্রবেশ করেই তাঁরা হৃদয় উজাড় করে দুআ করলেন: “হে আমাদের রব! আপনার পক্ষ থেকে আমাদের ওপর রহমত দান করুন এবং আমাদের এই সংকটে সঠিক পথ সহজ করে দিন” (১৮:১০)।

                অতঃপর ঘটল অবিশ্বাস্য মুজিযা: আল্লাহ তাঁদের ওপর শান্তিময় গভীর ঘুম চাপিয়ে দিলেন, যা স্থায়ী হলো সৌরবর্ষ হিসেবে ৩০০ বছর এবং চন্দ্রবর্ষ হিসেবে ৩০৯ বছর! এই তিন শতাব্দী ধরে আল্লাহ তাঁদের পরম যত্নে রক্ষা করলেন—সূর্যের আলো গুহার ডান ও বাম পাশ দিয়ে সরে যেত, আল্লাহ তাঁদের দেহ ডান-বামে উল্টে দিতেন যাতে শরীর অক্ষত থাকে, আর কুকুরটি গুহার দ্বারে পাহারারত ছিল।

                তিনশ বছর পর জেগে উঠে তাঁরা ভাবলেন মাত্র একদিন বা অর্ধেক দিন ঘুমিয়েছেন! ক্ষুধা লাগায় এক সঙ্গীকে পুরনো রূপার মুদ্রা দিয়ে বাজারে হালাল খাবার আনতে পাঠালে পুরো শহর বিস্ময়ে স্তব্ধ হয়ে গেল—ততদিনে সেই জালিম রাজার যুগ শেষ হয়ে গেছে এবং গোটা জনপদ এক আল্লাহর ওপর ঈমান এনেছে! তাঁদের এই পুনরুত্থান কিয়ামতের সত্যতা ও ঈমানদার যুবকদের প্রতি আল্লাহর অসীম সাহায্যের চিরন্তন নিদর্শন হয়ে রইল।
            """.trimIndent(),
            explanationEn = """
                Scholarly Explanation & Tafsir Insights:
                1. Youth Are the Pioneers of Faith: The Quran deliberately calls them "Fityah" (youths — 18:13). Throughout Islamic history, young hearts have led moral renewal when elders grew hesitant.
                2. The Power of Righteous Friendship: Surah Al-Kahf immediately follows this story by commanding believers to stay patiently attached to sincere companions who remember Allah morning and evening (18:28)—even a loyal dog earned eternal mention in the Quran simply for keeping company with righteous people!
                3. Every Friday's Light: Prophet Muhammad ﷺ encouraged reading Surah Al-Kahf every Friday for spiritual light between Fridays (Mustadrak al-Hakim 3392; Sunan al-Kubra) and protection against modern trials of faith, wealth, knowledge, and power.
            """.trimIndent(),
            explanationBn = """
                তাফসীর ও প্রামাণ্য ব্যাখ্যা:
                ১. যুবকরাই সত্যের অগ্রদূত: কুরআন তাঁদের 'ফিতইয়াহ' (যুবক) বলে সম্মানিত করেছে—যা প্রমাণ করে যৌবনই ঈমান ও চরিত্র গঠনের শ্রেষ্ঠ সময়।
                ২. সৎসঙ্গের মহিমা: সৎ যুবকদের সঙ্গী হওয়ার কারণেই একটি সাধারণ কুকুরের কথাও কুরআনে চিরস্মরণীয় হয়ে গেছে!
                ৩. প্রতি শুক্রবার সূরা কাহফ: হাদীস অনুযায়ী জুমার দিন সূরা কাহফ তিলাওয়াত করলে এক জুমা থেকে আরেক জুমা পর্যন্ত অন্তরে বিশেষ নূর দান করা হয়।
            """.trimIndent(),
            keyVerseOrHadithEn = "Our Lord, grant us mercy directly from Yourself and prepare for us right guidance in our affair. — Surah Al-Kahf 18:10",
            keyVerseOrHadithBn = "হে আমাদের রব! আপনার পক্ষ থেকে আমাদের ওপর রহমত দান করুন এবং আমাদের কাজে সঠিক পথের ব্যবস্থা করে দিন। — সূরা কাহফ ১৮:১০",
            lessonEn = "Choose righteous friends who strengthen your Iman, never compromise your core faith for social pressure, and trust Allah to open miraculous doors when you stand firm for Him.",
            lessonBn = "এমন সৎ বন্ধু বেছে নিন যারা আপনার ঈমানকে মজবুত করে, সামাজিক চাপে সত্য ত্যাগ করবেন না—আল্লাহ অকল্পনীয়ভাবে আপনার পথ খুলে দেবেন।",
            sourceRef = "Quran 18:9–28 • Surah Al-Kahf",
            sourceUrl = "https://quran.com/18/10"
        ),
        NarratedIslamicStory(
            id = "story_20_zakariyya_yahya",
            categoryEn = "Answered Prayers & Youth",
            categoryBn = "কবুল হওয়া দুআ ও প্রজ্ঞাবান যৌবন",
            titleEn = "Prophets Zakariyya & Yahya (AS) — The Secret Prayer & Five Pillars of Wisdom",
            titleBn = "নবী যাকারিয়া ও ইয়াহইয়া (আ.) — গোপন দুআর অলৌকিক ফল ও পাঁচটি অমূল্য উপদেশ",
            arabicName = "زكريا ويحيى عليهما السلام",
            arabicNameTransliteration = "Zakariyya wa Yahya Alayhimas Salam",
            eraOrder = 20,
            eraLabelEn = "Era 20 • Bayt al-Maqdis • Miraculous Hope",
            eraLabelBn = "অধ্যায় ২০ • বাইতুল মাকদিস • অলৌকিক আশা",
            estimatedReadMinutes = 6,
            storyEn = """
                Serving faithfully as an elderly Prophet, guardian of Bayt al-Maqdis, and humble carpenter (Sahih Muslim 2379), Prophet Zakariyya (AS) had spent decades alongside his righteous wife longing for a child to carry forward the trust of faith—yet both had reached frail old age and his wife had been unable to bear children.

                One pivotal day, entering the quiet sanctuary where he cared for his pious young ward Maryam (AS), Zakariyya discovered miraculous out-of-season fresh fruit resting beside her. When young Maryam explained calmly that Allah provides without measure for whomever He wills (Surah Ali 'Imran 3:37), a bright spark of certainty lit Zakariyya's heart: the Lord who sends summer fruit in winter can surely grant a child in old age! Standing alone in prayer, he whispered a tender secret dua (Surah Maryam 19:2–6): acknowledging his weakened bones and silver hair, expressing heartfelt confidence that he had never once been left disappointed in calling upon Allah, and asking selflessly for a righteous heir to preserve faith.

                Instantly—while he was still standing in Salah—angels announced that Allah was gifting him a pure, chaste, noble Prophet-son named Yahya, a name never given to anyone before him (19:7). Granted profound wisdom even as a young boy, Prophet Yahya (AS) grew into an emblem of spiritual purity, deep tenderness toward his elderly parents, and fearless moral courage (19:12–15). In a famous authentic Hadith (Jami' at-Tirmidhi 2863), Prophet Muhammad ﷺ narrated that Yahya gathered the Children of Israel inside Bayt al-Maqdis until the sanctuary brimmed full and taught them five immortal commands: pure Tawheed, attentive Salah without distraction, fasting (dearer to Allah than fragrant musk), charity that ransoms the soul, and abundant Dhikr—an unbreakable fortress protecting the believer from Shaytan.
            """.trimIndent(),
            storyBn = """
                বাইতুল মাকদিসের সম্মানিত নবী এবং নিজ হাতে কাঠের কাজ করে জীবিকা নির্বাহকারী নবী যাকারিয়া (আ.) (সহীহ মুসলিম ২৩৭৯) ও তাঁর পুণ্যবতী স্ত্রী বার্ধক্যে পৌঁছে গেলেও তাঁদের কোনো সন্তান ছিল না। তবুও তিনি নীরবে দ্বীনের উত্তরাধিকারীর জন্য আশা পোষণ করতেন।

                একদিন তাঁর তত্ত্বাবধানে থাকা পুণ্যবতী মারইয়াম (আ.)-এর ইবাদতখানায় প্রবেশ করে তিনি অমৌসুমি তাজা ফল দেখে বিস্মিত হলেন। মারইয়াম (আ.) শান্তভাবে জানালেন যে আল্লাহ যাকে ইচ্ছা হিসাব ছাড়াই রিজিক দেন (সূরা আলে ইমরান ৩:৩৭)। সাথে সাথে যাকারিয়া (আ.)-এর অন্তরে দৃঢ় বিশ্বাস জাগল—যিনি শীতকালে গ্রীষ্মের ফল দিতে পারেন, তিনি বার্ধক্যেও সন্তান দিতে সক্ষম! নির্জনে অতি মৃদু স্বরে তিনি আল্লাহর কাছে দুআ করলেন: “হে আমার রব, আমার অস্থি দুর্বল হয়ে পড়েছে, মাথায় শুভ্রতা ছড়িয়েছে—তবুও আপনাকে ডেকে আমি কখনো ব্যর্থ হইনি; আমাকে একজন নেককার উত্তরাধিকারী দান করুন” (সূরা মারইয়াম ১৯:২-৬)।

                নামাজে দাঁড়ানো অবস্থাতেই ফেরেশতারা সুসংবাদ দিলেন—আল্লাহ তাঁকে এমন এক পবিত্র ও নবী পুত্র দান করবেন যাঁর নাম হবে 'ইয়াহইয়া', যে নাম আগে কখনো কারও ছিল না! শৈশব থেকেই গভীর প্রজ্ঞা ও পিতামাতার প্রতি পরম আনুগত্যে বেড়ে ওঠা নবী ইয়াহইয়া (আ.) বাইতুল মাকদিসে সমবেত জনতাকে পাঁচটি চিরন্তন উপদেশ দিয়েছিলেন (তিরমিযী ২৮৬৩): খাঁটি তাওহীদ, একাগ্রচিত্তে নামাজ, রোজা, দান-সদকা এবং বেশি বেশি আল্লাহর যিকির—যা শয়তানের বিরুদ্ধে দুর্ভেদ্য দুর্গ হিসেবে কাজ করে।
            """.trimIndent(),
            explanationEn = """
                Scholarly Explanation & Tafsir Insights:
                1. Good Company Inspires Higher Faith: Seeing Maryam's unshakeable trust immediately sparked Zakariyya's miraculous dua—choosing pious mentors and friends stretches your vision of what Allah can do.
                2. The Three Traits of Answered Families (21:90): Allah explains why He answered Zakariyya's family so swiftly: they raced toward good deeds, called upon Allah in both joyful hope and reverent awe, and remained deeply humble.
                3. Dhikr as a Fortress: Prophet Yahya's parable of Dhikr as a walled fortress reminds every believer that daily Adhkar protect mental peace and spiritual strength.
            """.trimIndent(),
            explanationBn = """
                তাফসীর ও প্রামাণ্য ব্যাখ্যা:
                ১. নেককারদের সান্নিধ্য ঈমান বাড়ায়: মারইয়াম (আ.)-এর তাওয়াক্কুল দেখেই যাকারিয়া (আ.)-এর হৃদয়ে অলৌকিক দুআর প্রেরণা জেগেছিল।
                ২. দুআ কবুলের তিনটি চাবিকাঠি (২১:৯০): দ্রুত সৎকাজে এগিয়ে যাওয়া, আশা ও ভয়ের সমন্বয়ে আল্লাহকে ডাকা এবং অন্তরে বিনয় ধারণ করা।
                ৩. যিকিরের দুর্ভেদ্য দুর্গ: ইয়াহইয়া (আ.)-এর উপমা অনুযায়ী সকাল-সন্ধ্যার যিকির মুমিনের অন্তরকে শয়তানের কুমন্ত্রণা থেকে রক্ষা করে।
            """.trimIndent(),
            keyVerseOrHadithEn = "And never have I been disappointed in my supplication to You, my Lord. — Surah Maryam 19:4",
            keyVerseOrHadithBn = "আর হে আমার রব, আপনাকে ডেকে আমি কখনো ব্যর্থ হইনি। — সূরা মারইয়াম ১৯:৪",
            lessonEn = "Never retire your duas because circumstances look impossible—whisper your deepest hopes to Allah with beautiful expectation and race toward good deeds.",
            lessonBn = "পরিস্থিতি অসম্ভব মনে হলেও দুআ থামাবেন না—আল্লাহর প্রতি সুধারণা রেখে নির্জনে তাঁকে ডাকুন এবং সৎকাজে এগিয়ে থাকুন।",
            sourceRef = "Quran 19:2–15 • 21:89–90 • Jami' at-Tirmidhi 2863",
            sourceUrl = "https://quran.com/19/4"
        ),
        NarratedIslamicStory(
            id = "story_21_luqman_wisdom",
            categoryEn = "Quranic Wisdom & Parenting",
            categoryBn = "কুরআনী প্রজ্ঞা ও আদর্শ পরিবার",
            titleEn = "Luqman the Wise — The Complete Blueprint of Character & Faith",
            titleBn = "হাকীম লুকমান — সন্তান ও চরিত্র গঠনের সম্পূর্ণ কুরআনী নির্দেশিকা",
            arabicName = "لقمان الحكيم • ولقد آتينا لقمان الحكمة",
            arabicNameTransliteration = "Luqman Al-Hakim • Surah Luqman (31)",
            eraOrder = 21,
            eraLabelEn = "Era 21 • Surah Luqman • Timeless Ethics",
            eraLabelBn = "অধ্যায় ২১ • সূরা লুকমান • চিরন্তন চরিত্রশিক্ষা",
            estimatedReadMinutes = 6,
            storyEn = """
                Although not a Prophet according to the majority of scholars (including Ibn Kathir), Luqman was a humble, deeply wise righteous man of Nubian/Abyssinian heritage whom Allah honored so highly that an entire Surah of the Noble Quran—Surah Luqman (31)—bears his name forever. Allah reveals the very foundation of the wisdom He bestowed upon him in one gleaming sentence: "Be grateful to Allah" (31:12), proving that genuine wisdom always begins with Shukr (gratitude).

                Sitting tenderly with his young son, Luqman addressed him repeatedly with the affectionate term "Ya Bunayya" ("O my dear little son")—demonstrating that powerful parenting flows from warmth and love, never harshness—and laid out a complete ten-part life curriculum (31:13–19):

                First, protect pure Tawheed and never commit Shirk, the greatest injustice. Second, honor and care for parents with gratitude—especially mothers who carried us through hardship upon hardship—while remembering that obedience to creation never overrides obedience to the Creator, yet even disagreeing parents must always be treated with kindness in worldly life. Third, live with Muraqabah (God-awareness): even a deed tiny as a mustard seed hidden deep inside a solid rock is fully seen and rewarded by Allah. Fourth, establish regular Salah as the anchor of every day. Fifth, courageously encourage goodness and discourage harm, paired sixth with steadfast patience for whatever trials follow. Seventh and eighth, never turn your cheek away from people in arrogance nor strut boastfully across the earth. Ninth and tenth, walk with balanced dignity and lower your voice with grace—for shouting and harshness carry no nobility.
            """.trimIndent(),
            storyBn = """
                অধিকাংশ আলেম ও ইবনে কাসীর (রহ.)-এর মতে লুকমান (রহ.) নবী না হলেও ছিলেন একজন অত্যন্ত প্রজ্ঞাবান ও নেককার মানুষ, যাঁর মর্যাদা এত উঁচু যে মহান আল্লাহ তাঁর নামেই পবিত্র কুরআনের ৩১তম সূরা (সূরা লুকমান) নাযিল করেছেন। আল্লাহ জানিয়েছেন, তাঁকে দান করা হিকমত বা প্রজ্ঞার প্রথম ভিত্তিই ছিল—“আল্লাহর শুকরিয়া আদায় করো” (৩১:১২)।

                নিজের সন্তানকে পরম স্নেহে বারবার “ইয়া বুনাইয়্যা” (হে আমার প্রিয় বৎস) সম্বোধন করে তিনি জীবন গড়ার এক সম্পূর্ণ নৈতিক ও আধ্যাত্মিক পাঠ্যক্রম তুলে ধরেছেন (সূরা লুকমান ৩১:১৩-১৯)—যা প্রমাণ করে সন্তান গঠনের শ্রেষ্ঠ ভাষা হলো ভালোবাসা, রূঢ়তা নয়।

                তাঁর উপদেশগুলো ছিল জীবনের পূর্ণাঙ্গ মানচিত্র: (১) কখনো আল্লাহর সাথে শিরক কোরো না, (২) পিতামাতার প্রতি কৃতজ্ঞ ও সদাচরণকারী হও—বিশেষত মায়ের প্রতি যিনি কষ্টের পর কষ্ট সহ্য করে সন্তান ধারণ করেছেন, (৩) হৃদয়ে আল্লাহর সার্বক্ষণিক পর্যবেক্ষণ (মুরাকাবা) রাখো—সরিষার দানা পরিমাণ আমলও আল্লাহ হিসাবের সামনে আনবেন, (৪) নিয়মিত নামাজ কায়েম করো, (৫) সৎকাজের আদেশ ও অসৎকাজের নিষেধ করো, (৬) বিপদে অটল ধৈর্য ধরো, (৭) মানুষের প্রতি অহংকার করে মুখ ফিরিয়ে নিও না, (৮) পৃথিবীতে দম্ভভরে চলো না, (৯) চলাফেরায় ভারসাম্য ও মর্যাদা বজায় রাখো, এবং (১০) কণ্ঠস্বর সংযত ও কোমল রাখো।
            """.trimIndent(),
            explanationEn = """
                Scholarly Explanation & Tafsir Insights:
                1. Wisdom Starts With Gratitude: Allah sums up Luqman's entire gift of Hikmah as gratitude to Allah (31:12)—because an ungrateful heart can never see life clearly.
                2. Complete Balance of Theology + Manners: Notice how seamlessly Luqman moves from the highest theology (Tawheed and Muraqabah) to practical daily etiquette (walking modestly and speaking softly)—showing Islam refines both soul and social manners together.
                3. Kindness Even in Disagreement: Surah Luqman (31:15) sets a lofty standard: even if parents disagree with your faith, you must still accompany them in this world with genuine kindness and respect.
            """.trimIndent(),
            explanationBn = """
                তাফসীর ও প্রামাণ্য ব্যাখ্যা:
                ১. কৃতজ্ঞতাই প্রজ্ঞার মূল: যে হৃদয়ে শুকরিয়া নেই, সে হৃদয়ে প্রকৃত প্রজ্ঞা স্থায়ী হয় না (৩১:১২)।
                ২. আকীদা ও আদবের সমন্বয়: লুকমান (রহ.) তাওহীদ ও নামাজের সাথেই বিনয়ী হাঁটাচলা ও নরম কণ্ঠের শিক্ষা দিয়েছেন—ইসলাম অন্তর ও বাহ্যিক আচরণ উভয়কেই সুন্দর করে।
                ৩. মতভেদেও পিতামাতার প্রতি সদাচরণ: দ্বীনের বিষয়ে মতভেদ থাকলেও দুনিয়ার ক্ষেত্রে পিতামাতার সাথে কোমল ও সম্মানজনক আচরণ বজায় রাখা ফরজ (৩১:১৫)।
            """.trimIndent(),
            keyVerseOrHadithEn = "And We had certainly given Luqman wisdom, saying: 'Be grateful to Allah.' — Surah Luqman 31:12",
            keyVerseOrHadithBn = "আর আমি অবশ্যই লুকমানকে প্রজ্ঞা দান করেছিলাম এই নির্দেশ দিয়ে যে—আল্লাহর শুকরিয়া আদায় করো। — সূরা লুকমান ৩১:১২",
            lessonEn = "Real wisdom shines through gratitude to Allah, tenderness toward parents, steady Salah, humility toward people, and a calm, respectful voice.",
            lessonBn = "প্রকৃত প্রজ্ঞার পরিচয় মেলে আল্লাহর শুকরিয়া, পিতামাতার সেবা, নিয়মিত নামাজ, মানুষের প্রতি বিনয় এবং কোমল কণ্ঠস্বরে।",
            sourceRef = "Quran 31:12–19 • Surah Luqman",
            sourceUrl = "https://quran.com/31/12"
        ),
        NarratedIslamicStory(
            id = "story_22_bilal_steadfastness",
            categoryEn = "Noble Companions (Sahabah)",
            categoryBn = "সাহাবায়ে কেরামের অমর কাহিনী",
            titleEn = "Bilal ibn Rabah (RA) — From Burning Sand to the Roof of the Ka'bah",
            titleBn = "বিলাল ইবনে রাবাহ (রা.) — উত্তপ্ত বালুকা থেকে কাবার ছাদে প্রথম আযান",
            arabicName = "بلال بن رباح رضي الله عنه • مؤذن الرسول ﷺ",
            arabicNameTransliteration = "Bilal ibn Rabah Radiyallahu Anhu • Mu'adhdhin ar-Rasul",
            eraOrder = 22,
            eraLabelEn = "Era 22 • Equality, Courage & Devotion",
            eraLabelBn = "অধ্যায় ২২ • সাম্য, সাহস ও ভালোবাসা",
            estimatedReadMinutes = 6,
            storyEn = """
                Born into slavery in Makkah to Abyssinian parents, Bilal ibn Rabah (RA) possessed no tribe, no wealth, and no worldly protector—yet he became one of the earliest believers in Islam and a towering symbol of human dignity and unbreakable faith. When his cruel master Umayyah ibn Khalaf discovered Bilal's Islam, he dragged him out at the scorching peak of midday onto Makkah's blazing gravel, pinned his chest beneath a massive sun-baked boulder, and demanded that he curse Prophet Muhammad ﷺ and worship idols.

                Gasping under crushing weight and blistering heat, Bilal refused to surrender his conscience. Every time his torturers pressed harder, only one defiant whisper rose from his parched lips: "Ahad! Ahad!" ("The One! The One!"). Witnessing this harrowing torture, Abu Bakr as-Siddiq (RA) immediately stepped forward, paid a steep ransom out of his own pocket, and freed Bilal completely for the sake of Allah—prompting Caliph Umar (RA) later to say affectionately: "Abu Bakr is our master, and he freed our master [Bilal]!" (Sahih al-Bukhari 3754).

                When the Muslims built Masjid an-Nabawi in Madinah and the call to prayer (Adhan) was legislated, Prophet Muhammad ﷺ personally chose Bilal (RA) to be Islam's very first Mu'adhdhin because of his deep, resonant, soul-stirring voice. One morning after Fajr, the Prophet ﷺ asked Bilal which deed gave him the greatest hope in Islam, revealing: "I heard the sound of your footsteps right ahead of me in Paradise!" Humbly, Bilal replied that whenever he performed Wudu at any hour of the day or night, he would pray as many voluntary rak'ahs as Allah decreed for him (Sahih al-Bukhari 1149).

                The ultimate triumph of Islamic equality arrived on the day of the Conquest of Makkah (8 AH): standing before all of Quraysh's proud aristocrats, the Prophet ﷺ invited formerly enslaved Bilal to climb atop the roof of the Sacred Ka'bah itself and call the Adhan—shattering racial hierarchy forever. After the Prophet's passing, Bilal's heart ached so deeply whenever he reached "Ashhadu anna Muhammadar-Rasulullah" that he moved to Ash-Sham; years later, visiting Jerusalem with Caliph Umar (RA) and calling the Adhan one final time, the entire gathering of senior Companions wept uncontrollably in longing for the Messenger of Allah ﷺ.
            """.trimIndent(),
            storyBn = """
                মক্কায় হাবশী বংশোদ্ভূত ক্রীতদাস হিসেবে জন্ম নেওয়া বিলাল ইবনে রাবাহ (রা.)-এর কোনো গোত্রীয় শক্তি বা সম্পদ ছিল না—তবুও তিনি ছিলেন ইসলামের প্রথম দিকের সাহসী মুমিনদের একজন। তাঁর নিষ্ঠুর মনিব উমাইয়া ইবনে খালাফ তাঁর ইসলাম গ্রহণের খবর পেয়ে দুপুরের প্রচণ্ড রোদে উত্তপ্ত বালুকার ওপর তাঁকে শুইয়ে বুকে বিশাল পাথর চাপা দিয়ে মূর্তির নামে শপথ করতে বাধ্য করত।

                অসহ্য যন্ত্রণায় কাতর হয়েও বিলাল (রা.) সত্য ছাড়েননি; তাঁর শুষ্ক ঠোঁট থেকে কেবল একটিই ধ্বনি বের হতো—“আহাদ! আহাদ!” (আল্লাহ এক! আল্লাহ এক!)। এই দৃশ্য দেখে আবু বকর সিদ্দীক (রা.) চড়া মূল্যে তাঁকে কিনে আল্লাহর সন্তুষ্টির জন্য সম্পূর্ণ মুক্ত করে দেন। তাই খলিফা উমর (রা.) শ্রদ্ধায় বলতেন: “আবু বকর আমাদের নেতা, আর তিনি আমাদের নেতা (বিলাল)-কে মুক্ত করেছেন!” (সহীহ বুখারী ৩৭৫৪)।

                মদিনায় মসজিদে নববী নির্মিত হলে তাঁর মধুর ও গম্ভীর কণ্ঠের জন্য নবী মুহাম্মদ ﷺ তাঁকে ইসলামের প্রথম মুয়াযযিন মনোনীত করেন। এক ফজরের পর নবীজি ﷺ তাঁকে সুসংবাদ দেন যে তিনি জান্নাতে তাঁর আগে বিলালের পায়ের জুতার শব্দ শুনেছেন! বিলাল (রা.) বিনয়ে জানান—দিন-রাতের যেকোনো সময় অযু করার পরপরই তিনি নফল নামাজ আদায় করতেন (সহীহ বুখারী ১১৪৯)।

                মক্কা বিজয়ের দিন কুরাইশ নেতাদের চোখের সামনেই নবীজি ﷺ একসময়ের নির্যাতিত দাস বিলাল (রা.)-কে পবিত্র কাবার ছাদে তুলে আযান দেওয়ার নির্দেশ দিয়ে বর্ণবাদের মূলে চিরতরে কুঠারাঘাত করেন। নবীজির ইন্তেকালের পর শোকে বিহ্বল বিলাল (রা.) শামে চলে যান; বহু বছর পর খলিফা উমর (রা.)-এর অনুরোধে আবার আযান দিলে প্রিয় নবীর স্মৃতিতে উপস্থিত সকল সাহাবী কান্নায় ভেঙে পড়েছিলেন।
            """.trimIndent(),
            explanationEn = """
                Scholarly Explanation & Tafsir Insights:
                1. Islam Elevated Character Above Race or Wealth: Placing Bilal (RA) atop the Ka'bah proved that honor in Islam comes solely from Taqwa and courage, never skin color or lineage.
                2. The Habit Behind Paradise's Footsteps: Notice the deed that placed Bilal's footsteps in Paradise (Bukhari 1149) was not something impossible—it was a quiet, consistent daily Sunnah: praying two light rak'ahs (Tahiyyatul-Wudu) whenever he made Wudu!
                3. True Love for the Prophet ﷺ: Bilal's lifelong longing after the Prophet's passing shows that authentic Islam touches the deepest tenderness of the human heart.
            """.trimIndent(),
            explanationBn = """
                তাফসীর ও প্রামাণ্য ব্যাখ্যা:
                ১. ইসলামের প্রকৃত সাম্য: কাবার ছাদে বিলাল (রা.)-এর আযান প্রমাণ করেছে ইসলামে মর্যাদার একমাত্র ভিত্তি হলো তাকওয়া, বর্ণ বা বংশ নয়।
                ২. ছোট্ট আমলের বিরাট পুরস্কার: অযুর পর মাত্র দুই রাকাত নফল নামাজের নিয়মিত অভ্যাসই তাঁকে জান্নাতের সুসংবাদ এনে দিয়েছিল (বুখারী ১১৪৯)।
                ৩. নবীপ্রেমের গভীরতা: নবীজি ﷺ-এর প্রতি সাহাবীদের ভালোবাসা ছিল হৃদয়ের গভীরতম আবেগ।
            """.trimIndent(),
            keyVerseOrHadithEn = "O Bilal, tell me of the most hopeful deed you have done in Islam, for I heard the sound of your footsteps ahead of me in Paradise. — Sahih al-Bukhari 1149",
            keyVerseOrHadithBn = "হে বিলাল! ইসলাম গ্রহণের পর তোমার সবচেয়ে আশাব্যঞ্জক আমল কোনটি? কারণ আমি জান্নাতে আমার সামনে তোমার পায়ের শব্দ শুনেছি। — সহীহ বুখারী ১১৪৯",
            lessonEn = "Stand firm for truth when tested, treat every human being with equal dignity, and guard small, consistent acts of worship that quietly carry you to Paradise.",
            lessonBn = "কঠিন পরীক্ষায় সত্যের ওপর অটল থাকুন, প্রতিটি মানুষকে সমান মর্যাদা দিন এবং ছোট্ট অথচ নিয়মিত নেক আমলের অভ্যাস গড়ে তুলুন।",
            sourceRef = "Sahih al-Bukhari 1149 • 3754 • Surah Al-Hujurat 49:13",
            sourceUrl = "https://sunnah.com/bukhari:1149"
        ),
        NarratedIslamicStory(
            id = "story_23_salman_truth",
            categoryEn = "Noble Companions (Sahabah)",
            categoryBn = "সাহাবায়ে কেরামের অমর কাহিনী",
            titleEn = "Salman al-Farsi (RA) — The Epic Search for Truth Across Empires",
            titleBn = "সালমান ফারসী (রা.) — সত্যের সন্ধানে দেশ থেকে দেশান্তরের মহাযাত্রা",
            arabicName = "سلمان الفارسي رضي الله عنه • الباحث عن الحقيقة",
            arabicNameTransliteration = "Salman Al-Farisi Radiyallahu Anhu • Al-Bahith anil-Haqq",
            eraOrder = 23,
            eraLabelEn = "Era 23 • Unrelenting Quest for Guidance",
            eraLabelBn = "অধ্যায় ২৩ • সত্য অন্বেষণের অনন্য দৃষ্টান্ত",
            estimatedReadMinutes = 6,
            storyEn = """
                Growing up as the beloved, sheltered son of a wealthy Persian landowner in Isfahan, Salman al-Farsi (RA) was dedicated to tending his family's sacred Zoroastrian fire—so cherished that his father rarely even let him leave the estate. Yet one afternoon, sent briefly to inspect a farm, Salman passed a small Christian chapel and heard worshippers praying inside. Stepping in out of curiosity, he realized instantly that their worship of One God was far closer to truth than tending flames.

                Refusing comfort without truth, Salman left behind wealth and inheritance—even breaking free after his father chained his feet—and journeyed from Persia to Syria, Mosul, Nisibis, and Ammuriyah (in Anatolia), faithfully serving one righteous elderly scholar after another in search of pure guidance (Musnad Ahmad 23737). On his deathbed, his final mentor told Salman a breathtaking secret: the age of the final Prophet following the pure religion of Ibrahim had nearly arrived! He would appear in Arabia, migrate to a palm-filled oasis nestled between two black volcanic lava plains, and bear three unmistakable signs: he accepts gifts, refuses charity (Sadaqah) for himself, and bears the Seal of Prophethood between his shoulders.

                Paying a passing Arab caravan all his remaining cattle to guide him toward Arabia, Salman was cruelly betrayed, sold into slavery, and brought to work in the date palm orchards of Yathrib (Madinah)—the exact oasis between two volcanic plains his teacher had described! Months later, perched atop a palm tree harvesting dates, he overheard news that a Prophet from Makkah had just arrived in Quba. Trembling so hard he nearly fell from the tree, Salman quietly tested all three signs: first bringing dates labeled as charity (which the Prophet ﷺ gave entirely to his Companions without eating a single bite), then bringing dates as a friendly gift (which the Prophet ﷺ joyfully ate alongside them), and finally spotting the Seal of Prophethood between his shoulders! Bursting into tears, Salman kissed the Prophet's shoulder and embraced Islam.

                With the Prophet's ﷺ direct help planting 300 date-palm saplings to fulfill his freedom contract, Salman became free and rose among the most brilliant minds of the Ummah—proposing the ingenious defensive trench (Khandaq) that saved Madinah in 5 AH, when the Prophet ﷺ honored him eternally: "Salman is one of us, from the People of the Household (Ahl al-Bayt)!"
            """.trimIndent(),
            storyBn = """
                পারস্যের ইসফাহানের এক ধনী জমিদারের আদরের সন্তান ছিলেন সালমান ফারসী (রা.)। অগ্নিপূজার মন্দিরের প্রধান সেবক হিসেবে বিলাসবহুল জীবন কাটালেও একদিন এক গির্জায় এক আল্লাহর ইবাদত দেখে তাঁর অন্তরে সত্য জানার তীব্র তৃষ্ণা জেগে ওঠে।

                সত্যের সন্ধানে তিনি পিতার বিশাল সম্পত্তি ও শৃঙ্খল ত্যাগ করে পারস্য থেকে সিরিয়া, মসুল, নাসিবীন ও আম্মুরিয়ায় বছরের পর বছর একের পর এক সত্যনিষ্ঠ আলেমের সেবা করেন (মুসনাদে আহমদ ২৩৭৩৭)। সর্বশেষ বৃদ্ধ পাদ্রী মৃত্যুর পূর্বে তাঁকে জানালেন—ইবরাহীম (আ.)-এর খাঁটি দ্বীন নিয়ে শেষ নবীর আগমনের সময় হয়ে গেছে; তিনি দুই কালো প্রস্তরময় প্রান্তরের মাঝে খেজুর বাগানঘেরা শহরে হিজরত করবেন এবং তাঁর তিনটি নিদর্শন থাকবে: তিনি হাদিয়া গ্রহণ করবেন, সদকা খাবেন না এবং তাঁর দুই কাঁধের মাঝে নবুওয়াতের মোহর থাকবে।

                আরব বণিকদের সাথে যাত্রা করতে গিয়ে বিশ্বাসঘাতকতার শিকার হয়ে দাস হিসেবে বিক্রি হয়ে তিনি ঘটনাক্রমে সেই কাঙ্ক্ষিত খেজুরের শহর মদিনাতেই পৌঁছে যান! একদিন খেজুর গাছের ওপরে কাজ করার সময় মক্কা থেকে নবীর আগমনের খবর শুনে আনন্দে কেঁপে ওঠেন। পরপর তিনটি নিদর্শন—সদকা না খাওয়া, হাদিয়া গ্রহণ করা এবং কাঁধের নবুওয়াতের মোহর—নিজ চোখে পরীক্ষা করে অশ্রুসিক্ত নয়নে ইসলাম গ্রহণ করেন!

                নবীজি ﷺ নিজ হাতে তিনশ খেজুর চারা রোপণ করে তাঁকে দাসত্ব থেকে মুক্ত করেন। খন্দকের যুদ্ধে তাঁর প্রজ্ঞাপূর্ণ পরিখা খননের পরামর্শ মদিনাকে রক্ষা করে, এবং নবীজি ﷺ তাঁকে অমর মর্যাদা দিয়ে ঘোষণা করেন—“সালমান আমাদেরই, আমার আহলে বাইতের অন্তর্ভুক্ত!”
            """.trimIndent(),
            explanationEn = """
                Scholarly Explanation & Tafsir Insights:
                1. Truth Demands Active Courage: Salman did not wait passively for guidance—he sacrificed wealth, homeland, and years of travel until Allah led him straight to Madinah, even turning betrayal and slavery into the very vehicle that delivered him to the Prophet ﷺ!
                2. Critical Thinking in Faith: Notice Salman respectfully verified all three scholarly signs before declaring Islam—Islamic faith welcomes sincere inquiry and clear proof.
                3. Universal Brotherhood: A Persian seeker became honored as "Ahl al-Bayt" (family of the Arab Prophet ﷺ), proving Islam unites every nation and background.
            """.trimIndent(),
            explanationBn = """
                তাফসীর ও প্রামাণ্য ব্যাখ্যা:
                ১. সত্য অন্বেষণের ত্যাগ: আন্তরিকভাবে সত্য খুঁজলে আল্লাহ বিপদ ও দাসত্বের মধ্য দিয়েও বান্দাকে গন্তব্যে পৌঁছে দেন।
                ২. যাচাই ও প্রজ্ঞা: সালমান (রা.) তিনটি নিদর্শন যাচাই করে তবেই ঈমান এনেছিলেন—ইসলাম যুক্তি ও সত্যনিষ্ঠ অনুসন্ধানকে স্বাগত জানায়।
                ৩. বিশ্বজনীন ভ্রাতৃত্ব: একজন পারস্যবাসী হয়েও নবী পরিবারের মর্যাদা লাভ করা ইসলামের উদার ভ্রাতৃত্বের অনন্য প্রমাণ।
            """.trimIndent(),
            keyVerseOrHadithEn = "And those who strive sincerely for Us—We will surely guide them to Our ways. — Surah Al-'Ankabut 29:69",
            keyVerseOrHadithBn = "আর যারা আমার পথে আন্তরিকভাবে প্রচেষ্টা চালায়, আমি অবশ্যই তাদের আমার পথসমূহে পরিচালিত করব। — সূরা আনকাবূত ২৯:৬৯",
            lessonEn = "Never settle for comfortable routine over living truth—every sincere step you take seeking Allah will be met by Allah guiding you straight home.",
            lessonBn = "আরামদায়ক অভ্যাসের বদলে সত্যের অন্বেষণকে বেছে নিন—আল্লাহর পথে আপনার প্রতিটি আন্তরিক পদক্ষেপকে তিনি নিজেই গন্তব্যে পৌঁছে দেবেন।",
            sourceRef = "Quran 29:69 • Sahih al-Bukhari 4897 • Musnad Ahmad 23737",
            sourceUrl = "https://quran.com/29/69"
        )
    )
}
