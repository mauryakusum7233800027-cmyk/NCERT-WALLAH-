package com.example.data

/**
 * Seeds authentic NCERT Class 6–12 structure and clearly labeled SAMPLE study notes,
 * important Q&As, and MCQs in both English and Hindi.
 *
 * Content is original exam-oriented summaries referencing official NCERT textbooks
 * without reproducing copyrighted textbook chapters.
 */
object NcertSeedData {

    data class SubjectKey(val grade: Int, val nameEn: String)

    suspend fun seedIfEmpty(dao: NcertDao) {
        if (dao.getClassCount() > 0) return

        val classIds = mutableMapOf<Int, Long>()
        val classSpecs = listOf(
            StudyClassEntity(
                gradeNumber = 6,
                nameEn = "Class 6",
                nameHi = "कक्षा 6",
                subtitleEn = "Science • Maths • Social Science",
                subtitleHi = "विज्ञान • गणित • सामाजिक विज्ञान"
            ),
            StudyClassEntity(
                gradeNumber = 7,
                nameEn = "Class 7",
                nameHi = "कक्षा 7",
                subtitleEn = "Science • Maths • Social Science",
                subtitleHi = "विज्ञान • गणित • सामाजिक विज्ञान"
            ),
            StudyClassEntity(
                gradeNumber = 8,
                nameEn = "Class 8",
                nameHi = "कक्षा 8",
                subtitleEn = "Science • Maths • Social Science",
                subtitleHi = "विज्ञान • गणित • सामाजिक विज्ञान"
            ),
            StudyClassEntity(
                gradeNumber = 9,
                nameEn = "Class 9",
                nameHi = "कक्षा 9",
                subtitleEn = "Science • Maths • Social Science",
                subtitleHi = "विज्ञान • गणित • सामाजिक विज्ञान"
            ),
            StudyClassEntity(
                gradeNumber = 10,
                nameEn = "Class 10",
                nameHi = "कक्षा 10",
                subtitleEn = "Board Foundation • All Core Subjects",
                subtitleHi = "बोर्ड आधार • सभी मुख्य विषय"
            ),
            StudyClassEntity(
                gradeNumber = 11,
                nameEn = "Class 11",
                nameHi = "कक्षा 11",
                subtitleEn = "Science • Humanities • Economics",
                subtitleHi = "विज्ञान • मानविकी • अर्थशास्त्र"
            ),
            StudyClassEntity(
                gradeNumber = 12,
                nameEn = "Class 12",
                nameHi = "कक्षा 12",
                subtitleEn = "Senior Secondary Board Prep",
                subtitleHi = "उच्च माध्यमिक बोर्ड तैयारी"
            ),
        )
        for (spec in classSpecs) {
            classIds[spec.gradeNumber] = dao.insertClass(spec)
        }

        val subjectIds = mutableMapOf<SubjectKey, Long>()
        suspend fun addSub(
            grade: Int,
            nameEn: String,
            nameHi: String,
            groupEn: String = "",
            groupHi: String = "",
            iconKey: String,
            refEn: String,
            refHi: String,
            order: Int,
        ) {
            val cid = classIds[grade] ?: return
            val id = dao.insertSubject(
                SubjectEntity(
                    classId = cid,
                    nameEn = nameEn,
                    nameHi = nameHi,
                    groupEn = groupEn,
                    groupHi = groupHi,
                    iconKey = iconKey,
                    textbookRefEn = refEn,
                    textbookRefHi = refHi,
                    sortOrder = order,
                )
            )
            subjectIds[SubjectKey(grade, nameEn)] = id
        }

        // Classes 6–8: Science, Mathematics, Social Science (History, Geography, Civics)
        for (g in 6..8) {
            val histBook = when (g) {
                6 -> "Our Pasts – I" to "हमारे अतीत – I"
                7 -> "Our Pasts – II" to "हमारे अतीत – II"
                else -> "Our Pasts – III" to "हमारे अतीत – III"
            }
            val geoBook = when (g) {
                6 -> "The Earth: Our Habitat" to "पृथ्वी: हमारा आवास"
                7 -> "Our Environment" to "हमारा पर्यावरण"
                else -> "Resources and Development" to "संसाधन एवं विकास"
            }
            val civicsBook = when (g) {
                6 -> "Social and Political Life – I" to "सामाजिक एवं राजनीतिक जीवन – I"
                7 -> "Social and Political Life – II" to "सामाजिक एवं राजनीतिक जीवन – II"
                else -> "Social and Political Life – III" to "सामाजिक एवं राजनीतिक जीवन – III"
            }
            addSub(g, "Science", "विज्ञान", iconKey = "science", refEn = "NCERT Science Textbook Class $g", refHi = "एनसीईआरटी विज्ञान कक्षा $g", order = 1)
            addSub(g, "Mathematics", "गणित", iconKey = "math", refEn = "NCERT Mathematics Textbook Class $g", refHi = "एनसीईआरटी गणित कक्षा $g", order = 2)
            addSub(g, "History", "इतिहास", "Social Science", "सामाजिक विज्ञान", "history", "NCERT ${histBook.first}", "एनसीईआरटी ${histBook.second}", 3)
            addSub(g, "Geography", "भूगोल", "Social Science", "सामाजिक विज्ञान", "geography", "NCERT ${geoBook.first}", "एनसीईआरटी ${geoBook.second}", 4)
            addSub(g, "Political Science / Civics", "राजनीति विज्ञान / नागरिक शास्त्र", "Social Science", "सामाजिक विज्ञान", "civics", "NCERT ${civicsBook.first}", "एनसीईआरटी ${civicsBook.second}", 5)
        }

        // Classes 9–10: Science, Mathematics, Social Science (History, Geography, Civics, Economics)
        for (g in 9..10) {
            val part = if (g == 9) "I" else "II"
            val econBook = if (g == 9) "Economics" to "अर्थशास्त्र" else "Understanding Economic Development" to "आर्थिक विकास की समझ"
            addSub(g, "Science", "विज्ञान", iconKey = "science", refEn = "NCERT Science Class $g", refHi = "एनसीईआरटी विज्ञान कक्षा $g", order = 1)
            addSub(g, "Mathematics", "गणित", iconKey = "math", refEn = "NCERT Mathematics Class $g", refHi = "एनसीईआरटी गणित कक्षा $g", order = 2)
            addSub(g, "History", "इतिहास", "Social Science", "सामाजिक विज्ञान", "history", "NCERT India and the Contemporary World – $part", "एनसीईआरटी भारत और समकालीन विश्व – $part", 3)
            addSub(g, "Geography", "भूगोल", "Social Science", "सामाजिक विज्ञान", "geography", "NCERT Contemporary India – $part", "एनसीईआरटी समकालीन भारत – $part", 4)
            addSub(g, "Political Science / Civics", "राजनीति विज्ञान / नागरिक शास्त्र", "Social Science", "सामाजिक विज्ञान", "civics", "NCERT Democratic Politics – $part", "एनसीईआरटी लोकतांत्रिक राजनीति – $part", 5)
            addSub(g, "Economics", "अर्थशास्त्र", "Social Science", "सामाजिक विज्ञान", "economics", "NCERT ${econBook.first}", "एनसीईआरटी ${econBook.second}", 6)
        }

        // Classes 11–12: Stream-specific NCERT subjects only
        addSub(11, "Physics", "भौतिक विज्ञान", "Science Stream", "विज्ञान संकाय", "physics", "NCERT Physics Part I & II (Class 11)", "एनसीईआरटी भौतिकी भाग I एवं II (कक्षा 11)", 1)
        addSub(11, "Chemistry", "रसायन विज्ञान", "Science Stream", "विज्ञान संकाय", "chemistry", "NCERT Chemistry Part I & II (Class 11)", "एनसीईआरटी रसायन भाग I एवं II (कक्षा 11)", 2)
        addSub(11, "Biology", "जीव विज्ञान", "Science Stream", "विज्ञान संकाय", "biology", "NCERT Biology (Class 11)", "एनसीईआरटी जीव विज्ञान (कक्षा 11)", 3)
        addSub(11, "Mathematics", "गणित", "Science / Commerce", "विज्ञान / वाणिज्य", "math", "NCERT Mathematics (Class 11)", "एनसीईआरटी गणित (कक्षा 11)", 4)
        addSub(11, "History", "इतिहास", "Humanities Stream", "मानविकी संकाय", "history", "NCERT Themes in World History", "एनसीईआरटी विश्व इतिहास के कुछ विषय", 5)
        addSub(11, "Geography", "भूगोल", "Humanities Stream", "मानविकी संकाय", "geography", "NCERT Fundamentals of Physical Geography", "एनसीईआरटी भौतिक भूगोल के मूल सिद्धांत", 6)
        addSub(11, "Political Science", "राजनीति विज्ञान", "Humanities Stream", "मानविकी संकाय", "civics", "NCERT Indian Constitution at Work", "एनसीईआरटी भारत का संविधान: सिद्धांत और व्यवहार", 7)
        addSub(11, "Economics", "अर्थशास्त्र", "Commerce / Humanities", "वाणिज्य / मानविकी", "economics", "NCERT Statistics & Microeconomics", "एनसीईआरटी सांख्यिकी एवं व्यष्टि अर्थशास्त्र", 8)

        addSub(12, "Physics", "भौतिक विज्ञान", "Science Stream", "विज्ञान संकाय", "physics", "NCERT Physics Part I & II (Class 12)", "एनसीईआरटी भौतिकी भाग I एवं II (कक्षा 12)", 1)
        addSub(12, "Chemistry", "रसायन विज्ञान", "Science Stream", "विज्ञान संकाय", "chemistry", "NCERT Chemistry Part I & II (Class 12)", "एनसीईआरटी रसायन भाग I एवं II (कक्षा 12)", 2)
        addSub(12, "Biology", "जीव विज्ञान", "Science Stream", "विज्ञान संकाय", "biology", "NCERT Biology (Class 12)", "एनसीईआरटी जीव विज्ञान (कक्षा 12)", 3)
        addSub(12, "Mathematics", "गणित", "Science / Commerce", "विज्ञान / वाणिज्य", "math", "NCERT Mathematics Part I & II (Class 12)", "एनसीईआरटी गणित भाग I एवं II (कक्षा 12)", 4)
        addSub(12, "History", "इतिहास", "Humanities Stream", "मानविकी संकाय", "history", "NCERT Themes in Indian History", "एनसीईआरटी भारतीय इतिहास के कुछ विषय", 5)
        addSub(12, "Geography", "भूगोल", "Humanities Stream", "मानविकी संकाय", "geography", "NCERT Fundamentals of Human Geography", "एनसीईआरटी मानव भूगोल के मूल सिद्धांत", 6)
        addSub(12, "Political Science", "राजनीति विज्ञान", "Humanities Stream", "मानविकी संकाय", "civics", "NCERT Contemporary World Politics", "एनसीईआरटी समकालीन विश्व राजनीति", 7)
        addSub(12, "Economics", "अर्थशास्त्र", "Commerce / Humanities", "वाणिज्य / मानविकी", "economics", "NCERT Introductory Macroeconomics", "एनसीईआरटी समष्टि अर्थशास्त्र एक परिचय", 8)

        val now = System.currentTimeMillis()
        NcertSeedClasses6to9.seed(dao, subjectIds, now)
        NcertSeedClasses10to12.seed(dao, subjectIds, now)
    }
}
