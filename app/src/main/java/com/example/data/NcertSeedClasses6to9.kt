package com.example.data

internal object NcertSeedClasses6to9 {

    private suspend fun addFullChapter(
        dao: NcertDao,
        subjectIds: Map<NcertSeedData.SubjectKey, Long>,
        grade: Int,
        subjectNameEn: String,
        chapter: ChapterEntity,
        questions: List<QuestionEntity> = emptyList(),
        mcqs: List<McqEntity> = emptyList(),
    ) {
        val sid = subjectIds[NcertSeedData.SubjectKey(grade, subjectNameEn)] ?: return
        val cid = dao.insertChapter(chapter.copy(subjectId = sid, isSample = true))
        questions.forEach { dao.insertQuestion(it.copy(chapterId = cid)) }
        mcqs.forEach { dao.insertMcq(it.copy(chapterId = cid)) }
    }

    suspend fun seed(
        dao: NcertDao,
        subjectIds: Map<NcertSeedData.SubjectKey, Long>,
        now: Long,
    ) {
        // CLASS 6 - Science
        addFullChapter(
            dao, subjectIds, 6, "Science",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Components of Food",
                titleHi = "भोजन के घटक",
                shortNotesEn = "• Food contains essential nutrients: carbohydrates, proteins, fats, vitamins, and minerals.\n• Dietary fibres (roughage) and water help digestion and waste removal.\n• A balanced diet includes all nutrients in the right proportion.\n• Deficiency diseases occur when a nutrient is missing over a long time.",
                shortNotesHi = "• भोजन में मुख्य पोषक तत्व होते हैं: कार्बोहाइड्रेट, प्रोटीन, वसा, विटामिन और खनिज।\n• आहारी रेशे (रुक्षांश) और जल पाचन और अपशिष्ट बाहर निकालने में मदद करते हैं।\n• संतुलित आहार में सभी पोषक तत्व सही अनुपात में होते हैं।\n• लंबे समय तक किसी पोषक तत्व की कमी से अभावजन्य रोग होते हैं।",
                detailedNotesEn = "Major Nutrients and Their Roles\n• Carbohydrates: Primary source of quick energy (e.g., rice, wheat, potato).\n• Fats: Provide concentrated energy—more than the same amount of carbohydrates (e.g., ghee, nuts, oils).\n• Proteins: Body-building foods needed for growth and tissue repair (e.g., pulses, eggs, milk, paneer).\n• Vitamins & Minerals: Protective nutrients needed in small amounts to keep eyes, bones, teeth, and gums healthy.\n\nSimple Food Tests\n• Starch test: Iodine solution turns food sample blue-black.\n• Protein test: Copper sulphate + caustic soda turns sample violet.\n• Fat test: Rubbing food on paper leaves an oily translucent patch.\n\nCommon Deficiency Diseases\n• Vitamin A → Loss of vision / night blindness\n• Vitamin B1 → Beriberi\n• Vitamin C → Scurvy (bleeding gums)\n• Vitamin D → Rickets (soft bones)\n• Iron → Anaemia • Iodine → Goitre",
                detailedNotesHi = "प्रमुख पोषक तत्व और उनके कार्य\n• कार्बोहाइड्रेट: शरीर को तुरंत ऊर्जा देने वाले मुख्य स्रोत (चावल, गेहूँ, आलू)।\n• वसा: समान मात्रा के कार्बोहाइड्रेट से अधिक ऊर्जा देते हैं (घी, तेल, मेवे)।\n• प्रोटीन: शरीर की वृद्धि और मरम्मत के लिए आवश्यक (दालें, दूध, पनीर, अंडे)।\n• विटामिन और खनिज: कम मात्रा में चाहिए लेकिन रोगों से रक्षा और स्वस्थ शरीर के लिए जरूरी हैं।\n\nभोजन के सरल परीक्षण\n• मंड (स्टार्च): आयोडीन विलयन डालने पर नीला-काला रंग आता है।\n• प्रोटीन: कॉपर सल्फेट और कास्टिक सोडा से बैंगनी रंग आता है।\n• वसा: कागज पर रगड़ने से तेल का पारभासी धब्बा दिखता है।\n\nप्रमुख अभावजन्य रोग\n• विटामिन A → दृष्टिहीनता / रतौंधी\n• विटामिन B1 → बेरीबेरी\n• विटामिन C → स्कर्वी (मसूड़ों से खून)\n• विटामिन D → रिकेट्स (हड्डियाँ कमजोर)\n• आयरन → अरक्तता (एनीमिया) • आयोडीन → घेंघा",
                quickRevisionEn = "• Energy-giving: Carbohydrates & Fats\n• Body-building: Proteins\n• Protective: Vitamins & Minerals\n• Iodine + Starch = Blue-black\n• Vitamin C deficiency = Scurvy\n• Iodine deficiency = Goitre",
                quickRevisionHi = "• ऊर्जा देने वाले: कार्बोहाइड्रेट व वसा\n• शरीर-वर्धक: प्रोटीन\n• सुरक्षात्मक: विटामिन व खनिज\n• आयोडीन + मंड = नीला-काला रंग\n• विटामिन C की कमी = स्कर्वी\n• आयोडीन की कमी = घेंघा",
                textbookRefEn = "NCERT Science Class 6 – Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी विज्ञान कक्षा 6 – पाठ 1 (नमूना सारांश)",
                isPopular = true, addedAt = now - 86_400_000L * 4
            ),
            questions = listOf(
                QuestionEntity(chapterId = 0, questionEn = "Why is water important in our diet even though it provides no nutrients?", questionHi = "पोषक तत्व न देने पर भी भोजन में जल क्यों महत्वपूर्ण है?", answerEn = "Water helps the body absorb nutrients from food and removes wastes such as urine and sweat.", answerHi = "जल भोजन से पोषक तत्वों को अवशोषित करने तथा मूत्र और पसीने के रूप में अपशिष्ट पदार्थों को बाहर निकालने में सहायता करता है।", marks = 2),
                QuestionEntity(chapterId = 0, questionEn = "Define a balanced diet and list two deficiency diseases.", questionHi = "संतुलित आहार को परिभाषित कीजिए और दो अभावजन्य रोगों के नाम लिखिए।", answerEn = "A balanced diet contains all essential nutrients, roughage, and water in the right quantities for proper growth and health. Two deficiency diseases are Scurvy (Vitamin C) and Goitre (Iodine).", answerHi = "संतुलित आहार वह भोजन है जिसमें शरीर की वृद्धि और अच्छे स्वास्थ्य के लिए सभी पोषक तत्व, रुक्षांश और जल उचित मात्रा में हों। उदाहरण: स्कर्वी (विटामिन C) और घेंघा (आयोडीन)।", marks = 3)
            ),
            mcqs = listOf(
                McqEntity(chapterId = 0, questionEn = "Which nutrient is primarily called a body-building food?", questionHi = "किस पोषक तत्व को शरीर-वर्धक भोजन कहा जाता है?", optionAEn = "Carbohydrates", optionAHi = "कार्बोहाइड्रेट", optionBEn = "Proteins", optionBHi = "प्रोटीन", optionCEn = "Roughage", optionCHi = "रुक्षांश", optionDEn = "Water", optionDHi = "जल", correctIndex = 1, explanationEn = "Proteins help in growth and repair of body cells.", explanationHi = "प्रोटीन शरीर की वृद्धि और कोशिकाओं की मरम्मत में सहायक होते हैं।"),
                McqEntity(chapterId = 0, questionEn = "Blue-black colour with iodine solution confirms the presence of:", questionHi = "आयोडीन विलयन के साथ नीला-काला रंग किसकी उपस्थिति दर्शाता है?", optionAEn = "Protein", optionAHi = "प्रोटीन", optionBEn = "Fat", optionBHi = "वसा", optionCEn = "Starch", optionCHi = "मंड (स्टार्च)", optionDEn = "Vitamin D", optionDHi = "विटामिन D", correctIndex = 2, explanationEn = "Starch reacts with dilute iodine to form a blue-black colour.", explanationHi = "मंड आयोडीन विलयन के साथ नीला-काला रंग बनाता है।")
            )
        )

