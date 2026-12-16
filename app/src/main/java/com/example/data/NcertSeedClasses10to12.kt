package com.example.data

internal object NcertSeedClasses10to12 {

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
        // CLASS 10 - Science
        addFullChapter(
            dao, subjectIds, 10, "Science",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Chemical Reactions and Equations",
                titleHi = "रासायनिक अभिक्रियाएँ एवं समीकरण",
                shortNotesEn = "• Chemical reactions form new substances with new properties.\n• Equations must be balanced to satisfy the Law of Conservation of Mass.\n• Main types: Combination, Decomposition, Displacement, Double Displacement, and Redox.\n• Corrosion and rancidity are everyday oxidation effects.",
                shortNotesHi = "• रासायनिक अभिक्रिया में नए गुणों वाले नए पदार्थ बनते हैं।\n• द्रव्यमान संरक्षण के नियम का पालन करने हेतु समीकरण संतुलित किया जाता है।\n• मुख्य प्रकार: संयोजन, वियोजन, विस्थापन, द्विविस्थापन और रेडॉक्स अभिक्रिया।\n• संक्षारण और विकृतगंधिता दैनिक जीवन में उपचयन (ऑक्सीकरण) के प्रभाव हैं।",
                detailedNotesEn = "Signs of a Chemical Reaction\n• Change in state, colour, temperature, or evolution of a gas.\n\nTypes of Chemical Reactions\n• Combination: A + B → AB (e.g., CaO + H₂O → Ca(OH)₂ + heat).\n• Decomposition: AB → A + B (thermal, electrolytic, or photolytic).\n• Displacement: More reactive element displaces less reactive element (Fe + CuSO₄ → FeSO₄ + Cu).\n• Double Displacement: Exchange of ions forming a precipitate (Na₂SO₄ + BaCl₂ → BaSO₄↓ + 2NaCl).\n• Redox: Oxidation (gain of O / loss of H) and Reduction (loss of O / gain of H) occur together.\n\nPrevention of Corrosion & Rancidity\n• Corrosion: Painting, oiling, galvanisation.\n• Rancidity: Antioxidants, airtight containers, flushing chip bags with nitrogen gas.",
                detailedNotesHi = "रासायनिक अभिक्रिया की पहचान\n• अवस्था में परिवर्तन, रंग में परिवर्तन, गैस का उत्सर्जन, तापमान में परिवर्तन।\n\nअभिक्रियाओं के प्रकार\n• संयोजन: दो या अधिक अभिकारक मिलकर एक उत्पाद बनाते हैं।\n• वियोजन: एक अभिकारक टूटकर छोटे उत्पाद बनाता है (ऊष्मीय, विद्युत या प्रकाशीय)।\n• विस्थापन: अधिक क्रियाशील तत्व कम क्रियाशील तत्व को विस्थापित करता है।\n• रेडॉक्स: उपचयन और अपचयन एक साथ होते हैं।\n\nदैनिक जीवन में प्रभाव\n• संक्षारण रोकने के लिए पेंट, तेल या यशदलेपन (गैल्वनीकरण)।\n• विकृतगंधिता रोकने के लिए चिप्स के पैकेट में नाइट्रोजन गैस भरी जाती है।",
                quickRevisionEn = "• Law of Conservation of Mass → Balance equations\n• Exothermic: releases heat (respiration)\n• Endothermic: absorbs heat (photosynthesis)\n• Chips bags: Nitrogen gas prevents rancidity",
                quickRevisionHi = "• द्रव्यमान संरक्षण नियम → संतुलित समीकरण\n• ऊष्माक्षेपी: ऊष्मा निकलती है (श्वसन)\n• ऊष्माशोषी: ऊष्मा अवशोषित होती है\n• चिप्स की थैली: नाइट्रोजन गैस",
                textbookRefEn = "NCERT Science Class 10 – Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी विज्ञान कक्षा 10 – पाठ 1 (नमूना सारांश)",
                isPopular = true, addedAt = now - 3_600_000L * 4
            ),
            questions = listOf(
                QuestionEntity(chapterId = 0, questionEn = "Why is respiration considered an exothermic reaction?", questionHi = "श्वसन को ऊष्माक्षेपी अभिक्रिया क्यों कहते हैं?", answerEn = "During respiration, glucose combines with oxygen in our cells to produce CO₂, water, and releases energy (heat). Because energy is released, it is exothermic.", answerHi = "श्वसन के दौरान कोशिकाओं में ग्लूकोज ऑक्सीजन से जुड़कर CO₂, जल और ऊर्जा (ऊष्मा) मुक्त करता है, इसलिए यह ऊष्माक्षेपी अभिक्रिया है।", marks = 2),
                QuestionEntity(chapterId = 0, questionEn = "Why are oil and fat containing food items flushed with nitrogen?", questionHi = "तेल एवं वसायुक्त खाद्य पदार्थों को नाइट्रोजन से प्रभावित क्यों किया जाता है?", answerEn = "Nitrogen is an inert gas that prevents oxidation (rancidity) of fats and oils, keeping the food fresh and free from bad smell or taste.", answerHi = "नाइट्रोजन एक अक्रिय गैस है जो तेल और वसा का उपचयन (विकृतगंधिता) होने से रोकती है जिससे भोजन खराब नहीं होता।", marks = 3)
            ),
            mcqs = listOf(
                McqEntity(chapterId = 0, questionEn = "In Fe + CuSO₄ → FeSO₄ + Cu, which type of reaction occurs?", questionHi = "Fe + CuSO₄ → FeSO₄ + Cu किस प्रकार की अभिक्रिया है?", optionAEn = "Combination", optionAHi = "संयोजन", optionBEn = "Displacement", optionBHi = "विस्थापन", optionCEn = "Decomposition", optionCHi = "वियोजन", optionDEn = "Double displacement", optionDHi = "द्विविस्थापन", correctIndex = 1, explanationEn = "Iron is more reactive than copper and displaces it from CuSO₄ solution.", explanationHi = "आयरन कॉपर से अधिक क्रियाशील होने के कारण उसे विस्थापित कर देता है।"),
                McqEntity(chapterId = 0, questionEn = "Which gas is filled in packets of fried chips to prevent rancidity?", questionHi = "विकृतगंधिता रोकने के लिए चिप्स के पैकेट में कौन-सी गैस भरी जाती है?", optionAEn = "Oxygen", optionAHi = "ऑक्सीजन", optionBEn = "Hydrogen", optionBHi = "हाइड्रोजन", optionCEn = "Nitrogen", optionCHi = "नाइट्रोजन", optionDEn = "Chlorine", optionDHi = "क्लोरीन", correctIndex = 2, explanationEn = "Nitrogen acts as an antioxidant preventing fat oxidation.", explanationHi = "नाइट्रोजन उपचयन को रोकने का कार्य करती है।")
            )
        )

        addFullChapter(
            dao, subjectIds, 10, "Mathematics",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Real Numbers",
                titleHi = "वास्तविक संख्याएँ",
                shortNotesEn = "• Fundamental Theorem of Arithmetic: every composite number can be uniquely factorised into primes.\n• For two positive integers a and b: HCF(a, b) × LCM(a, b) = a × b.\n• Proof by contradiction is used to show √2, √3, and √5 are irrational.",
                shortNotesHi = "• अंकगणित की आधारभूत प्रमेय: प्रत्येक भाज्य संख्या को अभाज्य संख्याओं के गुणनफल के रूप में अद्वितीय रूप से व्यक्त किया जा सकता है।\n• दो धनात्मक पूर्णांकों a और b के लिए: HCF(a, b) × LCM(a, b) = a × b।\n• √2, √3, √5 को अपरिमेय सिद्ध करने में विरोधाभास विधि का उपयोग होता है।",
                detailedNotesEn = "Prime Factorisation Method\n• HCF = product of smallest power of each common prime factor.\n• LCM = product of greatest power of each prime factor involved.\n• Note: The relation HCF × LCM = a × b holds strictly for TWO numbers, not three.",
                detailedNotesHi = "अभाज्य गुणनखंडन विधि\n• HCF = उभयनिष्ठ अभाज्य गुणनखंडों की सबसे छोटी घात का गुणनफल।\n• LCM = सभी अभाज्य गुणनखंडों की सबसे बड़ी घात का गुणनफल।\n• ध्यान दें: HCF × LCM = a × b केवल दो संख्याओं के लिए सत्य है।",
                quickRevisionEn = "• HCF(a,b) × LCM(a,b) = a × b\n• Only even prime number = 2\n• √p is irrational if p is prime",
                quickRevisionHi = "• HCF × LCM = a × b\n• एकमात्र सम अभाज्य संख्या = 2\n• यदि p अभाज्य है तो √p अपरिमेय है",
                textbookRefEn = "NCERT Mathematics Class 10 – Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी गणित कक्षा 10 – पाठ 1 (नमूना सारांश)",
                isPopular = true, addedAt = now - 3_600_000L * 8
            ),
            mcqs = listOf(
                McqEntity(chapterId = 0, questionEn = "If HCF(a, b) = 9 and a × b = 2700, find LCM(a, b).", questionHi = "यदि HCF(a, b) = 9 और a × b = 2700 है, तो LCM(a, b) ज्ञात करें।", optionAEn = "200", optionAHi = "200", optionBEn = "300", optionBHi = "300", optionCEn = "400", optionCHi = "400", optionDEn = "900", optionDHi = "900", correctIndex = 1, explanationEn = "LCM = (a × b) / HCF = 2700 / 9 = 300.", explanationHi = "LCM = 2700 ÷ 9 = 300।")
            )
        )

        addFullChapter(
            dao, subjectIds, 10, "History",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "The Rise of Nationalism in Europe",
                titleHi = "यूरोप में राष्ट्रवाद का उदय",
                shortNotesEn = "• Nationalism emerged in 19th-century Europe transforming monarchies into nation-states.\n• Napoleonic Code (1804) abolished birth privileges and established equality before law.\n• Unification of Italy led by Mazzini, Cavour, and Garibaldi; Germany unified by Otto von Bismarck.",
                shortNotesHi = "• 19वीं सदी में यूरोप में राष्ट्रवाद ने राजतंत्रों को राष्ट्र-राज्यों में बदला।\n• नेपोलियन संहिता (1804) ने जन्म आधारित विशेषाधिकार समाप्त किए।\n• इटली के एकीकरण में मैत्सिनी, कावूर व गैरीबाल्डी तथा जर्मनी में बिस्मार्क का योगदान था।",
                detailedNotesEn = "Key Milestones\n• 1815: Treaty of Vienna reversed Napoleon's changes.\n• 1834: Zollverein customs union formed in Prussia.\n• 1861: Victor Emmanuel II proclaimed King of united Italy.\n• 1871: Kaiser William I proclaimed German Emperor at Versailles.",
                detailedNotesHi = "प्रमुख घटनाएँ\n• 1815: वियना संधि द्वारा नेपोलियन के बदलाव उलटे गए।\n• 1834: ज़ॉलवेराइन शुल्क संघ की स्थापना।\n• 1861: विक्टर इमैनुएल II एकीकृत इटली के राजा बने।\n• 1871: जर्मनी का एकीकरण पूर्ण हुआ।",
                quickRevisionEn = "• 1804: Civil Code (Napoleon)\n• 1815: Treaty of Vienna\n• Germany: Bismarck • Italy: Cavour/Mazzini",
                quickRevisionHi = "• 1804: नेपोलियन संहिता\n• 1815: वियना संधि\n• जर्मनी: बिस्मार्क • इटली: मैत्सिनी/कावूर",
                textbookRefEn = "NCERT India and the Contemporary World – II, Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी भारत और समकालीन विश्व – II, पाठ 1 (नमूना सारांश)",
                addedAt = now - 86_400_000L * 1
            )
        )

        addFullChapter(
            dao, subjectIds, 10, "Geography",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Resources and Development",
                titleHi = "संसाधन एवं विकास",
                shortNotesEn = "• Resource planning ensures equitable and sustainable use across regions.\n• Agenda 21 (Rio Earth Summit, 1992) promotes global sustainable development.\n• Major Indian soils: Alluvial, Black (Regur), Red & Yellow, Laterite, Arid, and Forest soils.",
                shortNotesHi = "• संसाधन नियोजन से संसाधनों का संतुलित और सतत उपयोग संभव होता है।\n• एजेंडा 21 (रियो पृथ्वी सम्मेलन, 1992) सतत विकास को बढ़ावा देता है।\n• भारत की प्रमुख मृदाएँ: जलोढ़, काली (रेगुर), लाल व पीली, लैटेराइट, मरुस्थलीय एवं वन मृदा।",
                detailedNotesEn = "Alluvial vs Black Soil\n• Alluvial: Most widespread, very fertile, ideal for wheat, paddy, and sugarcane.\n• Black (Regur): Rich in clay and moisture retention, ideal for cotton cultivation (Deccan Trap).\n• Soil conservation: Contour ploughing, terrace farming, strip cropping, shelter belts.",
                detailedNotesHi = "जलोढ़ बनाम काली मृदा\n• जलोढ़: सर्वाधिक विस्तृत और उपजाऊ, गेहूँ, धान व गन्ने के लिए उपयुक्त।\n• काली (रेगुर): नमी धारण करने में सक्षम, कपास की खेती के लिए सर्वोत्तम।",
                quickRevisionEn = "• Regur soil = Black soil (cotton)\n• 1992 Rio Summit → Agenda 21\n• Soil conservation: Terrace farming",
                quickRevisionHi = "• रेगुर मृदा = काली मृदा (कपास)\n• 1992 रियो सम्मेलन → एजेंडा 21\n• मृदा संरक्षण: सीढ़ीदार खेती",
                textbookRefEn = "NCERT Contemporary India – II, Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी समकालीन भारत – II, पाठ 1 (नमूना सारांश)",
                addedAt = now - 86_400_000L * 2
            )
        )

        addFullChapter(
            dao, subjectIds, 10, "Political Science / Civics",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Power-sharing",
                titleHi = "सत्ता की साझेदारी",
                shortNotesEn = "• Belgium accommodated Dutch, French, and German communities through equal representation and community government.\n• Sri Lanka followed majoritarianism favouring Sinhala speakers, leading to conflict.\n• Four forms: Horizontal (organs), Vertical (levels), Social groups, and Political parties.",
                shortNotesHi = "• बेल्जियम ने सभी समुदायों को समान प्रतिनिधित्व देकर शांति बनाए रखी।\n• श्रीलंका ने बहुसंख्यकवाद अपनाया जिससे गृहयुद्ध जैसी स्थिति बनी।\n• सत्ता की साझेदारी के चार रूप: क्षैतिज, ऊर्ध्वाधर, सामाजिक समूह और राजनीतिक दल।",
                detailedNotesEn = "Why Power-sharing is Desirable\n• Prudential reason: Reduces conflict and ensures political stability.\n• Moral reason: Deepens democracy because citizens have a right to be consulted.",
                detailedNotesHi = "सत्ता की साझेदारी क्यों आवश्यक है\n• युक्तिपरक तर्क: सामाजिक टकराव कम करती है और राजनीतिक स्थिरता लाती है।\n• नैतिक तर्क: लोकतंत्र की आत्मा है क्योंकि जनता की भागीदारी आवश्यक है।",
                quickRevisionEn = "• Horizontal: Legislature, Executive, Judiciary\n• Vertical: Centre → State → Local\n• Belgium: Accommodation model",
                quickRevisionHi = "• क्षैतिज: विधायिका, कार्यपालिका, न्यायपालिका\n• ऊर्ध्वाधर: केंद्र → राज्य → स्थानीय\n• बेल्जियम: समझदारी मॉडल",
                textbookRefEn = "NCERT Democratic Politics – II, Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी लोकतांत्रिक राजनीति – II, पाठ 1 (नमूना सारांश)",
                addedAt = now - 86_400_000L * 3
            )
        )

        addFullChapter(
            dao, subjectIds, 10, "Economics",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Development",
                titleHi = "विकास",
                shortNotesEn = "• People have different—and sometimes conflicting—developmental goals.\n• World Bank compares countries using Per Capita Income (Total Income ÷ Population).\n• UNDP's Human Development Index (HDI) includes health (life expectancy), education, and income.",
                shortNotesHi = "• अलग-अलग लोगों के विकास के लक्ष्य भिन्न और कभी-कभी परस्पर विरोधी होते हैं।\n• विश्व बैंक प्रति व्यक्ति आय (कुल आय ÷ जनसंख्या) से तुलना करता है।\n• यूएनडीपी का मानव विकास सूचकांक (HDI) स्वास्थ्य, शिक्षा और आय को शामिल करता है।",
                detailedNotesEn = "Key Indicators\n• Infant Mortality Rate (IMR): Deaths of infants under 1 year per 1,000 live births.\n• Literacy Rate: Proportion of literate population aged 7 and above.\n• Sustainable development ensures economic progress without exhausting groundwater and non-renewable resources.",
                detailedNotesHi = "प्रमुख सूचक\n• शिशु मृत्यु दर (IMR): प्रति 1000 जीवित बच्चों में एक वर्ष से कम आयु में मृत्यु।\n• साक्षरता दर: 7 वर्ष और उससे अधिक आयु के साक्षर लोगों का अनुपात।\n• धारणीय विकास भावी पीढ़ियों के लिए संसाधनों की रक्षा करता है।",
                quickRevisionEn = "• Per Capita Income = Total Income / Population\n• HDI published by UNDP\n• Health + Education + Income = HDI",
                quickRevisionHi = "• प्रति व्यक्ति आय = कुल आय / जनसंख्या\n• HDI जारीकर्ता: UNDP\n• स्वास्थ्य + शिक्षा + आय = HDI",
                textbookRefEn = "NCERT Understanding Economic Development, Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी आर्थिक विकास की समझ, पाठ 1 (नमूना सारांश)",
                addedAt = now - 86_400_000L * 4
            )
        )

        // CLASS 11
        addFullChapter(
            dao, subjectIds, 11, "Physics",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Units and Measurements",
                titleHi = "मात्रक और मापन",
                shortNotesEn = "• Seven SI base units: metre (m), kilogram (kg), second (s), ampere (A), kelvin (K), mole (mol), candela (cd).\n• Significant figures indicate precision of a measured value.\n• Dimensional analysis checks correctness of physical equations and converts units.",
                shortNotesHi = "• सात मूल SI मात्रक: मीटर (m), किलोग्राम (kg), सेकंड (s), एम्पियर (A), केल्विन (K), मोल (mol), कैंडेला (cd)।\n• सार्थक अंक माप की यथार्थता दर्शाते हैं।\n• विमीय विश्लेषण भौतिक समीकरणों की शुद्धता जाँचने में उपयोगी है।",
                detailedNotesEn = "Dimensional Formulas\n• Velocity: [L T⁻¹] | Acceleration: [L T⁻²]\n• Force: [M L T⁻²] | Work / Energy: [M L² T⁻²]\n• Power: [M L² T⁻³] | Pressure: [M L⁻¹ T⁻²]\n\nLimitation: Dimensional analysis cannot determine dimensionless constants (like ½ or π) and cannot distinguish formulas with identical dimensions.",
                detailedNotesHi = "प्रमुख विमीय सूत्र\n• वेग: [L T⁻¹] | त्वरण: [L T⁻²]\n• बल: [M L T⁻²] | कार्य / ऊर्जा: [M L² T⁻²]\n• शक्ति: [M L² T⁻³] | दाब: [M L⁻¹ T⁻²]",
                quickRevisionEn = "• Force = [M L T⁻²]\n• Work = [M L² T⁻²]\n• 1 AU ≈ 1.496 × 10¹¹ m",
                quickRevisionHi = "• बल = [M L T⁻²]\n• कार्य = [M L² T⁻²]\n• 1 खगोलीय मात्रक ≈ 1.496 × 10¹¹ m",
                textbookRefEn = "NCERT Physics Part I Class 11 – Units and Measurements (Sample Summary)",
                textbookRefHi = "एनसीईआरटी भौतिकी भाग I कक्षा 11 (नमूना सारांश)",
                isPopular = true, addedAt = now - 3_600_000L * 12
            ),
            mcqs = listOf(
                McqEntity(chapterId = 0, questionEn = "What is the dimensional formula of Force?", questionHi = "बल का विमीय सूत्र क्या है?", optionAEn = "[M L T⁻¹]", optionAHi = "[M L T⁻¹]", optionBEn = "[M L T⁻²]", optionBHi = "[M L T⁻²]", optionCEn = "[M L² T⁻²]", optionCHi = "[M L² T⁻²]", optionDEn = "[M⁻¹ L T⁻²]", optionDHi = "[M⁻¹ L T⁻²]", correctIndex = 1, explanationEn = "F = m × a = [M][L T⁻²] = [M L T⁻²].", explanationHi = "F = m × a = [M][L T⁻²] = [M L T⁻²]।")
            )
        )

        addFullChapter(
            dao, subjectIds, 11, "Biology",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "The Living World",
                titleHi = "जीव जगत",
                shortNotesEn = "• Biodiversity refers to the variety and number of organisms present on Earth.\n• Binomial nomenclature (Carolus Linnaeus) gives each species a two-word scientific name: Genus + species.\n• Taxonomic hierarchy: Kingdom → Phylum/Division → Class → Order → Family → Genus → Species.",
                shortNotesHi = "• जैव विविधता पृथ्वी पर पाए जाने वाले जीवों की विभिन्नता और संख्या है।\n• द्विनाम पद्धति (कैरोलस लीनियस) में प्रत्येक जीव का नाम दो शब्दों से बनता है: वंश (Genus) + जाति (species)।\n• वर्गिकी पदानुक्रम: जगत → संघ/प्रभाग → वर्ग → गण → कुल → वंश → जाति।",
                detailedNotesEn = "Rules of Binomial Nomenclature\n• Written in Latin (or Latinised) and printed in italics; underlined separately when handwritten.\n• Genus starts with a capital letter; specific epithet starts with a lowercase letter.\n• Example: Homo sapiens (human), Mangifera indica (mango).",
                detailedNotesHi = "द्विनाम पद्धति के नियम\n• नाम लैटिन में और तिरछे अक्षरों में मुद्रित होते हैं; हाथ से लिखते समय अलग-अलग रेखांकित करते हैं।\n• वंश का पहला अक्षर बड़ा और जाति का पहला अक्षर छोटा होता है।\n• उदाहरण: Homo sapiens (मानव), Mangifera indica (आम)।",
                quickRevisionEn = "• Father of Taxonomy: Linnaeus\n• Mango: Mangifera indica\n• Basic unit of classification: Species",
                quickRevisionHi = "• वर्गिकी के जनक: लीनियस\n• आम: Mangifera indica\n• वर्गीकरण की मूल इकाई: जाति (Species)",
                textbookRefEn = "NCERT Biology Class 11 – Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी जीव विज्ञान कक्षा 11 – पाठ 1 (नमूना सारांश)",
                addedAt = now - 86_400_000L * 2
            )
        )

        addFullChapter(
            dao, subjectIds, 11, "Chemistry",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Some Basic Concepts of Chemistry",
                titleHi = "रसायन विज्ञान की कुछ मूल अवधारणाएँ",
                shortNotesEn = "• One mole equals 6.022 × 10²³ entities (Avogadro's constant, Nₐ).\n• Molarity (M) = moles of solute / volume of solution in litres.\n• Limiting reagent is consumed first and controls the amount of product formed.",
                shortNotesHi = "• 1 मोल में 6.022 × 10²³ कण होते हैं (आवोगाद्रो स्थिरांक, Nₐ)।\n• मोलरता (M) = विलेय के मोल / विलयन का आयतन (लीटर में)।\n• सीमांत अभिकर्मक पहले समाप्त होता है और उत्पाद की मात्रा तय करता है।",
                detailedNotesEn = "Concentration & Laws\n• Molality (m) = moles of solute / mass of solvent in kg (temperature independent).\n• Empirical formula gives simplest whole-number ratio of atoms; Molecular formula gives exact count.",
                detailedNotesHi = "सांद्रता और नियम\n• मोललता (m) = विलेय के मोल / विलायक का द्रव्यमान (kg में)। यह ताप पर निर्भर नहीं करती।\n• मूलानुपाती सूत्र परमाणुओं का सरलतम अनुपात दर्शाता है।",
                quickRevisionEn = "• Nₐ = 6.022 × 10²³ mol⁻¹\n• M = n / V(L)\n• m = n / mass of solvent(kg)",
                quickRevisionHi = "• Nₐ = 6.022 × 10²³ mol⁻¹\n• मोलरता = n / V(L)\n• मोललता = n / विलायक(kg)",
                textbookRefEn = "NCERT Chemistry Part I Class 11 – Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी रसायन भाग I कक्षा 11 – पाठ 1 (नमूना सारांश)",
                addedAt = now - 86_400_000L * 3
            )
        )

        addFullChapter(
            dao, subjectIds, 11, "History",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Writing and City Life",
                titleHi = "लेखन कला और शहरी जीवन",
                shortNotesEn = "• Mesopotamia (between Tigris and Euphrates rivers) saw the earliest urban centres.\n• Cuneiform writing was impressed on clay tablets using a reed stylus.\n• Trade, temple administration, and specialisation drove city growth.",
                shortNotesHi = "• मेसोपोटामिया (दजला और फरात नदियों के बीच) में सबसे पहले शहरों का विकास हुआ।\n• कीलाकार (क्यूनीफॉर्म) लिपि गीली मिट्टी की पट्टियों पर लिखी जाती थी।\n• व्यापार, मंदिर प्रशासन और श्रम विभाजन ने शहरी जीवन को आगे बढ़ाया।",
                detailedNotesEn = "Highlights\n• Uruk, Ur, and Mari were major Mesopotamian cities.\n• Clay tablets recorded grain distribution, trade agreements, and astronomical observations.",
                detailedNotesHi = "मुख्य बिंदु\n• उरुक, उर और मारी मेसोपोटामिया के प्रमुख शहर थे।\n• मिट्टी की पट्टियों पर अनाज वितरण और व्यापार का हिसाब रखा जाता था।",
                quickRevisionEn = "• Rivers: Tigris & Euphrates\n• Script: Cuneiform on clay tablets",
                quickRevisionHi = "• नदियाँ: दजला और फरात\n• लिपि: कीलाकार (मिट्टी की पट्टियाँ)",
                textbookRefEn = "NCERT Themes in World History Class 11 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी विश्व इतिहास के कुछ विषय कक्षा 11 (नमूना सारांश)",
                addedAt = now - 86_400_000L * 5
            )
        )

        // CLASS 12
        addFullChapter(
            dao, subjectIds, 12, "Physics",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Electric Charges and Fields",
                titleHi = "वैद्युत आवेश तथा क्षेत्र",
                shortNotesEn = "• Charge is conserved and quantized: q = ±ne (e = 1.6 × 10⁻¹⁹ C).\n• Coulomb's Law: F = (1 / 4πε₀) · |q₁q₂| / r².\n• Gauss's Law: Φ = ∮ E·dS = q_enclosed / ε₀.",
                shortNotesHi = "• आवेश संरक्षित और क्वांटित होता है: q = ±ne (e = 1.6 × 10⁻¹⁹ C)।\n• कूलॉम का नियम: F = (1 / 4πε₀) · |q₁q₂| / r²।\n• गॉस का नियम: कुल फ्लक्स Φ = q_परिबद्ध / ε₀।",
                detailedNotesEn = "Electric Dipole & Field Lines\n• Electric dipole moment: p = q × 2a (directed from −q to +q).\n• Field lines originate from positive charge, terminate on negative charge, and never intersect.\n• Axial field is twice the equatorial field for a short dipole (2kp/r³ vs kp/r³).",
                detailedNotesHi = "वैद्युत द्विध्रुव और क्षेत्र रेखाएँ\n• द्विध्रुव आघूर्ण: p = q × 2a (दिशा −q से +q)।\n• क्षेत्र रेखाएँ कभी एक-दूसरे को नहीं काटतीं।\n• लघु द्विध्रुव के लिए अक्षीय क्षेत्र निरक्षीय क्षेत्र का दोगुना होता है।",
                quickRevisionEn = "• e = 1.6 × 10⁻¹⁹ C\n• 1/(4πε₀) = 9 × 10⁹ N·m²/C²\n• Gauss's law: Φ = q / ε₀",
                quickRevisionHi = "• e = 1.6 × 10⁻¹⁹ C\n• 1/(4πε₀) = 9 × 10⁹ N·m²/C²\n• गॉस नियम: Φ = q / ε₀",
                textbookRefEn = "NCERT Physics Part I Class 12 – Ch 1 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी भौतिकी भाग I कक्षा 12 – पाठ 1 (नमूना सारांश)",
                isPopular = true, addedAt = now - 3_600_000L * 2
            ),
            mcqs = listOf(
                McqEntity(chapterId = 0, questionEn = "What is the SI unit of electric dipole moment?", questionHi = "वैद्युत द्विध्रुव आघूर्ण का SI मात्रक क्या है?", optionAEn = "C/m", optionAHi = "C/m", optionBEn = "C·m", optionBHi = "C·m", optionCEn = "N/C", optionCHi = "N/C", optionDEn = "V·m", optionDHi = "V·m", correctIndex = 1, explanationEn = "Dipole moment p = q × 2a has SI unit Coulomb-metre (C·m).", explanationHi = "p = q × 2a का SI मात्रक कूलॉम-मीटर (C·m) होता है।")
            )
        )

        addFullChapter(
            dao, subjectIds, 12, "Chemistry",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "Solutions",
                titleHi = "विलयन",
                shortNotesEn = "• Raoult's Law: partial vapour pressure of a volatile component is proportional to its mole fraction.\n• Four colligative properties depend on number of solute particles: RLVP, ΔTb, ΔTf, and osmotic pressure (π = CRT).\n• Van't Hoff factor (i) accounts for dissociation or association.",
                shortNotesHi = "• राउल्ट का नियम: किसी वाष्पशील घटक का आंशिक वाष्प दाब उसके मोल अंश के समानुपाती होता है।\n• चार अणुसंख्य गुणधर्म: वाष्प दाब में आपेक्षिक अवनमन, क्वथनांक उन्नयन, हिमांक अवनमन और परासरण दाब (π = CRT)।\n• वांट हॉफ गुणांक (i) वियोजन या संगुणन को दर्शाता है।",
                detailedNotesEn = "Ideal vs Non-ideal Solutions\n• Ideal solutions obey Raoult's law over the entire concentration range (ΔH_mix = 0, ΔV_mix = 0).\n• Positive deviation: weaker A–B interactions (e.g., ethanol + acetone).\n• Negative deviation: stronger A–B interactions (e.g., chloroform + acetone).",
                detailedNotesHi = "आदर्श और अनादर्श विलयन\n• आदर्श विलयन राउल्ट के नियम का पालन करते हैं (ΔH_mix = 0, ΔV_mix = 0)।\n• धनात्मक विचलन: कमजोर A–B आकर्षण (जैसे एथेनॉल + ऐसीटोन)।\n• ऋणात्मक विचलन: प्रबल A–B आकर्षण (जैसे क्लोरोफॉर्म + ऐसीटोन)।",
                quickRevisionEn = "• ΔTb = i·Kb·m\n• ΔTf = i·Kf·m\n• Osmotic pressure π = i·C·R·T",
                quickRevisionHi = "• ΔTb = i·Kb·m\n• ΔTf = i·Kf·m\n• परासरण दाब π = i·C·R·T",
                textbookRefEn = "NCERT Chemistry Part I Class 12 – Solutions (Sample Summary)",
                textbookRefHi = "एनसीईआरटी रसायन भाग I कक्षा 12 – विलयन (नमूना सारांश)",
                addedAt = now - 3_600_000L * 6
            )
        )

        addFullChapter(
            dao, subjectIds, 12, "Economics",
            ChapterEntity(
                subjectId = 0, chapterNumber = 2,
                titleEn = "National Income Accounting",
                titleHi = "राष्ट्रीय आय का लेखांकन",
                shortNotesEn = "• GDP measures total value of final goods and services produced within domestic territory in a year.\n• Three methods: Value Added (Product), Income, and Expenditure methods.\n• Nominal GDP uses current prices; Real GDP uses constant base-year prices.",
                shortNotesHi = "• सकल घरेलू उत्पाद (GDP) एक वर्ष में देश की घरेलू सीमा के भीतर उत्पादित अंतिम वस्तुओं व सेवाओं का मूल्य है।\n• तीन विधियाँ: मूल्य वर्धित, आय और व्यय विधि।\n• मौद्रिक GDP चालू कीमतों पर और वास्तविक GDP आधार वर्ष की स्थिर कीमतों पर मापी जाती है।",
                detailedNotesEn = "Key Identities\n• GNP = GDP + NFIA (Net Factor Income from Abroad)\n• NNP at Factor Cost (National Income) = GNP_MP − Depreciation − Net Indirect Taxes\n• Expenditure Method: GDP_MP = C + I + G + (X − M)",
                detailedNotesHi = "प्रमुख सूत्र\n• GNP = GDP + विदेशों से शुद्ध कारक आय (NFIA)\n• राष्ट्रीय आय (NNP_FC) = GNP_MP − मूल्यह्रास − शुद्ध अप्रत्यक्ष कर\n• व्यय विधि: GDP_MP = C + I + G + (X − M)",
                quickRevisionEn = "• National Income = NNP at FC\n• Real GDP removes inflation effect\n• GDP = C + I + G + (X − M)",
                quickRevisionHi = "• राष्ट्रीय आय = NNP_FC\n• वास्तविक GDP मुद्रास्फीति हटाती है\n• GDP = C + I + G + (X − M)",
                textbookRefEn = "NCERT Introductory Macroeconomics Class 12 – Ch 2 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी समष्टि अर्थशास्त्र एक परिचय कक्षा 12 – पाठ 2 (नमूना सारांश)",
                addedAt = now - 86_400_000L * 1
            )
        )

        addFullChapter(
            dao, subjectIds, 12, "Political Science",
            ChapterEntity(
                subjectId = 0, chapterNumber = 1,
                titleEn = "The End of Bipolarity",
                titleHi = "दो ध्रुवीयता का अंत",
                shortNotesEn = "• The Soviet Union (USSR) disintegrated in 1991, ending the Cold War and bipolar order.\n• Gorbachev introduced Glasnost (openness) and Perestroika (restructuring).\n• Shock Therapy shifted post-Soviet economies rapidly from state control to market capitalism.",
                shortNotesHi = "• 1991 में सोवियत संघ (USSR) का विघटन हुआ और शीत युद्ध समाप्त हुआ।\n• गोर्बाचेव ने ग्लासनोस्ट (खुलापन) और पेरेस्त्रोइका (पुनर्गठन) सुधार लागू किए।\n• शॉक थेरेपी के अंतर्गत समाजवादी अर्थव्यवस्था को तेजी से पूँजीवादी बाजार व्यवस्था में बदला गया।",
                detailedNotesEn = "Consequences of Disintegration\n• End of Cold War confrontations and arms race.\n• Emergence of US as the dominant power in a unipolar world.\n• Rise of 15 newly independent states including Russia, Ukraine, and Central Asian republics.",
                detailedNotesHi = "विघटन के परिणाम\n• शीत युद्ध और हथियारों की होड़ समाप्त हुई।\n• विश्व राजनीति में अमेरिका एक प्रमुख महाशक्ति बनकर उभरा।\n• रूस, यूक्रेन सहित 15 नए स्वतंत्र देश बने।",
                quickRevisionEn = "• Berlin Wall fell: 9 Nov 1989\n• USSR dissolved: Dec 1991\n• Successor state: Russia",
                quickRevisionHi = "• बर्लिन की दीवार गिरी: 1989\n• सोवियत संघ विघटन: दिसंबर 1991\n• उत्तराधिकारी राज्य: रूस",
                textbookRefEn = "NCERT Contemporary World Politics Class 12 (Sample Summary)",
                textbookRefHi = "एनसीईआरटी समकालीन विश्व राजनीति कक्षा 12 (नमूना सारांश)",
                addedAt = now - 86_400_000L * 3
            )
        )
    }
}