        addFullChapter(
            dao, subjectIds, 6, "Mathematics",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Knowing Our Numbers",
                titleHi = "अपनी संख्याओं की जानकारी",
                shortNotesEn = "• Compare numbers first by digit count, then from the leftmost place value.\n• Indian system uses commas as 3, 2, 2 (Crore, Lakh, Thousand).\n• International system uses commas every 3 digits (Billion, Million, Thousand).\n• Estimation rounds numbers to the nearest 10, 100, or 1000 for quick mental checks.",
                shortNotesHi = "• संख्याओं की तुलना पहले अंकों की संख्या से, फिर बाईं ओर के स्थानीय मान से करें।\n• भारतीय पद्धति में अल्पविराम 3, 2, 2 के बाद लगते हैं (करोड़, लाख, हजार)।\n• अंतरराष्ट्रीय पद्धति में अल्पविराम हर 3 अंक बाद लगते हैं (मिलियन, हजार)।\n• सन्निकटन (अंदाजा) से गणना को जल्दी जाँचा जा सकता है।",
                detailedNotesEn = "Place Value Systems\n• Indian System: Ones, Tens, Hundreds | Thousands, Ten Thousands | Lakhs, Ten Lakhs | Crores.\n• Example: 5,08,01,592 → Five crore eight lakh one thousand five hundred ninety-two.\n• International System: Ones, Thousands, Millions, Billions (grouped in threes).\n• 1 Lakh = 100 Thousand | 1 Million = 10 Lakh | 1 Crore = 10 Million.\n\nUnit Conversions\n• 1 km = 1000 m | 1 m = 100 cm | 1 cm = 10 mm\n• 1 kg = 1000 g | 1 L = 1000 mL\n\nRounding Rules\n• To nearest 10: if ones digit is 5 or more, round up; otherwise round down.",
                detailedNotesHi = "स्थानीय मान पद्धतियाँ\n• भारतीय पद्धति: इकाई, दहाई, सैकड़ा | हजार, दस हजार | लाख, दस लाख | करोड़।\n• अंतरराष्ट्रीय पद्धति: हर तीन अंक का समूह बनता है—हजार, मिलियन, बिलियन।\n• 1 लाख = 100 हजार | 1 मिलियन = 10 लाख | 1 करोड़ = 10 मिलियन।\n\nइकाई परिवर्तन\n• 1 किमी = 1000 मी | 1 मी = 100 सेमी | 1 सेमी = 10 मिमी\n• 1 किग्रा = 1000 ग्राम | 1 लीटर = 1000 मिली",
                quickRevisionEn = "• 1 Million = 10 Lakh\n• 1 Crore = 10 Million\n• 1 km = 1,00,000 cm\n• Greatest 4-digit number = 9999",
                quickRevisionHi = "• 1 मिलियन = 10 लाख\n• 1 करोड़ = 10 मिलियन\n• 1 किमी = 1,00,000 सेमी\n• 4 अंकों की सबसे बड़ी संख्या = 9999",
                textbookRefEn = "NCERT Mathematics Class 6 – Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी गणित कक्षा 6 – पाठ 1 (नमूना सारांश)",
                addedAt = now - 86_400_000L * 5
            ),
            mcqs = listOf(
                McqEntity(chapterId = 0, questionEn = "How many lakhs make 1 million?", questionHi = "1 मिलियन में कितने लाख होते हैं?", optionAEn = "1 lakh", optionAHi = "1 लाख", optionBEn = "10 lakhs", optionBHi = "10 लाख", optionCEn = "100 lakhs", optionCHi = "100 लाख", optionDEn = "1000 lakhs", optionDHi = "1000 लाख", correctIndex = 1, explanationEn = "1,000,000 equals 10,00,000 which is 10 lakhs.", explanationHi = "1,000,000 का मान 10,00,000 अर्थात् 10 लाख होता है।")
            )
        )

        addFullChapter(
            dao, subjectIds, 6, "History",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "What, Where, How and When?",
                titleHi = "क्या, कब, कहाँ और कैसे?",
                shortNotesEn = "• Early settlements grew along rivers like the Narmada and Indus.\n• Historians study manuscripts, inscriptions, and archaeological remains.\n• Manuscripts were written on palm leaves or birch bark; inscriptions were carved on stone or metal.\n• Dates are counted using BCE (Before Common Era) and CE (Common Era).",
                shortNotesHi = "• आरंभिक बस्तियाँ नर्मदा और सिंधु जैसी नदियों के किनारे बसीं।\n• इतिहासकार पांडुलिपियों, अभिलेखों और पुरातात्विक अवशेषों का अध्ययन करते हैं।\n• पांडुलिपियाँ ताड़पत्र या भोजपत्र पर लिखी जाती थीं; अभिलेख पत्थर या धातु पर उत्कीर्ण होते थे।\n• तिथियाँ ईसा पूर्व (BCE) और ईस्वी (CE) में गिनी जाती हैं।",
                detailedNotesEn = "Sources of History\n• Manuscripts: Handwritten books on palm leaves or Himalayan birch bark.\n• Inscriptions: Durable records engraved on hard surfaces like stone pillars or metal plates.\n• Archaeology: Excavation of tools, pots, coins, bones, and ruins to learn about everyday life.\n\nName of Our Land\n• 'India' comes from the river Indus (called Sindhu in Sanskrit).\n• 'Bharata' was used for a group of people living in the northwest, mentioned in the Rigveda.",
                detailedNotesHi = "इतिहास के प्रमुख स्रोत\n• पांडुलिपियाँ: ताड़ के पत्तों या भोजपत्र की छाल पर हाथ से लिखी पुस्तकें।\n• अभिलेख: पत्थर या धातु जैसी कठोर सतह पर खुदे लेख जो लंबे समय तक सुरक्षित रहते हैं।\n• पुरातत्व: औजार, बर्तन, सिक्के, हड्डियाँ और भवनों के अवशेषों की खुदाई।\n\nहमारे देश का नाम\n• 'इंडिया' शब्द इंडस (सिंधु) से निकला है।\n• 'भारत' नाम उत्तर-पश्चिम में रहने वाले एक समूह के लिए ऋग्वेद में मिलता है।",
                quickRevisionEn = "• Manuscripts = Palm leaves / birch bark\n• Inscriptions = Stone / metal\n• Rigveda mentions 'Bharata'\n• Narmada: early gatherers",
                quickRevisionHi = "• पांडुलिपि = ताड़पत्र / भोजपत्र\n• अभिलेख = पत्थर / धातु\n• ऋग्वेद में 'भारत' का उल्लेख\n• नर्मदा तट: आरंभिक संग्राहक",
                textbookRefEn = "NCERT Our Pasts – I, Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी हमारे अतीत – I, पाठ 1 (नमूना सारांश)",
                addedAt = now - 86_400_000L * 6
            )
        )

        addFullChapter(
            dao, subjectIds, 6, "Geography",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "The Earth in the Solar System",
                titleHi = "सौरमंडल में पृथ्वी",
                shortNotesEn = "• The Solar System consists of the Sun, eight planets, satellites, asteroids, and meteoroids.\n• Order of planets from Sun: Mercury, Venus, Earth, Mars, Jupiter, Saturn, Uranus, Neptune.\n• Earth is called the 'Blue Planet' because two-thirds of its surface is covered by water.\n• The Moon is Earth's only natural satellite and takes about 27 days to orbit Earth.",
                shortNotesHi = "• सौरमंडल में सूर्य, आठ ग्रह, उपग्रह, क्षुद्रग्रह और उल्कापिंड शामिल हैं।\n• सूर्य से दूरी के क्रम में ग्रह: बुध, शुक्र, पृथ्वी, मंगल, बृहस्पति, शनि, यूरेनस, नेप्च्यून।\n• दो-तिहाई भाग जल से ढका होने के कारण पृथ्वी को 'नीला ग्रह' कहते हैं।\n• चंद्रमा पृथ्वी का एकमात्र प्राकृतिक उपग्रह है।",
                detailedNotesEn = "Celestial Bodies\n• Stars emit their own heat and light (e.g., the Sun).\n• Planets do not have their own light; they reflect sunlight.\n• Inner planets (Mercury, Venus, Earth, Mars) are rocky and close to the Sun.\n• Outer planets (Jupiter, Saturn, Uranus, Neptune) are large gas/ice giants.",
                detailedNotesHi = "खगोलीय पिंड\n• तारे अपनी ऊष्मा और प्रकाश स्वयं उत्पन्न करते हैं (जैसे सूर्य)।\n• ग्रह अपना प्रकाश उत्पन्न नहीं करते, वे तारों के प्रकाश से चमकते हैं।\n• आंतरिक ग्रह चट्टानों से बने होते हैं, जबकि बाहरी ग्रह विशाल गैसीय होते हैं।",
                quickRevisionEn = "• Nearest planet to Sun: Mercury\n• Earth's twin: Venus\n• Blue Planet: Earth\n• Asteroid belt: Between Mars & Jupiter",
                quickRevisionHi = "• सूर्य के सबसे निकट: बुध\n• पृथ्वी का जुड़वाँ ग्रह: शुक्र\n• नीला ग्रह: पृथ्वी\n• क्षुद्रग्रह पट्टी: मंगल और बृहस्पति के बीच",
                textbookRefEn = "NCERT The Earth: Our Habitat, Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी पृथ्वी: हमारा आवास, पाठ 1 (नमूना सारांश)",
                addedAt = now - 86_400_000L * 7
            )
        )

        addFullChapter(
            dao, subjectIds, 6, "Political Science / Civics",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Understanding Diversity",
                titleHi = "विविधता की समझ",
                shortNotesEn = "• Diversity includes differences in language, food, festivals, religion, and customs.\n• Geography and history shape local culture and livelihoods.\n• 'Unity in Diversity' describes how India stays united while respecting differences.",
                shortNotesHi = "• विविधता में भाषा, भोजन, त्योहार, धर्म और रीति-रिवाजों की भिन्नता शामिल है।\n• भूगोल और इतिहास स्थानीय संस्कृति को आकार देते हैं।\n• 'विविधता में एकता' भारत की पहचान है।",
                detailedNotesEn = "How Geography Shapes Diversity\n• Ladakh is a cold desert region known for Pashmina wool and trade routes.\n• Kerala is a coastal state rich in spices, fishing, and backwaters.\n• Both regions show how environment and history enrich Indian culture.",
                detailedNotesHi = "भूगोल और विविधता का संबंध\n• लद्दाख एक ठंडा मरुस्थल है जो पश्मीना ऊन और व्यापार के लिए प्रसिद्ध है।\n• केरल एक तटीय राज्य है जो मसालों और मत्स्य पालन के लिए जाना जाता है।",
                quickRevisionEn = "• Diversity ≠ Inequality\n• Ladakh: Cold desert\n• Kerala: Coastal spice region\n• Unity in Diversity: strength of India",
                quickRevisionHi = "• विविधता ≠ असमानता\n• लद्दाख: ठंडा मरुस्थल\n• केरल: मसालों का तटीय राज्य",
                textbookRefEn = "NCERT Social and Political Life – I, Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी सामाजिक एवं राजनीतिक जीवन – I, पाठ 1 (नमूना सारांश)",
                addedAt = now - 86_400_000L * 8
            )
        )

        // CLASS 7
        addFullChapter(
            dao, subjectIds, 7, "Science",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Nutrition in Plants",
                titleHi = "पादपों में पोषण",
                shortNotesEn = "• Autotrophs (green plants) make their own food via photosynthesis.\n• Heterotrophs depend on other organisms for food.\n• Photosynthesis formula: CO₂ + Water → (Sunlight, Chlorophyll) → Carbohydrate + O₂.\n• Stomata on leaves allow exchange of gases.",
                shortNotesHi = "• स्वपोषी (हरे पौधे) प्रकाश संश्लेषण द्वारा अपना भोजन स्वयं बनाते हैं।\n• विषमपोषी भोजन के लिए अन्य जीवों पर निर्भर रहते हैं।\n• प्रकाश संश्लेषण: कार्बन डाइऑक्साइड + जल → (सूर्य का प्रकाश, क्लोरोफिल) → कार्बोहाइड्रेट + ऑक्सीजन।\n• पत्तियों के रंध्र (स्टोमेटा) गैसों का आदान-प्रदान करते हैं।",
                detailedNotesEn = "Modes of Nutrition\n• Autotrophic: Plants synthesize glucose using sunlight, water, CO₂, and chlorophyll.\n• Parasitic: Cuscuta (Amarbel) absorbs nutrients from a host plant.\n• Insectivorous: Pitcher plant traps insects to meet nitrogen needs.\n• Saprotrophic: Fungi grow on dead and decaying matter.\n• Symbiotic: Lichens (algae + fungus) and Rhizobium bacteria in legume roots.",
                detailedNotesHi = "पोषण की विधियाँ\n• स्वपोषी: हरे पौधे सूर्य के प्रकाश और क्लोरोफिल से ग्लूकोज बनाते हैं।\n• परजीवी: अमरबेल जैसे पौधे परपोषी से भोजन लेते हैं।\n• कीटभक्षी: घटपर्णी (पिचर प्लांट) नाइट्रोजन की पूर्ति के लिए कीटों को पकड़ता है।\n• मृतजीवी: कवक मृत और सड़े पदार्थों से पोषण लेते हैं।\n• सहजीवी: लाइकेन (शैवाल + कवक) और राइजोबियम जीवाणु।",
                quickRevisionEn = "• Green pigment: Chlorophyll\n• Tiny pores on leaves: Stomata\n• Parasite example: Cuscuta\n• Nitrogen fixer: Rhizobium",
                quickRevisionHi = "• हरा वर्णक: क्लोरोफिल\n• पत्तियों के सूक्ष्म छिद्र: रंध्र\n• परजीवी: अमरबेल\n• नाइट्रोजन स्थिरीकरण: राइजोबियम",
                textbookRefEn = "NCERT Science Class 7 – Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी विज्ञान कक्षा 7 – पाठ 1 (नमूना सारांश)",
                isPopular = true, addedAt = now - 86_400_000L * 3
            ),
            mcqs = listOf(
                McqEntity(chapterId = 0, questionEn = "Which gas is released during photosynthesis?", questionHi = "प्रकाश संश्लेषण के दौरान कौन-सी गैस निकलती है?", optionAEn = "Carbon dioxide", optionAHi = "कार्बन डाइऑक्साइड", optionBEn = "Nitrogen", optionBHi = "नाइट्रोजन", optionCEn = "Oxygen", optionCHi = "ऑक्सीजन", optionDEn = "Hydrogen", optionDHi = "हाइड्रोजन", correctIndex = 2, explanationEn = "Plants take in CO₂ and release O₂ during photosynthesis.", explanationHi = "पौधे CO₂ लेते हैं और ऑक्सीजन गैस मुक्त करते हैं।")
            )
        )

        addFullChapter(
            dao, subjectIds, 7, "Mathematics",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Integers",
                titleHi = "पूर्णांक",
                shortNotesEn = "• Integers include negative numbers, zero, and positive numbers.\n• Product of two like signs is positive (+); two unlike signs is negative (−).\n• Closure, commutative, associative, and distributive properties simplify calculations.",
                shortNotesHi = "• पूर्णांकों में ऋणात्मक संख्याएँ, शून्य और धनात्मक संख्याएँ शामिल होती हैं।\n• समान चिह्नों का गुणनफल धनात्मक (+) और विपरीत चिह्नों का ऋणात्मक (−) होता है।\n• संवृत, क्रमविनिमेय, साहचर्य और वितरण गुण गणना को आसान बनाते हैं।",
                detailedNotesEn = "Key Properties\n• Additive identity: a + 0 = a\n• Multiplicative identity: a × 1 = a\n• Distributive property: a × (b + c) = a × b + a × c\n• Division by zero is not defined.",
                detailedNotesHi = "प्रमुख गुणधर्म\n• योज्य तत्समक: a + 0 = a\n• गुणन तत्समक: a × 1 = a\n• वितरण गुण: a × (b + c) = a × b + a × c\n• शून्य से विभाजन परिभाषित नहीं है।",
                quickRevisionEn = "• (−a) × (−b) = +ab\n• (−a) × (+b) = −ab\n• Additive identity = 0\n• Multiplicative identity = 1",
                quickRevisionHi = "• (−a) × (−b) = +ab\n• (−a) × (+b) = −ab\n• योज्य तत्समक = 0\n• गुणन तत्समक = 1",
                textbookRefEn = "NCERT Mathematics Class 7 – Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी गणित कक्षा 7 – पाठ 1 (नमूना सारांश)",
                addedAt = now - 86_400_000L * 9
            )
        )

        // CLASS 8
        addFullChapter(
            dao, subjectIds, 8, "Science",
            ChapterEntity(
                subjectId = 0, chapterNumber = 8,
                titleEn = "Force and Pressure",
                titleHi = "बल तथा दाब",
                shortNotesEn = "• A push or pull on an object is called a force.\n• Forces can change state of motion, direction, speed, or shape.\n• Contact forces: muscular, friction. Non-contact forces: gravitational, electrostatic, magnetic.\n• Pressure = Force ÷ Area (SI unit: Pascal, Pa).",
                shortNotesHi = "• किसी वस्तु पर लगने वाले धक्के या खिंचाव को बल कहते हैं।\n• बल गति, दिशा, चाल या आकार बदल सकता है।\n• संपर्क बल: पेशीय, घर्षण। असंपर्क बल: गुरुत्वाकर्षण, स्थिरवैद्युत, चुंबकीय।\n• दाब = बल ÷ क्षेत्रफल (SI मात्रक: पास्कल, Pa)।",
                detailedNotesEn = "Effects and Types of Force\n• Forces acting in the same direction add up; opposite forces subtract.\n• Net force is zero when equal forces act in opposite directions.\n\nPressure in Liquids and Gases\n• Smaller contact area produces greater pressure for the same force (e.g., sharp knife, pointed nail).\n• Liquids exert pressure on the walls of their container and pressure increases with depth.\n• Atmospheric pressure is caused by the weight of air column above us.",
                detailedNotesHi = "बल के प्रभाव और प्रकार\n• एक ही दिशा में लगने वाले बल जुड़ जाते हैं; विपरीत दिशा के बल घटते हैं।\n• बराबर और विपरीत बल लगाने पर परिणामी बल शून्य होता है।\n\nद्रवों और गैसों में दाब\n• क्षेत्रफल कम होने पर समान बल से अधिक दाब उत्पन्न होता है (जैसे नुकीली कील)।\n• द्रव बर्तन की दीवारों पर दाब डालते हैं और गहराई बढ़ने पर दाब बढ़ता है।",
                quickRevisionEn = "• Force unit: Newton (N)\n• Pressure = Force / Area\n• Pressure unit: Pascal (Pa)\n• Less area = More pressure",
                quickRevisionHi = "• बल का मात्रक: न्यूटन (N)\n• दाब = बल / क्षेत्रफल\n• दाब का मात्रक: पास्कल (Pa)\n• कम क्षेत्रफल = अधिक दाब",
                textbookRefEn = "NCERT Science Class 8 – Force and Pressure (Sample Summary)",
                textbookRefHi = "एनसीईआरटी विज्ञान कक्षा 8 – बल तथा दाब (नमूना सारांश)",
                isPopular = true, addedAt = now - 86_400_000L * 2
            ),
            mcqs = listOf(
                McqEntity(chapterId = 0, questionEn = "Which of the following is a non-contact force?", questionHi = "निम्न में से कौन-सा एक असंपर्क बल है?", optionAEn = "Friction", optionAHi = "घर्षण बल", optionBEn = "Muscular force", optionBHi = "पेशीय बल", optionCEn = "Magnetic force", optionCHi = "चुंबकीय बल", optionDEn = "Tension force", optionDHi = "तनाव बल", correctIndex = 2, explanationEn = "Magnetic force acts at a distance without physical contact.", explanationHi = "चुंबकीय बल बिना भौतिक संपर्क के दूरी से कार्य करता है।")
            )
        )

        addFullChapter(
            dao, subjectIds, 8, "Geography",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Resources",
                titleHi = "संसाधन",
                shortNotesEn = "• Anything that satisfies a human need and has utility/value is a resource.\n• Three main types: Natural, Human-made, and Human resources.\n• Sustainable development balances present needs with conservation for future generations.",
                shortNotesHi = "• प्रत्येक वस्तु जिसका उपयोग मानवीय आवश्यकता पूरी करने में होता है, संसाधन है।\n• तीन मुख्य प्रकार: प्राकृतिक, मानव निर्मित और मानव संसाधन।\n• सतत पोषणीय विकास वर्तमान आवश्यकताओं और भविष्य की सुरक्षा के बीच संतुलन है।",
                detailedNotesEn = "Classification of Natural Resources\n• Renewable resources renew quickly (solar, wind).\n• Non-renewable resources have limited stocks (coal, petroleum, natural gas).\n\nPrinciples of Conservation\n• Reduce consumption, Reuse items, and Recycle materials.\n• Protect biodiversity and minimize environmental damage.",
                detailedNotesHi = "प्राकृतिक संसाधनों का वर्गीकरण\n• नवीकरणीय संसाधन शीघ्र पुनः पूरित होते हैं (सौर, पवन ऊर्जा)।\n• अनवीकरणीय संसाधनों का भंडार सीमित है (कोयला, पेट्रोलियम)।\n\nसंरक्षण के सिद्धांत\n• उपयोग कम करें, पुनः उपयोग करें और पुनः चक्रण करें (Reduce, Reuse, Recycle)।",
                quickRevisionEn = "• Utility gives a substance value\n• 3 Rs: Reduce, Reuse, Recycle\n• Solar & wind = Renewable",
                quickRevisionHi = "• उपयोगिता वस्तु को मूल्य देती है\n• 3R: कम उपयोग, पुनः उपयोग, पुनः चक्रण\n• सौर एवं पवन = नवीकरणीय",
                textbookRefEn = "NCERT Resources and Development Class 8 – Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी संसाधन एवं विकास कक्षा 8 – पाठ 1 (नमूना सारांश)",
                addedAt = now - 86_400_000L * 10
            )
        )

        // CLASS 9
        addFullChapter(
            dao, subjectIds, 9, "Science",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Matter in Our Surroundings",
                titleHi = "हमारे आस-पास के पदार्थ",
                shortNotesEn = "• Matter is made of tiny particles with spaces between them, constantly moving and attracting each other.\n• Three states: Solid, Liquid, Gas.\n• Evaporation causes cooling because fast-moving surface particles absorb latent heat.",
                shortNotesHi = "• पदार्थ अत्यंत छोटे कणों से बना है जिनके बीच रिक्त स्थान होता है और वे निरंतर गतिशील रहते हैं।\n• तीन अवस्थाएँ: ठोस, द्रव, गैस।\n• वाष्पीकरण से शीतलता आती है क्योंकि सतह के कण गुप्त ऊष्मा अवशोषित करते हैं।",
                detailedNotesEn = "Change of State\n• Temperature (melting/boiling) and pressure can change state of matter.\n• Kelvin scale: K = °C + 273.15 (0°C ≈ 273 K).\n• Sublimation: Solid directly turns into gas without becoming liquid (e.g., camphor, naphthalene).\n\nFactors Affecting Evaporation\n• Increases with: higher surface area, higher temperature, higher wind speed.\n• Decreases with: higher humidity.",
                detailedNotesHi = "अवस्था परिवर्तन\n• तापमान और दाब बदलकर पदार्थ की अवस्था बदली जा सकती है।\n• केल्विन पैमाना: K = °C + 273।\n• ऊर्ध्वपातन: ठोस का बिना द्रव बने सीधे गैस में बदलना (जैसे कपूर, नेफ्थलीन)।\n\nवाष्पीकरण को प्रभावित करने वाले कारक\n• सतह क्षेत्र, तापमान और हवा की गति बढ़ने से वाष्पीकरण बढ़ता है।\n• आर्द्रता बढ़ने से वाष्पीकरण घटता है।",
                quickRevisionEn = "• 0°C = 273 K | 100°C = 373 K\n• Sublimation: Solid ↔ Gas\n• Evaporation causes cooling",
                quickRevisionHi = "• 0°C = 273 K | 100°C = 373 K\n• ऊर्ध्वपातन: ठोस ↔ गैस\n• वाष्पीकरण से ठंडक होती है",
                textbookRefEn = "NCERT Science Class 9 – Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी विज्ञान कक्षा 9 – पाठ 1 (नमूना सारांश)",
                isPopular = true, addedAt = now - 86_400_000L * 2
            ),
            questions = listOf(
                QuestionEntity(chapterId = 0, questionEn = "Why does a desert cooler cool better on a hot dry day?", questionHi = "गर्म शुष्क दिन में कूलर अधिक ठंडक क्यों देता है?", answerEn = "High temperature and low humidity speed up evaporation of water, which absorbs heat from the surrounding air and cools it effectively.", answerHi = "अधिक तापमान और कम आर्द्रता के कारण जल का वाष्पीकरण तेजी से होता है, जिससे आस-पास की ऊष्मा अवशोषित होकर ठंडक मिलती है।", marks = 3)
            ),
            mcqs = listOf(
                McqEntity(chapterId = 0, questionEn = "Convert 25°C to Kelvin (approx).", questionHi = "25°C को केल्विन में बदलें (लगभग)।", optionAEn = "248 K", optionAHi = "248 K", optionBEn = "273 K", optionBHi = "273 K", optionCEn = "298 K", optionCHi = "298 K", optionDEn = "325 K", optionDHi = "325 K", correctIndex = 2, explanationEn = "K = °C + 273 = 25 + 273 = 298 K.", explanationHi = "K = °C + 273 = 25 + 273 = 298 K।")
            )
        )

        addFullChapter(
            dao, subjectIds, 9, "History",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "The French Revolution",
                titleHi = "फ्रांसीसी क्रांति",
                shortNotesEn = "• Began on 14 July 1789 with the storming of the Bastille.\n• French society was divided into Three Estates; only the Third Estate paid taxes.\n• Declaration of the Rights of Man and Citizen established liberty, equality, and fraternity ideals.",
                shortNotesHi = "• 14 जुलाई 1789 को बास्तील किले के पतन के साथ फ्रांसीसी क्रांति शुरू हुई।\n• समाज तीन एस्टेट में बँटा था; केवल तीसरा एस्टेट ही कर चुकाता था।\n• मानव एवं नागरिक अधिकार घोषणापत्र ने स्वतंत्रता, समानता और बंधुत्व के विचार दिए।",
                detailedNotesEn = "Causes of the Revolution\n• Social: Clergy (1st) and Nobility (2nd) enjoyed birth privileges; Third Estate (peasants, workers, middle class) bore all taxes.\n• Economic: Empty treasury, war debts, subsistence crisis from bad harvests.\n• Political: Weak leadership of Louis XVI and influence of Enlightenment thinkers (Rousseau, Montesquieu, Locke).\n\nKey Outcomes\n• End of feudal privileges and absolute monarchy in France.\n• Rise of democratic rights and later Napoleon Bonaparte.",
                detailedNotesHi = "क्रांति के कारण\n• सामाजिक: प्रथम और द्वितीय एस्टेट को विशेषाधिकार प्राप्त थे, कर का बोझ तीसरे एस्टेट पर था।\n• आर्थिक: खाली राजकोष, युद्ध ऋण और अनाज की कमी से जीविका संकट।\n• दार्शनिक: लॉक, रूसो और मोंटेस्क्यू के विचारों ने जनचेतना बढ़ाई।",
                quickRevisionEn = "• 14 July 1789: Bastille stormed\n• Author of 'The Social Contract': Rousseau\n• Tax payers: Third Estate",
                quickRevisionHi = "• 14 जुलाई 1789: बास्तील का पतन\n• 'द सोशल कॉन्ट्रैक्ट': रूसो\n• करदाता वर्ग: तीसरा एस्टेट",
                textbookRefEn = "NCERT India and the Contemporary World – I, Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी भारत और समकालीन विश्व – I, पाठ 1 (नमूना सारांश)",
                addedAt = now - 86_400_000L * 4
            )
        )
    }
}
